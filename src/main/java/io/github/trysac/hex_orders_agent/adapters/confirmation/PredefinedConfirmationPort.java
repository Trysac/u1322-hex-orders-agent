package io.github.trysac.hex_orders_agent.adapters.confirmation;

import io.github.trysac.hex_orders_agent.application.port.in.ConfirmationPort;
import java.util.Objects;

/**
 * Confirmation adapter that answers every request with a fixed decision.
 *
 * <p>Useful for wiring and tests; a production adapter would ask a real human.
 */
public final class PredefinedConfirmationPort implements ConfirmationPort {

  private final boolean approved;
  private final String confirmedBy;

  /**
   * Creates the port.
   *
   * @param approved the decision returned for every request
   * @param confirmedBy who is recorded as the decider
   */
  public PredefinedConfirmationPort(boolean approved, String confirmedBy) {
    this.approved = approved;
    this.confirmedBy = new Confirmation(approved, confirmedBy).confirmedBy();
  }

  /**
   * Answers with the configured decision.
   *
   * @param action the action to confirm
   * @param summary the summary shown to the human
   * @return the configured decision
   */
  @Override
  public Confirmation confirm(String action, String summary) {
    Objects.requireNonNull(action, "action");
    Objects.requireNonNull(summary, "summary");
    return new Confirmation(approved, confirmedBy);
  }
}
