/*
 * @(#)CatalogIterator.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.behaviors.iterator;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
/**
 * The concrete iterator. It knows how the catalog stores its listings (an array and a size)
 * and remembers how far it has got. Each iterator has its own position, so two loops over the
 * same catalog don't disturb each other.
 *
 * <p>It is fail-fast: if a listing is added while it is walking, the next call throws
 * {@link ConcurrentModificationException} instead of giving confusing results.
 *
 * @author hoa.tn
 * @since 1.0
 */
class CatalogIterator implements Iterator<Listing> {
  private final ListingCatalog catalog;
  private final int expectedModCount;
  private int position;
  CatalogIterator(ListingCatalog catalog) {
    this.catalog = catalog;
    this.expectedModCount = catalog.modCount();
  }
  @Override
  public boolean hasNext() {
    checkNotChanged();
    return position < catalog.size();
  }
  @Override
  public Listing next() {
    if (!hasNext()) {
      throw new NoSuchElementException("No more listings");
    }
    return catalog.get(position++);
  }
  private void checkNotChanged() {
    if (catalog.modCount() != expectedModCount) {
      throw new ConcurrentModificationException("Catalog changed while iterating");
    }
  }
}
