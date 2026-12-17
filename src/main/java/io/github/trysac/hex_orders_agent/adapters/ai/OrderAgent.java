package io.github.trysac.hex_orders_agent.adapters.ai;

import io.github.trysac.hex_orders_agent.application.port.in.CancelOrder;
import io.github.trysac.hex_orders_agent.application.port.in.ConfirmationPort;
import io.github.trysac.hex_orders_agent.application.port.in.GetOrder;
import io.github.trysac.hex_orders_agent.application.port.in.ListOrders;
import io.github.trysac.hex_orders_agent.application.port.in.PlaceOrder;
import io.github.trysac.hex_orders_agent.domain.exception.DomainException;
import io.github.trysac.hex_orders_agent.domain.model.Customer;
import io.github.trysac.hex_orders_agent.domain.model.Order;
import io.github.trysac.hex_orders_agent.domain.model.OrderId;
import io.github.trysac.hex_orders_agent.domain.model.OrderLine;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * The Spring AI agent of this service.
 *
 * <p>The agent has exactly four tools — {@code placeOrder}, {@code cancelOrder}, {@code getOrder}
 * and {@code listOrders} — and each tool calls one inbound port, never an adapter or a repository.
 * {@code placeOrder} and {@code cancelOrder} run only after an approved {@link ConfirmationPort}
 * confirmation; without it the use case is not called.
 */
public final class OrderAgent {

  private static final int MAX_MODEL_ANSWER_LENGTH = 2_000;

  private final PlaceOrder placeOrderPort;
  private final CancelOrder cancelOrderPort;
  private final GetOrder getOrderPort;
  private final ListOrders listOrdersPort;
  private final ConfirmationPort confirmationPort;

  /**
   * Creates the agent.
   *
   * @param placeOrderPort the inbound port that places orders
   * @param cancelOrderPort the inbound port that cancels orders
   * @param getOrderPort the inbound port that reads one order
   * @param listOrdersPort the inbound port that lists orders
   * @param confirmationPort the port that asks a human for confirmation
   */
  public OrderAgent(
      PlaceOrder placeOrderPort,
      CancelOrder cancelOrderPort,
      GetOrder getOrderPort,
      ListOrders listOrdersPort,
      ConfirmationPort confirmationPort) {
    this.placeOrderPort = Objects.requireNonNull(placeOrderPort, "placeOrderPort");
    this.cancelOrderPort = Objects.requireNonNull(cancelOrderPort, "cancelOrderPort");
    this.getOrderPort = Objects.requireNonNull(getOrderPort, "getOrderPort");
    this.listOrdersPort = Objects.requireNonNull(listOrdersPort, "listOrdersPort");
    this.confirmationPort = Objects.requireNonNull(confirmationPort, "confirmationPort");
  }

  /**
   * Tool: places a new order after human confirmation.
   *
   * @param customer the name of the customer
   * @param sku the sku of the product
   * @param quantity the quantity to order
   * @return a summary of the placed order, or a denial when the human refused
   */
  @Tool(
      name = "placeOrder",
      description = "Places a new order for one product line after human confirmation.")
  public String placeOrder(
      @ToolParam(description = "name of the customer") String customer,
      @ToolParam(description = "sku of the product") String sku,
      @ToolParam(description = "quantity to order") int quantity) {
    String summary = truncate("customer=" + customer + " sku=" + sku + " quantity=" + quantity);
    ConfirmationPort.Confirmation confirmation = confirmationPort.confirm("placeOrder", summary);
    if (!confirmation.approved()) {
      return "placeOrder not executed: confirmation denied";
    }
    Order order =
        placeOrderPort.place(new Customer(customer), List.of(new OrderLine(sku, quantity)));
    return "placed order " + order.id().value();
  }

  /**
   * Tool: cancels an order after human confirmation.
   *
   * @param orderId the identifier of the order to cancel
   * @return a summary of the cancellation, or a denial when the human refused
   */
  @Tool(name = "cancelOrder", description = "Cancels a pending order after human confirmation.")
  public String cancelOrder(@ToolParam(description = "identifier of the order") String orderId) {
    ConfirmationPort.Confirmation confirmation =
        confirmationPort.confirm("cancelOrder", truncate("orderId=" + orderId));
    if (!confirmation.approved()) {
      return "cancelOrder not executed: confirmation denied";
    }
    cancelOrderPort.cancel(new OrderId(orderId));
    return "cancelled order " + orderId;
  }

  /**
   * Tool: reads one order.
   *
   * @param orderId the identifier of the order
   * @return a summary of the order
   */
  @Tool(name = "getOrder", description = "Reads one order by its identifier.")
  public String getOrder(@ToolParam(description = "identifier of the order") String orderId) {
    Order order = getOrderPort.get(new OrderId(orderId));
    return "order " + order.id().value() + " state=" + order.state() + " lines=" + order.lines();
  }

