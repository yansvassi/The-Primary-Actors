package mapper;

import domain.MedicalSpecialty;
import tdg.MedicalSpecialtyTDG;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Data Mapper: moves MedicalSpecialty objects to/from the database through MedicalSpecialtyTDG. */
public class MedicalSpecialtyMapper {

    private final MedicalSpecialtyTDG tdg = new MedicalSpecialtyTDG();
    private final Map<String, MedicalSpecialty> identityMap = new HashMap<>();   // Identity Map: id -> the one loaded object

    public MedicalSpecialty save(MedicalSpecialty specialty) {
        if (tdg.update(specialty.getId(), specialty.getName()) == 0) {   // no row updated -> it's new
            tdg.insert(specialty.getId(), specialty.getName());
        }
        identityMap.put(specialty.getId(), specialty);
        return specialty;
    }

    public Optional<MedicalSpecialty> findById(String id) {
        if (identityMap.containsKey(id)) {
            return Optional.of(identityMap.get(id));   // already loaded -> no database call
        }
        return tdg.findById(id).stream().findFirst().map(this::load);
    }

    public Optional<MedicalSpecialty> findByName(String name) {
        return tdg.findByName(name).stream().findFirst().map(this::load);
    }

    /** Row -> object. Reuses the object from the Identity Map if this row was already loaded. */
    private MedicalSpecialty load(Map<String, String> row) {
        return identityMap.computeIfAbsent(row.get("id"),
                id -> new MedicalSpecialty(id, row.get("name")));
    }
}
