/*
 * @(#)StateDemo.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.behaviors.state;
/**
 * Runs the State example. One order goes through editing, is rejected once at quality check,
 * is delivered, then comes back for a correction. A second order shows an action that its
 * current status does not allow.
 *
 * @author hoa.tn
 * @since 1.0
 */
public class StateDemo {
  public static void main(String[] args) {
    PhotoOrder order = new PhotoOrder("ORD-1001");
    print(order);
    order.startEditing();
    print(order);
    order.submitForReview();
    print(order);
    order.reject("sky is too dark");
    print(order);
    order.submitForReview();
    order.approve();
    print(order);
    order.requestCorrection("remove car from driveway");
    print(order);
    try {
      order.approve();
    } catch (IllegalStateException refused) {
      System.out.println("Refused: " + refused.getMessage());
    }
    PhotoOrder cancelled = new PhotoOrder("ORD-1002");
    cancelled.cancel();
    try {
      cancelled.startEditing();
    } catch (IllegalStateException refused) {
      System.out.println("Refused: " + refused.getMessage());
    }
    System.out.println("History of " + order.getId() + " (reworks: " + order.getReworkCount() + "):");
    order.getHistory().forEach(line -> System.out.println("  " + line));
  }
  private static void print(PhotoOrder order) {
    System.out.println(order.getId() + " is " + order.status());
  }
}
