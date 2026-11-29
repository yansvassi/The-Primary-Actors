package repository.memory;

import domain.HealthcareProfessional;
import repository.HealthcareProfessionalRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryHealthcareProfessionalRepository implements HealthcareProfessionalRepository {

    private final Map<String, HealthcareProfessional> professionalsById = new HashMap<>();

    @Override
    public HealthcareProfessional save(HealthcareProfessional professional) {
        professionalsById.put(professional.getId(), professional);
        return professional;
    }

    @Override
    public Optional<HealthcareProfessional> findById(String id) {
        return Optional.ofNullable(professionalsById.get(id));
    }

    @Override
    public Optional<HealthcareProfessional> findByNameAndSpecialty(String fullName, String specialtyName) {
        return professionalsById.values().stream()
                .filter(p -> p.getName().equalsIgnoreCase(fullName)
                        && p.getSpecialty().getName().equalsIgnoreCase(specialtyName))
                .findFirst();
    }
}
