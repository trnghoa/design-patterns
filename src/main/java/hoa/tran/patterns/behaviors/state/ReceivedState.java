/*
 * @(#)ReceivedState.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.behaviors.state;
/**
 * The order has arrived and nobody is working on it yet. An editor can pick it up, or the
 * customer can still cancel it.
 *
 * @author hoa.tn
 * @since 1.0
 */
public class ReceivedState implements OrderState {
  @Override
  public String name() {
    return "RECEIVED";
  }
  @Override
  public void startEditing(PhotoOrder order) {
    order.changeTo(new InEditingState(), "editor picked up the order");
  }
  @Override
  public void cancel(PhotoOrder order) {
    order.changeTo(new CancelledState(), "cancelled by customer");
  }
}
