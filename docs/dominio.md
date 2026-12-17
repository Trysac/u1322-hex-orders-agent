# Domain model

The ubiquitous language, the aggregates with their invariants and the context map of
`hex-orders-agent`. The domain lives in `io.github.trysac.hex_orders_agent.domain` and imports
nothing outside the JDK.

## Glossary

| Term | Meaning |
|---|---|
| **Order** | The aggregate root: a customer's request for product lines. |
| **Order Line** | One product (sku) with a positive quantity, at most 10 000. |
| **Customer** | The person placing an order, named. |
| **Order Id** | Identifier of an order: letters, digits and `-`, at most 64 characters. |
| **SKU** | Product identifier of a line, at most 32 characters. |
| **Order State** | `PENDING`, `SHIPPED` or `CANCELLED`. |
| **Domain Event** | Fact raised by the aggregate: `OrderPlaced`, `OrderCancelled`. |
| **Use Case** | Application service behind an inbound port: `PlaceOrder`, `CancelOrder`, `GetOrder`, `ListOrders`. |
| **Port** | Interface boundary: inbound (use cases, `ConfirmationPort`) and outbound (`OrderRepository`). |
| **Tool** | One of the agent's four callable actions, each bound to one inbound port. |
| **Confirmation** | The human decision (`approved`, `confirmedBy`) required before `placeOrder` and `cancelOrder` run. |
| **Agent** | The Spring AI adapter (`OrderAgent`) that can only act through tools. |

## Aggregates

### Order

Root of the only aggregate. Created through `Order.place(id, customer, lines)`.

Invariants, enforced inside the aggregate:

1. An order has an id, a customer and at least one line.
2. Every line has a non-blank sku and a quantity between 1 and 10 000
   (`InvalidQuantityException` otherwise).
3. A placed order starts `PENDING`.
4. Only a `PENDING` order can be cancelled; otherwise `OrderNotCancellableException` is raised.
5. Only a `PENDING` order can be shipped.
6. State changes raise domain events, drained with `pullEvents()`.

Value objects (`OrderId`, `Customer`, `OrderLine`) are immutable records that validate in their
compact constructor.

### Events

`OrderEvent` is a sealed interface of records: `OrderPlaced(orderId, customer)` and
`OrderCancelled(orderId)`. The aggregate collects them; `pullEvents()` drains and forgets them.

## Context map

```
         tools (4)                 use cases               repository
Agent ───────────▶ application ports (in) ──▶ domain ◀── OrderRepository (out port)
   ▲                                                        implemented by InMemoryOrderRepository
   └── ConfirmationPort (in port) ── human confirmation before placeOrder/cancelOrder
```

- **Application** owns the ports and the use cases; it depends only on the domain.
- **Adapters** (AI, persistence, confirmation) implement or call ports and are never imported by
  the domain or the application.
- **Bootstrap** wires adapters and use cases together.
