/*
 * @(#)QualityCheckState.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.behaviors.state;
/**
 * A reviewer checks the edited photos. Approving delivers them to the customer. Rejecting
 * sends them back to the editor and counts as one rework. The work is almost done, so the
 * order can no longer be cancelled.
 *
 * @author hoa.tn
 * @since 1.0
 */
public class QualityCheckState implements OrderState {
  @Override
  public String name() {
    return "QUALITY_CHECK";
  }
  @Override
  public void approve(PhotoOrder order) {
    order.changeTo(new DeliveredState(), "approved and delivered");
  }
  @Override
  public void reject(PhotoOrder order, String reason) {
    order.countRework();
    order.changeTo(new InEditingState(), "rejected: " + reason);
  }
}
