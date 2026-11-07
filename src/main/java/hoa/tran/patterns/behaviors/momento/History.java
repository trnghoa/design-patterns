/*
 * @(#)History.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.behaviors.momento;
import java.util.ArrayDeque;
import java.util.Deque;
/**
 * The caretaker. It decides when to take a snapshot and when to go back to one, and keeps the
 * snapshots in a stack. It never reads or changes what is inside a snapshot.
 *
 * @author hoa.tn
 * @since 1.0
 */
public class History {
  private final Editor editor;
  private final Deque<EditorState> states = new ArrayDeque<>();
  public History(Editor editor) {
    this.editor = editor;
  }
  /** Saves the editor's current content. Call this before making a change. */
  public void backup() {
    states.push(editor.createState());
  }
  /**
   * Puts the editor back to the most recent snapshot. Returns {@code false} if there is
   * nothing to undo; the editor is then left as it is.
   */
  public boolean undo() {
    EditorState state = states.poll();
    if (state == null) {
      return false;
    }
    editor.restore(state);
    return true;
  }
  public int size() {
    return states.size();
  }
}
