# ms-analise — análise de crédito

Microserviço Spring Boot (Java 21) que consome propostas pendentes via RabbitMQ, executa estratégias de pontuação e publica o resultado.

## Fluxo da mensagem

1. Um produtor publica a proposta em JSON na fila durável `proposta-pendente.ms-analise`.
2. `PropostaEmAnaliseListener` recebe a mensagem (desserializada via `JacksonJsonMessageConverter`) e chama `AnaliseCreditoService.analisar`.
3. As estratégias de `CalculoPonto` são executadas em ordem (`@Order`): `NomeNegativado`, `PontuacaoScore`, `OutrosEmprestimos`, `PrazoPagamento` e `RendaCompativel`.
4. Se a soma for **maior que 400**, `aprovada = true` e `observacao = null`; se for `<= 400`, `aprovada = false` e `observacao = "Pontuação insuficiente"`. Se alguma estratégia lançar `StrategyException`, `aprovada = false` e `observacao` recebe a mensagem da exceção.
5. `NotificacaoRabbitService` publica a proposta resultante no exchange fanout `proposta-concluida.ex`. Para recebê-la, o consumidor precisa ligar uma fila ao exchange; sem fila ligada, a mensagem é descartada.
6. Erros de processamento fora de `StrategyException` (com `default-requeue-rejected=false`) vão para a DLQ `proposta-pendente.ms-analise.dlq`.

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
| 4 | `PrazoPagamento` | Prazo em meses | `1–119`: `80`; `<= 0` ou `>= 120`: `0` |
| 5 | `RendaCompativel` | Renda vs. valor solicitado | Renda ou valor negativo/inválido reprova; `renda > valorSolicitado`: `100`; senão `0` |

## Como rodar

```bash
docker compose up -d
./mvnw spring-boot:run
./mvnw test
```

No Windows PowerShell, use `.\mvnw.cmd spring-boot:run` e `.\mvnw.cmd test`.

Painel do RabbitMQ: http://localhost:15672 (`pedro` / `admin` — apenas para desenvolvimento local).

Variáveis de ambiente aceitas: `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USERNAME` e `RABBITMQ_PASSWORD`.

O workflow do GitHub Actions (`.github/workflows/ci.yml`) executa `./mvnw -B test` com Java 21 a cada `push` e `pull_request`.

## Limitações conhecidas

- **Critérios simulados:** negativação, score e outros empréstimos são derivados de dígitos do CPF, sem integração com bureaus externos.
- **Validação de CPF e valores monetários:** `Dados.cpf` valida apenas se há 11 dígitos (sem dígitos verificadores); `valorSolicitado` e `renda` usam `Double` em vez de `BigDecimal`.
- **Cálculo de renda:** `RendaCompativel` compara `renda > valorSolicitado` diretamente, sem considerar o prazo/valor da parcela.
- **Confiabilidade e observabilidade:** não há retry/backoff antes da DLQ, publisher confirms, idempotência, logs estruturados nem health checks (Actuator).
- **Entrada nula:** `AnaliseCreditoService.analisar` não trata `proposta == null`.
- **Credenciais padrão:** `application.properties` usa `pedro` / `admin` como fallback local; em produção, defina via variáveis de ambiente.
- **Cobertura de testes:** os testes atuais são unitários; não há testes de integração com RabbitMQ/DLQ nem de serialização JSON.
