package mapper;

import domain.Availability;
import domain.AvailabilityStatus;
import domain.HealthcareProfessional;
import tdg.AvailabilityTDG;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Data Mapper: moves Availability objects to/from the database through AvailabilityTDG. */
public class AvailabilityMapper {

    private final AvailabilityTDG tdg = new AvailabilityTDG();
    private final HealthcareProfessionalMapper professionals;
    private final Map<String, Availability> identityMap = new HashMap<>();

    public AvailabilityMapper(HealthcareProfessionalMapper professionals) {
        this.professionals = professionals;
    }

    public Availability save(Availability a) {
        if (tdg.update(a.getId(), a.getStatus().name()) == 0) {
            tdg.insert(a.getId(), a.getProfessional().getId(), a.getDate().toString(),
                    a.getStartTime().toString(), a.getEndTime().toString(), a.getStatus().name());
        }
        identityMap.put(a.getId(), a);
        return a;
    }

    public Optional<Availability> findById(String id) {
        if (identityMap.containsKey(id)) {
            return Optional.of(identityMap.get(id));
        }
        return tdg.findById(id).stream().findFirst().map(this::load);
    }

    public List<Availability> findAll() {
        return tdg.findAll().stream().map(this::load).toList();
    }

    /** Open slots matching the filters; any filter left null is ignored. The filtering happens in SQL. */
    public List<Availability> findAvailable(String professionalId, String specialtyName, LocalDate fromDate, LocalDate toDate) {
        return tdg.findAvailable(professionalId, specialtyName,
                        fromDate == null ? null : fromDate.toString(),
                        toDate == null ? null : toDate.toString())
                .stream().map(this::load).toList();
    }

    /** Drops an object from the Identity Map so the next find() reloads it from the database. */
    void evict(String id) {
        identityMap.remove(id);
    }

    private Availability load(Map<String, String> row) {
        Availability cached = identityMap.get(row.get("id"));
        if (cached != null) {
            return cached;
        }
        HealthcareProfessional professional = professionals.findById(row.get("professional_id")).orElseThrow();
        Availability a = new Availability(
                row.get("id"),
                professional,
                LocalDate.parse(row.get("date")),
                LocalTime.parse(row.get("start_time")),
                LocalTime.parse(row.get("end_time")),
                AvailabilityStatus.valueOf(row.get("status")));
        identityMap.put(a.getId(), a);
        return a;
    }
}
