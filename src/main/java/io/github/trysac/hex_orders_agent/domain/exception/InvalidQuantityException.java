package io.github.trysac.hex_orders_agent.domain.exception;

/** Raised when an order line quantity is zero, negative or above the maximum. */
public final class InvalidQuantityException extends DomainException {

  private static final long serialVersionUID = 1L;

  /**
   * Creates the error.
   *
   * @param message description of the refused quantity
   */
  public InvalidQuantityException(String message) {
    super(message);
  }

  /**
   * Returns the code of this error kind.
   *
   * @return {@code "invalid-quantity"}
   */
  @Override
  public String code() {
    return "invalid-quantity";
  }
}
