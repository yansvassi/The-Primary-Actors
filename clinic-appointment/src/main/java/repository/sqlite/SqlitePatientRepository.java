package repository.sqlite;

import db.Database;
import domain.Patient;
import repository.PatientRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** Data Mapper for Patient <-> patient table. */
public class SqlitePatientRepository implements PatientRepository {

    @Override
    public Patient save(Patient patient) {
        String sql = """
                INSERT INTO patient (id, first_name, last_name, phone, ramq_number)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT(id) DO UPDATE SET
                    first_name  = excluded.first_name,
                    last_name   = excluded.last_name,
                    phone       = excluded.phone,
                    ramq_number = excluded.ramq_number""";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patient.getId());
            ps.setString(2, patient.getFirstName());
            ps.setString(3, patient.getLastName());
            ps.setString(4, patient.getPhoneNumber());
            ps.setString(5, patient.getRamqNumber());   // may be null -> stored as NULL
            ps.executeUpdate();
            return patient;
        } catch (SQLException e) {
            throw new RuntimeException("Could not save patient " + patient.getId(), e);
        }
    }

    @Override
    public Optional<Patient> findById(String id) {
        return findOne("SELECT * FROM patient WHERE id = ?", id);
    }

    @Override
    public Optional<Patient> findByRamq(String ramqNumber) {
        if (ramqNumber == null) {
            return Optional.empty();   // patients without a RAMQ number can't be looked up this way
        }
        return findOne("SELECT * FROM patient WHERE ramq_number = ?", ramqNumber);
    }

    private Optional<Patient> findOne(String sql, String param) {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(load(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load patient", e);
        }
    }

    private Patient load(ResultSet rs) throws SQLException {
        return new Patient(
                rs.getString("id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("phone"),
                rs.getString("ramq_number"));
    }
}
