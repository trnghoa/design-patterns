/*
 * @(#)PageIterator.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.behaviors.iterator;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
/**
 * An iterator that wraps another one and hands out items in groups of a fixed size. The last
 * page may be shorter. Like {@link FilteringIterator}, it works on top of any iterator.
 *
 * @author hoa.tn
 * @since 1.0
 */
class PageIterator<T> implements Iterator<List<T>> {
  private final Iterator<T> source;
  private final int pageSize;
  PageIterator(Iterator<T> source, int pageSize) {
    this.source = source;
    this.pageSize = pageSize;
  }
  @Override
  public boolean hasNext() {
    return source.hasNext();
  }
  @Override
  public List<T> next() {
    if (!hasNext()) {
      throw new NoSuchElementException("No more pages");
    }
    List<T> page = new ArrayList<>(pageSize);
    while (page.size() < pageSize && source.hasNext()) {
      page.add(source.next());
    }
    return List.copyOf(page);
  }
}
