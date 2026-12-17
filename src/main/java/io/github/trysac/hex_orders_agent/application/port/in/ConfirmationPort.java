package io.github.trysac.hex_orders_agent.application.port.in;

/**
 * Inbound port: human confirmation of a risky action.
 *
 * <p>The AI adapter asks before it runs {@code placeOrder} or {@code cancelOrder}; the use case is
 * only called after an approved {@link Confirmation}.
 */
public interface ConfirmationPort {

  /** Longest summary an implementation must accept. */
  int MAX_SUMMARY_LENGTH = 200;

  /**
   * Asks a human to approve the action.
   *
   * @param action the action to confirm, such as {@code "placeOrder"}
   * @param summary what to show the human; at most {@value #MAX_SUMMARY_LENGTH} characters
   * @return the decision of the human
   */
  Confirmation confirm(String action, String summary);

  /**
   * The decision of the human.
   *
   * @param approved whether the action may run
   * @param confirmedBy who decided; non-blank, at most 64 characters
   */
  record Confirmation(boolean approved, String confirmedBy) {

    /**
     * Validates the decision.
     *
     * @throws IllegalArgumentException when {@code confirmedBy} is blank or too long
     */
    public Confirmation {
      if (confirmedBy == null || confirmedBy.isBlank()) {
        throw new IllegalArgumentException("confirmedBy is blank");
      }
      String normalized = confirmedBy.strip();
      if (normalized.length() > 64) {
        throw new IllegalArgumentException("confirmedBy is longer than 64 characters");
      }
      confirmedBy = normalized;
    }
  }
}
