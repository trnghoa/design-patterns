/*
 * @(#)PropertyMap.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.structures.flyweight;
import java.util.ArrayList;
import java.util.List;
/**
 * The client. A map of properties for sale. It asks the factory for a style each time it adds
 * a pin, so pins of the same type and colour share one style.
 *
 * @author hoa.tn
 * @since 1.0
 */
public class PropertyMap {
  /** Rough size of one pin without its icon: two numbers, a label reference, a style reference. */
  public static final int PIN_BYTES = 48;
  private final PinStyleFactory styles;
  private final List<MapPin> pins = new ArrayList<>();
  public PropertyMap(PinStyleFactory styles) {
    this.styles = styles;
  }
  public void addPin(double latitude, double longitude, String label, String propertyType,
      String colour) {
    pins.add(new MapPin(latitude, longitude, label, styles.get(propertyType, colour)));
  }
  public List<String> render() {
    return pins.stream().map(MapPin::draw).toList();
  }
  public List<MapPin> getPins() {
    return List.copyOf(pins);
  }
  /** Estimated memory with shared styles: one icon per style, plus the small pins. */
  public long memoryWithSharing() {
    return (long) styles.count() * PinStyle.ICON_BYTES + (long) pins.size() * PIN_BYTES;
  }
  /** Estimated memory if every pin carried its own copy of the icon. */
  public long memoryWithoutSharing() {
    return (long) pins.size() * (PinStyle.ICON_BYTES + PIN_BYTES);
  }
}
