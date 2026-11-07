/*
 * @(#)OrderState.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.behaviors.state;
/**
 * The state. One status an order can be in. Each action has a default that refuses it, so a
 * state only overrides the actions it allows, and decides which state comes next.
 *
 * @author hoa.tn
 * @since 1.0
 */
public interface OrderState {
  /** Status name, e.g. "IN_EDITING". */
  String name();
  default void startEditing(PhotoOrder order) {
    throw notAllowed("start editing");
  }
  default void submitForReview(PhotoOrder order) {
    throw notAllowed("submit for review");
  }
  default void approve(PhotoOrder order) {
    throw notAllowed("approve");
  }
  default void reject(PhotoOrder order, String reason) {
    throw notAllowed("reject");
  }
  default void requestCorrection(PhotoOrder order, String reason) {
    throw notAllowed("request a correction for");
  }
  default void cancel(PhotoOrder order) {
    throw notAllowed("cancel");
  }
  private IllegalStateException notAllowed(String action) {
    return new IllegalStateException("Cannot " + action + " an order that is " + name());
  }
}
