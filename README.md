# Marketplace de Serviços Locais — Microsserviços (Sprint 07)

| Serviço | Porta | Banco isolado (H2 em arquivo) | Chama |
|---|---|---|---|
| profissionais-service | 8081 | `./data/profissionais_db` | — |
| agendamentos-service | 8082 | `./data/agendamentos_db` | Profissionais (`GET /profissionais/{id}`) |
| avaliacoes-service | 8083 | `./data/avaliacoes_db` | Agendamentos (`GET /agendamentos/{id}`) e Profissionais (`PATCH /profissionais/{id}/nota-media`) |

## Como subir (um terminal por serviço)
```bash
cd profissionais-service && mvn spring-boot:run
cd agendamentos-service  && mvn spring-boot:run
cd avaliacoes-service    && mvn spring-boot:run
```
Requisitos: Java 17+ e Maven 3.9+. Cada serviço sobe de forma independente; a ordem acima só importa para testar a integração.

## Testes unitários
```bash
mvn test        # dentro de cada pasta de serviço
```

## Fluxo de integração para evidências (Parte IV)
1. `POST :8081/profissionais` — cadastrar um profissional.
2. `POST :8082/agendamentos` — criar agendamento (consulta o Profissionais).
3. `PUT :8082/agendamentos/1/status` — CONFIRMADO e depois CONCLUIDO.
4. `POST :8083/avaliacoes` — avaliar (consulta o Agendamentos e atualiza a nota no Profissionais).
5. `GET :8081/profissionais/1` — conferir `notaMedia` atualizada.
Cada serviço tem um `requests.http` com as requisições prontas, inclusive os casos de erro.

Atenção ao gateway: `/profissionais/{id}/historico` (Agendamentos) e `/profissionais/{id}/media` (Avaliações)
compartilham o prefixo `/profissionais` com o serviço de Profissionais; o roteamento deve ser por caminho completo.

## NE-87 a NE-91

| Item | Alteração |
| --- | --- |
| NE-87 | Inspeção dos três módulos Maven e das dependências REST indicadas na tabela acima |
| NE-88 | Perfil Spring `prod`, configuração por ambiente e verificação de saúde |
| NE-89 | Dockerfiles e Blueprint Render com um PostgreSQL por serviço |
| NE-90 | GitHub Actions com testes dos três módulos e publicação condicionada à aprovação dos testes |
| NE-91 | Guia de execução, publicação e verificação neste README |

### Variáveis do perfil `prod`

| Variável | Onde usar | Valor |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | Todos | `prod` |
| `PORT` | Todos | `8080` por padrão na imagem e `10000` no Render |
| `DB_URL` | Todos | JDBC do banco próprio, como `jdbc:postgresql://localhost:5432/profissionais_db` |
| `DB_USER`, `DB_PASSWORD` | Todos | Credenciais exclusivas do banco do serviço |
| `RENDER_POSTGRES_URI` | Render | URI privada injetada pelo Blueprint. O script de inicialização deriva a JDBC URL quando `DB_URL` não foi fornecida |
| `PROFISSIONAIS_BASE_URL` | Agendamentos e Avaliações | URL HTTP do serviço de Profissionais |
| `AGENDAMENTOS_BASE_URL` | Avaliações | URL HTTP do serviço de Agendamentos |
| `PROFISSIONAIS_HOSTPORT`, `AGENDAMENTOS_HOSTPORT` | Render | Alternativas às respectivas URLs completas, preenchidas pela rede privada do Blueprint |
| `PROFISSIONAIS_TIMEOUT_MS`, `AGENDAMENTOS_TIMEOUT_MS` | Clientes REST correspondentes | Padrão de 5000 ms em produção |
| `DB_DDL_AUTO` | Todos | `update` por padrão para criar as tabelas na primeira inicialização. Para um ambiente com migrações controladas, aplique-as e use `validate` |

No perfil padrão, cada serviço ainda usa seu próprio H2 em arquivo. O perfil `postgres` anterior continua disponível para desenvolvimento. Em `prod`, o console H2 fica desativado e `GET /actuator/health` informa a saúde da aplicação e do banco sem mostrar detalhes.

### Rodar os testes e construir as imagens

Na raiz, execute com Maven 3.9+ e Java 17. Cada módulo tem seu próprio POM.

```sh
mvn -B -ntp -f profissionais-service/pom.xml verify
mvn -B -ntp -f agendamentos-service/pom.xml verify
mvn -B -ntp -f avaliacoes-service/pom.xml verify
```

Com Docker em execução, use a raiz como contexto para os três builds.

```sh
docker build -f profissionais-service/Dockerfile -t marketplace-profissionais .
docker build -f agendamentos-service/Dockerfile -t marketplace-agendamentos .
docker build -f avaliacoes-service/Dockerfile -t marketplace-avaliacoes .
```

Para executar as imagens localmente, crie uma rede com `docker network create marketplace` e disponibilize nela três bancos PostgreSQL com credenciais próprias. Crie um arquivo `.env` por serviço a partir de `.env.example`, ajuste a JDBC URL para o endereço do respectivo banco acessível ao contêiner e defina as URLs das APIs auxiliares indicadas no modelo. Com a porta interna em `8080`, execute:

