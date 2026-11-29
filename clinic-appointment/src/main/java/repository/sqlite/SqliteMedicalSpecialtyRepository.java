package repository.sqlite;

import db.Database;
import domain.MedicalSpecialty;
import repository.MedicalSpecialtyRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** Data Mapper for MedicalSpecialty <-> medical_specialty table. Worked example for the other mappers. */
public class SqliteMedicalSpecialtyRepository implements MedicalSpecialtyRepository {

    @Override
    public MedicalSpecialty save(MedicalSpecialty specialty) {
        String sql = """
                INSERT INTO medical_specialty (id, name) VALUES (?, ?)
                ON CONFLICT(id) DO UPDATE SET name = excluded.name""";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, specialty.getId());
            ps.setString(2, specialty.getName());
            ps.executeUpdate();
            return specialty;
        } catch (SQLException e) {
            throw new RuntimeException("Could not save specialty " + specialty.getName(), e);
        }
    }

    @Override
    public Optional<MedicalSpecialty> findById(String id) {
        return findOne("SELECT id, name FROM medical_specialty WHERE id = ?", id);
    }

    @Override
    public Optional<MedicalSpecialty> findByName(String name) {
        return findOne("SELECT id, name FROM medical_specialty WHERE name = ? COLLATE NOCASE", name);
    }

    private Optional<MedicalSpecialty> findOne(String sql, String param) {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(load(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load specialty", e);
        }
    }

    /** Turns one row into a domain object, using the constructor that takes an id. */
    private MedicalSpecialty load(ResultSet rs) throws SQLException {
        return new MedicalSpecialty(rs.getString("id"), rs.getString("name"));
    }
}
