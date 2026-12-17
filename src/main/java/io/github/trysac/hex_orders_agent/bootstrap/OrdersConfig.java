package io.github.trysac.hex_orders_agent.bootstrap;

import io.github.trysac.hex_orders_agent.adapters.ai.OrderAgent;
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
import io.github.trysac.hex_orders_agent.domain.model.OrderId;
import io.github.trysac.hex_orders_agent.domain.repository.OrderRepository;
import java.util.UUID;
import java.util.function.Supplier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wiring of the orders agent.
 *
 * <p>Spring context wiring only: every bean is an existing adapter or use case, and the
 * dependencies point inward — the agent receives ports, never adapters.
 */
@Configuration
public class OrdersConfig {

  /** Wiring only; Spring instantiates this class. */
  OrdersConfig() {}

  /** In-memory order store with the default capacity. */
  @Bean
  OrderRepository orderRepository() {
    return new InMemoryOrderRepository();
  }

  /** Supplies fresh order identifiers. */
  @Bean
  Supplier<OrderId> orderIdSupplier() {
    return () -> new OrderId("ORD-" + UUID.randomUUID());
  }

  /** The place-order use case. */
  @Bean
  PlaceOrder placeOrder(OrderRepository orderRepository, Supplier<OrderId> orderIdSupplier) {
    return new PlaceOrderUseCase(orderRepository, orderIdSupplier);
  }

  /** The cancel-order use case. */
  @Bean
  CancelOrder cancelOrder(OrderRepository orderRepository) {
    return new CancelOrderUseCase(orderRepository);
  }

  /** The read-one-order use case. */
  @Bean
  GetOrder getOrder(OrderRepository orderRepository) {
    return new GetOrderUseCase(orderRepository);
  }

  /** The list-orders use case. */
  @Bean
  ListOrders listOrders(OrderRepository orderRepository) {
    return new ListOrdersUseCase(orderRepository);
  }

  /** Confirms every request; replace with an adapter that asks a real human. */
  @Bean
  ConfirmationPort confirmationPort() {
    return new PredefinedConfirmationPort(true, "human-reviewer");
  }

  /** The AI agent with its four tools. */
  @Bean
  OrderAgent orderAgent(
      PlaceOrder placeOrder,
      CancelOrder cancelOrder,
      GetOrder getOrder,
      ListOrders listOrders,
      ConfirmationPort confirmationPort) {
    return new OrderAgent(placeOrder, cancelOrder, getOrder, listOrders, confirmationPort);
  }
}
