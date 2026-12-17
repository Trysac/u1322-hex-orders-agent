package io.github.trysac.hex_orders_agent.application.port.in;

import io.github.trysac.hex_orders_agent.domain.model.Order;
import java.util.List;

/** Inbound port: list every order. */
public interface ListOrders {

  /**
   * Lists every stored order.
   *
   * @return all orders, in insertion order
   */
  List<Order> list();
}
