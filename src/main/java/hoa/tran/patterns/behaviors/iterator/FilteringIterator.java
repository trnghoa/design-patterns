/*
 * @(#)FilteringIterator.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.behaviors.iterator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Predicate;
/**
 * An iterator that wraps another one and skips the items that don't match. It only knows the
 * {@link Iterator} interface, so it works on top of any iterator, not just the catalog's.
 *
 * <p>{@code hasNext()} can only answer by looking ahead, so the next matching item is found
 * early and kept until {@code next()} is called.
 *
 * @author hoa.tn
 * @since 1.0
 */
class FilteringIterator<T> implements Iterator<T> {
  private final Iterator<T> source;
  private final Predicate<T> condition;
  private T nextMatch;
  private boolean found;
  FilteringIterator(Iterator<T> source, Predicate<T> condition) {
    this.source = source;
    this.condition = condition;
  }
  @Override
  public boolean hasNext() {
    while (!found && source.hasNext()) {
      T candidate = source.next();
      if (condition.test(candidate)) {
        nextMatch = candidate;
        found = true;
      }
    }
    return found;
  }
  @Override
  public T next() {
    if (!hasNext()) {
      throw new NoSuchElementException("No more matching items");
    }
    found = false;
    T result = nextMatch;
    nextMatch = null;
    return result;
  }
}
