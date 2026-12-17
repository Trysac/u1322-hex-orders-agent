package io.github.trysac.hex_orders_agent.adapters.persistence;

import io.github.trysac.hex_orders_agent.domain.model.Order;
import io.github.trysac.hex_orders_agent.domain.model.OrderId;
import io.github.trysac.hex_orders_agent.domain.repository.OrderRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * In-memory {@link OrderRepository} for wiring, demos and tests.
 *
 * <p>The store is capped: when it holds {@code maxEntries} orders, saving a new one evicts the
 * oldest entry first.
 */
public final class InMemoryOrderRepository implements OrderRepository {

  /** Default capacity of the store. */
  public static final int DEFAULT_MAX_ENTRIES = 1024;

  private final int maxEntries;
  private final LinkedHashMap<OrderId, Order> orders = new LinkedHashMap<>();

  /** Creates a store with the default capacity. */
  public InMemoryOrderRepository() {
    this(DEFAULT_MAX_ENTRIES);
  }

  /**
   * Creates a store with the given capacity.
   *
   * @param maxEntries the maximum number of stored orders
   * @throws IllegalArgumentException when {@code maxEntries} is not positive
   */
  public InMemoryOrderRepository(int maxEntries) {
    if (maxEntries <= 0) {
      throw new IllegalArgumentException("maxEntries must be positive");
    }
    this.maxEntries = maxEntries;
  }

  /**
   * Saves the order, evicting the oldest entry when the store is full.
   *
   * @param order the aggregate to store
   */
  @Override
  public synchronized void save(Order order) {
    Objects.requireNonNull(order, "order");
    if (!orders.containsKey(order.id()) && orders.size() >= maxEntries) {
      orders.remove(orders.keySet().iterator().next());
    }
    orders.put(order.id(), order);
  }

  /**
   * Finds an order by identifier.
   *
   * @param id the identifier to look up
   * @return the stored order, or empty when absent
   */
  @Override
  public synchronized Optional<Order> findById(OrderId id) {
    Objects.requireNonNull(id, "id");
    return Optional.ofNullable(orders.get(id));
  }

  /**
   * Lists every stored order in insertion order.
   *
   * @return an immutable copy of all stored orders
   */
  @Override
  public synchronized List<Order> findAll() {
    return List.copyOf(orders.values());
  }
}
