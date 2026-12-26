# hex-orders-agent

[![CI](https://github.com/Trysac/u1322-hex-orders-agent/actions/workflows/ci.yml/badge.svg)](https://github.com/Trysac/u1322-hex-orders-agent/actions/workflows/ci.yml)

Orders with DDD where a Spring AI agent acts only through application use cases (tools are
inbound ports) and needs human confirmation.

LLM agents that call databases directly bypass business rules. This agent can only call the
application use cases, so every domain invariant still applies: quantities are validated,
shipped orders cannot be cancelled, and `placeOrder`/`cancelOrder` run only after an approved
`Confirmation`.

## Architecture

Hexagonal, four layers as packages of the single Maven module `io.github.trysac:hex-orders-agent`
(base package `io.github.trysac.hex_orders_agent`):

| Layer | Package | May import |
|---|---|---|
| Domain | `...domain` | JDK only |
| Application | `...application` | domain |
| Adapters | `...adapters` | application, domain |
| Bootstrap | `...bootstrap` | adapters, application, domain |

ArchUnit tests in `src/test` enforce the rules in every `make ci` run. See
[docs/dominio.md](docs/dominio.md) for the ubiquitous language, the aggregates with their
invariants and the context map, and [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the design
decisions.

## Usage

```java
InMemoryOrderRepository repository = new InMemoryOrderRepository();
OrderAgent agent =
    new OrderAgent(
        new PlaceOrderUseCase(repository, () -> new OrderId("ORD-1")),
        new CancelOrderUseCase(repository),
        new GetOrderUseCase(repository),
        new ListOrdersUseCase(repository),
        new PredefinedConfirmationPort(true, "human-reviewer"));
String result = agent.placeOrder("Ada", "SKU-1", 2); // placed order ORD-1
```

## The agent and its tools

`OrderAgent` has exactly 4 tools, each calling one inbound port:

| Tool | Inbound port | Confirmation |
|---|---|---|
| `placeOrder` | `PlaceOrder` | required |
| `cancelOrder` | `CancelOrder` | required |
| `getOrder` | `GetOrder` | — |
| `listOrders` | `ListOrders` | — |

Without an approved `Confirmation` (`approved = true`) the use case is not called. Cancelling an
order in state `SHIPPED` is refused with `OrderNotCancellableException`, and a quantity of `0` or
less with `InvalidQuantityException` — even when the recorded model asks for it.

## Connecting a model

The repository has no model client: it brings the tools and the rules around them. In an application with a Spring AI
starter, the four tools go to the model like this, and Spring AI runs the ones it asks for:

```java
String answer =
    ChatClient.create(chatModel)
        .prompt("Order two units of SKU-1 for Ada")
        .toolCallbacks(ToolCallbacks.from(agent))
        .call()
        .content();
```

A test runs the tools through those same callbacks, with the JSON arguments a model sends. `dispatch` is only for the
recorded evals. No live model has been measured with this agent.

## How to verify

```bash
mvn test                # unit, property and eval tests, with the coverage report
java scripts/Check.java # every gate: format, lint, tests, coverage, docs, secret scan
```

The tool-choice evals replay 12 recorded model answers from
`src/test/resources/fixtures/tool-choice-evals.csv`; no test calls a live model or a remote
service.

## Documentation

- [docs/dominio.md](docs/dominio.md) — glossary, aggregates, context map
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) — layers and design decisions
- [docs/index.md](docs/index.md) — project page
- [docs/TESTING.md](docs/TESTING.md), [docs/SECURITY.md](docs/SECURITY.md)

## License

MIT
