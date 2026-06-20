# RideWise

RideWise is a simple ride-sharing application inspired by services such as Uber and Ola. It runs in the terminal and is designed as a learning project for object-oriented programming and low-level system design.

The project focuses on clean, understandable Java code rather than production features such as maps, online payments, or mobile apps.

## What can the application do?

With RideWise, you can:

- Register a rider.
- Register a driver and their vehicle.
- See which drivers are currently available.
- Request a ride for a registered rider.
- Automatically assign an available driver.
- Complete a ride and calculate its fare.
- View every requested ride and its current status.

A ride can have one of these statuses:

- `REQUESTED` — the ride was created and is waiting for a driver.
- `ASSIGNED` — a driver was assigned to the ride.
- `COMPLETED` — the trip finished and a fare receipt was created.
- `CANCELLED` — the ride was cancelled or no driver was available.

## How driver matching works

RideWise includes two ways to choose a driver:

1. **Nearest driver:** chooses the available driver closest to the rider.
2. **Least active driver:** chooses the driver who has completed the fewest rides. If two drivers have completed the same number of rides, the closer driver is selected.

The console application uses the nearest-driver option by default. These matching rules are kept separate from the ride-booking code, so another rule can be added later without rewriting `RideService`.

## How fares are calculated

The standard fare is calculated with this formula:

```text
fare = ₹30 base fare + (trip distance × vehicle rate)
```

The rate depends on the vehicle:

| Vehicle | Rate per kilometre |
|---|---:|
| Bike | ₹8 |
| Auto | ₹12 |
| Car | ₹18 |

The project also includes a peak-hour fare option. It applies a default multiplier of `1.5` to the standard fare.

## What you need

Install the following software before running the project:

- Java 17 or a newer version
- Maven 3.9 or a newer version

You can check your installed versions with:

```bash
java -version
mvn -version
```

## How to run RideWise

Open a terminal in the project folder and run the tests:

```bash
mvn clean test
```

Then start the application:

```bash
mvn exec:java
```

Follow the numbered menu shown in the terminal.

## Understanding locations and distances

For simplicity, a location is represented by two coordinates: `x` and `y`.

For example:

```text
Rider location: (2, 3)
Driver location: (5, 7)
```

The matching strategy uses these coordinates to find the nearest driver. When requesting a ride, the user separately enters the total trip distance in kilometres. That distance is used to calculate the fare.

## Project structure

```text
src/
├── main/java/com/airtribe/ridewise/
│   ├── Main.java              Starts the console application
│   ├── model/                 Rider, Driver, Ride, and other domain objects
│   ├── service/               Application operations and business workflows
│   ├── strategy/              Driver-matching and fare-calculation rules
│   ├── exception/             Application-specific errors
│   └── util/                  ID generation
└── test/java/                 Automated tests

docs/
├── Requirements.md            What the system must do
├── Class_Model.md             Explanation of the main classes
├── SOLID_Reflection.md        How good design principles are used
└── Object_Relationships.md    How objects are connected
```

## Changing the strategies

The strategies are selected when `RideService` is created in `Main.java`.

For example, the following setup uses the least-active driver and peak-hour pricing:

```java
RideService rideService = new RideService(
    riderService,
    driverService,
    new LeastActiveDriverStrategy(),
    new PeakHourFareStrategy(),
    idGenerator
);
```

No changes are needed inside `RideService`. This is the main benefit of keeping changeable rules behind small interfaces.

## Automated tests

The test suite checks that:

- The nearest available driver is selected correctly.
- The least-active strategy uses distance when two drivers are tied.
- Standard and peak-hour fares are calculated correctly.
- A driver becomes unavailable after assignment.
- A driver becomes available again after ride completion.
- A request is cancelled when no driver is available.
- A completed ride cannot be completed a second time.

Run the tests with:

```bash
mvn test
```

## More documentation

- [System requirements](docs/Requirements.md)
- [Class model](docs/Class_Model.md)
- [SOLID principles used in the project](docs/SOLID_Reflection.md)
- [Object relationships and ride lifecycle](docs/Object_Relationships.md)

