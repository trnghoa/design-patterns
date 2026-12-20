/*
 * @(#)LRUCache.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */

package hoa.tran.exercises;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 *
 * @author hoa.tn
 * @since 1.0
 */
public class LRUCache<K, V> extends LinkedHashMap<K, V> {
  private final int capacity;

  public LRUCache(int capacity) {
    // initialCapacity, loadFactor=0.75f, accessOrder=true (reorders on get & put!)
    super(capacity, 0.75f, true);
    this.capacity = capacity;
  }

  @Override
  protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
    return size() > capacity;
  }
}
