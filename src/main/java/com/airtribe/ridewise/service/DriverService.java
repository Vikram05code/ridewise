package com.airtribe.ridewise.service;

import com.airtribe.ridewise.exception.EntityNotFoundException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.VehicleType;
import com.airtribe.ridewise.util.IdGenerator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DriverService {
    private final Map<String, Driver> drivers = new LinkedHashMap<>();
    private final IdGenerator idGenerator;

    public DriverService(IdGenerator idGenerator) { this.idGenerator = idGenerator; }

    public Driver registerDriver(String name, Location location, VehicleType vehicleType) {
        Driver driver = new Driver(idGenerator.nextId("DRV"), name, location, vehicleType);
        drivers.put(driver.getId(), driver);
        return driver;
    }

    public Driver getDriverById(String id) {
        Driver driver = drivers.get(id);
        if (driver == null) throw new EntityNotFoundException("Driver not found: " + id);
        return driver;
    }

    public void updateAvailability(String id, boolean available) { getDriverById(id).setAvailable(available); }

    public List<Driver> listAvailableDrivers() {
        return drivers.values().stream().filter(Driver::isAvailable).toList();
    }
}
