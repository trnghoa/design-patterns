/*
 * @(#)FlyweightTest.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.structures.flyweight;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.List;
import org.junit.jupiter.api.Test;
/**
 * Checks that styles are shared, that each pin keeps its own position and label, and the
 * memory saving.
 *
 * @author hoa.tn
 * @since 1.0
 */
class FlyweightTest {
  @Test
  void sameTypeAndColourGiveTheSameStyle() {
    PinStyleFactory factory = new PinStyleFactory();
    assertSame(factory.get("house", "green"), factory.get("house", "green"));
    assertEquals(1, factory.count());
  }
  @Test
  void differentTypeOrColourGiveDifferentStyles() {
    PinStyleFactory factory = new PinStyleFactory();
    PinStyle greenHouse = factory.get("house", "green");
    assertNotSame(greenHouse, factory.get("house", "red"));
    assertNotSame(greenHouse, factory.get("office", "green"));
    assertEquals(3, factory.count());
  }
  @Test
  void pinsShareStyleButKeepTheirOwnPositionAndLabel() {
    PropertyMap map = new PropertyMap(new PinStyleFactory());
    map.addPin(55.6761, 12.5683, "Listing #1", "house", "green");
    map.addPin(55.7000, 12.6000, "Listing #2", "house", "green");
    List<MapPin> pins = map.getPins();
    assertSame(pins.get(0).style(), pins.get(1).style());
    assertEquals(List.of(
            "green house pin at (55.6761, 12.5683): Listing #1",
            "green house pin at (55.7000, 12.6000): Listing #2"),
        map.render());
  }
  @Test
  void manyPinsNeedOnlyOneIconPerStyle() {
    PinStyleFactory factory = new PinStyleFactory();
    PropertyMap map = new PropertyMap(factory);
    for (int i = 0; i < 1_000; i++) {
      String type = i % 2 == 0 ? "house" : "apartment";
      map.addPin(55.0 + i / 1000.0, 12.0, "Listing #" + i, type, "blue");
    }
    assertEquals(2, factory.count());
    long expectedShared = 2L * PinStyle.ICON_BYTES + 1_000L * PropertyMap.PIN_BYTES;
    assertEquals(expectedShared, map.memoryWithSharing());
    assertTrue(map.memoryWithSharing() * 100 < map.memoryWithoutSharing());
  }
  @Test
  void mapsUsingTheSameFactoryShareStyles() {
    PinStyleFactory factory = new PinStyleFactory();
    PropertyMap forSale = new PropertyMap(factory);
    PropertyMap forRent = new PropertyMap(factory);
    forSale.addPin(55.0, 12.0, "Sale #1", "office", "grey");
    forRent.addPin(56.0, 10.0, "Rent #1", "office", "grey");
    assertSame(forSale.getPins().get(0).style(), forRent.getPins().get(0).style());
    assertEquals(1, factory.count());
  }
}
