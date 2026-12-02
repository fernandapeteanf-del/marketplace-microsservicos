# Microsserviço Agendamentos

Marketplace de Serviços Locais — Sprint 07. Controla a agenda, o status do serviço e o histórico.

## Executar
```bash
mvn spring-boot:run      # porta 8082 (suba antes o Profissionais, porta 8081)
```
Banco isolado: H2 em arquivo (`./data/agendamentos_db`), console em http://localhost:8082/h2-console.
PostgreSQL: perfil `postgres` (variáveis `DB_URL`, `DB_USER`, `DB_PASSWORD`).

## Estrutura
`domain` · `repository` · `dto` · `service` · `controller` · `client` (chamadas REST a outros serviços) · `config` · `exception`.

## Endpoints
| Método | Endpoint | Finalidade | Sucesso | Erros |
|---|---|---|---|---|
| POST | `/agendamentos` | Cria o agendamento | 201 | 400, 409, 422, 503 |
| GET | `/agendamentos/{id}` | Consulta (usado por Avaliações) | 200 | 404 |
| PUT | `/agendamentos/{id}/status` | Altera o status | 200 | 400, 404, 422 |
| DELETE | `/agendamentos/{id}` | Cancela | 204 | 404, 422 |
| GET | `/profissionais/{id}/historico` | Histórico do profissional | 200 | - |

## Comunicação REST (obrigatória na Sprint)
- **Quem inicia:** Agendamentos. **Quem recebe:** Profissionais.
- **Endpoint:** `GET {profissionais.base-url}/profissionais/{id}` (padrão `http://localhost:8081`).
- **Dados enviados:** apenas o id na URL. **Resposta usada:** `id`, `nome`, `precoMedio`, `ativo`.
- **Falhas:** profissional 404 ou inativo -> 422 (nada é gravado); serviço fora do ar, timeout (2 s) ou erro -> 503 (nada é gravado).
- Se `valor` não for enviado, usa o `precoMedio` do profissional.

## Regras de negócio
- Data/hora no futuro.
- Profissional deve existir e estar ativo.
- Mesmo profissional não pode ter dois agendamentos não cancelados no mesmo horário (409).
- Transições: SOLICITADO -> CONFIRMADO -> CONCLUIDO; cancelamento a partir de SOLICITADO ou CONFIRMADO. Concluído e cancelado são finais (422).
- Cancelar serviço concluído é proibido (422).

## Exemplos (curl)
```bash
curl -i -X POST http://localhost:8082/agendamentos -H "Content-Type: application/json" -d '{
  "clienteId": 5, "profissionalId": 1, "dataHora": "2030-01-15T14:00:00", "descricao": "Trocar tomadas" }'
curl http://localhost:8082/agendamentos/1
curl -i -X PUT http://localhost:8082/agendamentos/1/status -H "Content-Type: application/json" -d '{"status":"CONFIRMADO"}'
curl http://localhost:8082/profissionais/1/historico
curl -i -X DELETE http://localhost:8082/agendamentos/1
```

## Testes unitários sugeridos
Criar com profissional válido · rejeitar profissional inexistente/inativo · rejeitar horário ocupado · rejeitar data passada ·
impedir cancelar concluído · transições de status · propagar `ServicoIndisponivelException`. O `ProfissionalClient` e o `Clock` são injetados, então podem ser simulados com Mockito.
