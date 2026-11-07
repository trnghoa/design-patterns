/*
 * @(#)InEditingState.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.behaviors.state;
/**
 * An editor is working on the photos. When done, the editor sends them to quality check.
 * The customer can still cancel.
 *
 * @author hoa.tn
 * @since 1.0
 */
public class InEditingState implements OrderState {
  @Override
  public String name() {
    return "IN_EDITING";
  }
  @Override
  public void submitForReview(PhotoOrder order) {
    order.changeTo(new QualityCheckState(), "sent to quality check");
  }
  @Override
  public void cancel(PhotoOrder order) {
    order.changeTo(new CancelledState(), "cancelled by customer");
  }
}
