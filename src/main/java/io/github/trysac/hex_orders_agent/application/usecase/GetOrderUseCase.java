package io.github.trysac.hex_orders_agent.application.usecase;

import io.github.trysac.hex_orders_agent.application.port.in.GetOrder;
import io.github.trysac.hex_orders_agent.domain.exception.OrderNotFoundException;
import io.github.trysac.hex_orders_agent.domain.model.Order;
import io.github.trysac.hex_orders_agent.domain.model.OrderId;
import io.github.trysac.hex_orders_agent.domain.repository.OrderRepository;
import java.util.Objects;

/** Reads single orders through the {@link GetOrder} inbound port. */
public final class GetOrderUseCase implements GetOrder {

  private final OrderRepository repository;

  /**
   * Creates the use case.
   *
   * @param repository the outbound persistence port
   */
  public GetOrderUseCase(OrderRepository repository) {
    this.repository = Objects.requireNonNull(repository, "repository");
  }

  /**
   * Reads the order.
   *
   * @param id the identifier of the order
   * @return the stored order
   * @throws NullPointerException when {@code id} is null
   * @throws OrderNotFoundException when no order with that id is stored
   */
  @Override
  public Order get(OrderId id) {
    Objects.requireNonNull(id, "id");
    return repository
        .findById(id)
        .orElseThrow(() -> new OrderNotFoundException("order " + id + " not found"));
  }
}
