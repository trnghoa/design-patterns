/*
 * @(#)MapPin.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.structures.flyweight;
/**
 * One pin on the map. It holds only what is different for each pin, its position and label,
 * plus a reference to a shared {@link PinStyle}. That keeps each pin small.
 *
 * @author hoa.tn
 * @since 1.0
 */
public record MapPin(double latitude, double longitude, String label, PinStyle style) {
  public String draw() {
    return style.draw(latitude, longitude, label);
  }
}
