package io.github.trysac.hex_orders_agent.domain.exception;

/** Raised when a stored order is looked up but does not exist. */
public final class OrderNotFoundException extends DomainException {

  private static final long serialVersionUID = 1L;

  /**
   * Creates the error.
   *
   * @param message description of the missing order
   */
  public OrderNotFoundException(String message) {
    super(message);
  }

  /**
   * Returns the code of this error kind.
   *
   * @return {@code "order-not-found"}
   */
  @Override
  public String code() {
    return "order-not-found";
  }
}
