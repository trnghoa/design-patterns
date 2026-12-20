/*
 * @(#)FlyweightDemo.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.structures.flyweight;
import java.util.Random;
/**
 * Runs the Flyweight example. It puts 10,000 property pins on a map. There are only a few
 * kinds of pin, so only a few icons are kept in memory.
 *
 * @author hoa.tn
 * @since 1.0
 */
public class FlyweightDemo {
  private static final String[][] KINDS = {
      {"house", "green"}, {"apartment", "blue"}, {"office", "grey"}, {"house", "red"}};
  public static void main(String[] args) {
    PinStyleFactory factory = new PinStyleFactory();
    PropertyMap map = new PropertyMap(factory);
    Random random = new Random(42);
    for (int i = 1; i <= 10_000; i++) {
      String[] kind = KINDS[random.nextInt(KINDS.length)];
      map.addPin(55.6 + random.nextDouble() / 10, 12.5 + random.nextDouble() / 10,
          "Listing #" + i, kind[0], kind[1]);
    }
    System.out.println("First 3 pins:");
    map.render().stream().limit(3).forEach(line -> System.out.println("  " + line));
    System.out.println("Pins:   " + map.getPins().size());
    System.out.println("Styles: " + factory.count());
    System.out.printf("Memory with sharing:    %,d bytes%n", map.memoryWithSharing());
    System.out.printf("Memory without sharing: %,d bytes%n", map.memoryWithoutSharing());
  }
}
