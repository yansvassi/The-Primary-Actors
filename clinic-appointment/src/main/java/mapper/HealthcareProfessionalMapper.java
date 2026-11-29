package mapper;

import domain.HealthcareProfessional;
import domain.MedicalSpecialty;
import tdg.ClinicStaffTDG;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Data Mapper: moves HealthcareProfessional objects to/from the clinic_staff table (staff_type = 'PROFESSIONAL'). */
public class HealthcareProfessionalMapper {

    private static final String STAFF_TYPE = "PROFESSIONAL";   // discriminator value for this subclass

    private final ClinicStaffTDG tdg = new ClinicStaffTDG();
    private final MedicalSpecialtyMapper specialties;
    private final Map<String, HealthcareProfessional> identityMap = new HashMap<>();

    public HealthcareProfessionalMapper(MedicalSpecialtyMapper specialties) {
        this.specialties = specialties;
    }

    public HealthcareProfessional save(HealthcareProfessional professional) {
        // The specialty row must exist first (foreign key). Reuse one with the same name to avoid duplicates.
        MedicalSpecialty specialty = specialties.findByName(professional.getSpecialty().getName())
                .orElseGet(() -> specialties.save(professional.getSpecialty()));

        if (tdg.update(professional.getId(), professional.getName(), professional.getTitle(), specialty.getId()) == 0) {
            tdg.insert(professional.getId(), STAFF_TYPE, professional.getName(), professional.getTitle(), specialty.getId());
        }
        identityMap.put(professional.getId(), professional);
        return professional;
    }

    public Optional<HealthcareProfessional> findById(String id) {
        if (identityMap.containsKey(id)) {
            return Optional.of(identityMap.get(id));
        }
        return tdg.findById(id).stream()
                .filter(row -> STAFF_TYPE.equals(row.get("staff_type")))
                .findFirst()
                .map(this::load);
    }

    public Optional<HealthcareProfessional> findByNameAndSpecialty(String fullName, String specialtyName) {
        return tdg.findByNameAndSpecialtyName(STAFF_TYPE, fullName, specialtyName).stream()
                .findFirst()
                .map(this::load);
    }

    private HealthcareProfessional load(Map<String, String> row) {
        HealthcareProfessional cached = identityMap.get(row.get("id"));
        if (cached != null) {
            return cached;
        }
        // Foreign key -> object: the row stores specialty_id, the object needs the MedicalSpecialty itself
        MedicalSpecialty specialty = specialties.findById(row.get("specialty_id")).orElseThrow();
        HealthcareProfessional professional = new HealthcareProfessional(
                row.get("id"), row.get("name"), row.get("title"), specialty);
        identityMap.put(professional.getId(), professional);
        return professional;
    }
}
