/*
 * @(#)PinStyle.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.structures.flyweight;
import java.util.Objects;
/**
 * The flyweight. The heavy part of a map pin that many pins have in common: the property type,
 * the colour and the icon image. It is immutable, so one instance can be shared safely by
 * thousands of pins. It never stores where a pin is; the caller passes that in.
 *
 * @author hoa.tn
 * @since 1.0
 */
public final class PinStyle {
  /** Size of one icon image. A real icon would be loaded from a file; here it is simulated. */
  public static final int ICON_BYTES = 20_000;
  private final String propertyType;
  private final String colour;
  private final byte[] icon;
  PinStyle(String propertyType, String colour) {
    this.propertyType = Objects.requireNonNull(propertyType, "propertyType");
    this.colour = Objects.requireNonNull(colour, "colour");
    this.icon = new byte[ICON_BYTES];
  }
  /**
   * Draws this style at the given place. The position and label change per pin, so they
   * come in as arguments instead of being stored here.
   */
  public String draw(double latitude, double longitude, String label) {
    return String.format("%s %s pin at (%.4f, %.4f): %s", colour, propertyType, latitude,
        longitude, label);
  }
  public String getPropertyType() {
    return propertyType;
  }
  public String getColour() {
    return colour;
  }
  public int iconSize() {
    return icon.length;
  }
}
