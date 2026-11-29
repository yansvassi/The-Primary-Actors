package repository.memory;

import domain.Patient;
import repository.PatientRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryPatientRepository implements PatientRepository {

    private final Map<String, Patient> patientsById = new HashMap<>();

    @Override
    public Patient save(Patient patient) {
        patientsById.put(patient.getId(), patient);
        return patient;
    }

    @Override
    public Optional<Patient> findById(String id) {
        return Optional.ofNullable(patientsById.get(id));
    }

    @Override
    public Optional<Patient> findByRamq(String ramqNumber) {
        return patientsById.values().stream()
                .filter(p -> ramqNumber != null && ramqNumber.equals(p.getRamqNumber()))
                .findFirst();
    }
}
