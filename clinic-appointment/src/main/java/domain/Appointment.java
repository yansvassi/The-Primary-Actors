package domain;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * A booked appointment. Status lifecycle: BOOKED -> ARRIVED -> COMPLETED,
 * or BOOKED/ARRIVED -> CANCELLED. A completed appointment cannot be cancelled.
 */
public class Appointment {

    private final String id;
    private final HealthcareProfessional professional;
    private final Patient patient;
    private final LocalDate date;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final Referral referral;
    private String additionalNotes;
    private AppointmentStatus status;

    public Appointment(HealthcareProfessional professional, Patient patient, LocalDate date, LocalTime startTime, LocalTime endTime) {
        this(UUID.randomUUID().toString(), professional, patient, date, startTime, endTime, null, AppointmentStatus.BOOKED);
    }

    public Appointment(HealthcareProfessional professional, Patient patient, LocalDate date, LocalTime startTime, LocalTime endTime, Referral referral) {
        this(UUID.randomUUID().toString(), professional, patient, date, startTime, endTime, referral, AppointmentStatus.BOOKED);
    }

    public Appointment(String id, HealthcareProfessional professional, Patient patient, LocalDate date, LocalTime startTime, LocalTime endTime) {
        this(id, professional, patient, date, startTime, endTime, null, AppointmentStatus.BOOKED);
    }

    public Appointment(String id, HealthcareProfessional professional, Patient patient, LocalDate date, LocalTime startTime, LocalTime endTime, Referral referral, AppointmentStatus status) {
        this.id = id;
        this.professional = professional;
        this.patient = patient;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.referral = referral;
        this.additionalNotes = "";
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public HealthcareProfessional getProfessional() {
        return professional;
    }

    public Patient getPatient() {
        return patient;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    /** Null when the appointment was not booked from a referral. */
    public Referral getReferral() {
        return referral;
    }

    public String getAdditionalNotes() {
        return additionalNotes;
    }

    /** Used by the mapper when loading. */
    public void restoreNotes(String notes) {
        this.additionalNotes = notes == null ? "" : notes;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public boolean isCancelled() {
        return status == AppointmentStatus.CANCELLED;
    }

    /**
     * Cancel the appointment
     * @throws IllegalStateException if the appointment is already completed
     */
    public void cancel() {
        if (status == AppointmentStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel completed appointment " + id);
        }
        status = AppointmentStatus.CANCELLED;
    }

    /**
     * Complete an appointment and set the additional notes
     * @param notes Additional notes provided
     * @throws IllegalStateException if the appointment is not booked or arrived
     */
    public void complete(String notes) {
        if(status != AppointmentStatus.BOOKED && status != AppointmentStatus.ARRIVED) {
            throw new IllegalStateException("Only a booked or arrived appointment can be completed: " + id);
        }
        this.additionalNotes = notes == null ? "" : notes;
        this.status = AppointmentStatus.COMPLETED;
    }

    /**
     * Mark an appointment as arrived
     * @throws IllegalStateException if the appointment is not booked
     */
    public void markArrived() {
        if(status != AppointmentStatus.BOOKED) {
            throw new IllegalStateException("Only a booked appointment can be marked as arrived: " + id);
        }
        this.status = AppointmentStatus.ARRIVED;
    }

    @Override
    public String toString() {
        return professional.getName() + "," + professional.getSpecialty().getName() + "," + date + "," + startTime 
            + "," + endTime + "," + patient.getFirstName() + "," + patient.getLastName() + "," + patient.getPhoneNumber()
            + "," + patient.getRamqNumber();
    }
}
