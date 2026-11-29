package repository;

import domain.Availability;

import java.util.List;
import java.util.Optional;

public interface AvailabilityRepository {

    Availability save(Availability availability);

    Optional<Availability> findById(String id);

    List<Availability> findAll();
}
