package io.github.trysac.hex_orders_agent.tests.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_orders_agent.domain.exception.InvalidQuantityException;
import io.github.trysac.hex_orders_agent.domain.exception.OrderNotCancellableException;
import io.github.trysac.hex_orders_agent.domain.model.Customer;
import io.github.trysac.hex_orders_agent.domain.model.Order;
import io.github.trysac.hex_orders_agent.domain.model.OrderEvent;
import io.github.trysac.hex_orders_agent.domain.model.OrderId;
import io.github.trysac.hex_orders_agent.domain.model.OrderLine;
import io.github.trysac.hex_orders_agent.domain.model.OrderState;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests of the domain model: aggregate, events and value objects. */
class OrderTest {

  private static Order pendingOrder() {
    return Order.place(
        new OrderId("ORD-1"), new Customer("Ada"), List.of(new OrderLine("SKU-1", 2)));
  }

  @Test
  void placingCreatesAPendingOrderWithOneEvent() {
    Order order = pendingOrder();
    assertEquals(OrderState.PENDING, order.state());
    assertEquals("ORD-1", order.id().value());
    assertEquals("Ada", order.customer().name());
    assertEquals(1, order.lines().size());
    List<OrderEvent> events = order.pullEvents();
    assertEquals(1, events.size());
    assertInstanceOf(OrderEvent.OrderPlaced.class, events.getFirst());
  }

  @Test
  void pullEventsDrainsTheEvents() {
    Order order = pendingOrder();
    assertFalse(order.pullEvents().isEmpty());
    assertTrue(order.pullEvents().isEmpty());
  }

  @Test
  void placingNeedsAtLeastOneLine() {
    assertThrows(
        IllegalArgumentException.class,
        () -> Order.place(new OrderId("ORD-1"), new Customer("Ada"), List.of()));
  }

  @Test
  void placingRejectsNullArguments() {
    assertThrows(
        NullPointerException.class,
        () -> Order.place(null, new Customer("Ada"), List.of(new OrderLine("SKU-1", 1))));
    assertThrows(
        NullPointerException.class,
        () -> Order.place(new OrderId("ORD-1"), null, List.of(new OrderLine("SKU-1", 1))));
    assertThrows(
        NullPointerException.class,
        () -> Order.place(new OrderId("ORD-1"), new Customer("Ada"), null));
  }

  @Test
  void cancellingAPendingOrderRaisesAnEvent() {
    Order order = pendingOrder();
    order.pullEvents();
    order.cancel();
    assertEquals(OrderState.CANCELLED, order.state());
    assertInstanceOf(OrderEvent.OrderCancelled.class, order.pullEvents().getFirst());
  }

  @Test
  void cancellingAShippedOrderIsRefused() {
    Order order = pendingOrder();
    order.ship();
    OrderNotCancellableException exception =
        assertThrows(OrderNotCancellableException.class, order::cancel);
    assertEquals("order-not-cancellable", exception.code());
    assertTrue(exception.getMessage().contains("SHIPPED"));
    assertEquals(OrderState.SHIPPED, order.state());
  }

  @Test
  void cancellingTwiceIsRefused() {
    Order order = pendingOrder();
    order.cancel();
    assertThrows(OrderNotCancellableException.class, order::cancel);
  }

  @Test
  void shippingOnlyWorksWhilePending() {
    Order order = pendingOrder();
    order.ship();
    assertEquals(OrderState.SHIPPED, order.state());
    assertThrows(IllegalStateException.class, order::ship);
  }

  @Test
  void shippingACancelledOrderIsRefused() {
    Order order = pendingOrder();
    order.cancel();
    assertThrows(IllegalStateException.class, order::ship);
  }

  @Test
  void linesAreImmutable() {
    Order order = pendingOrder();
    assertThrows(
        UnsupportedOperationException.class, () -> order.lines().add(new OrderLine("SKU-2", 1)));
  }

  @Test
  void zeroQuantityIsRefused() {
    InvalidQuantityException exception =
        assertThrows(InvalidQuantityException.class, () -> new OrderLine("SKU-1", 0));
    assertEquals("invalid-quantity", exception.code());
  }

  @Test
  void negativeQuantityIsRefused() {
    assertThrows(InvalidQuantityException.class, () -> new OrderLine("SKU-1", -3));
  }

  @Test
  void quantityAboveTheMaximumIsRefused() {
    assertThrows(
        InvalidQuantityException.class, () -> new OrderLine("SKU-1", OrderLine.MAX_QUANTITY + 1));
  }

  @Test
  void blankSkuIsRefused() {
    assertThrows(IllegalArgumentException.class, () -> new OrderLine("   ", 1));
  }

  @Test
  void tooLongSkuIsRefused() {
    assertThrows(IllegalArgumentException.class, () -> new OrderLine("S".repeat(33), 1));
  }

  @Test
  void blankCustomerNameIsRefused() {
    assertThrows(IllegalArgumentException.class, () -> new Customer("   "));
  }

  @Test
  void tooLongCustomerNameIsRefused() {
    assertThrows(IllegalArgumentException.class, () -> new Customer("A".repeat(101)));
  }

  @Test
  void blankOrderIdIsRefused() {
    assertThrows(IllegalArgumentException.class, () -> new OrderId("   "));
  }

  @Test
  void orderIdRejectsInvalidCharacters() {
    assertThrows(IllegalArgumentException.class, () -> new OrderId("ORD 1"));
  }

  @Test
  void tooLongOrderIdIsRefused() {
    assertThrows(IllegalArgumentException.class, () -> new OrderId("O".repeat(65)));
  }
}
