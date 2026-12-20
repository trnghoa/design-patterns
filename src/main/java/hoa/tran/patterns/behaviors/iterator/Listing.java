/*
 * @(#)Listing.java
 *
 * Copyright 2026 by hoa.tn.
 */
package hoa.tran.patterns.behaviors.iterator;
/**
 * One property for sale. The item the catalog holds.
 *
 * @author hoa.tn
 * @since 1.0
 */
public record Listing(String id, String city, int bedrooms, long priceDkk) {
}
