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
