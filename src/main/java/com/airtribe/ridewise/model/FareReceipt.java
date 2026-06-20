package com.airtribe.ridewise.model;

import java.time.LocalDateTime;
import java.util.Objects;

public record FareReceipt(String rideId, double amount, LocalDateTime generatedAt) {
    public FareReceipt {
        if (rideId == null || rideId.isBlank()) throw new IllegalArgumentException("Ride id cannot be blank");
        if (!Double.isFinite(amount) || amount < 0) throw new IllegalArgumentException("Amount cannot be negative");
        Objects.requireNonNull(generatedAt, "Generated time cannot be null");
    }
}
