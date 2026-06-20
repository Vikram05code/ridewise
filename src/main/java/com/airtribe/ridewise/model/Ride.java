package com.airtribe.ridewise.model;

import java.util.Objects;
import java.util.Optional;

public class Ride {
    private final String id;
    private final Rider rider;
    private final double distance;
    private Driver driver;
    private RideStatus status;
    private FareReceipt fareReceipt;

    public Ride(String id, Rider rider, double distance) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Ride id cannot be blank");
        if (!Double.isFinite(distance) || distance <= 0) throw new IllegalArgumentException("Distance must be positive");
        this.id = id.trim();
        this.rider = Objects.requireNonNull(rider, "Rider cannot be null");
        this.distance = distance;
        this.status = RideStatus.REQUESTED;
    }

    public String getId() { return id; }
    public Rider getRider() { return rider; }
    public Driver getDriver() { return driver; }
    public double getDistance() { return distance; }
    public RideStatus getStatus() { return status; }
    public Optional<FareReceipt> getFareReceipt() { return Optional.ofNullable(fareReceipt); }

    public void assignDriver(Driver driver) {
        requireStatus(RideStatus.REQUESTED);
        this.driver = Objects.requireNonNull(driver, "Driver cannot be null");
        this.status = RideStatus.ASSIGNED;
    }

    public void complete(FareReceipt receipt) {
        requireStatus(RideStatus.ASSIGNED);
        this.fareReceipt = Objects.requireNonNull(receipt, "Fare receipt cannot be null");
        if (!id.equals(receipt.rideId())) throw new IllegalArgumentException("Receipt belongs to another ride");
        this.status = RideStatus.COMPLETED;
    }

    public void cancel() {
        if (status != RideStatus.REQUESTED && status != RideStatus.ASSIGNED) {
            throw new IllegalStateException("Only requested or assigned rides can be cancelled");
        }
        status = RideStatus.CANCELLED;
    }

    private void requireStatus(RideStatus expected) {
        if (status != expected) throw new IllegalStateException("Ride must be " + expected + " but is " + status);
    }

    @Override
    public String toString() {
        String driverName = driver == null ? "unassigned" : driver.getName() + " (" + driver.getId() + ")";
        String fare = fareReceipt == null ? "pending" : "%.2f".formatted(fareReceipt.amount());
        return "Ride{id='%s', rider=%s, driver=%s, distance=%.2f km, status=%s, fare=%s}"
                .formatted(id, rider.getName(), driverName, distance, status, fare);
    }
}
