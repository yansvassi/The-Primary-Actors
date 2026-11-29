package mapper;

import domain.Patient;
import tdg.PatientTDG;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Data Mapper: moves Patient objects to/from the database through PatientTDG. */
public class PatientMapper {

    private final PatientTDG tdg = new PatientTDG();
    private final Map<String, Patient> identityMap = new HashMap<>();

    public Patient save(Patient patient) {
        if (tdg.update(patient.getId(), patient.getFirstName(), patient.getLastName(),
                patient.getPhoneNumber(), patient.getRamqNumber()) == 0) {
            tdg.insert(patient.getId(), patient.getFirstName(), patient.getLastName(),
                    patient.getPhoneNumber(), patient.getRamqNumber());
        }
        identityMap.put(patient.getId(), patient);
        return patient;
    }

    public Optional<Patient> findById(String id) {
        if (identityMap.containsKey(id)) {
            return Optional.of(identityMap.get(id));
        }
        return tdg.findById(id).stream().findFirst().map(this::load);
    }

    public Optional<Patient> findByRamq(String ramqNumber) {
        if (ramqNumber == null) {
            return Optional.empty();   // patients without a RAMQ number can't be looked up this way
        }
        return tdg.findByRamq(ramqNumber).stream().findFirst().map(this::load);
    }

    /** Drops an object from the Identity Map so the next find() reloads it from the database. */
    void evict(String id) {
        identityMap.remove(id);
    }

    private Patient load(Map<String, String> row) {
        return identityMap.computeIfAbsent(row.get("id"), id -> new Patient(
                id, row.get("first_name"), row.get("last_name"), row.get("phone"), row.get("ramq_number")));
    }
}
