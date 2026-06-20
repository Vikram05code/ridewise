# Class Model

This document introduces the main classes in RideWise and explains what each one is responsible for.

## Domain classes

### Rider

A `Rider` represents a person who can request a ride. It stores:

- A unique ID
- The rider's name
- The rider's current location

The location can be updated if the rider moves.

### Driver

A `Driver` represents a person who can be assigned to a ride. It stores:

- A unique ID
- The driver's name
- The current location
- The vehicle type
- Whether the driver is available
- The number of rides the driver has completed

The completed-ride count is used by `LeastActiveDriverStrategy`.

### Location

A `Location` is a small, immutable value containing `x` and `y` coordinates. It can calculate the straight-line distance to another location.

Coordinates are used only to demonstrate nearest-driver matching. A production application would normally use a mapping or GPS service.

### Ride

A `Ride` connects one rider with an optional driver. It stores:

- A unique ride ID
- The rider who requested the trip
- The assigned driver, if one exists
- The trip distance
- The current ride status
- The fare receipt after completion

The `Ride` class controls its own status changes. This prevents impossible situations, such as completing a ride before assigning a driver.

### FareReceipt

A `FareReceipt` is created when a ride is completed. It contains:

- The ride ID
- The final fare amount
- The date and time when the receipt was created

The receipt is immutable, meaning its values cannot be changed after creation.

## Service classes

### RiderService

`RiderService` registers riders and finds a rider by ID. Riders are stored in memory for the duration of the application.

### DriverService

`DriverService` registers drivers, finds drivers, updates their availability, and returns the list of available drivers.

### RideService

`RideService` coordinates the complete ride workflow. It:

- Creates ride requests
- Finds a driver through a matching strategy
- Marks the selected driver as unavailable
- Calculates the final fare through a fare strategy
- Completes or cancels rides
- Makes drivers available again

`RideService` does not contain the details of driver selection or pricing. It delegates those decisions to strategy interfaces.

## Strategy interfaces

### RideMatchingStrategy

This interface answers one question: which driver should be assigned to this rider?

The project provides:

- `NearestDriverStrategy`
- `LeastActiveDriverStrategy`

### FareStrategy

This interface calculates the price of an assigned ride.

The project provides:

- `DefaultFareStrategy`
- `PeakHourFareStrategy`

## Class diagram

```mermaid
classDiagram
    class Rider {
      -String id
      -String name
      -Location location
    }
    class Driver {
      -String id
      -String name
      -Location currentLocation
      -VehicleType vehicleType
      -boolean available
      -int completedRideCount
    }
    class Ride {
      -String id
      -Rider rider
      -Driver driver
      -double distance
      -RideStatus status
      -FareReceipt fareReceipt
    }
    class FareReceipt {
      +String rideId
      +double amount
      +LocalDateTime generatedAt
    }
    class RideMatchingStrategy {
      <<interface>>
      +findDriver(Rider, List~Driver~) Driver
    }
    class FareStrategy {
      <<interface>>
      +calculateFare(Ride) double
    }
    class RideService
    Rider "1" <-- "0..*" Ride : requests
    Driver "0..1" <-- "0..*" Ride : serves
    Ride "1" *-- "0..1" FareReceipt : owns
    RideService --> RideMatchingStrategy : uses
    RideService --> FareStrategy : uses
```

In simple terms, a rider can request many rides over time, and a driver can serve many rides over time. Each completed ride owns one receipt. `RideService` uses matching and fare strategies to make decisions without knowing how those strategies work internally.
