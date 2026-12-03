package mapper;

import db.Database;
import domain.Appointment;
import domain.AppointmentStatus;
import domain.HealthcareProfessional;
import domain.Patient;
import domain.Referral;
import domain.ReferralType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Data Mapper for Appointment <-> appointment table. */
public class AppointmentMapper {

    private final HealthcareProfessionalMapper professionals;
    private final PatientMapper patients;
    private final ReferralMapper referrals;
    private final Map<String, Appointment> identityMap = new HashMap<>();

    public AppointmentMapper(HealthcareProfessionalMapper professionals, PatientMapper patients, ReferralMapper referrals) {
        this.professionals = professionals;
        this.patients = patients;
        this.referrals = referrals;
    }

    public Appointment save(Appointment appointment) {
        String sql = """
        INSERT INTO appointment (id, professional_id, patient_id, date, start_time, end_time, status, referral_id, additional_notes)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        ON CONFLICT(id) DO UPDATE SET
            date             = excluded.date,
            start_time       = excluded.start_time,
            end_time         = excluded.end_time,
            status           = excluded.status,
            referral_id      = excluded.referral_id,
            additional_notes = excluded.additional_notes""";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, appointment.getId());
            ps.setString(2, appointment.getProfessional().getId());
            ps.setString(3, appointment.getPatient().getId());
            ps.setString(4, appointment.getDate().toString());
            ps.setString(5, appointment.getStartTime().toString());
            ps.setString(6, appointment.getEndTime().toString());
            ps.setString(7, appointment.getStatus().name());
            ps.setString(8, appointment.getReferral() == null ? null : appointment.getReferral().getId());
            ps.setString(9, appointment.getAdditionalNotes());
            ps.executeUpdate();
            identityMap.put(appointment.getId(), appointment);   // saved objects count as "loaded" too
            return appointment;
        } catch (SQLException e) {
            throw new RuntimeException("Could not save appointment " + appointment.getId(), e);
        }
    }

    public Optional<Appointment> findById(String id) {
        if (identityMap.containsKey(id)) {
            return Optional.of(identityMap.get(id));   // already in memory -> skip the database
        }
        return findOne("SELECT * FROM appointment WHERE id = ?", id);
    }

    /** True if this patient already has an appointment on that date at that start time. */
    public boolean existsForPatientAt(String patientId, LocalDate date, LocalTime startTime) {
        String sql = "SELECT 1 FROM appointment WHERE patient_id = ? AND date = ? AND start_time = ? AND status <> 'CANCELLED'";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patientId);
            ps.setString(2, date.toString());
            ps.setString(3, startTime.toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();   // any row at all means "yes, it exists" -- no object is built
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not check appointments for patient " + patientId, e);
        }
    }

    public List<Appointment> findAll() {
        return findMany("SELECT * FROM appointment ORDER BY date, start_time");
    }

    /** Appointments for a professional on or after fromDate (used by the iCal export). */
    public List<Appointment> findByProfessional(String professionalId, LocalDate fromDate) {
        return findMany("SELECT * FROM appointment WHERE professional_id = ? AND date >= ? ORDER BY date, start_time",
                professionalId, fromDate.toString());
    }

    /** Appointments for a patient on or after fromDate (used by the iCal export). */
    public List<Appointment> findByPatient(String patientId, LocalDate fromDate) {
        return findMany("SELECT * FROM appointment WHERE patient_id = ? AND date >= ? ORDER BY date, start_time",
                patientId, fromDate.toString());
    }

    /** A patient's appointments on a given day (used for registering arrival). */
    public List<Appointment> findByPatientOnDate(String patientId, LocalDate date) {
        return findMany("SELECT * FROM appointment WHERE patient_id = ? AND date = ? ORDER BY start_time",
                patientId, date.toString());
    }

    /** Appointments whose referral has this type. NONE also matches appointments booked without a referral. */
    public List<Appointment> findByReferralType(ReferralType referralType, LocalDate fromDate) {
        String sql = """
        SELECT a.* FROM appointment a
        LEFT JOIN referral r ON r.id = a.referral_id
        WHERE (r.referral_type = ? OR (? = 'NONE' AND a.referral_id IS NULL))
          AND a.date >= ?
        ORDER BY a.date, a.start_time""";
        return findMany(sql, referralType.name(), referralType.name(), fromDate.toString());
    }

    private Appointment load(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        Appointment cached = identityMap.get(id);
        if (cached != null) {
            return cached;
        }
        HealthcareProfessional professional = professionals.findById(rs.getString("professional_id")).orElseThrow();
        Patient patient = patients.findById(rs.getString("patient_id")).orElseThrow();
        String referralId = rs.getString("referral_id");
        Referral referral = referralId == null ? null : referrals.findById(referralId).orElseThrow();
        Appointment appointment = new Appointment(
                id,
                professional,
                patient,
                LocalDate.parse(rs.getString("date")),
                LocalTime.parse(rs.getString("start_time")),
                LocalTime.parse(rs.getString("end_time")),
                referral,
                AppointmentStatus.valueOf(rs.getString("status")));
        appointment.restoreNotes(rs.getString("additional_notes"));
        identityMap.put(id, appointment);
        return appointment;
    }

    private Optional<Appointment> findOne(String sql, String param) {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(load(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load appointment", e);
        }
    }

    /** Like findOne, but for queries that return many rows and take several parameters. */
    private List<Appointment> findMany(String sql, String... params) {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Appointment> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(load(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load appointments", e);
        }
    }
}
