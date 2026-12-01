package mapper;

import db.Database;
import domain.MedicalSpecialty;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Data Mapper for MedicalSpecialty <-> medical_specialty table. Worked example for the other mappers.
 *
 * Identity Map rules (same in every mapper):
 *  - the map is a normal (non-static) field, so each mapper object has its own;
 *  - Main creates ONE mapper object per entity and shares it everywhere;
 *  - save() puts the object in the map, and load() checks the map before building a new object.
 */
public class MedicalSpecialtyMapper {

    /** Identity Map: id -> the single in-memory object for that row. */
    private final Map<String, MedicalSpecialty> identityMap = new HashMap<>();

    public MedicalSpecialty save(MedicalSpecialty specialty) {
        String sql = """
                INSERT INTO medical_specialty (id, name) VALUES (?, ?)
                ON CONFLICT(id) DO UPDATE SET name = excluded.name""";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, specialty.getId());
            ps.setString(2, specialty.getName());
            ps.executeUpdate();
            identityMap.put(specialty.getId(), specialty);   // saved objects count as "loaded" too
            return specialty;
        } catch (SQLException e) {
            throw new RuntimeException("Could not save specialty " + specialty.getName(), e);
        }
    }

    public Optional<MedicalSpecialty> findById(String id) {
        if (identityMap.containsKey(id)) {
            return Optional.of(identityMap.get(id));   // already in memory -> skip the database
        }
        return findOne("SELECT id, name FROM medical_specialty WHERE id = ?", id);
    }

    public Optional<MedicalSpecialty> findByName(String name) {
        return findOne("SELECT id, name FROM medical_specialty WHERE name = ? COLLATE NOCASE", name);
    }

    public List<MedicalSpecialty> findAll() {
        String sql = "SELECT id, name FROM medical_specialty ORDER BY name";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<MedicalSpecialty> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(load(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load specialties", e);
        }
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

    /**
     * Turns one row into a domain object, using the constructor that takes an id.
     * If this row's object is already in the Identity Map, return that one instead of building a duplicate.
     */
    private MedicalSpecialty load(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        MedicalSpecialty cached = identityMap.get(id);
        if (cached != null) {
            return cached;
        }
        MedicalSpecialty specialty = new MedicalSpecialty(id, rs.getString("name"));
        identityMap.put(id, specialty);
        return specialty;
    }
}
