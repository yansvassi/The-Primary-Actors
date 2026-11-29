package repository.memory;

import domain.MedicalSpecialty;
import repository.MedicalSpecialtyRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryMedicalSpecialtyRepository implements MedicalSpecialtyRepository {

    private final Map<String, MedicalSpecialty> specialtiesById = new HashMap<>();

    @Override
    public MedicalSpecialty save(MedicalSpecialty specialty) {
        specialtiesById.put(specialty.getId(), specialty);
        return specialty;
    }

    @Override
    public Optional<MedicalSpecialty> findById(String id) {
        return Optional.ofNullable(specialtiesById.get(id));
    }

    @Override
    public Optional<MedicalSpecialty> findByName(String name) {
        return specialtiesById.values().stream()
                .filter(s -> s.getName().equalsIgnoreCase(name))
                .findFirst();
    }
}
