package io.github.trysac.hex_orders_agent.application.port.in;

import io.github.trysac.hex_orders_agent.domain.model.Order;
import io.github.trysac.hex_orders_agent.domain.model.OrderId;

/** Inbound port: read one order. */
public interface GetOrder {

  /**
   * Reads the order.
   *
   * @param id the identifier of the order
   * @return the stored order
   */
  Order get(OrderId id);
}
