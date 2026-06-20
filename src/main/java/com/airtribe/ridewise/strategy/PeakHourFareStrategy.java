package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;

/** Decorates another fare strategy with a configurable surge multiplier. */
public class PeakHourFareStrategy implements FareStrategy {
    private final FareStrategy baseStrategy;
    private final double multiplier;

    public PeakHourFareStrategy() {
        this(new DefaultFareStrategy(), 1.5);
    }

    public PeakHourFareStrategy(FareStrategy baseStrategy, double multiplier) {
        if (baseStrategy == null) throw new IllegalArgumentException("Base strategy cannot be null");
        if (!Double.isFinite(multiplier) || multiplier < 1) throw new IllegalArgumentException("Multiplier must be at least 1");
        this.baseStrategy = baseStrategy;
        this.multiplier = multiplier;
    }

    @Override
    public double calculateFare(Ride ride) {
        return Math.round(baseStrategy.calculateFare(ride) * multiplier * 100.0) / 100.0;
    }
}
