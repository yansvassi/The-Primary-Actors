package tdg;

import db.Database;

import java.util.List;
import java.util.Map;

/**
 * Table Data Gateway for the clinic_staff table.
 * One table holds every ClinicStaff subclass (Single Table Inheritance); staff_type is the discriminator.
 */
public class ClinicStaffTDG {

    public List<Map<String, String>> findById(String id) {
        return Database.query("SELECT * FROM clinic_staff WHERE id = ?", id);
    }

    public List<Map<String, String>> findByNameAndSpecialtyName(String staffType, String name, String specialtyName) {
        String sql = """
                SELECT s.* FROM clinic_staff s
                JOIN medical_specialty m ON m.id = s.specialty_id
                WHERE s.staff_type = ?
                  AND s.name = ? COLLATE NOCASE
                  AND m.name = ? COLLATE NOCASE""";
        return Database.query(sql, staffType, name, specialtyName);
    }

    public void insert(String id, String staffType, String name, String title, String specialtyId) {
        Database.execute("INSERT INTO clinic_staff (id, staff_type, name, title, specialty_id) VALUES (?, ?, ?, ?, ?)",
                id, staffType, name, title, specialtyId);
    }

    public int update(String id, String name, String title, String specialtyId) {
        return Database.execute("UPDATE clinic_staff SET name = ?, title = ?, specialty_id = ? WHERE id = ?",
                name, title, specialtyId, id);
    }
}
