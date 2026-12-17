package io.github.trysac.hex_orders_agent.domain.model;

/**
 * Immutable identifier of an {@link Order}.
 *
 * @param value the identifier text; letters, digits and '-' only, at most 64 characters
 */
public record OrderId(String value) {

  private static final int MAX_LENGTH = 64;

  /**
   * Validates the identifier.
   *
   * @throws IllegalArgumentException when the value is blank, too long or has invalid characters
   */
  public OrderId {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("order id is blank");
    }
    String normalized = value.strip();
    if (normalized.length() > MAX_LENGTH) {
      throw new IllegalArgumentException("order id is longer than " + MAX_LENGTH + " characters");
    }
    if (!normalized.matches("[A-Za-z0-9-]+")) {
      throw new IllegalArgumentException("order id may only contain letters, digits and '-'");
    }
    value = normalized;
  }

  /**
   * Returns the identifier text.
   *
   * @return the identifier text
   */
  @Override
  public String toString() {
    return value;
  }
}
