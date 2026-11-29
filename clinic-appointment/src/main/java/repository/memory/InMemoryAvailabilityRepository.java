package repository.memory;

import domain.Availability;
import repository.AvailabilityRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryAvailabilityRepository implements AvailabilityRepository {

    private final Map<String, Availability> availabilitiesById = new HashMap<>();

    @Override
    public Availability save(Availability availability) {
        availabilitiesById.put(availability.getId(), availability);
        return availability;
    }

    @Override
    public Optional<Availability> findById(String id) {
        return Optional.ofNullable(availabilitiesById.get(id));
    }

    @Override
    public List<Availability> findAll() {
        return List.copyOf(availabilitiesById.values());
    }
}
