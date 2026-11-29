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
        // TODO SELECT * FROM appointment WHERE id = ?
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public boolean existsForPatientAt(String patientId, LocalDate date, LocalTime startTime) {
        // TODO SELECT 1 FROM appointment WHERE patient_id = ? AND date = ? AND start_time = ?
        //      return rs.next();
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public List<Appointment> findByProfessional(String professionalId, LocalDate fromDate) {
        // TODO SELECT * FROM appointment WHERE professional_id = ? AND date >= ? ORDER BY date, start_time
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public List<Appointment> findByPatient(String patientId, LocalDate fromDate) {
        // TODO SELECT * FROM appointment WHERE patient_id = ? AND date >= ? ORDER BY date, start_time
        throw new UnsupportedOperationException("TODO");
    }

    private Appointment load(ResultSet rs) throws SQLException {
        // TODO look up professional + patient by their *_id columns, parse date/times,
        //      then the Appointment constructor that takes an id
        throw new UnsupportedOperationException("TODO");
    }
}
