package io.github.trysac.hex_orders_agent.tests.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_orders_agent.application.usecase.CancelOrderUseCase;
import io.github.trysac.hex_orders_agent.application.usecase.GetOrderUseCase;
import io.github.trysac.hex_orders_agent.application.usecase.ListOrdersUseCase;
import io.github.trysac.hex_orders_agent.application.usecase.PlaceOrderUseCase;
import io.github.trysac.hex_orders_agent.domain.exception.OrderNotFoundException;
import io.github.trysac.hex_orders_agent.domain.model.Customer;
import io.github.trysac.hex_orders_agent.domain.model.Order;
import io.github.trysac.hex_orders_agent.domain.model.OrderId;
import io.github.trysac.hex_orders_agent.domain.model.OrderLine;
import io.github.trysac.hex_orders_agent.domain.model.OrderState;
import io.github.trysac.hex_orders_agent.domain.repository.OrderRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/** Tests of the use cases with hand-written fakes of the outbound ports. */
class ApplicationUseCasesTest {

  private static final class FakeOrderRepository implements OrderRepository {

    private final Map<OrderId, Order> orders = new LinkedHashMap<>();

    @Override
    public void save(Order order) {
      orders.put(order.id(), order);
    }

    @Override
    public Optional<Order> findById(OrderId id) {
      return Optional.ofNullable(orders.get(id));
    }

    @Override
    public List<Order> findAll() {
      return List.copyOf(orders.values());
    }
  }

  private final FakeOrderRepository repository = new FakeOrderRepository();
  private final AtomicInteger nextId = new AtomicInteger();
  private final PlaceOrderUseCase placeOrder =
      new PlaceOrderUseCase(repository, () -> new OrderId("ORD-" + nextId.incrementAndGet()));
  private final CancelOrderUseCase cancelOrder = new CancelOrderUseCase(repository);
  private final GetOrderUseCase getOrder = new GetOrderUseCase(repository);
  private final ListOrdersUseCase listOrders = new ListOrdersUseCase(repository);

  @Test
  void placingSavesAndReturnsTheOrder() {
    Order order = placeOrder.place(new Customer("Ada"), List.of(new OrderLine("SKU-1", 2)));
    assertEquals("ORD-1", order.id().value());
    assertTrue(repository.findById(new OrderId("ORD-1")).isPresent());
  }

  @Test
  void cancellingUpdatesTheStoredState() {
    placeOrder.place(new Customer("Ada"), List.of(new OrderLine("SKU-1", 2)));
    Order cancelled = cancelOrder.cancel(new OrderId("ORD-1"));
    assertEquals(OrderState.CANCELLED, cancelled.state());
    assertEquals(OrderState.CANCELLED, getOrder.get(new OrderId("ORD-1")).state());
  }

  @Test
  void cancellingAnUnknownOrderIsRefused() {
    OrderNotFoundException exception =
        assertThrows(
            OrderNotFoundException.class, () -> cancelOrder.cancel(new OrderId("ORD-404")));
    assertEquals("order-not-found", exception.code());
  }

  @Test
  void readingAnUnknownOrderIsRefused() {
    assertThrows(OrderNotFoundException.class, () -> getOrder.get(new OrderId("ORD-404")));
  }

  @Test
  void listingReturnsEveryStoredOrder() {
    placeOrder.place(new Customer("Ada"), List.of(new OrderLine("SKU-1", 1)));
    placeOrder.place(new Customer("Grace"), List.of(new OrderLine("SKU-2", 3)));
    assertEquals(2, listOrders.list().size());
  }

  @Test
  void listingAnEmptyStoreReturnsNothing() {
    assertTrue(listOrders.list().isEmpty());
  }

  @Test
  void placingRejectsNullArguments() {
    assertThrows(
        NullPointerException.class,
        () -> placeOrder.place(null, List.of(new OrderLine("SKU-1", 1))));
    assertThrows(NullPointerException.class, () -> placeOrder.place(new Customer("Ada"), null));
  }

  @Test
  void cancellingRejectsNullArguments() {
    assertThrows(NullPointerException.class, () -> cancelOrder.cancel(null));
  }

  @Test
  void readingRejectsNullArguments() {
    assertThrows(NullPointerException.class, () -> getOrder.get(null));
  }
}
