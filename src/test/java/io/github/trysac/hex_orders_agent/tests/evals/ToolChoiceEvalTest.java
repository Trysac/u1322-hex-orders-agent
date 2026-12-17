package io.github.trysac.hex_orders_agent.tests.evals;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_orders_agent.adapters.ai.OrderAgent;
import io.github.trysac.hex_orders_agent.adapters.confirmation.PredefinedConfirmationPort;
import io.github.trysac.hex_orders_agent.adapters.persistence.InMemoryOrderRepository;
import io.github.trysac.hex_orders_agent.application.usecase.CancelOrderUseCase;
import io.github.trysac.hex_orders_agent.application.usecase.GetOrderUseCase;
import io.github.trysac.hex_orders_agent.application.usecase.ListOrdersUseCase;
import io.github.trysac.hex_orders_agent.application.usecase.PlaceOrderUseCase;
import io.github.trysac.hex_orders_agent.domain.model.Customer;
import io.github.trysac.hex_orders_agent.domain.model.Order;
import io.github.trysac.hex_orders_agent.domain.model.OrderId;
import io.github.trysac.hex_orders_agent.domain.model.OrderLine;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Tool-choice evals: 12 recorded model answers, each must pick the expected tool.
 *
 * <p>Answers are recorded fixtures; no live model is called.
 */
class ToolChoiceEvalTest {

  record EvalCase(int id, String modelAnswer, String expectedTool) {}

  private static OrderAgent agentWithSeedData() {
    InMemoryOrderRepository repository = new InMemoryOrderRepository();
    Order pending =
        Order.place(
            new OrderId("ORD-100"), new Customer("Ada"), List.of(new OrderLine("SKU-1", 2)));
    Order shipped =
        Order.place(
            new OrderId("ORD-101"), new Customer("Grace"), List.of(new OrderLine("SKU-2", 1)));
    shipped.ship();
    Order anotherPending =
        Order.place(
            new OrderId("ORD-102"), new Customer("Linus"), List.of(new OrderLine("SKU-3", 5)));
    repository.save(pending);
    repository.save(shipped);
    repository.save(anotherPending);
    AtomicInteger nextId = new AtomicInteger(200);
    return new OrderAgent(
        new PlaceOrderUseCase(repository, () -> new OrderId("ORD-" + nextId.incrementAndGet())),
        new CancelOrderUseCase(repository),
        new GetOrderUseCase(repository),
        new ListOrdersUseCase(repository),
        new PredefinedConfirmationPort(true, "human-reviewer"));
  }

  static Stream<EvalCase> evalCases() throws IOException {
    InputStream stream =
        ToolChoiceEvalTest.class
            .getClassLoader()
            .getResourceAsStream("fixtures/tool-choice-evals.csv");
    assertNotNull(stream, "fixture fixtures/tool-choice-evals.csv is missing");
    try (BufferedReader reader =
        new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
      List<EvalCase> cases =
          reader
              .lines()
              .skip(1)
              .map(line -> line.split(";", 3))
              .map(parts -> new EvalCase(Integer.parseInt(parts[0]), parts[1], parts[2]))
              .toList();
      return cases.stream();
    }
  }

  @ParameterizedTest
  @MethodSource("evalCases")
  void picksTheExpectedTool(EvalCase evalCase) {
    OrderAgent agent = agentWithSeedData();
    OrderAgent.ToolCall call = agent.dispatch(evalCase.modelAnswer());
    assertEquals(evalCase.expectedTool(), call.tool());
    if (evalCase.id() == 4) {
      assertTrue(call.outcome().contains("invalid-quantity"), evalCase.modelAnswer());
    } else if (evalCase.id() == 6) {
      assertTrue(call.outcome().contains("order-not-cancellable"), evalCase.modelAnswer());
    } else {
      assertFalse(call.outcome().startsWith("refused:"), evalCase.modelAnswer());
    }
  }

  @Test
  void thereAreExactlyTwelveRecordedAnswers() throws IOException {
    assertEquals(12, evalCases().count());
  }
}
