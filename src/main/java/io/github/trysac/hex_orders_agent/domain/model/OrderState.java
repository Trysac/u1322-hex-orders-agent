package io.github.trysac.hex_orders_agent.domain.model;

/** Lifecycle state of an {@link Order}. */
public enum OrderState {
  /** A placed order waiting to be shipped; only this state may be cancelled or shipped. */
  PENDING,
  /** Handed to the carrier; can no longer be cancelled. */
  SHIPPED,
  /** Cancelled before shipping. */
  CANCELLED
}
