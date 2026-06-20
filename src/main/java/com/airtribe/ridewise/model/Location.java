package com.airtribe.ridewise.model;

/** A simple Cartesian coordinate used by matching strategies. */
public record Location(double x, double y) {
    public double distanceTo(Location other) {
        if (other == null) {
            throw new IllegalArgumentException("Other location cannot be null");
        }
        return Math.hypot(x - other.x, y - other.y);
    }

    @Override
    public String toString() {
        return "(%.2f, %.2f)".formatted(x, y);
    }
}
