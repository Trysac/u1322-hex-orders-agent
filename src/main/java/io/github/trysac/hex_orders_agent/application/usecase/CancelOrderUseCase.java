package io.github.trysac.hex_orders_agent.application.usecase;

import io.github.trysac.hex_orders_agent.application.port.in.CancelOrder;
import io.github.trysac.hex_orders_agent.domain.exception.OrderNotFoundException;
import io.github.trysac.hex_orders_agent.domain.model.Order;
import io.github.trysac.hex_orders_agent.domain.model.OrderId;
import io.github.trysac.hex_orders_agent.domain.repository.OrderRepository;
import java.util.Objects;

/** Cancels orders through the {@link CancelOrder} inbound port. */
public final class CancelOrderUseCase implements CancelOrder {

  private final OrderRepository repository;

  /**
   * Creates the use case.
   *
   * @param repository the outbound persistence port
   */
  public CancelOrderUseCase(OrderRepository repository) {
    this.repository = Objects.requireNonNull(repository, "repository");
  }

  /**
   * Cancels the order.
   *
   * @param id the identifier of the order to cancel
   * @return the cancelled order
   * @throws NullPointerException when {@code id} is null
   * @throws OrderNotFoundException when no order with that id is stored
   */
  @Override
  public Order cancel(OrderId id) {
    Objects.requireNonNull(id, "id");
    Order order =
        repository
            .findById(id)
            .orElseThrow(() -> new OrderNotFoundException("order " + id + " not found"));
    order.cancel();
    repository.save(order);
    return order;
  }
}
