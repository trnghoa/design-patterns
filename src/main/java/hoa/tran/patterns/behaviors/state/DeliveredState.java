/*
 * @(#)DeliveredState.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.behaviors.state;
/**
 * The customer has the photos. The order can't be cancelled any more, but the customer can
 * ask for a correction, which sends it back to editing.
 *
 * @author hoa.tn
 * @since 1.0
 */
public class DeliveredState implements OrderState {
  @Override
  public String name() {
    return "DELIVERED";
  }
  @Override
  public void requestCorrection(PhotoOrder order, String reason) {
    order.changeTo(new InEditingState(), "correction requested: " + reason);
  }
}
