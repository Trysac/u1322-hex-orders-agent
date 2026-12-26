package io.github.trysac.hex_orders_agent.tests.adapters;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_orders_agent.adapters.ai.OrderAgent;
import io.github.trysac.hex_orders_agent.adapters.ai.UnknownToolException;
import io.github.trysac.hex_orders_agent.adapters.confirmation.PredefinedConfirmationPort;
import io.github.trysac.hex_orders_agent.adapters.persistence.InMemoryOrderRepository;
import io.github.trysac.hex_orders_agent.application.port.in.CancelOrder;
import io.github.trysac.hex_orders_agent.application.port.in.ConfirmationPort;
import io.github.trysac.hex_orders_agent.application.port.in.GetOrder;
import io.github.trysac.hex_orders_agent.application.port.in.ListOrders;
import io.github.trysac.hex_orders_agent.application.port.in.PlaceOrder;
import io.github.trysac.hex_orders_agent.application.usecase.CancelOrderUseCase;
import io.github.trysac.hex_orders_agent.application.usecase.GetOrderUseCase;
import io.github.trysac.hex_orders_agent.application.usecase.ListOrdersUseCase;
import io.github.trysac.hex_orders_agent.application.usecase.PlaceOrderUseCase;
import io.github.trysac.hex_orders_agent.domain.exception.InvalidQuantityException;
import io.github.trysac.hex_orders_agent.domain.exception.OrderNotCancellableException;
import io.github.trysac.hex_orders_agent.domain.exception.OrderNotFoundException;
import io.github.trysac.hex_orders_agent.domain.model.Customer;
import io.github.trysac.hex_orders_agent.domain.model.Order;
import io.github.trysac.hex_orders_agent.domain.model.OrderId;
import io.github.trysac.hex_orders_agent.domain.model.OrderLine;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.annotation.Tool;

/** Tests of the AI adapter: tools, confirmation gating and dispatch. */
class OrderAgentToolsTest {

  private static final class CountingPlaceOrder implements PlaceOrder {

    private final PlaceOrder delegate;
    private int calls;

    CountingPlaceOrder(PlaceOrder delegate) {
      this.delegate = delegate;
    }

    @Override
    public Order place(Customer customer, List<OrderLine> lines) {
      calls++;
      return delegate.place(customer, lines);
    }
  }

  private static final class CountingCancelOrder implements CancelOrder {

    private final CancelOrder delegate;
    private int calls;

    CountingCancelOrder(CancelOrder delegate) {
      this.delegate = delegate;
    }

    @Override
    public Order cancel(OrderId id) {
      calls++;
      return delegate.cancel(id);
    }
  }

  private final InMemoryOrderRepository repository = new InMemoryOrderRepository();
  private final AtomicInteger nextId = new AtomicInteger();
  private final CountingPlaceOrder placeOrder =
      new CountingPlaceOrder(
          new PlaceOrderUseCase(repository, () -> new OrderId("ORD-" + nextId.incrementAndGet())));
  private final CountingCancelOrder cancelOrder =
      new CountingCancelOrder(new CancelOrderUseCase(repository));
  private final GetOrder getOrder = new GetOrderUseCase(repository);
  private final ListOrders listOrders = new ListOrdersUseCase(repository);
  private final OrderAgent approvedAgent =
      new OrderAgent(
          placeOrder,
          cancelOrder,
          getOrder,
          listOrders,
          new PredefinedConfirmationPort(true, "human-reviewer"));
  private final OrderAgent deniedAgent =
      new OrderAgent(
          placeOrder,
          cancelOrder,
          getOrder,
          listOrders,
          new PredefinedConfirmationPort(false, "human-reviewer"));

  @Test
  void theAgentHasExactlyFourTools() {
    long tools =
        Arrays.stream(OrderAgent.class.getDeclaredMethods())
            .filter(method -> method.isAnnotationPresent(Tool.class))
            .count();
    assertEquals(4, tools);
  }

  @Test
  void anApprovedConfirmationCarriesApprovedTrue() {
    // placeOrder and cancelOrder run only after a Confirmation with approved = true.
    ConfirmationPort.Confirmation confirmation =
        new ConfirmationPort.Confirmation(true, "human-reviewer");
    assertTrue(confirmation.approved());
    assertEquals("human-reviewer", confirmation.confirmedBy());
  }

  @Test
  void placeOrderRunsOnlyAfterApproval() {
    String result = approvedAgent.placeOrder("Ada", "SKU-1", 2);
    assertTrue(result.startsWith("placed order ORD-"));
    assertEquals(1, placeOrder.calls);
  }

  @Test
  void placeOrderWithoutApprovalDoesNotCallTheUseCase() {
    String result = deniedAgent.placeOrder("Ada", "SKU-1", 2);
    assertEquals("placeOrder not executed: confirmation denied", result);
    assertEquals(0, placeOrder.calls);
  }

  @Test
  void cancelOrderWithoutApprovalDoesNotCallTheUseCase() {
    String result = deniedAgent.cancelOrder("ORD-1");
    assertEquals("cancelOrder not executed: confirmation denied", result);
    assertEquals(0, cancelOrder.calls);
  }

