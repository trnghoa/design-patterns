/*
 * @(#)Editor.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.behaviors.momento;
import java.util.Objects;
/**
 * The originator. The object whose state we want to save and restore. It is the only class
 * that knows what goes into a snapshot and how to put it back.
 *
 * @author hoa.tn
 * @since 1.0
 */
public class Editor {
  private String content = "";
  public String getContent() {
    return content;
  }
  public void setContent(String content) {
    this.content = Objects.requireNonNull(content, "content");
  }
  /** Adds text to the end of the current content. */
  public void type(String text) {
    setContent(content + text);
  }
  /** Takes a snapshot of the current content. */
  public EditorState createState() {
    return new EditorState(content);
  }
  /** Puts the content back to what it was when the snapshot was taken. */
  public void restore(EditorState state) {
    Objects.requireNonNull(state, "state");
    this.content = state.getContent();
  }
}
