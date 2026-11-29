package mapper;

import domain.Appointment;
import domain.HealthcareProfessional;
import domain.Patient;
import tdg.AppointmentTDG;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Data Mapper: moves Appointment objects to/from the database through AppointmentTDG. */
public class AppointmentMapper {

    private final AppointmentTDG tdg = new AppointmentTDG();
    private final HealthcareProfessionalMapper professionals;
    private final PatientMapper patients;
    private final Map<String, Appointment> identityMap = new HashMap<>();

    public AppointmentMapper(HealthcareProfessionalMapper professionals, PatientMapper patients) {
        this.professionals = professionals;
        this.patients = patients;
    }

    public Appointment save(Appointment a) {
        if (tdg.update(a.getId(), a.getDate().toString(), a.getStartTime().toString(), a.getEndTime().toString()) == 0) {
            tdg.insert(a.getId(), a.getProfessional().getId(), a.getPatient().getId(),
                    a.getDate().toString(), a.getStartTime().toString(), a.getEndTime().toString());
        }
        identityMap.put(a.getId(), a);
        return a;
    }

    public Optional<Appointment> findById(String id) {
        if (identityMap.containsKey(id)) {
            return Optional.of(identityMap.get(id));
        }
        return tdg.findById(id).stream().findFirst().map(this::load);
    }

    public boolean existsForPatientAt(String patientId, LocalDate date, LocalTime startTime) {
        return !tdg.findByPatientAt(patientId, date.toString(), startTime.toString()).isEmpty();
    }

    /** Appointments for a professional on or after fromDate (used by the iCal export). */
    public List<Appointment> findByProfessional(String professionalId, LocalDate fromDate) {
        return tdg.findByProfessionalFrom(professionalId, fromDate.toString()).stream().map(this::load).toList();
    }

    /** Appointments for a patient on or after fromDate (used by the iCal export). */
    public List<Appointment> findByPatient(String patientId, LocalDate fromDate) {
        return tdg.findByPatientFrom(patientId, fromDate.toString()).stream().map(this::load).toList();
    }

    /** Drops an object from the Identity Map so the next find() reloads it from the database. */
    void evict(String id) {
        identityMap.remove(id);
    }

    private Appointment load(Map<String, String> row) {
        Appointment cached = identityMap.get(row.get("id"));
        if (cached != null) {
            return cached;
        }
        HealthcareProfessional professional = professionals.findById(row.get("professional_id")).orElseThrow();
        Patient patient = patients.findById(row.get("patient_id")).orElseThrow();
        Appointment a = new Appointment(
                row.get("id"),
                professional,
                patient,
                LocalDate.parse(row.get("date")),
                LocalTime.parse(row.get("start_time")),
                LocalTime.parse(row.get("end_time")));
        identityMap.put(a.getId(), a);
        return a;
    }
}
