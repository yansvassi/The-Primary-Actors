package service;

import domain.Appointment;
import domain.AppointmentStatus;
import domain.Availability;
import domain.AvailabilityStatus;
import domain.Patient;
import domain.Referral;
import mapper.AppointmentMapper;
import mapper.AvailabilityMapper;
import mapper.PatientMapper;
import mapper.ReferralMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class BookingService {

    private final AvailabilityMapper availabilityMapper;
    private final AppointmentMapper appointmentMapper;
    private final PatientMapper patientMapper;
    private final ReferralMapper referralMapper;

    public BookingService(AvailabilityMapper availabilityMapper, AppointmentMapper appointmentMapper,
                          PatientMapper patientMapper, ReferralMapper referralMapper) {
        this.availabilityMapper = availabilityMapper;
        this.appointmentMapper = appointmentMapper;
        this.patientMapper = patientMapper;
        this.referralMapper = referralMapper;
    }

    public Appointment bookAppointment(Patient patient, String availabilityId) {
        return bookAppointment(patient, availabilityId, null);
    }

    /** Referral may be null. Its referring professional must already be saved. */
    public Appointment bookAppointment(Patient patient, String availabilityId, Referral referral) {
        Objects.requireNonNull(patient, "patient is required");

        Availability availability = availabilityMapper.findById(availabilityId)
                .filter(a -> a.getStatus() == AvailabilityStatus.AVAILABLE)
                .orElseThrow(() -> new SlotUnavailableException(availabilityId));

        if (appointmentMapper.existsForPatientAt(patient.getId(), availability.getDate(), availability.getStartTime())) {
            throw new DuplicateAppointmentException(patient.getId());
        }

        patientMapper.save(patient);
        if (referral != null) {
            referralMapper.save(referral);
        }
        availability.markBooked();
        availabilityMapper.save(availability);

        Appointment appointment = new Appointment(
                availability.getProfessional(),
                patient,
                availability.getDate(),
                availability.getStartTime(),
                availability.getEndTime(),
                referral);

        return appointmentMapper.save(appointment);
    }


    /**
     * Cancel an appointment and frees the corresponding availability slot
     * @param appointment Appointment to be cancelled. Must be BOOKED.
     * @throws IllegalStateException if the appointment is not booked
     */
    public void cancelAppointment(Appointment appointment) {
        Objects.requireNonNull(appointment, "Appointment is required");

        if(appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new IllegalStateException("Only booked appointments can be cancelled.");
        }

        appointment.cancel();
        appointmentMapper.save(appointment);

        // Free the corresponding availability slot
        availabilityMapper.findAll().stream()
            .filter(a -> a.getProfessional().getId().equals(appointment.getProfessional().getId()))
            .filter(a->a.getDate().equals(appointment.getDate()))
            .filter(a->a.getStartTime().equals(appointment.getStartTime()))
            .findFirst()
            .ifPresent(slot -> {
                slot.markAvailable();
                availabilityMapper.save(slot);
            });
    }

    public List<Appointment> getTodaysAppointments(String patientId) {
        return appointmentMapper.findByPatientOnDate(patientId, LocalDate.now());
    }

    public Appointment registerArrival(String appointmentId) {
        Appointment appointment = appointmentMapper.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("No appointment with id " + appointmentId));
        appointment.markArrived();
        return appointmentMapper.save(appointment);
    }
}
