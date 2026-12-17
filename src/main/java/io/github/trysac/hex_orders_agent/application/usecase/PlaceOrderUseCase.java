package io.github.trysac.hex_orders_agent.application.usecase;

import io.github.trysac.hex_orders_agent.application.port.in.PlaceOrder;
import io.github.trysac.hex_orders_agent.domain.model.Customer;
import io.github.trysac.hex_orders_agent.domain.model.Order;
import io.github.trysac.hex_orders_agent.domain.model.OrderId;
import io.github.trysac.hex_orders_agent.domain.model.OrderLine;
import io.github.trysac.hex_orders_agent.domain.repository.OrderRepository;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Places orders through the {@link PlaceOrder} inbound port.
 *
 * <p>The use case only coordinates the domain: the aggregate enforces the invariants and the
 * repository is an outbound port.
 */
public final class PlaceOrderUseCase implements PlaceOrder {

  private final OrderRepository repository;
  private final Supplier<OrderId> orderIds;

  /**
   * Creates the use case.
   *
   * @param repository the outbound persistence port
   * @param orderIds supplies fresh order identifiers; injectable for deterministic tests
   */
  public PlaceOrderUseCase(OrderRepository repository, Supplier<OrderId> orderIds) {
    this.repository = Objects.requireNonNull(repository, "repository");
    this.orderIds = Objects.requireNonNull(orderIds, "orderIds");
  }

  /**
   * Places the order.
   *
   * @param customer the customer that places the order
   * @param lines the order lines
   * @return the placed, saved order
   * @throws NullPointerException when an argument is null
   */
  @Override
  public Order place(Customer customer, List<OrderLine> lines) {
    Objects.requireNonNull(customer, "customer");
    Objects.requireNonNull(lines, "lines");
    Order order = Order.place(orderIds.get(), customer, lines);
    repository.save(order);
    return order;
  }
}
