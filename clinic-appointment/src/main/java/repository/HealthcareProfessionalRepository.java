package repository;

import domain.HealthcareProfessional;

import java.util.Optional;

public interface HealthcareProfessionalRepository {

    HealthcareProfessional save(HealthcareProfessional professional);

    Optional<HealthcareProfessional> findById(String id);

    Optional<HealthcareProfessional> findByNameAndSpecialty(String fullName, String specialtyName);
}
