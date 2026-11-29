package repository.sqlite;

import db.Database;
import domain.Appointment;
import domain.HealthcareProfessional;
import domain.Patient;
import repository.AppointmentRepository;
import repository.HealthcareProfessionalRepository;
import repository.PatientRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Data Mapper for Appointment <-> appointment table. */
public class SqliteAppointmentRepository implements AppointmentRepository {

    private final HealthcareProfessionalRepository professionals;
    private final PatientRepository patients;

    public SqliteAppointmentRepository(HealthcareProfessionalRepository professionals, PatientRepository patients) {
        this.professionals = professionals;
        this.patients = patients;
    }

    @Override
    public Appointment save(Appointment appointment) {
        String sql = """
        INSERT INTO appointment (id, professional_id, patient_id, date, start_time, end_time, status)
        VALUES (?, ?, ?, ?, ?, ?, 'BOOKED')
        ON CONFLICT(id) DO UPDATE SET
            date       = excluded.date,
            start_time = excluded.start_time,
            end_time   = excluded.end_time,
            status     = excluded.status""";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, appointment.getId());
            ps.setString(2, appointment.getProfessional().getId());
            ps.setString(3, appointment.getPatient().getId());
            ps.setString(4, appointment.getDate().toString());
            ps.setString(5, appointment.getStartTime().toString());
            ps.setString(6, appointment.getEndTime().toString());
            ps.executeUpdate();
            return appointment;
        } catch (SQLException e) {
            throw new RuntimeException("Could not save appointment " + appointment.getId(), e);
        }
    }

    @Override
    public Optional<Appointment> findById(String id) {
        return findMany("SELECT * FROM appointment WHERE id = ?", id).stream().findFirst();
    }

    @Override
    public boolean existsForPatientAt(String patientId, LocalDate date, LocalTime startTime) {
        String sql = "SELECT 1 FROM appointment WHERE patient_id = ? AND date = ? AND start_time = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patientId);
            ps.setString(2, date.toString());
            ps.setString(3, startTime.toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();   // any row at all means "yes, it exists"
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not check appointments for patient " + patientId, e);
        }
    }

    @Override
    public List<Appointment> findByProfessional(String professionalId, LocalDate fromDate) {
        return findMany("SELECT * FROM appointment WHERE professional_id = ? AND date >= ? ORDER BY date, start_time",
                professionalId, fromDate.toString());
    }

    @Override
    public List<Appointment> findByPatient(String patientId, LocalDate fromDate) {
        return findMany("SELECT * FROM appointment WHERE patient_id = ? AND date >= ? ORDER BY date, start_time",
                patientId, fromDate.toString());
    }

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

    private Appointment load(ResultSet rs) throws SQLException {
        HealthcareProfessional professional = professionals.findById(rs.getString("professional_id")).orElseThrow();
        Patient patient = patients.findById(rs.getString("patient_id")).orElseThrow();
        return new Appointment(
                rs.getString("id"),
                professional,
                patient,
                LocalDate.parse(rs.getString("date")),
                LocalTime.parse(rs.getString("start_time")),
                LocalTime.parse(rs.getString("end_time")));
    }
}
