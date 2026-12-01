# E-commerce com Sistema Legado, Event Stream e RabbitMQ

A Loja Web é um sistema legado: ela só sabe fazer chamadas HTTP síncronas e gravar no banco. Toda a parte assíncrona começa no **change stream do MongoDB**, que avisa o Gerenciador de Eventos quando uma compra nova é gravada.

```
Loja Web (8080) ──HTTP──► Produtos Service (8081) ── produtos.json
        │       ──HTTP──► CEP Service (8082)      ── enderecos.json
        ▼
     MongoDB (compras) ──change stream──► Gerenciador de Eventos
                                              │ fila.email (confirmação)
                                              ▼ fila.pagamento
                                         Pagamento Service
                     valor negativo ──► fila.pagamento.dlq ──► Gerenciador (PAGAMENTO_RECUSADO)
                     aprovado ──► fila.email, fila.fiscal, fila.estoque, fila.entrega
                                   Fiscal ──► fila.email
                                   Entrega ──► fila.email
                                   Produtos (baixa estoque) ──► fila.compra.concluida ──► Gerenciador (CONCLUIDA)
```

- **Orquestração:** o Gerenciador de Eventos decide o próximo passo e é o único que muda o status da compra no banco.
- **Coreografia:** depois do pagamento aprovado, Fiscal, Estoque, Entrega e Email reagem às próprias filas sem ninguém coordenar.
- **DLQ:** `fila.pagamento` é declarada com `x-dead-letter-routing-key = fila.pagamento.dlq`. Quando o Pagamento rejeita a mensagem, o RabbitMQ manda ela para a DLQ.
- **Erro simulado:** informar valor de pagamento negativo na tela.

| Módulo | Porta / fila |
|---|---|
| `loja-web` | http://localhost:8080 |
| `produtos-service` | 8081, consome `fila.estoque` |
| `cep-service` | 8082 |
| `gerenciador-eventos` | change stream + `fila.pagamento.dlq` + `fila.compra.concluida` |
| `pagamento-service` | `fila.pagamento` |
| `fiscal-service` | `fila.fiscal` |
| `entrega-service` | `fila.entrega` |
| `email-service` | `fila.email` |

## Como rodar

```
docker compose up -d
mvn package
```

Depois, um terminal para cada serviço:

```
java -jar email-service/target/email-service.jar
java -jar fiscal-service/target/fiscal-service.jar
java -jar entrega-service/target/entrega-service.jar
java -jar pagamento-service/target/pagamento-service.jar
java -jar produtos-service/target/produtos-service.jar
java -jar cep-service/target/cep-service.jar
java -jar gerenciador-eventos/target/gerenciador-eventos.jar
java -jar loja-web/target/loja-web.jar
```

Ou tudo de uma vez no Windows: `.\iniciar.ps1`

Abrir http://localhost:8080. Painel do RabbitMQ: http://localhost:15672 (guest/guest).

Variáveis opcionais: `MONGO_URI`, `RABBIT_HOST`, `RABBIT_USER`, `RABBIT_PASS`.
