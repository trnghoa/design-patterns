/*
 * @(#)PhotoOrder.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.behaviors.state;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
/**
 * The context. A photo-editing order. Its public methods look the same whatever the status,
 * but each one is handed to the current state object, which decides what happens. The order
 * itself has no {@code if} or {@code switch} on its status.
 *
 * @author hoa.tn
 * @since 1.0
 */
public class PhotoOrder {
  private final String id;
  private OrderState state = new ReceivedState();
  private int reworkCount;
  private final List<String> history = new ArrayList<>();
  public PhotoOrder(String id) {
    this.id = Objects.requireNonNull(id, "id");
  }
  public void startEditing() {
    state.startEditing(this);
  }
  public void submitForReview() {
    state.submitForReview(this);
  }
  public void approve() {
    state.approve(this);
  }
  public void reject(String reason) {
    state.reject(this, reason);
  }
  public void requestCorrection(String reason) {
    state.requestCorrection(this, reason);
  }
  public void cancel() {
    state.cancel(this);
  }
  public String getId() {
    return id;
  }
  public String status() {
    return state.name();
  }
  public int getReworkCount() {
    return reworkCount;
  }
  public List<String> getHistory() {
    return List.copyOf(history);
  }
  /** Called only by state objects, to move the order to the next state. */
  void changeTo(OrderState next, String note) {
    history.add(state.name() + " -> " + next.name() + " (" + note + ")");
    state = next;
  }
  /** Called only by {@link QualityCheckState} when the reviewer rejects the work. */
  void countRework() {
    reworkCount++;
  }
}
