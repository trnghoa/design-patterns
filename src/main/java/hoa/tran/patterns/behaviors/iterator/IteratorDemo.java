/*
 * @(#)IteratorDemo.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.behaviors.iterator;
import java.util.List;
/**
 * Runs the Iterator example. The same catalog is walked three ways: everything, only the
 * matches, and page by page. The loops look the same each time and never touch the array
 * inside the catalog.
 *
 * @author hoa.tn
 * @since 1.0
 */
public class IteratorDemo {
  public static void main(String[] args) {
    ListingCatalog catalog = new ListingCatalog();
    catalog.add(new Listing("L-01", "Copenhagen", 2, 3_200_000));
    catalog.add(new Listing("L-02", "Aarhus", 4, 4_100_000));
    catalog.add(new Listing("L-03", "Copenhagen", 3, 5_600_000));
    catalog.add(new Listing("L-04", "Odense", 5, 2_900_000));
    catalog.add(new Listing("L-05", "Aarhus", 1, 1_800_000));
    catalog.add(new Listing("L-06", "Copenhagen", 4, 7_400_000));
    catalog.add(new Listing("L-07", "Odense", 3, 2_400_000));
    System.out.println("All listings:");
    for (Listing listing : catalog) {
      System.out.println("  " + format(listing));
    }
    System.out.println("Copenhagen, 3+ bedrooms:");
    for (Listing listing : catalog.where(l -> l.city().equals("Copenhagen") && l.bedrooms() >= 3)) {
      System.out.println("  " + format(listing));
    }
    System.out.println("Pages of 3:");
    int number = 1;
    for (List<Listing> page : catalog.pages(3)) {
      System.out.println("  Page " + number++ + ": " + page.stream().map(Listing::id).toList());
    }
  }
  private static String format(Listing listing) {
    return String.format("%s %-10s %d bed %,11d DKK", listing.id(), listing.city(),
        listing.bedrooms(), listing.priceDkk());
  }
}
