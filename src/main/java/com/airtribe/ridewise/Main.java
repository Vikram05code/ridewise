package com.airtribe.ridewise;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.FareReceipt;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.model.VehicleType;
import com.airtribe.ridewise.service.DriverService;
import com.airtribe.ridewise.service.RideService;
import com.airtribe.ridewise.service.RiderService;
import com.airtribe.ridewise.strategy.DefaultFareStrategy;
import com.airtribe.ridewise.strategy.NearestDriverStrategy;
import com.airtribe.ridewise.util.IdGenerator;
import java.util.List;
import java.util.Scanner;

public class Main {
    private final Scanner scanner;
    private final RiderService riderService;
    private final DriverService driverService;
    private final RideService rideService;

    public Main() {
        this(new Scanner(System.in));
    }

    Main(Scanner scanner) {
        this.scanner = scanner;
        IdGenerator idGenerator = new IdGenerator();
        riderService = new RiderService(idGenerator);
        driverService = new DriverService(idGenerator);
        rideService = new RideService(riderService, driverService, new NearestDriverStrategy(),
                new DefaultFareStrategy(), idGenerator);
    }

    public static void main(String[] args) { new Main().run(); }

    public void run() {
        System.out.println("Welcome to RideWise");
        boolean running = true;
        while (running) {
            printMenu();
            try {
                running = handleChoice(readInt("Choose an option: "));
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
        System.out.println("Thanks for using RideWise!");
    }

    private boolean handleChoice(int choice) {
        switch (choice) {
            case 1 -> addRider();
            case 2 -> addDriver();
            case 3 -> viewAvailableDrivers();
            case 4 -> requestRide();
            case 5 -> completeRide();
            case 6 -> viewRides();
            case 7 -> { return false; }
            default -> System.out.println("Please choose a number from 1 to 7.");
        }
        return true;
    }

    private void addRider() {
        Rider rider = riderService.registerRider(readText("Rider name: "), readLocation());
        System.out.println("Registered: " + rider);
    }

    private void addDriver() {
        String name = readText("Driver name: ");
        Location location = readLocation();
        VehicleType type = VehicleType.valueOf(readText("Vehicle (BIKE/AUTO/CAR): ").toUpperCase());
        Driver driver = driverService.registerDriver(name, location, type);
        System.out.println("Registered: " + driver);
    }

    private void viewAvailableDrivers() {
        List<Driver> drivers = driverService.listAvailableDrivers();
        if (drivers.isEmpty()) System.out.println("No drivers are currently available.");
        else drivers.forEach(System.out::println);
    }

    private void requestRide() {
        String riderId = readText("Rider id: ");
        double distance = readDouble("Trip distance (km): ");
        Ride ride = rideService.requestRide(riderId, distance);
        System.out.println("Ride assigned: " + ride);
    }

    private void completeRide() {
        FareReceipt receipt = rideService.completeRide(readText("Ride id: "));
        System.out.printf("Ride completed. Fare: %.2f (receipt generated %s)%n",
                receipt.amount(), receipt.generatedAt());
    }

    private void viewRides() {
        List<Ride> rides = rideService.getAllRides();
        if (rides.isEmpty()) System.out.println("No rides found.");
        else rides.forEach(System.out::println);
    }

    private Location readLocation() {
        return new Location(readDouble("Location x: "), readDouble("Location y: "));
    }

    private String readText(String prompt) {
        System.out.print(prompt);
        String value = scanner.nextLine().trim();
        if (value.isEmpty()) throw new IllegalArgumentException("Input cannot be blank");
        return value;
    }

    private int readInt(String prompt) {
        String value = readText(prompt);
        try { return Integer.parseInt(value); }
        catch (NumberFormatException exception) { throw new IllegalArgumentException("Enter a valid whole number"); }
    }

    private double readDouble(String prompt) {
        String value = readText(prompt);
        try {
            double result = Double.parseDouble(value);
            if (!Double.isFinite(result)) throw new NumberFormatException();
            return result;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Enter a valid number");
        }
    }

    private void printMenu() {
        System.out.println("""

                1. Add Rider
                2. Add Driver
                3. View Available Drivers
                4. Request Ride
                5. Complete Ride
                6. View Rides
                7. Exit
                """);
    }
}
