package com.airtribe.ridewise.service;

import com.airtribe.ridewise.exception.EntityNotFoundException;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.util.IdGenerator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RiderService {
    private final Map<String, Rider> riders = new LinkedHashMap<>();
    private final IdGenerator idGenerator;

    public RiderService(IdGenerator idGenerator) { this.idGenerator = idGenerator; }

    public Rider registerRider(String name, Location location) {
        Rider rider = new Rider(idGenerator.nextId("RDR"), name, location);
        riders.put(rider.getId(), rider);
        return rider;
    }

    public Rider getRiderById(String id) {
        Rider rider = riders.get(id);
        if (rider == null) throw new EntityNotFoundException("Rider not found: " + id);
        return rider;
    }

    public List<Rider> getAllRiders() { return List.copyOf(riders.values()); }
}
