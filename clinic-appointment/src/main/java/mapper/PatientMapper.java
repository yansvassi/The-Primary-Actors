package mapper;

import db.Database;
import domain.Patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Data Mapper for Patient <-> patient table. */
public class PatientMapper {

    private final Map<String, Patient> identityMap = new HashMap<>();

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
            identityMap.put(patient.getId(), patient);   // saved objects count as "loaded" too
            return patient;
        } catch (SQLException e) {
            throw new RuntimeException("Could not save patient " + patient.getId(), e);
        }
    }

    public Optional<Patient> findById(String id) {
        if (identityMap.containsKey(id)) {
            return Optional.of(identityMap.get(id));   // already in memory -> skip the database
        }
        return findOne("SELECT * FROM patient WHERE id = ?", id);
    }

    public Optional<Patient> findByRamq(String ramqNumber) {
        if (ramqNumber == null) {
            return Optional.empty();   // patients without a RAMQ number can't be looked up this way
        }
        return findOne("SELECT * FROM patient WHERE ramq_number = ?", ramqNumber);
    }

    /** For patients without a RAMQ number. */
    public List<Patient> findByName(String firstName, String lastName) {
        String sql = "SELECT * FROM patient WHERE first_name = ? COLLATE NOCASE AND last_name = ? COLLATE NOCASE";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            try (ResultSet rs = ps.executeQuery()) {
                List<Patient> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(load(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not search patients", e);
        }
    }

    private Patient load(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        Patient cached = identityMap.get(id);
        if (cached != null) {
            return cached;
        }
        Patient patient = new Patient(id, rs.getString("first_name"), rs.getString("last_name"), rs.getString("phone"), rs.getString("ramq_number"));
        identityMap.put(id, patient);
        return patient;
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
}
