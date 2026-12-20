/*
 * @(#)SlidingWindowRateLimiter.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */

package hoa.tran.exercises;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 *
 * @author hoa.tn
 * @since 1.0
 */
public class SlidingWindowRateLimiter {
  private final int maxRequests;
  private final long windowMillis;
  private final Map<String, Deque<Long>> userTimestamps = new ConcurrentHashMap<>();
  public SlidingWindowRateLimiter(int maxRequests, long windowMillis) {
    this.maxRequests = maxRequests;
    this.windowMillis = windowMillis;
  }
  public synchronized boolean allowRequest(String userId) {
    long now = System.currentTimeMillis();
    Deque<Long> timestamps = userTimestamps.computeIfAbsent(userId, k -> new ArrayDeque<>());
    // Evict expired timestamps outside the rolling window
    long cutoff = now - windowMillis;
    while (!timestamps.isEmpty() && timestamps.peekFirst() <= cutoff) {
      timestamps.pollFirst();
    }
    if (timestamps.size() < maxRequests) {
      timestamps.addLast(now);
      return true; // Allowed
    }
    return false; // Rate limited
  }
}
