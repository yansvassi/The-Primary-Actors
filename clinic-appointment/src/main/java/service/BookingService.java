package service;

import domain.Appointment;
import domain.Availability;
import domain.AvailabilityStatus;
import domain.Patient;
import mapper.AppointmentMapper;
import mapper.AvailabilityMapper;
import mapper.PatientMapper;

import java.util.Objects;

public class BookingService {

    private final AvailabilityMapper availabilityMapper;
    private final AppointmentMapper appointmentMapper;
    private final PatientMapper patientMapper;

    public BookingService(AvailabilityMapper availabilityMapper, AppointmentMapper appointmentMapper, PatientMapper patientMapper) {
        this.availabilityMapper = availabilityMapper;
        this.appointmentMapper = appointmentMapper;
        this.patientMapper = patientMapper;
    }

    public Appointment bookAppointment(Patient patient, String availabilityId) {
        Objects.requireNonNull(patient, "patient is required");

        Availability availability = availabilityMapper.findById(availabilityId)
                .filter(a -> a.getStatus() == AvailabilityStatus.AVAILABLE)
                .orElseThrow(() -> new SlotUnavailableException(availabilityId));

        if (appointmentMapper.existsForPatientAt(patient.getId(), availability.getDate(), availability.getStartTime())) {
            throw new DuplicateAppointmentException(patient.getId());
        }

        patientMapper.save(patient);
        availability.markBooked();
        availabilityMapper.save(availability);

        Appointment appointment = new Appointment(
                availability.getProfessional(),
                patient,
                availability.getDate(),
                availability.getStartTime(),
                availability.getEndTime());

        return appointmentMapper.save(appointment);
    }
}
