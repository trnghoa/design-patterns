/*
 * @(#)EditorState.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.behaviors.momento;
/**
 * The memento. A snapshot of the editor's content at one moment. It cannot be changed after it
 * is created, so a saved state stays exactly as it was, whatever the editor does later.
 *
 * <p>The constructor and the getter are package-private. Code outside this package can hold
 * and pass a snapshot around, but cannot create one or look inside it. Only {@link Editor}
 * is meant to read it.
 *
 * @author hoa.tn
 * @since 1.0
 */
public final class EditorState {
  private final String content;
  EditorState(String content) {
    this.content = content;
  }
  String getContent() {
    return content;
  }
}
