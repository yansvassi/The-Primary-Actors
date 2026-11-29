package tdg;

import db.Database;

import java.util.List;
import java.util.Map;

/** Table Data Gateway for the availability table. */
public class AvailabilityTDG {

    public List<Map<String, String>> findById(String id) {
        return Database.query("SELECT * FROM availability WHERE id = ?", id);
    }

    public List<Map<String, String>> findAll() {
        return Database.query("SELECT * FROM availability ORDER BY date, start_time");
    }

    /** Open slots, filtered by any combination of professional, specialty and date range (null = no filter). */
    public List<Map<String, String>> findAvailable(String professionalId, String specialtyName, String fromDate, String toDate) {
        String sql = """
                SELECT a.* FROM availability a
                JOIN clinic_staff s      ON s.id = a.professional_id
                JOIN medical_specialty m ON m.id = s.specialty_id
                WHERE a.status = 'AVAILABLE'
                  AND (? IS NULL OR a.professional_id = ?)
                  AND (? IS NULL OR m.name = ? COLLATE NOCASE)
                  AND (? IS NULL OR a.date >= ?)
                  AND (? IS NULL OR a.date <= ?)
                ORDER BY a.date, a.start_time""";
        // each filter value is passed twice: once for "IS NULL", once for the comparison
        return Database.query(sql,
                professionalId, professionalId,
                specialtyName, specialtyName,
                fromDate, fromDate,
                toDate, toDate);
    }

    public void insert(String id, String professionalId, String date, String startTime, String endTime, String status) {
        Database.execute("INSERT INTO availability (id, professional_id, date, start_time, end_time, status) VALUES (?, ?, ?, ?, ?, ?)",
                id, professionalId, date, startTime, endTime, status);
    }

    /** Only the status of a slot ever changes (AVAILABLE -> BOOKED). */
    public int update(String id, String status) {
        return Database.execute("UPDATE availability SET status = ? WHERE id = ?", status, id);
    }
}
