# Microsserviço Avaliações

Marketplace de Serviços Locais — Sprint 07. Reputação e confiança: notas e comentários.

## Executar
```bash
mvn spring-boot:run      # porta 8083 (para avaliar de verdade, suba também Agendamentos 8082 e Profissionais 8081)
```
Banco isolado: H2 em arquivo (`./data/avaliacoes_db`), console em http://localhost:8083/h2-console.
PostgreSQL: perfil `postgres` (variáveis `DB_URL`, `DB_USER`, `DB_PASSWORD`).

## Estrutura
`domain` · `repository` · `dto` · `service` · `controller` · `client` · `config` · `exception`.

## Endpoints
| Método | Endpoint | Finalidade | Sucesso | Erros |
|---|---|---|---|---|
| POST | `/avaliacoes` | Registra avaliação | 201 | 400, 409, 422, 503 |
| GET | `/avaliacoes/media?profissionalId=` | Nota média do profissional | 200 | 400 |
| GET | `/profissionais/{id}/media` | Idem, por caminho | 200 | - |

## Comunicação REST (obrigatória na Sprint)
- **Quem inicia:** Avaliações. **Quem recebe:** Agendamentos.
- **Endpoint:** `GET {agendamentos.base-url}/agendamentos/{id}` (padrão `http://localhost:8082`).
- **Dados enviados:** apenas o id na URL. **Resposta usada:** `id`, `clienteId`, `profissionalId`, `status`.
- **Falhas:** agendamento 404, não concluído ou de outro cliente -> 422; serviço fora do ar, timeout (2 s) ou erro -> 503 (nada é gravado).
- Após gravar, envia `PATCH /profissionais/{id}/nota-media` ao Profissionais para atualizar a cópia da nota. Falha nessa etapa só gera log; a avaliação permanece gravada.

## Regras de negócio
- Nota de 1 a 5.
- Só avalia atendimento CONCLUIDO, e somente o cliente do agendamento.
- Um agendamento só pode ser avaliado uma vez (409).
- Média aritmética com 2 casas decimais; sem avaliações, 0.00.

## Exemplos (curl)
```bash
curl -i -X POST http://localhost:8083/avaliacoes -H "Content-Type: application/json" -d '{
  "agendamentoId": 1, "clienteId": 5, "nota": 5, "comentario": "Ótimo atendimento" }'
curl "http://localhost:8083/avaliacoes/media?profissionalId=1"
curl http://localhost:8083/profissionais/1/media
```

## Testes unitários sugeridos
Aceitar nota de 1 a 5 e rejeitar fora do intervalo · calcular média · impedir avaliar atendimento não concluído ·
impedir avaliação duplicada · propagar `ServicoIndisponivelException`. Os clientes REST são interfaces, então podem ser simulados com Mockito.
