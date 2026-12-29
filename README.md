# ms-analise — análise de crédito

Consome propostas da fila `proposta-pendente.ms-analise`, calcula a pontuação e publica o resultado
no exchange fanout `proposta-concluida.ex`.

## Como rodar

```bash
docker compose up -d
./mvnw spring-boot:run
./mvnw test
```

Painel do RabbitMQ: http://localhost:15672 (pedro / admin — apenas para desenvolvimento local).

## Mensagem de entrada (JSON)

```json
{"id": 1, "valorSolicitado": 5000, "prazoPagamento": 24,
 "usuario": {"nome": "Maria", "cpf": "700.000.000-01", "renda": 10000}}
```

A saída é a mesma proposta com `aprovada` e `observacao` preenchidos.
Para recebê-la, o consumidor precisa ligar uma fila ao exchange; sem fila ligada, ela é descartada.

## Critérios (aprovada se a soma for maior que 400)

| Critério | Pontos |
|---|---|
| Nome negativado (simulado: CPF termina em 0) | reprova; senão 100 |
| Score (simulado: 3 primeiros dígitos do CPF) | <200 reprova; ≤400: 150; ≤600: 180; acima: 220 |
| Sem outros empréstimos (simulado: penúltimo dígito par) | 80 |
| Prazo menor que 120 meses | 80 |
| Renda maior que o valor solicitado | 100 |

Mensagens que falham no processamento vão para `proposta-pendente.ms-analise.dlq`.
