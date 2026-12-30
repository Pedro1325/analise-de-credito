# ms-analise — análise de crédito

Microserviço Spring Boot (Java 21) que consome propostas pendentes via RabbitMQ, executa estratégias de pontuação, salva a análise no PostgreSQL e publica o resultado.

## Fluxo da mensagem

1. Um produtor publica a proposta em JSON na fila durável `proposta-pendente.ms-analise`.
2. `PropostaEmAnaliseListener` recebe a mensagem (desserializada via `JacksonJsonMessageConverter`) e chama `AnaliseCreditoService.analisar`.
3. Se a proposta for `null`, `AnaliseCreditoService` lança `IllegalArgumentException` fora do bloco `try/catch` — sem publicar resposta no exchange — e a mensagem vai para a DLQ `proposta-pendente.ms-analise.dlq` (`default-requeue-rejected=false`).
4. Antes de executar qualquer estratégia, `Dados.validar` valida os dados de entrada (sem depender de `@Order`): campos obrigatórios (`usuario`, `cpf`, `renda`, `valorSolicitado`, `prazoPagamento`), CPF com 11 dígitos, `renda` e `valorSolicitado` finitos e `> 0`, e `prazoPagamento > 0`.
5. As estratégias de `CalculoPonto` são executadas em ordem (`@Order`): `NomeNegativado`, `PontuacaoScore`, `OutrosEmprestimos`, `PrazoPagamento` e `RendaCompativel`.
6. Se a soma for **maior que 400**, `aprovada = true` e `observacao = null`; se for `<= 400`, `aprovada = false` e `observacao = "Pontuação insuficiente"`. Se `Dados.validar` ou alguma estratégia lançar `StrategyException`, `aprovada = false` e `observacao` recebe a mensagem da exceção.
7. A análise (aprovada ou reprovada) é salva na tabela `propostas_analisadas` antes da publicação. Se a mesma proposta chegar de novo, a linha é atualizada em vez de duplicada (`proposta_id` é único). Se a gravação falhar, nada é publicado e a mensagem segue o fluxo de retry do item 9.
8. `NotificacaoRabbitService` publica a proposta resultante no exchange fanout `proposta-concluida.ex` com publisher confirms (`correlated`) e `mandatory=true`. Se o broker rejeitar (NACK) ou retornar a mensagem por não haver fila ligada ao exchange, o evento é registrado em log (sem expor CPF/body). Para recebê-la, o consumidor precisa ligar uma fila ao exchange; sem fila ligada, a mensagem é descartada após o retorno.
9. Erros de processamento fora de `StrategyException` passam por retry local stateless com backoff exponencial (até 3 retries após a tentativa inicial: `1s`, `2s`, `4s`, teto `5s`, configurados em `application.properties`) antes de irem para a DLQ `proposta-pendente.ms-analise.dlq` (`default-requeue-rejected=false`).

## Mensagem de entrada (JSON)

```json
{"id": 1, "valorSolicitado": 5000, "prazoPagamento": 24,
 "usuario": {"nome": "Maria", "cpf": "700.000.000-01", "renda": 10000}}
```

A saída é a mesma proposta com `aprovada` e `observacao` preenchidos.

## Tabela de pontuação (aprovada se soma > 400)

| Ordem | Estratégia | Regra | Pontos / Resultado |
|---|---|---|---|
| 1 | `NomeNegativado` | Simulado: CPF termina em `0` | Reprova (`Nome negativado`); senão `100` |
| 2 | `PontuacaoScore` | Simulado: 3 primeiros dígitos do CPF | `< 200` reprova (`Score de crédito muito baixo`); `200–400`: `150`; `401–600`: `180`; `> 600`: `220` |
| 3 | `OutrosEmprestimos` | Simulado: penúltimo dígito do CPF | Par: `80`; ímpar: `0` |
| 4 | `PrazoPagamento` | Prazo em meses | `<= 0` reprova (`Prazo de pagamento inválido`); `1–119`: `80`; `>= 120`: `0` |
| 5 | `RendaCompativel` | Renda vs. valor solicitado | Renda ou valor `<= 0`/não finito reprova; `renda > valorSolicitado`: `100`; senão `0` |

## Banco de dados

Exige um PostgreSQL ativo com o banco criado (o `docker-compose.yml` sobe apenas o RabbitMQ):

```sql
CREATE DATABASE analise_credito;
```

O Hibernate cria a tabela `propostas_analisadas` ao iniciar a aplicação (`ddl-auto=update`).

| Variável | Padrão |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/analise_credito` |
| `DB_USERNAME` | `postgres` |
| `DB_PASSWORD` | obrigatória, sem valor padrão |

Os testes usam H2 em memória e não precisam do PostgreSQL.

`PropostaAnalisada` (tabela) é separada de `Proposta` (mensagem do RabbitMQ), para que o banco possa mudar sem alterar o contrato da mensagem.

## Como rodar

```bash
docker compose up -d
export DB_PASSWORD=sua_senha
./mvnw spring-boot:run
./mvnw test
```

No Windows PowerShell, defina `$env:DB_PASSWORD="sua_senha"` e use `.\mvnw.cmd spring-boot:run` e `.\mvnw.cmd test`.

Para rodar também `RabbitMQIntegrationTest` localmente (exige RabbitMQ ativo via `docker compose up -d`), defina `RABBITMQ_IT=true` antes de executar os testes (no PowerShell: `$env:RABBITMQ_IT="true"; .\mvnw.cmd test`).

Painel do RabbitMQ: http://localhost:15672 (`pedro` / `admin` — apenas para desenvolvimento local).

Variáveis de ambiente aceitas: `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USERNAME` e `RABBITMQ_PASSWORD`.

O workflow do GitHub Actions (`.github/workflows/ci.yml`) sobe um serviço `rabbitmq:4-management` e executa `./mvnw -B test` com `RABBITMQ_IT=true` e Java 21 a cada `push` e `pull_request`.

## Limitações conhecidas

- **Critérios simulados:** negativação, score e outros empréstimos estão isolados em `ConsultaCreditoSimuladoClient` (implementando `ConsultaCreditoClient`) e são derivados de dígitos do CPF, prontos para serem trocados por integrações com bureaus externos.
- **Validação de CPF e valores monetários:** `Dados.cpf` valida apenas se há 11 dígitos (sem dígitos verificadores); `valorSolicitado` e `renda` usam `Double` em vez de `BigDecimal`.
- **Cálculo de renda:** `RendaCompativel` compara `renda > valorSolicitado` diretamente, sem considerar o prazo/valor da parcela.
- **Confiabilidade e observabilidade:** a gravação no banco não duplica propostas, mas uma mensagem repetida é publicada de novo no exchange. Não há health checks (Actuator). O retry atual é stateless e local (em memória), e os publisher confirms/returns apenas registram log (não reenviam).
- **Banco de dados:** o esquema é criado por `ddl-auto=update`, sem migrações versionadas (Flyway), e o CPF é gravado sem criptografia. Os testes usam H2, não PostgreSQL.
- **Credenciais padrão:** `application.properties` usa `pedro` / `admin` como fallback local; em produção, defina via variáveis de ambiente.
- **Testes de integração:** `RabbitMQIntegrationTest` só roda quando `RABBITMQ_IT=true` com um RabbitMQ ativo (e no CI).
