/*
 * @(#)StateTest.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.behaviors.state;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.List;
import org.junit.jupiter.api.Test;
/**
 * Checks each allowed move between statuses, that refused actions leave the order as it was,
 * and the history and rework count.
 *
 * @author hoa.tn
 * @since 1.0
 */
class StateTest {
  private static PhotoOrder inQualityCheck() {
    PhotoOrder order = new PhotoOrder("ORD-1");
    order.startEditing();
    order.submitForReview();
    return order;
  }
  @Test
  void newOrderIsReceived() {
    assertEquals("RECEIVED", new PhotoOrder("ORD-1").status());
  }
  @Test
  void happyPathEndsDelivered() {
    PhotoOrder order = inQualityCheck();
    assertEquals("QUALITY_CHECK", order.status());
    order.approve();
    assertEquals("DELIVERED", order.status());
    assertEquals(0, order.getReworkCount());
  }
  @Test
  void rejectSendsBackToEditingAndCountsRework() {
    PhotoOrder order = inQualityCheck();
    order.reject("sky is too dark");
    assertEquals("IN_EDITING", order.status());
    assertEquals(1, order.getReworkCount());
    order.submitForReview();
    order.reject("crooked walls");
    assertEquals(2, order.getReworkCount());
  }
  @Test
  void correctionReopensDeliveredOrder() {
    PhotoOrder order = inQualityCheck();
    order.approve();
    order.requestCorrection("remove car");
    assertEquals("IN_EDITING", order.status());
  }
  @Test
  void canCancelBeforeQualityCheck() {
    PhotoOrder received = new PhotoOrder("ORD-1");
    received.cancel();
    assertEquals("CANCELLED", received.status());
    PhotoOrder editing = new PhotoOrder("ORD-2");
    editing.startEditing();
    editing.cancel();
    assertEquals("CANCELLED", editing.status());
  }
  @Test
  void cannotCancelOnceInQualityCheckOrDelivered() {
    PhotoOrder order = inQualityCheck();
    assertThrows(IllegalStateException.class, order::cancel);
    assertEquals("QUALITY_CHECK", order.status());
    order.approve();
    assertThrows(IllegalStateException.class, order::cancel);
    assertEquals("DELIVERED", order.status());
  }
  @Test
  void refusedActionExplainsWhyAndChangesNothing() {
    PhotoOrder order = new PhotoOrder("ORD-1");
    IllegalStateException refused = assertThrows(IllegalStateException.class, order::approve);
    assertEquals("Cannot approve an order that is RECEIVED", refused.getMessage());
    assertEquals("RECEIVED", order.status());
    assertEquals(List.of(), order.getHistory());
  }
  @Test
  void cancelledOrderRefusesEverything() {
    PhotoOrder order = new PhotoOrder("ORD-1");
    order.cancel();
    assertThrows(IllegalStateException.class, order::startEditing);
    assertThrows(IllegalStateException.class, order::submitForReview);
    assertThrows(IllegalStateException.class, order::approve);
    assertThrows(IllegalStateException.class, () -> order.reject("x"));
    assertThrows(IllegalStateException.class, () -> order.requestCorrection("x"));
    assertThrows(IllegalStateException.class, order::cancel);
    assertEquals("CANCELLED", order.status());
  }
  @Test
  void historyRecordsEveryMove() {
    PhotoOrder order = inQualityCheck();
    order.reject("sky is too dark");
    order.submitForReview();
    order.approve();
    assertEquals(List.of(
            "RECEIVED -> IN_EDITING (editor picked up the order)",
            "IN_EDITING -> QUALITY_CHECK (sent to quality check)",
            "QUALITY_CHECK -> IN_EDITING (rejected: sky is too dark)",
            "IN_EDITING -> QUALITY_CHECK (sent to quality check)",
            "QUALITY_CHECK -> DELIVERED (approved and delivered)"),
        order.getHistory());
  }
}
