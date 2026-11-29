package repository;

import domain.MedicalSpecialty;

import java.util.Optional;

public interface MedicalSpecialtyRepository {

    MedicalSpecialty save(MedicalSpecialty specialty);

    Optional<MedicalSpecialty> findById(String id);

    Optional<MedicalSpecialty> findByName(String name);
}
