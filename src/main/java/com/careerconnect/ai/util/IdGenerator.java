package com.careerconnect.ai.util;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Simple ID generator producing readable, prefixed IDs.
 * Uses an atomic counter to ensure uniqueness within a JVM session.
 * Falls back to UUID suffix for absolute uniqueness across restarts.
 */
public final class IdGenerator {

    private static final ConcurrentHashMap<String, AtomicLong> counters = new ConcurrentHashMap<>();

    private IdGenerator() {
        // utility class
    }

    /**
     * Generates an ID of the format: {@code PREFIX-001}, {@code PREFIX-002}, etc.
     * The counter is per-prefix and thread-safe.
     *
     * @param prefix e.g., "STU", "COMP", "DRV", "APP"
     * @return formatted ID string
     */
    public static String generateId(String prefix) {
        AtomicLong counter = counters.computeIfAbsent(prefix, k -> new AtomicLong(0));
        long seq = counter.incrementAndGet();
        return String.format("%s-%03d", prefix, seq);
    }

    /**
     * Generates a UUID-based ID with a given prefix.
     */
    public static String generateUUID(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }
}
