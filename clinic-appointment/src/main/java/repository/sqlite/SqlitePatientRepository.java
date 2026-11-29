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
        // TODO SELECT * FROM patient WHERE id = ?
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Optional<Patient> findByRamq(String ramqNumber) {
        // TODO SELECT * FROM patient WHERE ramq_number = ?
        throw new UnsupportedOperationException("TODO");
    }

    private Patient load(ResultSet rs) throws SQLException {
        // TODO new Patient(id, first_name, last_name, phone, ramq_number)
        throw new UnsupportedOperationException("TODO");
    }
}