```sh
docker run -d --network marketplace --name profissionais -p 8081:8080 --env-file profissionais-service/.env marketplace-profissionais
docker run -d --network marketplace --name agendamentos -p 8082:8080 --env-file agendamentos-service/.env marketplace-agendamentos
docker run -d --network marketplace --name avaliacoes -p 8083:8080 --env-file avaliacoes-service/.env marketplace-avaliacoes
```

### Publicar no GitHub e provisionar o Render

1. Entre no GitHub com sua conta e confirme que tem permissão para propor alterações em `JAWI05/marketplace-microsservicos`. Extraia o ZIP e copie o conteúdo para uma branch do repositório, incluindo `.github` e os arquivos que começam com ponto. Abra um pull request para `main`.
2. Em **Actions**, confira os três jobs de verificação. Cada job executa `mvn verify` e constrói a imagem do serviço. Faça o merge quando os três passarem.
3. Entre no Render com sua conta. Em **New → Blueprint**, conecte o repositório e selecione a branch `main` e o arquivo `render.yaml`. Confira os três serviços web e os três bancos, a região e o custo exibido antes de aplicar. O primeiro deploy faz parte do provisionamento e pode começar assim que o Blueprint for aplicado.
4. No Render, confira se os três serviços ficaram saudáveis e se **Auto-Deploy** está desligado em cada um. Se quiser que toda alteração de infraestrutura também seja aplicada manualmente após o CI, desative o **Auto Sync** do Blueprint. Mudanças de configuração e sincronizações podem disparar deploys independentemente dos hooks.
5. Em cada serviço, copie o **Deploy Hook** em **Settings → Deploy**. No GitHub, abra **Settings → Secrets and variables → Actions → Secrets** e cadastre `RENDER_DEPLOY_HOOK_PROFISSIONAIS`, `RENDER_DEPLOY_HOOK_AGENDAMENTOS` e `RENDER_DEPLOY_HOOK_AVALIACOES`, cada um com o endereço do serviço correspondente.
6. Em **Actions → Variables**, crie a variável de repositório `RENDER_CD_ENABLED` com o valor `true`. Para verificar o fluxo, rode **CI e CD → Run workflow** na `main`. A publicação também é solicitada após pushes na `main`, sempre depois que os três jobs passam. O workflow envia o SHA testado e ignora uma execução antiga se a `main` tiver avançado.
7. Confira **Events** no Render para confirmar que o SHA entrou no ar em cada serviço. O HTTP 200 ou 202 do hook confirma apenas a aceitação da solicitação. Se precisar pausar os próximos disparos pelo GitHub, remova a variável de habilitação ou mude seu valor para `false`.

### Verificar as APIs e registrar evidências

1. Copie as três URLs HTTPS do painel Render. Em cada uma, solicite `GET /actuator/health` e confira HTTP 200 com `{"status":"UP"}`.
2. Use os arquivos `requests.http` ou importe as requisições em Postman ou Insomnia. Troque os endereços locais pelas URLs de cada serviço e use os IDs das respostas. Prefira IDs de usuários novos e um horário futuro.
3. Crie um profissional (201), consulte por ID (200) e teste o filtro geográfico ou de preço. Crie um agendamento para o profissional (201) e confirme com `PUT /agendamentos/{id}/status`. Antes de concluir, tente avaliar e confira o 422.
4. Atualize o agendamento para `CONCLUIDO`. Registre a avaliação (201) e consulte a média. Confira também a nota média sincronizada no cadastro do profissional.
5. Envie uma nota fora do intervalo para obter 400 e consulte um profissional inexistente para obter 404. Capture o método, caminho, código HTTP e resposta sem exibir credenciais. Registre as evidências no Jira após executar as verificações.

### Custos e persistência

O Blueprint escolhe três serviços web de 512 MB e três bancos PostgreSQL de 256 MB com 1 GB de disco cada. Pelos preços de referência, são **US$ 39/mês** em computação (3 × US$ 7 + 3 × US$ 6), antes de adicionais, franquias excedidas, plano do workspace e impostos. Confira o orçamento exibido antes de criar os recursos. [Preços do Render](https://render.com/pricing).

O PostgreSQL gerenciado mantém os dados quando uma imagem é substituída. O disco dos contêineres é efêmero e dados H2 existentes exigem migração separada. Cada banco tem credenciais próprias e o acesso público ao banco está bloqueado. Faça backup antes de excluir um banco ou alterar o esquema. [PostgreSQL no Render](https://render.com/docs/postgresql).

O PostgreSQL gratuito do Render é limitado a um por workspace e expira em 30 dias. Serviços web gratuitos também suspendem após inatividade e não recebem tráfego privado de outros serviços. Isso impede reproduzir o Blueprint com três bancos gratuitos e as mesmas conexões internas. [Limites do plano gratuito](https://render.com/docs/free) · [Rede privada](https://render.com/docs/private-network).

As três APIs do Blueprint têm endereços públicos e o código atual não implementa autenticação. Use dados fictícios na demonstração.

[Referência do Blueprint](https://render.com/docs/blueprint-spec) · [Deploy Hooks do Render](https://render.com/docs/deploy-hooks).
