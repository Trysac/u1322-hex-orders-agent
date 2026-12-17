package io.github.trysac.hex_orders_agent.tests.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_orders_agent.domain.exception.InvalidQuantityException;
import io.github.trysac.hex_orders_agent.domain.exception.OrderNotCancellableException;
import io.github.trysac.hex_orders_agent.domain.model.Customer;
import io.github.trysac.hex_orders_agent.domain.model.Order;
import io.github.trysac.hex_orders_agent.domain.model.OrderId;
import io.github.trysac.hex_orders_agent.domain.model.OrderLine;
import io.github.trysac.hex_orders_agent.domain.model.OrderState;
import java.util.List;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Assumptions;

/** Property tests of the domain invariants. */
class OrderPropertiesTest {

  @Property
  void everyPositiveQuantityIsAccepted(
      @ForAll @IntRange(min = 1, max = OrderLine.MAX_QUANTITY) int quantity) {
    new OrderLine("SKU-1", quantity);
  }

  @Property
  void everyNonPositiveQuantityIsRefused(@ForAll @IntRange(min = -1000, max = 0) int quantity) {
    assertThrows(InvalidQuantityException.class, () -> new OrderLine("SKU-1", quantity));
  }

  @Property
  void placedOrdersCanBeCancelled(
      @ForAll @StringLength(min = 1, max = 20) String name,
      @ForAll @IntRange(min = 1, max = 100) int quantity) {
    Assumptions.assumeTrue(!name.isBlank());
    Order order =
        Order.place(
            new OrderId("ORD-1"), new Customer(name), List.of(new OrderLine("SKU-1", quantity)));
    order.cancel();
    assertEquals(OrderState.CANCELLED, order.state());
  }

  @Property
  void shippedOrdersAreNeverCancellable(@ForAll @StringLength(min = 1, max = 20) String name) {
    Assumptions.assumeTrue(!name.isBlank());
    Order order =
        Order.place(new OrderId("ORD-1"), new Customer(name), List.of(new OrderLine("SKU-1", 1)));
    order.ship();
    assertThrows(OrderNotCancellableException.class, order::cancel);
  }
}
