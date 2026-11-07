/*
 * @(#)CancelledState.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.behaviors.state;
/**
 * The order was cancelled. This is a final state: it overrides no action, so every action
 * is refused.
 *
 * @author hoa.tn
 * @since 1.0
 */
public class CancelledState implements OrderState {
  @Override
  public String name() {
    return "CANCELLED";
  }
}
