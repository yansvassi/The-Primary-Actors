package repository;

import domain.Patient;

import java.util.Optional;

public interface PatientRepository {

    Patient save(Patient patient);

    Optional<Patient> findById(String id);

    Optional<Patient> findByRamq(String ramqNumber);
}
