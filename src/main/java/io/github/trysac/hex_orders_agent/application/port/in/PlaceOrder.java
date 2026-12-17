package io.github.trysac.hex_orders_agent.application.port.in;

import io.github.trysac.hex_orders_agent.domain.model.Customer;
import io.github.trysac.hex_orders_agent.domain.model.Order;
import io.github.trysac.hex_orders_agent.domain.model.OrderLine;
import java.util.List;

/** Inbound port: place a new order. */
public interface PlaceOrder {

  /**
   * Places the order.
   *
   * @param customer the customer that places the order
   * @param lines the order lines; at least one
   * @return the placed order
   */
  Order place(Customer customer, List<OrderLine> lines);
}
