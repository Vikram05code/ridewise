package com.airtribe.ridewise.util;

import java.util.concurrent.atomic.AtomicLong;

public class IdGenerator {
    private final AtomicLong sequence = new AtomicLong();

    public String nextId(String prefix) {
        if (prefix == null || prefix.isBlank()) throw new IllegalArgumentException("Prefix cannot be blank");
        return "%s-%04d".formatted(prefix.toUpperCase(), sequence.incrementAndGet());
    }
}
