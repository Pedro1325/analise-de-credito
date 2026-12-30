# ms-analise — análise de crédito

Microserviço Spring Boot (Java 21) que consome propostas pendentes via RabbitMQ, executa estratégias de pontuação e publica o resultado.

## Fluxo da mensagem

1. Um produtor publica a proposta em JSON na fila durável `proposta-pendente.ms-analise`.
2. `PropostaEmAnaliseListener` recebe a mensagem (desserializada via `JacksonJsonMessageConverter`) e chama `AnaliseCreditoService.analisar`.
3. Se a proposta for `null`, `AnaliseCreditoService` lança `IllegalArgumentException` fora do bloco `try/catch` — sem publicar resposta no exchange — e a mensagem vai para a DLQ `proposta-pendente.ms-analise.dlq` (`default-requeue-rejected=false`).
4. Antes de executar qualquer estratégia, `Dados.validar` valida os dados de entrada (sem depender de `@Order`): campos obrigatórios (`usuario`, `cpf`, `renda`, `valorSolicitado`, `prazoPagamento`), CPF com 11 dígitos, `renda` e `valorSolicitado` finitos e `> 0`, e `prazoPagamento > 0`.
5. As estratégias de `CalculoPonto` são executadas em ordem (`@Order`): `NomeNegativado`, `PontuacaoScore`, `OutrosEmprestimos`, `PrazoPagamento` e `RendaCompativel`.
6. Se a soma for **maior que 400**, `aprovada = true` e `observacao = null`; se for `<= 400`, `aprovada = false` e `observacao = "Pontuação insuficiente"`. Se `Dados.validar` ou alguma estratégia lançar `StrategyException`, `aprovada = false` e `observacao` recebe a mensagem da exceção.
7. `NotificacaoRabbitService` publica a proposta resultante no exchange fanout `proposta-concluida.ex` com publisher confirms (`correlated`) e `mandatory=true`. Se o broker rejeitar (NACK) ou retornar a mensagem por não haver fila ligada ao exchange, o evento é registrado em log (sem expor CPF/body). Para recebê-la, o consumidor precisa ligar uma fila ao exchange; sem fila ligada, a mensagem é descartada após o retorno.
8. Erros de processamento fora de `StrategyException` passam por retry local stateless com backoff exponencial (até 3 retries após a tentativa inicial: `1s`, `2s`, `4s`, teto `5s`, configurados em `application.properties`) antes de irem para a DLQ `proposta-pendente.ms-analise.dlq` (`default-requeue-rejected=false`).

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

## Como rodar

```bash
docker compose up -d
./mvnw spring-boot:run
./mvnw test
```

No Windows PowerShell, use `.\mvnw.cmd spring-boot:run` e `.\mvnw.cmd test`.

Para rodar também `RabbitMQIntegrationTest` localmente (exige RabbitMQ ativo via `docker compose up -d`), defina `RABBITMQ_IT=true` antes de executar os testes (no PowerShell: `$env:RABBITMQ_IT="true"; .\mvnw.cmd test`).

Painel do RabbitMQ: http://localhost:15672 (`pedro` / `admin` — apenas para desenvolvimento local).

Variáveis de ambiente aceitas: `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USERNAME` e `RABBITMQ_PASSWORD`.

O workflow do GitHub Actions (`.github/workflows/ci.yml`) sobe um serviço `rabbitmq:4-management` e executa `./mvnw -B test` com `RABBITMQ_IT=true` e Java 21 a cada `push` e `pull_request`.

## Limitações conhecidas

- **Critérios simulados:** negativação, score e outros empréstimos estão isolados em `ConsultaCreditoSimuladoClient` (implementando `ConsultaCreditoClient`) e são derivados de dígitos do CPF, prontos para serem trocados por integrações com bureaus externos.
- **Validação de CPF e valores monetários:** `Dados.cpf` valida apenas se há 11 dígitos (sem dígitos verificadores); `valorSolicitado` e `renda` usam `Double` em vez de `BigDecimal`.
- **Cálculo de renda:** `RendaCompativel` compara `renda > valorSolicitado` diretamente, sem considerar o prazo/valor da parcela.
- **Confiabilidade e observabilidade:** não há idempotência nem health checks (Actuator). O retry atual é stateless e local (em memória), e os publisher confirms/returns apenas registram log (não reenviam).
- **Credenciais padrão:** `application.properties` usa `pedro` / `admin` como fallback local; em produção, defina via variáveis de ambiente.
- **Testes de integração:** `RabbitMQIntegrationTest` só roda quando `RABBITMQ_IT=true` com um RabbitMQ ativo (e no CI).
