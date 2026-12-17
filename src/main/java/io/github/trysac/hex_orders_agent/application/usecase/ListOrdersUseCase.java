package io.github.trysac.hex_orders_agent.application.usecase;

import io.github.trysac.hex_orders_agent.application.port.in.ListOrders;
import io.github.trysac.hex_orders_agent.domain.model.Order;
import io.github.trysac.hex_orders_agent.domain.repository.OrderRepository;
import java.util.List;
import java.util.Objects;

/** Lists orders through the {@link ListOrders} inbound port. */
public final class ListOrdersUseCase implements ListOrders {

  private final OrderRepository repository;

  /**
   * Creates the use case.
   *
   * @param repository the outbound persistence port
   */
  public ListOrdersUseCase(OrderRepository repository) {
    this.repository = Objects.requireNonNull(repository, "repository");
  }

  /**
   * Lists every stored order.
   *
   * @return all orders, in insertion order
   */
  @Override
  public List<Order> list() {
    return repository.findAll();
  }
}
