package io.github.trysac.hex_orders_agent.domain.exception;

/** Raised when an order that is not pending is cancelled. */
public final class OrderNotCancellableException extends DomainException {

  private static final long serialVersionUID = 1L;

  /**
   * Creates the error.
   *
   * @param message description of the refused cancellation
   */
  public OrderNotCancellableException(String message) {
    super(message);
  }

  /**
   * Returns the code of this error kind.
   *
   * @return {@code "order-not-cancellable"}
   */
  @Override
  public String code() {
    return "order-not-cancellable";
  }
}
