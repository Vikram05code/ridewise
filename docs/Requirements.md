# RideWise Requirements

This document explains what RideWise is expected to do, the rules it follows, and the features that are intentionally left out of the first version.

## Main features

### 1. Register a rider

The application must allow a user to register a rider by entering:

- The rider's name
- The rider's current `x` coordinate
- The rider's current `y` coordinate

The application generates a unique rider ID automatically.

### 2. Register a driver

The application must allow a user to register a driver by entering:

- The driver's name
- The driver's current coordinates
- The vehicle type: `BIKE`, `AUTO`, or `CAR`

A newly registered driver is available by default. The application generates a unique driver ID automatically.

### 3. View available drivers

The application must display only drivers who are currently available to accept a ride. A driver assigned to an active ride must not appear in this list.

### 4. Request a ride

To request a ride, the user enters:

- A valid rider ID
- A positive trip distance in kilometres

The application creates a ride and asks the selected matching strategy to find a driver.

If a driver is found, the ride becomes `ASSIGNED`, and the driver becomes unavailable. If no driver is available, the ride becomes `CANCELLED`, and the user sees a clear error message.

### 5. Complete a ride

Only an assigned ride can be completed. When a ride is completed, the application must:

1. Calculate the fare using the selected fare strategy.
2. Create a receipt containing the ride ID, amount, and time of creation.
3. Change the ride status to `COMPLETED`.
4. Make the driver available again.
5. Increase the driver's completed-ride count.

### 6. View rides

The application must display all ride requests, including completed and cancelled rides. Each entry should show the rider, assigned driver, trip distance, ride status, and fare when available.

## Ride statuses

| Status | Meaning |
|---|---|
| `REQUESTED` | The ride was created but a driver has not yet been assigned. |
| `ASSIGNED` | A driver has accepted or been assigned to the ride. |
| `COMPLETED` | The trip finished and a receipt was generated. |
| `CANCELLED` | The ride will not take place. |

Valid status changes are:

```text
REQUESTED → ASSIGNED → COMPLETED
REQUESTED → CANCELLED
ASSIGNED  → CANCELLED
```

A completed or cancelled ride cannot move back to an earlier status.

## Business rules

- One driver can handle only one active ride at a time.
- Only available drivers can be considered for assignment.
- A ride must have a driver before its fare can be calculated.
- A trip distance must be a real, finite number greater than zero.
- A receipt belongs to exactly one ride.
- Unknown rider, driver, and ride IDs must produce clear error messages.
- Driver availability must be restored when an assigned ride is completed or cancelled.

## Quality expectations

The code should be easy to read, test, and extend. In particular:

- Driver-matching logic must be replaceable without changing ride workflow code.
- Fare-calculation logic must be replaceable without changing ride workflow code.
- Each class should have one clear responsibility.
- The console menu should use services instead of containing business rules.
- Invalid input should be handled without unexpectedly ending the application.
- The first version should remain small and avoid unnecessary frameworks.

## Features not included in this version

The following features may be useful in a production application, but they are deliberately excluded from this learning project:

- User accounts and login
- Real maps or GPS services
- Online payments
- Driver and rider ratings
- Notifications
- Database storage
- Web or mobile interfaces
- Multiple simultaneous users
- Real-world traffic and travel-time calculations

Keeping these features out allows the project to stay focused on clean object-oriented design.
