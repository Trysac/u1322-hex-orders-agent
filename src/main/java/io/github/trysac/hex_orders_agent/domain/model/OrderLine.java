package io.github.trysac.hex_orders_agent.domain.model;

import io.github.trysac.hex_orders_agent.domain.exception.InvalidQuantityException;

/**
 * One product line of an {@link Order}.
 *
 * @param sku the product identifier; non-blank, at most 32 characters
 * @param quantity the ordered amount; between 1 and {@value #MAX_QUANTITY}
 */
public record OrderLine(String sku, int quantity) {

  /** Largest accepted quantity of a single line. */
  public static final int MAX_QUANTITY = 10_000;

  private static final int MAX_SKU_LENGTH = 32;

  /**
   * Validates the line.
   *
   * @throws InvalidQuantityException when the quantity is zero, negative or above the maximum
   * @throws IllegalArgumentException when the sku is blank or too long
   */
  public OrderLine {
    if (sku == null || sku.isBlank()) {
      throw new IllegalArgumentException("sku is blank");
    }
    String normalized = sku.strip();
    if (normalized.length() > MAX_SKU_LENGTH) {
      throw new IllegalArgumentException("sku is longer than " + MAX_SKU_LENGTH + " characters");
    }
    if (quantity <= 0) {
      throw new InvalidQuantityException("quantity must be positive, got " + quantity);
    }
    if (quantity > MAX_QUANTITY) {
      throw new InvalidQuantityException(
          "quantity is above the maximum " + MAX_QUANTITY + ", got " + quantity);
    }
    sku = normalized;
  }
}
