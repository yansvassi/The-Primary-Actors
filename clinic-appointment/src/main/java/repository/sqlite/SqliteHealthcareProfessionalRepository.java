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
        // TODO SELECT * FROM clinic_staff WHERE id = ? AND staff_type = 'PROFESSIONAL'
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Optional<HealthcareProfessional> findByNameAndSpecialty(String fullName, String specialtyName) {
        // TODO SELECT s.* FROM clinic_staff s
        //      JOIN medical_specialty m ON m.id = s.specialty_id
        //      WHERE s.name = ? COLLATE NOCASE AND m.name = ? COLLATE NOCASE
        throw new UnsupportedOperationException("TODO");
    }

    private HealthcareProfessional load(ResultSet rs) throws SQLException {
        // TODO look up the specialty by rs.getString("specialty_id") with specialties.findById(...),
        //      then new HealthcareProfessional(id, name, title, specialty)
        throw new UnsupportedOperationException("TODO");
    }
}
