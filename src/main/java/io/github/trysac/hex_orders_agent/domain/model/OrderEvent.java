package io.github.trysac.hex_orders_agent.domain.model;

/**
 * Domain event raised by the {@link Order} aggregate.
 *
 * <p>Events are immutable records; the aggregate collects them and callers drain them with {@code
 * Order#pullEvents()}.
 */
public sealed interface OrderEvent {

  /**
   * Raised when an order is placed.
   *
   * @param orderId the identifier of the new order
   * @param customer the customer that placed the order
   */
  record OrderPlaced(OrderId orderId, Customer customer) implements OrderEvent {}

  /**
   * Raised when an order is cancelled.
   *
   * @param orderId the identifier of the cancelled order
   */
  record OrderCancelled(OrderId orderId) implements OrderEvent {}
}
