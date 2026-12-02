# Microsserviço Profissionais

Marketplace de Serviços Locais — Sprint 07. Responsável pelo perfil profissional, busca por filtros e cálculo de distância.

## Requisitos
- Java 17 ou superior
- Maven 3.9+

## Como executar
```bash
mvn spring-boot:run
```
O serviço sobe na porta **8081**. Para testar o executável:
```bash
mvn clean package
java -jar target/profissionais-service-1.0.0.jar
```

## Persistência (banco isolado)
- Banco exclusivo do serviço (database-per-service): H2 em arquivo, criado em `./data/profissionais_db`. Nenhum outro serviço acessa esse banco.
- As tabelas são criadas automaticamente pelo mapeamento JPA (`ddl-auto: update`): `profissionais` e `profissional_especialidades`.
- Console do H2: http://localhost:8081/h2-console (JDBC URL `jdbc:h2:file:./data/profissionais_db`, usuário `sa`, senha vazia).
- PostgreSQL (opcional): `mvn spring-boot:run -Dspring-boot.run.profiles=postgres`, configurando `DB_URL`, `DB_USER` e `DB_PASSWORD`.
- O vínculo com o serviço de Usuários é apenas o `usuarioId` (sem chave estrangeira entre bancos).

## Endpoints
| Método | Endpoint | Finalidade | Sucesso | Erros |
|---|---|---|---|---|
| POST | `/profissionais` | Cadastra perfil | 201 | 400, 409 |
| GET | `/profissionais` | Busca com filtros | 200 | 400 |
| GET | `/profissionais/{id}` | Consulta um perfil (usado por Agendamentos) | 200 | 404 |
| PUT | `/profissionais/{id}` | Atualiza o perfil | 200 | 400, 404, 422 |
| PATCH | `/profissionais/{id}/nota-media` | Uso interno: Avaliações sincroniza a cópia da nota média | 200 | 400, 404 |

### Filtros da busca (todos opcionais)
`cidade`, `especialidade`, `precoMax`, `notaMin`, `lat` + `lng` (origem para calcular `distanciaKm`), `raioKm` (exige `lat` e `lng`).
Somente profissionais ativos são retornados.
Ordenação: com `lat`/`lng`, do mais próximo ao mais distante; sem origem, maior nota e depois menor preço.

### Regras de negócio
- Um usuário só pode ter um perfil profissional (409 se repetir).
- Nome, cidade, ao menos uma especialidade e preço médio maior que zero são obrigatórios.
- Latitude e longitude são informadas juntas (ou nenhuma) e dentro do intervalo válido.
- Nota média entre 0 e 5.
- Não é permitido trocar o `usuarioId` de um perfil (422).

## Exemplos (curl)
```bash
curl -i -X POST http://localhost:8081/profissionais -H "Content-Type: application/json" -d '{
  "usuarioId": 10, "nome": "Carlos Silva", "especialidades": ["Eletricista", "Instalações"],
  "precoMedio": 120.00, "cidade": "São Paulo", "latitude": -23.5505, "longitude": -46.6333 }'

curl "http://localhost:8081/profissionais?cidade=São Paulo&precoMax=150&notaMin=4"
curl "http://localhost:8081/profissionais?especialidade=eletricista&lat=-23.56&lng=-46.65&raioKm=10"
curl http://localhost:8081/profissionais/1
curl -i http://localhost:8081/profissionais/999        # 404

curl -X PATCH http://localhost:8081/profissionais/1/nota-media -H "Content-Type: application/json" \
  -d '{"notaMedia": 4.6, "totalAvaliacoes": 12}'
```

Erros seguem o formato:
```json
{ "status": 400, "erro": "Bad Request", "mensagem": "Dados inválidos na requisição",
  "detalhes": ["precoMedio: deve ser maior que zero"], "timestamp": "2026-11-02T12:00:00Z" }
```
