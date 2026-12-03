# Marketplace de Serviços Locais — Sprints 7 e 8

O projeto permite cadastrar e buscar profissionais, agendar atendimentos e registrar avaliações após a conclusão do serviço. São três APIs REST independentes em Java 17 e Spring Boot, cada uma com seu próprio banco.

## Demonstração no Render gratuito

| Serviço | Endereço público | Teste de saúde |
| --- | --- | --- |
| Profissionais | [API de Profissionais](https://marketplace-profissionais.onrender.com) | [Ver status](https://marketplace-profissionais.onrender.com/actuator/health) |
| Agendamentos | [API de Agendamentos](https://marketplace-agendamentos.onrender.com) | [Ver status](https://marketplace-agendamentos.onrender.com/actuator/health) |
| Avaliações | [API de Avaliações](https://marketplace-avaliacoes.onrender.com) | [Ver status](https://marketplace-avaliacoes.onrender.com/actuator/health) |

Cada serviço usa o perfil `render-free` e um banco H2 isolado em memória. Os dados são apagados quando a instância para ou reinicia. Se uma instância estiver suspensa por inatividade, abra o teste de saúde e aguarde `UP` antes de usar a API. Use dados fictícios na demonstração, pois as APIs estão públicas.

O fluxo completo foi validado na nuvem. Cadastramos um profissional, criamos e concluímos um agendamento, registramos uma avaliação e consultamos o perfil. A resposta mostrou **nota média 5,00 e 1 avaliação**.

A [execução CI e CD #4](https://github.com/fernandapeteanf-del/marketplace-microsservicos/actions/runs/47158903691) passou nas três verificações. O [job de deploy](https://github.com/fernandapeteanf-del/marketplace-microsservicos/actions/runs/47158903691/job/144441166915) recebeu HTTP 200 nos três pedidos e o painel do Render confirmou os três serviços como **Live** no commit `f84940f`.

## Executar localmente

Requisitos: Java 17 e Maven 3.9 ou superior. Na raiz do repositório, abra um terminal separado para cada comando.

```sh
mvn -f profissionais-service/pom.xml spring-boot:run
mvn -f agendamentos-service/pom.xml spring-boot:run
mvn -f avaliacoes-service/pom.xml spring-boot:run
```

| Serviço | Porta local | Banco H2 em arquivo | Integração |
| --- | --- | --- | --- |
| Profissionais | 8081 | `./data/profissionais_db` | Expõe cadastro, consulta e atualização de perfis |
| Agendamentos | 8082 | `./data/agendamentos_db` | Consulta Profissionais com `GET /profissionais/{id}` |
| Avaliações | 8083 | `./data/avaliacoes_db` | Consulta Agendamentos e atualiza a média em Profissionais |

## Testes automatizados e build

```sh
mvn -B -ntp -f profissionais-service/pom.xml verify
mvn -B -ntp -f agendamentos-service/pom.xml verify
mvn -B -ntp -f avaliacoes-service/pom.xml verify
```

Foram aprovados 30 testes automatizados: 11 de Profissionais, 7 de Agendamentos e 12 de Avaliações. Para criar as imagens Docker, use a raiz do repositório como contexto.

```sh
docker build -f profissionais-service/Dockerfile -t marketplace-profissionais .
docker build -f agendamentos-service/Dockerfile -t marketplace-agendamentos .
docker build -f avaliacoes-service/Dockerfile -t marketplace-avaliacoes .
```

## Reproduzir o fluxo de integração

Use os arquivos `requests.http` de cada serviço. Para rodar na nuvem, troque os endereços locais pelas URLs do Render e verifique se os três testes de saúde retornam `UP`.

1. Cadastre um profissional com `POST /profissionais` e anote o ID retornado.
2. Crie um agendamento com `POST /agendamentos` usando o ID do profissional e um horário futuro. Guarde o ID retornado.
3. Envie `CONFIRMADO` e depois `CONCLUIDO` para `PUT /agendamentos/{id}/status`.
4. Envie a nota de 1 a 5 em `POST /avaliacoes`, usando o ID do agendamento e o mesmo cliente. Avaliações consulta Agendamentos e envia a média para `PATCH /profissionais/{id}/nota-media`.
5. Consulte `GET /profissionais/{id}` e confira `notaMedia` e `totalAvaliacoes`.

Nos testes locais, uma nota fora do intervalo retornou HTTP 400, um profissional inexistente retornou HTTP 404 e uma avaliação antes da conclusão retornou HTTP 422.

## Configurar a demonstração gratuita no Render

No Render, crie um **Web Service** para cada módulo. Selecione a branch `main`, o runtime **Docker** e o plano **Free**. Deixe **Root Directory** vazio, o contexto Docker em `.` e configure **Health Check Path** como `/actuator/health`.

| Serviço | Dockerfile Path | Variáveis adicionais |
| --- | --- | --- |
| Profissionais | `./profissionais-service/Dockerfile` | Nenhuma |
| Agendamentos | `./agendamentos-service/Dockerfile` | `PROFISSIONAIS_BASE_URL` |
| Avaliações | `./avaliacoes-service/Dockerfile` | `PROFISSIONAIS_BASE_URL`, `AGENDAMENTOS_BASE_URL` |

Defina `SPRING_PROFILES_ACTIVE=render-free` nos três serviços. Nas variáveis de integração, use as URLs HTTPS públicas dos serviços publicados, sem o caminho `/actuator/health`. O perfil usa a porta fornecida pelo Render e desativa o console do H2.

O arquivo `render.yaml` descreve a alternativa paga com PostgreSQL gerenciado e o perfil `prod`. Ele fica como referência para um ambiente com persistência. Para a demonstração gratuita, crie os serviços pelo painel conforme os passos acima. [Limites do plano gratuito](https://render.com/docs/free)

## CI e CD pelo GitHub Actions

O workflow `.github/workflows/ci-cd.yml` executa `mvn verify` e valida o build Docker de cada serviço. O deploy depende do sucesso das três verificações e roda em pushes para a `main` ou em execuções manuais na `main`, quando `RENDER_CD_ENABLED=true`.

1. No Render, coloque **Auto-Deploy** em **Off** nos três serviços.
2. Copie o **Deploy Hook** de cada serviço e salve o endereço correspondente em **Settings → Secrets and variables → Actions → Secrets** no GitHub. Use `RENDER_DEPLOY_HOOK_PROFISSIONAIS`, `RENDER_DEPLOY_HOOK_AGENDAMENTOS` e `RENDER_DEPLOY_HOOK_AVALIACOES`.
3. Na aba **Variables**, defina `RENDER_CD_ENABLED=true`. Em **Actions → CI e CD → Run workflow**, selecione a branch `main`.
4. Confira as três verificações e o job de deploy. Depois, no Render, confirme que o mesmo commit aparece como **Live** e que o gatilho do deploy foi **Deploy Hook**.

Guarde os Deploy Hooks apenas nos segredos do GitHub. A resposta HTTP do hook confirma a aceitação da solicitação. O painel do Render confirma a conclusão do deploy. [Documentação de Deploy Hooks](https://render.com/docs/deploy-hooks)

## Tarefas do Sprint 8

| Jira | Entrega |
| --- | --- |
| NE-87 | Perfil `render-free`, variáveis de ambiente e teste de saúde |
| NE-88 | Três Web Services Free no Render, com Docker e H2 em memória |
| NE-89 | CI dos três serviços com testes e construção das imagens Docker |
| NE-90 | Deploy disparado pelo GitHub Actions e confirmado nos três serviços |
| NE-91 | Validação do fluxo na nuvem e documentação de reprodução |
