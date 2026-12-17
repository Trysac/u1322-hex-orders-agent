package io.github.trysac.hex_orders_agent.tests.adapters;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_orders_agent.adapters.persistence.InMemoryOrderRepository;
import io.github.trysac.hex_orders_agent.domain.model.Customer;
import io.github.trysac.hex_orders_agent.domain.model.Order;
import io.github.trysac.hex_orders_agent.domain.model.OrderId;
import io.github.trysac.hex_orders_agent.domain.model.OrderLine;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests of the in-memory persistence adapter. */
class InMemoryOrderRepositoryTest {

  private static Order order(String id) {
    return Order.place(new OrderId(id), new Customer("Ada"), List.of(new OrderLine("SKU-1", 1)));
  }

  @Test
  void savesAndFindsOrders() {
    InMemoryOrderRepository repository = new InMemoryOrderRepository();
    Order saved = order("ORD-1");
    repository.save(saved);
    assertEquals(saved, repository.findById(new OrderId("ORD-1")).orElseThrow());
  }

  @Test
  void absentOrdersAreEmpty() {
    InMemoryOrderRepository repository = new InMemoryOrderRepository();
    assertTrue(repository.findById(new OrderId("ORD-404")).isEmpty());
  }

  @Test
  void findAllReturnsAnImmutableCopy() {
    InMemoryOrderRepository repository = new InMemoryOrderRepository();
    repository.save(order("ORD-1"));
    List<Order> found = repository.findAll();
    assertEquals(1, found.size());
    assertThrows(UnsupportedOperationException.class, () -> found.add(order("ORD-2")));
    assertEquals(1, repository.findAll().size());
  }

  @Test
  void evictsTheEldestEntryWhenFull() {
    InMemoryOrderRepository repository = new InMemoryOrderRepository(2);
    repository.save(order("ORD-1"));
    repository.save(order("ORD-2"));
    repository.save(order("ORD-3"));
    assertTrue(repository.findById(new OrderId("ORD-1")).isEmpty());
    assertTrue(repository.findById(new OrderId("ORD-3")).isPresent());
    assertEquals(2, repository.findAll().size());
  }

  @Test
  void replacingAnOrderDoesNotEvict() {
    InMemoryOrderRepository repository = new InMemoryOrderRepository(2);
    repository.save(order("ORD-1"));
    repository.save(order("ORD-2"));
    repository.save(order("ORD-1"));
    assertEquals(2, repository.findAll().size());
  }

  @Test
  void rejectsInvalidCapacity() {
    assertThrows(IllegalArgumentException.class, () -> new InMemoryOrderRepository(0));
  }

  @Test
  void rejectsNullArguments() {
    InMemoryOrderRepository repository = new InMemoryOrderRepository();
    assertThrows(NullPointerException.class, () -> repository.save(null));
    assertThrows(NullPointerException.class, () -> repository.findById(null));
  }
}