  @Test
  void cancellingAShippedOrderIsRefused() {
    Order shipped =
        Order.place(new OrderId("ORD-9"), new Customer("Ada"), List.of(new OrderLine("SKU-1", 1)));
    shipped.ship();
    repository.save(shipped);
    OrderNotCancellableException exception =
        assertThrows(OrderNotCancellableException.class, () -> approvedAgent.cancelOrder("ORD-9"));
    assertEquals("order-not-cancellable", exception.code());
  }

  @Test
  void placingWithQuantityZeroIsRefused() {
    InvalidQuantityException exception =
        assertThrows(
            InvalidQuantityException.class, () -> approvedAgent.placeOrder("Ada", "SKU-1", 0));
    assertEquals("invalid-quantity", exception.code());
  }

  @Test
  void getOrderSummarizesTheOrder() {
    approvedAgent.placeOrder("Ada", "SKU-1", 2);
    String result = approvedAgent.getOrder("ORD-1");
    assertTrue(result.contains("ORD-1"));
    assertTrue(result.contains("PENDING"));
  }

  @Test
  void getUnknownOrderIsRefused() {
    assertThrows(OrderNotFoundException.class, () -> approvedAgent.getOrder("ORD-404"));
  }

  @Test
  void listOrdersListsEveryOrder() {
    approvedAgent.placeOrder("Ada", "SKU-1", 2);
    String result = approvedAgent.listOrders();
    assertTrue(result.startsWith("orders[ORD-1:PENDING"));
  }

  @Test
  void dispatchRunsThePickedTool() {
    OrderAgent.ToolCall call =
        approvedAgent.dispatch("placeOrder(customer=\"Ada\", sku=\"SKU-1\", quantity=2)");
    assertEquals("placeOrder", call.tool());
    assertTrue(call.outcome().startsWith("placed order ORD-"));
  }

  @Test
  void dispatchRefusesUnknownTools() {
    UnknownToolException exception =
        assertThrows(UnknownToolException.class, () -> approvedAgent.dispatch("deleteAllOrders()"));
    assertEquals("unknown-tool", exception.code());
    assertTrue(exception.getMessage().contains("deleteallorders"));
  }

  @Test
  void dispatchRefusesBlankAnswers() {
    assertThrows(UnknownToolException.class, () -> approvedAgent.dispatch("   "));
  }

  @Test
  void dispatchRefusesNullAnswers() {
    assertThrows(UnknownToolException.class, () -> approvedAgent.dispatch(null));
  }

  @Test
  void dispatchRefusesMalformedAnswers() {
    assertThrows(
        UnknownToolException.class, () -> approvedAgent.dispatch("placeOrder[customer=\"Ada\"]"));
  }

  @Test
  void dispatchRefusesOverlongAnswers() {
    assertThrows(
        UnknownToolException.class,
        () -> approvedAgent.dispatch("placeOrder(" + "x".repeat(2100) + ")"));
  }

  @Test
  void confirmationRequiresAReviewer() {
    assertThrows(
        IllegalArgumentException.class, () -> new ConfirmationPort.Confirmation(true, "  "));
  }

  @Test
  void predefinedConfirmationPortRejectsNullSummary() {
    PredefinedConfirmationPort port = new PredefinedConfirmationPort(true, "human-reviewer");
    assertNotNull(port.confirm("placeOrder", "customer=Ada"));
    assertThrows(NullPointerException.class, () -> port.confirm("placeOrder", null));
  }

  @Test
  void theAgentRejectsNullPorts() {
    assertThrows(
        NullPointerException.class,
        () -> new OrderAgent(placeOrder, cancelOrder, getOrder, listOrders, null));
  }

  @Test
  void springAiRunsTheToolsWithTheJsonArgumentsOfAModel() {
    InMemoryOrderRepository repository = new InMemoryOrderRepository();
    AtomicBoolean approved = new AtomicBoolean(false);
    OrderAgent agent =
        new OrderAgent(
            new PlaceOrderUseCase(repository, () -> new OrderId("ORD-1")),
            new CancelOrderUseCase(repository),
            new GetOrderUseCase(repository),
            new ListOrdersUseCase(repository),
            (tool, summary) ->
                new PredefinedConfirmationPort(approved.get(), "human-reviewer")
                    .confirm(tool, summary));
    Map<String, ToolCallback> tools =
        Arrays.stream(ToolCallbacks.from(agent))
            .collect(Collectors.toMap(tool -> tool.getToolDefinition().name(), tool -> tool));
    assertEquals(Set.of("placeOrder", "cancelOrder", "getOrder", "listOrders"), tools.keySet());
    String arguments = "{\"customer\": \"Ada\", \"sku\": \"SKU-1\", \"quantity\": 2}";

    assertTrue(tools.get("placeOrder").call(arguments).contains("confirmation denied"));
    assertEquals("\"orders[]\"", tools.get("listOrders").call("{}"));

    approved.set(true);
    assertEquals("\"placed order ORD-1\"", tools.get("placeOrder").call(arguments));
    assertTrue(tools.get("getOrder").call("{\"orderId\": \"ORD-1\"}").contains("ORD-1"));
  }
}
