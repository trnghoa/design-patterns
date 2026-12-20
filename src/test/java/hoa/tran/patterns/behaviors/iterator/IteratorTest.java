/*
 * @(#)IteratorTest.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.behaviors.iterator;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
/**
 * Checks walking the whole catalog, filtering, paging, independent iterators, and the error
 * cases: an empty catalog, going past the end, and changing the catalog during a loop.
 *
 * @author hoa.tn
 * @since 1.0
 */
class IteratorTest {
  private static ListingCatalog catalogOf(int count) {
    ListingCatalog catalog = new ListingCatalog();
    for (int i = 1; i <= count; i++) {
      catalog.add(new Listing("L-" + i, i % 2 == 0 ? "Aarhus" : "Odense", i, i * 1_000_000L));
    }
    return catalog;
  }
  private static List<String> ids(Iterable<Listing> listings) {
    List<String> ids = new ArrayList<>();
    for (Listing listing : listings) {
      ids.add(listing.id());
    }
    return ids;
  }
  @Test
  void walksEveryListingInTheOrderAdded() {
    // 6 is more than the starting array size, so this also covers the array growing.
    assertEquals(List.of("L-1", "L-2", "L-3", "L-4", "L-5", "L-6"), ids(catalogOf(6)));
  }
  @Test
  void emptyCatalogHasNothingToWalk() {
    Iterator<Listing> iterator = new ListingCatalog().iterator();
    assertFalse(iterator.hasNext());
    assertThrows(NoSuchElementException.class, iterator::next);
  }
  @Test
  void goingPastTheEndThrows() {
    Iterator<Listing> iterator = catalogOf(1).iterator();
    iterator.next();
    assertThrows(NoSuchElementException.class, iterator::next);
  }
  @Test
  void twoIteratorsKeepTheirOwnPosition() {
    ListingCatalog catalog = catalogOf(3);
    Iterator<Listing> first = catalog.iterator();
    Iterator<Listing> second = catalog.iterator();
    first.next();
    first.next();
    assertEquals("L-1", second.next().id());
    assertEquals("L-3", first.next().id());
  }
  @Test
  void whereReturnsOnlyMatches() {
    ListingCatalog catalog = catalogOf(6);
    assertEquals(List.of("L-2", "L-4", "L-6"), ids(catalog.where(l -> l.city().equals("Aarhus"))));
    assertEquals(List.of("L-5", "L-6"), ids(catalog.where(l -> l.bedrooms() >= 5)));
    assertEquals(List.of(), ids(catalog.where(l -> l.priceDkk() > 99_000_000L)));
  }
  @Test
  void hasNextCanBeCalledManyTimesWithoutSkipping() {
    Iterator<Listing> iterator = catalogOf(4).where(l -> l.bedrooms() > 2).iterator();
    assertTrue(iterator.hasNext());
    assertTrue(iterator.hasNext());
    assertEquals("L-3", iterator.next().id());
    assertEquals("L-4", iterator.next().id());
    assertFalse(iterator.hasNext());
  }
  @Test
  void pagesSplitListingsAndLastPageMayBeShorter() {
    List<List<String>> pages = new ArrayList<>();
    for (List<Listing> page : catalogOf(7).pages(3)) {
      pages.add(page.stream().map(Listing::id).toList());
    }
    assertEquals(List.of(
            List.of("L-1", "L-2", "L-3"),
            List.of("L-4", "L-5", "L-6"),
            List.of("L-7")),
        pages);
  }
  @Test
  void pageSizeMustBePositive() {
    assertThrows(IllegalArgumentException.class, () -> catalogOf(3).pages(0));
  }
  @Test
  void addingDuringALoopIsDetected() {
    ListingCatalog catalog = catalogOf(3);
    Iterator<Listing> iterator = catalog.iterator();
    iterator.next();
    catalog.add(new Listing("L-new", "Odense", 2, 1_000_000L));
    assertThrows(ConcurrentModificationException.class, iterator::next);
  }
  @Test
  void removeIsNotSupported() {
    Iterator<Listing> iterator = catalogOf(1).iterator();
    iterator.next();
    assertThrows(UnsupportedOperationException.class, iterator::remove);
  }
}
