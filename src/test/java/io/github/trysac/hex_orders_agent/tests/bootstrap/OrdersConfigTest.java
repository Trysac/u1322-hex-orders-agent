package io.github.trysac.hex_orders_agent.tests.bootstrap;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_orders_agent.adapters.ai.OrderAgent;
import io.github.trysac.hex_orders_agent.bootstrap.OrdersConfig;
import io.github.trysac.hex_orders_agent.domain.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/** Tests the Spring wiring of the bootstrap layer. */
class OrdersConfigTest {

  @Test
  void wiresTheAgentWithItsPorts() {
    try (AnnotationConfigApplicationContext context =
        new AnnotationConfigApplicationContext(OrdersConfig.class)) {
      OrderAgent agent = context.getBean(OrderAgent.class);
      OrderRepository repository = context.getBean(OrderRepository.class);
      assertNotNull(repository);
      String placed = agent.placeOrder("Ada", "SKU-1", 2);
      assertTrue(placed.startsWith("placed order ORD-"));
      assertTrue(agent.listOrders().contains("PENDING"));
    }
  }
}
