package com.airtribe.ridewise.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.FareReceipt;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.RideStatus;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.model.VehicleType;
import com.airtribe.ridewise.strategy.DefaultFareStrategy;
import com.airtribe.ridewise.strategy.NearestDriverStrategy;
import com.airtribe.ridewise.util.IdGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RideServiceTest {
    private RiderService riders;
    private DriverService drivers;
    private RideService ridesService;

    @BeforeEach
    void setUp() {
        IdGenerator ids = new IdGenerator();
        riders = new RiderService(ids);
        drivers = new DriverService(ids);
        ridesService = new RideService(riders, drivers, new NearestDriverStrategy(),
                new DefaultFareStrategy(), ids);
    }

    @Test
    void requestAndCompleteRideMaintainsLifecycleAndAvailability() {
        Rider rider = riders.registerRider("Rohit", new Location(0, 0));
        Driver driver = drivers.registerDriver("Ashish", new Location(1, 1), VehicleType.AUTO);

        Ride ride = ridesService.requestRide(rider.getId(), 5);

        assertEquals(RideStatus.ASSIGNED, ride.getStatus());
        assertEquals(driver, ride.getDriver());
        assertFalse(driver.isAvailable());

        FareReceipt receipt = ridesService.completeRide(ride.getId());

        assertEquals(RideStatus.COMPLETED, ride.getStatus());
        assertEquals(90.0, receipt.amount());
        assertTrue(driver.isAvailable());
        assertEquals(1, driver.getCompletedRideCount());
    }

    @Test
    void noAvailableDriverProducesCancelledAuditRecord() {
        Rider rider = riders.registerRider("Rohit", new Location(0, 0));

        assertThrows(NoDriverAvailableException.class,
                () -> ridesService.requestRide(rider.getId(), 5));
        assertEquals(RideStatus.CANCELLED, ridesService.getAllRides().get(0).getStatus());
    }

    @Test
    void completedRideCannotBeCompletedTwice() {
        Rider rider = riders.registerRider("Rohit", new Location(0, 0));
        drivers.registerDriver("Ashish", new Location(1, 1), VehicleType.BIKE);
        Ride ride = ridesService.requestRide(rider.getId(), 5);
        ridesService.completeRide(ride.getId());

        assertThrows(IllegalStateException.class, () -> ridesService.completeRide(ride.getId()));
    }
}
