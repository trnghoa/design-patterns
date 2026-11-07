/*
 * @(#)MomentoDemo.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.behaviors.momento;
/**
 * Runs the Memento example. A photographer writes a property description, takes a snapshot
 * before each change, and undoes the changes one by one.
 *
 * @author hoa.tn
 * @since 1.0
 */
public class MomentoDemo {
  public static void main(String[] args) {
    Editor editor = new Editor();
    History history = new History(editor);
    history.backup();
    editor.type("Bright 3-room apartment.");
    print("type", editor);
    history.backup();
    editor.type(" Balcony with sea view.");
    print("type", editor);
    history.backup();
    editor.setContent("SOLD");
    print("replace", editor);
    while (history.undo()) {
      print("undo", editor);
    }
    System.out.println("Nothing left to undo.");
  }
  private static void print(String action, Editor editor) {
    System.out.printf("%-8s \"%s\"%n", action + ":", editor.getContent());
  }
}
