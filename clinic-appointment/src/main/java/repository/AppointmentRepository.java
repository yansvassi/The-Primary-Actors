package repository;

import domain.Appointment;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository {

    Appointment save(Appointment appointment);

    Optional<Appointment> findById(String id);

    boolean existsForPatientAt(String patientId, LocalDate date, LocalTime startTime);

    /** Appointments for a professional on or after fromDate (used by the iCal export). */
    List<Appointment> findByProfessional(String professionalId, LocalDate fromDate);

    /** Appointments for a patient on or after fromDate (used by the iCal export). */
    List<Appointment> findByPatient(String patientId, LocalDate fromDate);

    // TODO once Referral exists: List<Appointment> findByReferralType(String referralType, LocalDate fromDate);
}
