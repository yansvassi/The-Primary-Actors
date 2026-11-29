package repository.sqlite;

import db.Database;
import domain.HealthcareProfessional;
import domain.MedicalSpecialty;
import repository.HealthcareProfessionalRepository;
import repository.MedicalSpecialtyRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** Data Mapper for HealthcareProfessional <-> clinic_staff table (Single Table Inheritance, staff_type = 'PROFESSIONAL'). */
public class SqliteHealthcareProfessionalRepository implements HealthcareProfessionalRepository {

    private final MedicalSpecialtyRepository specialties;

    public SqliteHealthcareProfessionalRepository(MedicalSpecialtyRepository specialties) {
        this.specialties = specialties;
    }

    @Override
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
            return professional;
        } catch (SQLException e) {
            throw new RuntimeException("Could not save professional " + professional.getId(), e);
        }
    }

    @Override
    public Optional<HealthcareProfessional> findById(String id) {
        return findOne("SELECT * FROM clinic_staff WHERE id = ? AND staff_type = 'PROFESSIONAL'", id);
    }

    @Override
    public Optional<HealthcareProfessional> findByNameAndSpecialty(String fullName, String specialtyName) {
        String sql = """
                SELECT s.* FROM clinic_staff s
                JOIN medical_specialty m ON m.id = s.specialty_id
                WHERE s.staff_type = 'PROFESSIONAL'
                  AND s.name = ? COLLATE NOCASE
                  AND m.name = ? COLLATE NOCASE""";
        return findOne(sql, fullName, specialtyName);
    }

    private Optional<HealthcareProfessional> findOne(String sql, String... params) {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(load(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load professional", e);
        }
    }

    private HealthcareProfessional load(ResultSet rs) throws SQLException {
        // Foreign Key Mapping in reverse: the row stores specialty_id, the object needs a MedicalSpecialty
        MedicalSpecialty specialty = specialties.findById(rs.getString("specialty_id")).orElseThrow();
        return new HealthcareProfessional(
                rs.getString("id"),
                rs.getString("name"),
                rs.getString("title"),
                specialty);
    }
}
