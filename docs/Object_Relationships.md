# Object Relationships and Ride Lifecycle

This document explains how the main RideWise objects are connected and what happens during a ride.

## How the objects are connected

### Rider and Ride

A ride is requested by one rider. The rider exists independently of the ride and may request many rides over time.

This is an **association**: the two objects are connected, but neither controls the other's entire lifecycle.

### Driver and Ride

A ride may have one assigned driver. A driver exists independently and may serve many rides over time, although only one ride can be active for that driver at a time.

This is also an **association**.

### Ride and FareReceipt

A fare receipt is created only when a ride is completed. It belongs to that ride and is not shared with another ride.

This is **composition**: the receipt is treated as a part of the completed ride.

### RideService and the strategies

`RideService` receives a `RideMatchingStrategy` and a `FareStrategy` when it is created. It uses these objects to select drivers and calculate fares.

This is **composition and dependency injection**. In everyday language, `RideService` is assembled with the behavior it needs instead of creating fixed behavior inside itself.

### Services and stored entities

`RiderService`, `DriverService`, and `RideService` keep their respective objects in memory. The objects remain available while the application is running and disappear when it stops.

## Relationship summary

| Object | Connected object | Relationship | Plain-language explanation |
|---|---|---|---|
| `Ride` | `Rider` | Association | One rider requests the ride. |
| `Ride` | `Driver` | Association | One available driver may be assigned. |
| `Ride` | `FareReceipt` | Composition | A completed ride owns its receipt. |
| `RideService` | `RideMatchingStrategy` | Dependency | The strategy decides which driver to use. |
| `RideService` | `FareStrategy` | Dependency | The strategy decides how much the ride costs. |
| `RiderService` | `Rider` | Aggregation | The service stores and retrieves riders. |
| `DriverService` | `Driver` | Aggregation | The service stores and manages drivers. |

## What happens when a ride is requested?

1. The console sends the rider ID and trip distance to `RideService`.
2. `RideService` asks `RiderService` for the rider.
3. A new ride is created with the status `REQUESTED`.
4. `RideService` obtains the available drivers from `DriverService`.
5. The matching strategy selects one driver.
6. The ride becomes `ASSIGNED`.
7. The chosen driver becomes unavailable.

If no driver can be selected, the ride becomes `CANCELLED`, and the application reports that no driver is available.

## What happens when a ride is completed?

1. The console sends the ride ID to `RideService`.
2. The service checks that the ride is currently `ASSIGNED`.
3. The fare strategy calculates the final amount.
4. A fare receipt is created.
5. The ride becomes `COMPLETED`.
6. The driver's completed-ride count increases.
7. The driver becomes available for another request.

## Ride lifecycle diagram

```mermaid
stateDiagram-v2
    [*] --> REQUESTED: ride is created
    REQUESTED --> ASSIGNED: driver is found
    REQUESTED --> CANCELLED: no driver or rider cancels
    ASSIGNED --> COMPLETED: trip finishes
    ASSIGNED --> CANCELLED: ride is cancelled
    COMPLETED --> [*]
    CANCELLED --> [*]
```

The `Ride` class enforces these allowed changes. For example, a completed ride cannot be completed again, and a ride cannot be completed before a driver has been assigned. These checks keep the application's data consistent.
