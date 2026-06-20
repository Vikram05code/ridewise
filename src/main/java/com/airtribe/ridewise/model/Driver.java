package com.airtribe.ridewise.model;

import java.util.Objects;

public class Driver {
    private final String id;
    private final String name;
    private final VehicleType vehicleType;
    private Location currentLocation;
    private boolean available;
    private int completedRideCount;

    public Driver(String id, String name, Location currentLocation, VehicleType vehicleType) {
        this.id = requireText(id, "Driver id");
        this.name = requireText(name, "Driver name");
        this.currentLocation = Objects.requireNonNull(currentLocation, "Driver location cannot be null");
        this.vehicleType = Objects.requireNonNull(vehicleType, "Vehicle type cannot be null");
        this.available = true;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Location getCurrentLocation() { return currentLocation; }
    public VehicleType getVehicleType() { return vehicleType; }
    public boolean isAvailable() { return available; }
    public int getCompletedRideCount() { return completedRideCount; }

    public void updateLocation(Location location) {
        this.currentLocation = Objects.requireNonNull(location, "Driver location cannot be null");
    }

    public void setAvailable(boolean available) { this.available = available; }
    public void recordCompletedRide() { completedRideCount++; }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " cannot be blank");
        return value.trim();
    }

    @Override
    public String toString() {
        return "Driver{id='%s', name='%s', vehicle=%s, location=%s, available=%s, completedRides=%d}"
                .formatted(id, name, vehicleType, currentLocation, available, completedRideCount);
    }
}
