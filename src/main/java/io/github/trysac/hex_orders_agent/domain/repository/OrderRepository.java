package io.github.trysac.hex_orders_agent.domain.repository;

import io.github.trysac.hex_orders_agent.domain.model.Order;
import io.github.trysac.hex_orders_agent.domain.model.OrderId;
import java.util.List;
import java.util.Optional;

/**
 * Outbound port: persistence of {@link Order} aggregates.
 *
 * <p>Implementations are provided by the adapters layer; the domain never imports them.
 */
public interface OrderRepository {

  /**
   * Saves the order, creating or replacing the stored version.
   *
   * @param order the aggregate to store
   */
  void save(Order order);

  /**
   * Finds an order by identifier.
   *
   * @param id the identifier to look up
   * @return the stored order, or empty when absent
   */
  Optional<Order> findById(OrderId id);

  /**
   * Lists every stored order.
   *
   * @return all orders, in insertion order
   */
  List<Order> findAll();
}
