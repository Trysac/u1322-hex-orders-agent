package io.github.trysac.hex_orders_agent.domain.model;

import io.github.trysac.hex_orders_agent.domain.exception.OrderNotCancellableException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Aggregate root of the ordering domain.
 *
 * <p>An order is placed with at least one line, starts {@link OrderState#PENDING}, and enforces its
 * own invariants: only a pending order can be shipped or cancelled. Every state change raises a
 * {@link OrderEvent}.
 */
public final class Order {

  private final OrderId id;
  private final Customer customer;
  private final List<OrderLine> lines;
  private OrderState state;
  private final List<OrderEvent> events = new ArrayList<>();

  private Order(OrderId id, Customer customer, List<OrderLine> lines, OrderState state) {
    this.id = id;
    this.customer = customer;
    this.lines = lines;
    this.state = state;
  }

  /**
   * Places a new pending order and raises {@link OrderEvent.OrderPlaced}.
   *
   * @param id the identifier of the new order
   * @param customer the customer that places the order
   * @param lines the order lines; at least one
   * @return the new pending order
   * @throws NullPointerException when any argument is null
   * @throws IllegalArgumentException when {@code lines} is empty
   */
  public static Order place(OrderId id, Customer customer, List<OrderLine> lines) {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(customer, "customer");
    Objects.requireNonNull(lines, "lines");
    if (lines.isEmpty()) {
      throw new IllegalArgumentException("an order needs at least one line");
    }
    Order order = new Order(id, customer, List.copyOf(lines), OrderState.PENDING);
    order.events.add(new OrderEvent.OrderPlaced(id, customer));
    return order;
  }

  /**
   * Cancels a pending order and raises {@link OrderEvent.OrderCancelled}.
   *
   * @throws OrderNotCancellableException when the order is not pending
   */
  public void cancel() {
    if (state != OrderState.PENDING) {
      throw new OrderNotCancellableException(
          "order " + id + " in state " + state + " cannot be cancelled");
    }
    state = OrderState.CANCELLED;
    events.add(new OrderEvent.OrderCancelled(id));
  }

  /**
   * Ships a pending order.
   *
   * @throws IllegalStateException when the order is not pending
   */
  public void ship() {
    if (state != OrderState.PENDING) {
      throw new IllegalStateException("only a pending order can be shipped, state is " + state);
    }
    state = OrderState.SHIPPED;
  }

  /**
   * Returns the identifier of this order.
   *
   * @return the identifier
   */
  public OrderId id() {
    return id;
  }

  /**
   * Returns the customer of this order.
   *
   * @return the customer
   */
  public Customer customer() {
    return customer;
  }

  /**
   * Returns an immutable copy of the order lines.
   *
   * @return the order lines
   */
  public List<OrderLine> lines() {
    return List.copyOf(lines);
  }

  /**
   * Returns the current state of this order.
   *
   * @return the state
   */
  public OrderState state() {
    return state;
  }

  /**
   * Drains the events raised since the last call.
   *
   * @return the pending events in raising order; the aggregate forgets them
   */
  public List<OrderEvent> pullEvents() {
    List<OrderEvent> drained = List.copyOf(events);
    events.clear();
    return drained;
  }
}
