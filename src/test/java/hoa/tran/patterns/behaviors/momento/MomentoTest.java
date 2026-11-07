/*
 * @(#)MomentoTest.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.behaviors.momento;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
/**
 * Checks taking snapshots, restoring them, and undoing several changes in order.
 *
 * @author hoa.tn
 * @since 1.0
 */
class MomentoTest {
  @Test
  void restorePutsBackTheSavedContent() {
    Editor editor = new Editor();
    editor.setContent("Draft");
    EditorState saved = editor.createState();
    editor.setContent("Changed");
    editor.restore(saved);
    assertEquals("Draft", editor.getContent());
  }
  @Test
  void snapshotIsNotAffectedByLaterEdits() {
    Editor editor = new Editor();
    editor.type("Bright");
    EditorState saved = editor.createState();
    editor.type(" apartment");
    editor.type(" with balcony");
    editor.restore(saved);
    assertEquals("Bright", editor.getContent());
  }
  @Test
  void undoGoesBackOneSnapshotAtATime() {
    Editor editor = new Editor();
    History history = new History(editor);
    history.backup();
    editor.type("a");
    history.backup();
    editor.type("b");
    history.backup();
    editor.type("c");
    assertEquals("abc", editor.getContent());
    assertTrue(history.undo());
    assertEquals("ab", editor.getContent());
    assertTrue(history.undo());
    assertEquals("a", editor.getContent());
    assertTrue(history.undo());
    assertEquals("", editor.getContent());
    assertEquals(0, history.size());
  }
  @Test
  void undoWithNoSnapshotsLeavesEditorAsItIs() {
    Editor editor = new Editor();
    History history = new History(editor);
    editor.type("Unsaved text");
    assertFalse(history.undo());
    assertEquals("Unsaved text", editor.getContent());
  }
  @Test
  void undoRestoresContentThatWasReplacedCompletely() {
    Editor editor = new Editor();
    History history = new History(editor);
    editor.setContent("Bright 3-room apartment.");
    history.backup();
    editor.setContent("SOLD");
    history.undo();
    assertEquals("Bright 3-room apartment.", editor.getContent());
  }
  @Test
  void restoreRejectsMissingSnapshot() {
    assertThrows(NullPointerException.class, () -> new Editor().restore(null));
  }
}
