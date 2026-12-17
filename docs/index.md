# hex-orders-agent

Orders with DDD where a Spring AI agent acts only through application use cases (tools are
inbound ports) and needs human confirmation.

## Why

LLM agents that call databases directly bypass business rules. This agent can only call the
application use cases, so every domain invariant still applies: quantities are validated, shipped
orders cannot be cancelled, and `placeOrder`/`cancelOrder` run only after an approved
`Confirmation`.

## What

- **Domain**: `Order` aggregate with invariants and sealed domain events, pure Java 21.
- **Application**: `PlaceOrder`, `CancelOrder`, `GetOrder`, `ListOrders` use cases behind inbound
  ports, plus the `ConfirmationPort`.
- **Adapters**: `OrderAgent` with exactly 4 tools (`placeOrder`, `cancelOrder`, `getOrder`,
  `listOrders`), in-memory persistence, predefined confirmation.
- **Bootstrap**: Spring wiring.
- **Quality**: ArchUnit layer rules and 12 recorded tool-choice evals run in every CI gate; no
  test calls a live model.

## Verify

```bash
mvn test
java scripts/Check.java
```

See the [repository](https://github.com/Trysac/u1322-hex-orders-agent) and
[docs/dominio.md](dominio.md).
