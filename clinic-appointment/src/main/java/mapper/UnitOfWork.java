package mapper;

import db.Database;
import domain.Appointment;
import domain.Availability;
import domain.Patient;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Unit of Work (lecture 25): collects the objects a business transaction creates or changes,
 * then writes them all in ONE database transaction on commit(). Either the whole booking
 * is saved, or none of it is.
 *
 * Kept minimal on purpose: caller registration only (no dirty flags, no self-registration).
 */
public class UnitOfWork {

    private final PatientMapper patients;
    private final AvailabilityMapper availabilities;
    private final AppointmentMapper appointments;

    // One list per entity type, so commit() can save them in foreign-key order (see commit()).
    // registerNew and registerDirty land in the same list because each mapper's save()
    // already decides between INSERT (new) and UPDATE (dirty).
    private final Set<Patient> patientsToSave = new LinkedHashSet<>();
    private final Set<Availability> availabilitiesToSave = new LinkedHashSet<>();
    private final Set<Appointment> appointmentsToSave = new LinkedHashSet<>();

    public UnitOfWork(PatientMapper patients, AvailabilityMapper availabilities, AppointmentMapper appointments) {
        this.patients = patients;
        this.availabilities = availabilities;
        this.appointments = appointments;
    }

    public void registerNew(Patient p)        { patientsToSave.add(p); }
    public void registerNew(Appointment a)    { appointmentsToSave.add(a); }
    public void registerNew(Availability a)   { availabilitiesToSave.add(a); }
    public void registerDirty(Patient p)      { patientsToSave.add(p); }
    public void registerDirty(Availability a) { availabilitiesToSave.add(a); }

    /**
     * Saves everything in one transaction.
     * Order is fixed by type, NOT by registration order: rows that are referenced (patient, availability)
     * are written before the rows that reference them (appointment), so a foreign key can never point
     * at a row that doesn't exist yet.
     */
    public void commit() {
        try {
            Database.inTransaction(() -> {
                patientsToSave.forEach(patients::save);
                availabilitiesToSave.forEach(availabilities::save);
                appointmentsToSave.forEach(appointments::save);
            });
        } catch (RuntimeException e) {
            // The database rolled back, so forget the in-memory copies too:
            // the next find() reloads the real state instead of a half-booked object.
            patientsToSave.forEach(p -> patients.evict(p.getId()));
            availabilitiesToSave.forEach(a -> availabilities.evict(a.getId()));
            appointmentsToSave.forEach(a -> appointments.evict(a.getId()));
            throw e;
        } finally {
            patientsToSave.clear();
            availabilitiesToSave.clear();
            appointmentsToSave.clear();
        }
    }
}
