/*
 * @(#)ListingCatalog.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.behaviors.iterator;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
/**
 * The collection. It keeps listings in a plain array that grows when full, but callers never
 * see that. They only get iterators, so the storage could change to a list, a tree or a
 * database page without touching the code that loops over it.
 *
 * <p>It implements {@link Iterable}, so it works in a Java for-each loop.
 *
 * @author hoa.tn
 * @since 1.0
 */
public class ListingCatalog implements Iterable<Listing> {
  private Listing[] items = new Listing[4];
  private int size;
  private int modCount;
  public void add(Listing listing) {
    Objects.requireNonNull(listing, "listing");
    if (size == items.length) {
      items = Arrays.copyOf(items, size * 2);
    }
    items[size++] = listing;
    modCount++;
  }
  public int size() {
    return size;
  }
  /** Walks every listing in the order it was added. */
  @Override
  public Iterator<Listing> iterator() {
    return new CatalogIterator(this);
  }
  /** Walks only the listings that match, e.g. {@code where(l -> l.bedrooms() >= 3)}. */
  public Iterable<Listing> where(Predicate<Listing> condition) {
    Objects.requireNonNull(condition, "condition");
    return () -> new FilteringIterator<>(iterator(), condition);
  }
  /** Walks the listings in pages of {@code pageSize}, e.g. for a results page on a website. */
  public Iterable<List<Listing>> pages(int pageSize) {
    if (pageSize < 1) {
      throw new IllegalArgumentException("pageSize must be at least 1, was " + pageSize);
    }
    return () -> new PageIterator<>(iterator(), pageSize);
  }
  /** Used only by {@link CatalogIterator}. */
  Listing get(int index) {
    return items[index];
  }
  /** Counts changes, so an iterator can tell if the catalog changed while it was walking. */
  int modCount() {
    return modCount;
  }
}
