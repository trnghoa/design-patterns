/*
 * @(#)PinStyleFactory.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
package hoa.tran.patterns.structures.flyweight;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
/**
 * The flyweight factory. Hands out pin styles and makes sure there is only one per
 * property type and colour. The first request creates the style; every later request gets
 * the same object back.
 *
 * @author hoa.tn
 * @since 1.0
 */
public class PinStyleFactory {
  private final Map<String, PinStyle> styles = new ConcurrentHashMap<>();
  public PinStyle get(String propertyType, String colour) {
    return styles.computeIfAbsent(propertyType + "|" + colour,
        key -> new PinStyle(propertyType, colour));
  }
  /** How many different styles have been created so far. */
  public int count() {
    return styles.size();
  }
}
