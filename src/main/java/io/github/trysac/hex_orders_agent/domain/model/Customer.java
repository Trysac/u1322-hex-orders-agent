package io.github.trysac.hex_orders_agent.domain.model;

/**
 * The customer that places an {@link Order}.
 *
 * @param name the customer name; non-blank, at most 100 characters
 */
public record Customer(String name) {

  private static final int MAX_NAME_LENGTH = 100;

  /**
   * Validates the name.
   *
   * @throws IllegalArgumentException when the name is blank or too long
   */
  public Customer {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("customer name is blank");
    }
    String normalized = name.strip();
    if (normalized.length() > MAX_NAME_LENGTH) {
      throw new IllegalArgumentException(
          "customer name is longer than " + MAX_NAME_LENGTH + " characters");
    }
    name = normalized;
  }
}
