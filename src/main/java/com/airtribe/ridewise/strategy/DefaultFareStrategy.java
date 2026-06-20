package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;
import java.util.Map;

public class DefaultFareStrategy implements FareStrategy {
    private static final double BASE_FARE = 30.0;
    private static final Map<com.airtribe.ridewise.model.VehicleType, Double> PER_KM_RATES = Map.of(
            com.airtribe.ridewise.model.VehicleType.BIKE, 8.0,
            com.airtribe.ridewise.model.VehicleType.AUTO, 12.0,
            com.airtribe.ridewise.model.VehicleType.CAR, 18.0);

    @Override
    public double calculateFare(Ride ride) {
        if (ride.getDriver() == null) throw new IllegalStateException("Cannot calculate fare before driver assignment");
        double rate = PER_KM_RATES.get(ride.getDriver().getVehicleType());
        return round(BASE_FARE + ride.getDistance() * rate);
    }

    protected double round(double amount) { return Math.round(amount * 100.0) / 100.0; }
}
