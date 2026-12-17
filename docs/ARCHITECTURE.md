# Architecture

`hex-orders-agent` is a single Maven module whose four hexagonal layers are top-level packages
under `io.github.trysac.hex_orders_agent`; the build file is fixed to one module, so the layers are
packages, not modules.

## Layers

| Layer | Package | May import |
|---|---|---|
| Domain | `...domain` | JDK only |
| Application | `...application` | domain |
| Adapters | `...adapters` | application, domain |
| Bootstrap | `...bootstrap` | adapters, application, domain |

Dependencies always point inward. `HexagonalArchitectureTest` (ArchUnit) enforces the rules in
`make ci`:

- the domain imports no framework and nothing from the outer layers;
- the application depends only on the domain and the JDK;
- adapters and bootstrap are never imported by the domain or the application;
- packages `domain.repository` and `application.port` contain interfaces (nested value records
  such as `Confirmation` are allowed);
- methods annotated `@Tool` are never declared in a class that imports the persistence adapter or
  a repository.

## Design decisions

1. **Single module, layers as packages** — the build file is fixed to one Maven module, so the four
   layers are top-level packages; ArchUnit keeps the boundaries honest (see the ADRs in
   `docs/decisions/`).
2. **Chosen adapters** — persistence is an in-memory store with a capped number of entries
   (eldest-first eviction); confirmation is a predefined-decision adapter for wiring and tests; the
   AI adapter is a plain class with Spring AI `@Tool` methods, so tests never need a live model.
3. **Event handling** — the aggregate raises sealed domain events and drains them with
   `pullEvents()`; the domain only records facts, handlers subscribe in the adapters.
4. **Confirmation gating** — the AI adapter asks `ConfirmationPort` before `placeOrder` and
   `cancelOrder`; without `approved = true` the use case is not called. The use cases themselves
   stay pure, so non-AI callers can still use them directly.
5. **Recorded evals** — tool-choice evals replay 12 recorded model answers from a fixture; no test
   calls a live model or a remote service.

## Testing

- Domain tests are plain JUnit 5 and jqwik, no Spring, no container.
- Application tests use hand-written fakes of the outbound ports.
- Adapter tests use the real in-memory adapters; the bootstrap test wires everything through a
  Spring `AnnotationConfigApplicationContext`.
- `docs/TESTING.md` describes the tiers; coverage is enforced at 80 % by the gate.
