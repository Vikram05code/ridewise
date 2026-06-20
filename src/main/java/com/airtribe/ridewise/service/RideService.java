package com.airtribe.ridewise.service;

import com.airtribe.ridewise.exception.EntityNotFoundException;
import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.FareReceipt;
import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.RideStatus;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.strategy.FareStrategy;
import com.airtribe.ridewise.strategy.RideMatchingStrategy;
import com.airtribe.ridewise.util.IdGenerator;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class RideService {
    private final RiderService riderService;
    private final DriverService driverService;
    private final RideMatchingStrategy matchingStrategy;
    private final FareStrategy fareStrategy;
    private final IdGenerator idGenerator;
    private final Clock clock;
    private final Map<String, Ride> rides = new LinkedHashMap<>();

    public RideService(RiderService riderService, DriverService driverService,
                       RideMatchingStrategy matchingStrategy, FareStrategy fareStrategy,
                       IdGenerator idGenerator) {
        this(riderService, driverService, matchingStrategy, fareStrategy, idGenerator, Clock.systemDefaultZone());
    }

    RideService(RiderService riderService, DriverService driverService,
                RideMatchingStrategy matchingStrategy, FareStrategy fareStrategy,
                IdGenerator idGenerator, Clock clock) {
        this.riderService = Objects.requireNonNull(riderService);
        this.driverService = Objects.requireNonNull(driverService);
        this.matchingStrategy = Objects.requireNonNull(matchingStrategy);
        this.fareStrategy = Objects.requireNonNull(fareStrategy);
        this.idGenerator = Objects.requireNonNull(idGenerator);
        this.clock = Objects.requireNonNull(clock);
    }

    public Ride requestRide(String riderId, double distance) {
        Rider rider = riderService.getRiderById(riderId);
        Ride ride = new Ride(idGenerator.nextId("RIDE"), rider, distance);
        rides.put(ride.getId(), ride);

        Driver driver = matchingStrategy.findDriver(rider, driverService.listAvailableDrivers());
        if (driver == null) {
            ride.cancel();
            throw new NoDriverAvailableException("No driver is currently available; request " + ride.getId() + " was cancelled");
        }
        ride.assignDriver(driver);
        driverService.updateAvailability(driver.getId(), false);
        return ride;
    }

    public FareReceipt completeRide(String rideId) {
        Ride ride = getRideById(rideId);
        if (ride.getStatus() != RideStatus.ASSIGNED) throw new IllegalStateException("Only assigned rides can be completed");
        double fare = fareStrategy.calculateFare(ride);
        FareReceipt receipt = new FareReceipt(ride.getId(), fare, LocalDateTime.now(clock));
        ride.complete(receipt);
        Driver driver = ride.getDriver();
        driver.recordCompletedRide();
        driverService.updateAvailability(driver.getId(), true);
        return receipt;
    }

    public void cancelRide(String rideId) {
        Ride ride = getRideById(rideId);
        Driver driver = ride.getDriver();
        ride.cancel();
        if (driver != null) driverService.updateAvailability(driver.getId(), true);
    }

    public Ride getRideById(String id) {
        Ride ride = rides.get(id);
        if (ride == null) throw new EntityNotFoundException("Ride not found: " + id);
        return ride;
    }

    public List<Ride> getAllRides() { return List.copyOf(rides.values()); }
}