  /**
   * Tool: lists every order.
   *
   * @return a summary of every stored order
   */
  @Tool(name = "listOrders", description = "Lists every stored order with its state.")
  public String listOrders() {
    return listOrdersPort.list().stream()
        .map(order -> order.id().value() + ":" + order.state())
        .collect(Collectors.joining(", ", "orders[", "]"));
  }

  /**
   * Picks the tool named by a recorded model answer and runs it.
   *
   * <p>Used by the recorded tool-choice evals; a live model would call the tools directly.
   *
   * @param modelAnswer the recorded answer, such as {@code placeOrder(customer="Ada", sku="SKU-1",
   *     quantity=2)}
   * @return the picked tool and its outcome
   * @throws UnknownToolException when the answer is blank, too long, malformed or names an unknown
   *     tool
   */
  public ToolCall dispatch(String modelAnswer) {
    if (modelAnswer == null) {
      throw new UnknownToolException("model answer is null");
    }
    String answer = modelAnswer.strip();
    if (answer.isEmpty()) {
      throw new UnknownToolException("model answer is blank");
    }
    if (answer.length() > MAX_MODEL_ANSWER_LENGTH) {
      throw new UnknownToolException(
          "model answer is longer than " + MAX_MODEL_ANSWER_LENGTH + " characters");
    }
    int open = answer.indexOf('(');
    if (open < 0 || !answer.endsWith(")")) {
      throw new UnknownToolException("malformed model answer: " + truncate(answer));
    }
    String name = answer.substring(0, open).strip().toLowerCase(Locale.ROOT);
    Map<String, String> args = parseArgs(answer.substring(open + 1, answer.length() - 1));
    return switch (name) {
      case "placeorder" ->
          run(
              "placeOrder",
              () -> placeOrder(arg(args, "customer"), arg(args, "sku"), intArg(args, "quantity")));
      case "cancelorder" -> run("cancelOrder", () -> cancelOrder(arg(args, "orderId")));
      case "getorder" -> run("getOrder", () -> getOrder(arg(args, "orderId")));
      case "listorders" -> run("listOrders", this::listOrders);
      default -> throw new UnknownToolException("unknown tool: " + name);
    };
  }

  /**
   * The tool the agent picked for a recorded model answer and what happened.
   *
   * @param tool the name of the picked tool
   * @param outcome the tool result, or {@code "refused: <code>: <message>"} when the domain refused
   */
  public record ToolCall(String tool, String outcome) {}

  private ToolCall run(String tool, Supplier<String> call) {
    try {
      return new ToolCall(tool, call.get());
    } catch (DomainException exception) {
      return new ToolCall(tool, "refused: " + exception.code() + ": " + exception.getMessage());
    }
  }

  private static Map<String, String> parseArgs(String argsText) {
    Map<String, String> args = new HashMap<>();
    if (argsText.isBlank()) {
      return args;
    }
    int start = 0;
    while (start <= argsText.length()) {
      int comma = argsText.indexOf(',', start);
      String pair = argsText.substring(start, comma < 0 ? argsText.length() : comma);
      addArgument(args, pair);
      if (comma < 0) {
        break;
      }
      start = comma + 1;
    }
    return args;
  }

  private static void addArgument(Map<String, String> args, String pair) {
    int equals = pair.indexOf('=');
    if (equals < 0) {
      throw new UnknownToolException("malformed argument: " + truncate(pair.strip()));
    }
    String key = pair.substring(0, equals).strip();
    String value = pair.substring(equals + 1).strip();
    if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
      value = value.substring(1, value.length() - 1);
    }
    if (key.isEmpty() || value.isEmpty()) {
      throw new UnknownToolException("malformed argument: " + truncate(pair.strip()));
    }
    args.put(key, value);
  }

  private static String arg(Map<String, String> args, String key) {
    String value = args.get(key);
    if (value == null) {
      throw new UnknownToolException("missing argument: " + key);
    }
    return value;
  }

  private static int intArg(Map<String, String> args, String key) {
    String value = arg(args, key);
    try {
      return Integer.parseInt(value);
    } catch (NumberFormatException exception) {
      throw new UnknownToolException("argument " + key + " is not a number: " + truncate(value));
    }
  }

  private static String truncate(String text) {
    return text.length() <= ConfirmationPort.MAX_SUMMARY_LENGTH
        ? text
        : text.substring(0, ConfirmationPort.MAX_SUMMARY_LENGTH);
  }
}
