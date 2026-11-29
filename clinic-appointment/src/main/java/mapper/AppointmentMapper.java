package mapper;

import db.Database;
import domain.Appointment;
import domain.HealthcareProfessional;
import domain.Patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Data Mapper for Appointment <-> appointment table. */
public class AppointmentMapper {

    private final HealthcareProfessionalMapper professionals;
    private final PatientMapper patients;
    private final Map<String, Appointment> identityMap = new HashMap<>();

    public AppointmentMapper(HealthcareProfessionalMapper professionals, PatientMapper patients) {
        this.professionals = professionals;
        this.patients = patients;
    }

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

    public boolean existsForPatientAt(String patientId, LocalDate date, LocalTime startTime) {
        // TODO SELECT 1 FROM appointment WHERE patient_id = ? AND date = ? AND start_time = ?
        //      return rs.next();
        throw new UnsupportedOperationException("TODO");
    }

    public List<Appointment> findByProfessional(String professionalId, LocalDate fromDate) {
        // TODO SELECT * FROM appointment WHERE professional_id = ? AND date >= ? ORDER BY date, start_time
        throw new UnsupportedOperationException("TODO");
    }

    public List<Appointment> findByPatient(String patientId, LocalDate fromDate) {
        // TODO SELECT * FROM appointment WHERE patient_id = ? AND date >= ? ORDER BY date, start_time
        throw new UnsupportedOperationException("TODO");
    }

    private Appointment load(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        Appointment cached = identityMap.get(id);
        if (cached != null) {
            return cached;
        }
        HealthcareProfessional professional = professionals.findById(rs.getString("professional_id")).orElseThrow();
        Patient patient = patients.findById(rs.getString("patient_id")).orElseThrow();
        Appointment appointment = new Appointment(
                id,
                professional,
                patient,
                LocalDate.parse(rs.getString("date")),
                LocalTime.parse(rs.getString("start_time")),
                LocalTime.parse(rs.getString("end_time")));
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
}
