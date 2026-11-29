package mapper;

import db.Database;
import domain.HealthcareProfessional;
import domain.MedicalSpecialty;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Data Mapper for HealthcareProfessional <-> clinic_staff table (Single Table Inheritance, staff_type = 'PROFESSIONAL'). */
public class HealthcareProfessionalMapper {

    private final MedicalSpecialtyMapper specialties;
    private final Map<String, HealthcareProfessional> identityMap = new HashMap<>();

    public HealthcareProfessionalMapper(MedicalSpecialtyMapper specialties) {
        this.specialties = specialties;
    }

    public HealthcareProfessional save(HealthcareProfessional professional) {
        // The specialty row must exist before clinic_staff can point to it (foreign key).
        // Reuse an existing specialty with the same name so we don't get duplicates.
        MedicalSpecialty specialty = specialties.findByName(professional.getSpecialty().getName())
                .orElseGet(() -> specialties.save(professional.getSpecialty()));

        String sql = """
                INSERT INTO clinic_staff (id, staff_type, name, title, specialty_id)
                VALUES (?, 'PROFESSIONAL', ?, ?, ?)
                ON CONFLICT(id) DO UPDATE SET
                    name         = excluded.name,
                    title        = excluded.title,
                    specialty_id = excluded.specialty_id""";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, professional.getId());
            ps.setString(2, professional.getName());
            ps.setString(3, professional.getTitle());
            ps.setString(4, specialty.getId());
            ps.executeUpdate();
            identityMap.put(professional.getId(), professional);   // saved objects count as "loaded" too
            return professional;
        } catch (SQLException e) {
            throw new RuntimeException("Could not save professional " + professional.getId(), e);
        }
    }

    public Optional<HealthcareProfessional> findById(String id) {
        if (identityMap.containsKey(id)) {
            return Optional.of(identityMap.get(id));   // already in memory -> skip the database
        }
        return findOne("SELECT * FROM clinic_staff WHERE id = ? AND staff_type = 'PROFESSIONAL'", id);
    }

    public Optional<HealthcareProfessional> findByNameAndSpecialty(String fullName, String specialtyName) {
        // TODO SELECT s.* FROM clinic_staff s
        //      JOIN medical_specialty m ON m.id = s.specialty_id
        //      WHERE s.name = ? COLLATE NOCASE AND m.name = ? COLLATE NOCASE
        //      Needs TWO parameters -> change findOne below to findOne(String sql, String... params)
        throw new UnsupportedOperationException("TODO");
    }

    private HealthcareProfessional load(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        HealthcareProfessional cached = identityMap.get(id);
        if (cached != null) {
            return cached;
        }
        // Foreign key -> object: the row only stores specialty_id, the object needs the MedicalSpecialty itself
        MedicalSpecialty specialty = specialties.findById(rs.getString("specialty_id")).orElseThrow();
        HealthcareProfessional professional = new HealthcareProfessional(id, rs.getString("name"), rs.getString("title"), specialty);
        identityMap.put(id, professional);
        return professional;
    }

    private Optional<HealthcareProfessional> findOne(String sql, String param) {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(load(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load professional", e);
        }
    }
}
