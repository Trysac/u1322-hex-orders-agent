package io.github.trysac.hex_orders_agent.domain.exception;

/**
 * Base error of this library; every domain refusal is a subclass with a stable machine-readable
 * {@link #code()}.
 */
public abstract class DomainException extends IllegalArgumentException {

  private static final long serialVersionUID = 1L;

  /**
   * Creates the error.
   *
   * @param message the human-readable message; never contains more than 200 characters of input
   */
  protected DomainException(String message) {
    super(message);
  }

  /**
   * Returns the stable machine-readable code of this error kind.
   *
   * @return the code, such as {@code "invalid-quantity"}
   */
  public abstract String code();
}
