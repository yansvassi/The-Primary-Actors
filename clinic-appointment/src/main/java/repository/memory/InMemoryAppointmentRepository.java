package repository.memory;

import domain.Appointment;
import repository.AppointmentRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryAppointmentRepository implements AppointmentRepository {

    private final Map<String, Appointment> appointmentsById = new HashMap<>();

    @Override
    public Appointment save(Appointment appointment) {
        appointmentsById.put(appointment.getId(), appointment);
        return appointment;
    }

    @Override
    public Optional<Appointment> findById(String id) {
        return Optional.ofNullable(appointmentsById.get(id));
    }

    @Override
    public boolean existsForPatientAt(String patientId, LocalDate date, LocalTime startTime) {
        return appointmentsById.values().stream()
                .anyMatch(a -> a.getPatient().getId().equals(patientId)
                        && a.getDate().equals(date)
                        && a.getStartTime().equals(startTime));
    }

    @Override
    public List<Appointment> findByProfessional(String professionalId, LocalDate fromDate) {
        return appointmentsById.values().stream()
                .filter(a -> a.getProfessional().getId().equals(professionalId))
                .filter(a -> !a.getDate().isBefore(fromDate))
                .toList();
    }

    @Override
    public List<Appointment> findByPatient(String patientId, LocalDate fromDate) {
        return appointmentsById.values().stream()
                .filter(a -> a.getPatient().getId().equals(patientId))
                .filter(a -> !a.getDate().isBefore(fromDate))
                .toList();
    }
}
