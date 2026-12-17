package io.github.trysac.hex_orders_agent.adapters.ai;

import io.github.trysac.hex_orders_agent.domain.exception.DomainException;

/** Raised when a recorded model answer names an unknown tool or is malformed. */
public final class UnknownToolException extends DomainException {

  private static final long serialVersionUID = 1L;

  /**
   * Creates the error.
   *
   * @param message description of the malformed answer; never more than 200 characters of input
   */
  public UnknownToolException(String message) {
    super(message);
  }

  /**
   * Returns the code of this error kind.
   *
   * @return {@code "unknown-tool"}
   */
  @Override
  public String code() {
    return "unknown-tool";
  }
}
