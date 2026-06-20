# How RideWise Uses SOLID Design Principles

SOLID is a group of five guidelines that help developers create code that is easier to understand, test, and change. This document explains how each guideline appears in RideWise.

## 1. Single Responsibility Principle

**Simple meaning:** a class should have one clear job.

RideWise separates different responsibilities into different classes:

- `RiderService` manages riders.
- `DriverService` manages drivers and their availability.
- `RideService` coordinates ride requests and completion.
- Matching strategies select a driver.
- Fare strategies calculate a price.
- `Main` handles terminal input and output.

For example, fare calculation is not mixed into the console menu or driver service. This makes each part easier to understand and test.

## 2. Open/Closed Principle

**Simple meaning:** code should allow new behavior to be added without repeatedly changing existing, working code.

RideWise can support a new matching rule by creating another class that implements `RideMatchingStrategy`. It can support a new pricing rule by implementing `FareStrategy`.

For example, a future `HighestRatedDriverStrategy` could be added without editing `RideService`. The new class would simply be supplied when the service is created.

## 3. Liskov Substitution Principle

**Simple meaning:** one implementation of an interface should be replaceable with another without breaking the application.

Both matching strategies accept a rider and a list of drivers, and both return a suitable driver or `null` when no driver is available. Both fare strategies accept an assigned ride and return its price.

Because they follow the same contracts, the application can swap them safely.

## 4. Interface Segregation Principle

**Simple meaning:** interfaces should be small and focused, so classes do not have to implement methods they do not need.

RideWise has two small strategy interfaces:

- `RideMatchingStrategy` contains only `findDriver`.
- `FareStrategy` contains only `calculateFare`.

A fare calculator is never forced to implement driver-related methods, and a matching strategy does not need to know anything about fare calculation.

## 5. Dependency Inversion Principle

**Simple meaning:** important application logic should depend on general contracts rather than fixed implementations.

`RideService` depends on `RideMatchingStrategy` and `FareStrategy`. It does not directly create `NearestDriverStrategy` or `DefaultFareStrategy`.

The concrete choices are made in `Main`, where the application is assembled. This is called dependency injection. It keeps `RideService` flexible and makes it easy to test with different strategies.

## Other design principles

### DRY — Don't Repeat Yourself

Driver selection follows one strategy-based path. The application does not repeat allocation logic in the console, service, and entity layers.

### KISS — Keep It Simple

This is a small learning project, so data is stored in Java maps instead of a database. Locations use basic coordinates instead of a map service.

### YAGNI — You Aren't Gonna Need It

The project does not add payments, authentication, notifications, or frameworks before they are needed. It implements the requested minimum useful system first.

### Law of Demeter

**Simple meaning:** an object should communicate with its direct collaborators instead of reaching through long chains of objects.

The console calls service methods. Services communicate directly with their collaborators. The `Ride` object controls its own lifecycle. This avoids fragile code with deep method chains.

### Composition over inheritance

RideWise combines objects rather than building a large inheritance tree. `RideService` receives strategy objects, and `PeakHourFareStrategy` wraps another fare strategy. This makes behavior easier to combine and replace.

## Overall result

The design is intentionally modest, but each part has a clear boundary. A developer can change how drivers are chosen or how fares are calculated without disturbing the ride lifecycle, console menu, or domain objects. That is the practical value of applying SOLID principles here.
