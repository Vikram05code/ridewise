package com.airtribe.ridewise.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.model.VehicleType;
import java.util.List;
import org.junit.jupiter.api.Test;

class StrategyTest {
    @Test
    void nearestStrategyChoosesClosestAvailableDriver() {
        Rider rider = new Rider("R-1", "Rohit", new Location(0, 0));
        Driver far = new Driver("D-1", "Ashish", new Location(10, 10), VehicleType.CAR);
        Driver near = new Driver("D-2", "Abhinav", new Location(1, 1), VehicleType.BIKE);

        Driver result = new NearestDriverStrategy().findDriver(rider, List.of(far, near));

        assertEquals(near, result);
    }

    @Test
    void leastActiveStrategyUsesDistanceAsTieBreaker() {
        Rider rider = new Rider("R-1", "Rohit", new Location(0, 0));
        Driver far = new Driver("D-1", "AShish", new Location(10, 10), VehicleType.CAR);
        Driver near = new Driver("D-2", "Abhinav", new Location(1, 1), VehicleType.BIKE);

        Driver result = new LeastActiveDriverStrategy().findDriver(rider, List.of(far, near));

        assertEquals(near, result);
    }

    @Test
    void peakFareDecoratesDefaultFare() {
        Rider rider = new Rider("R-1", "Rohit", new Location(0, 0));
        Driver driver = new Driver("D-1", "Ashish", new Location(1, 1), VehicleType.BIKE);
        Ride ride = new Ride("RIDE-1", rider, 10);
        ride.assignDriver(driver);

        assertEquals(110.0, new DefaultFareStrategy().calculateFare(ride));
        assertEquals(165.0, new PeakHourFareStrategy().calculateFare(ride));
    }
}
