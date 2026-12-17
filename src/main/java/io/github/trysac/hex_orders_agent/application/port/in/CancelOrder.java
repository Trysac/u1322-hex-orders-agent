package io.github.trysac.hex_orders_agent.application.port.in;

import io.github.trysac.hex_orders_agent.domain.model.Order;
import io.github.trysac.hex_orders_agent.domain.model.OrderId;

/** Inbound port: cancel a pending order. */
public interface CancelOrder {

  /**
   * Cancels the order.
   *
   * @param id the identifier of the order to cancel
   * @return the cancelled order
   */
  Order cancel(OrderId id);
}
