package tdg;

import db.Database;

import java.util.List;
import java.util.Map;

/** Table Data Gateway for the appointment table. */
public class AppointmentTDG {

    public List<Map<String, String>> findById(String id) {
        return Database.query("SELECT * FROM appointment WHERE id = ?", id);
    }

    public List<Map<String, String>> findByPatientAt(String patientId, String date, String startTime) {
        return Database.query("SELECT * FROM appointment WHERE patient_id = ? AND date = ? AND start_time = ?",
                patientId, date, startTime);
    }

    public List<Map<String, String>> findByProfessionalFrom(String professionalId, String fromDate) {
        return Database.query("SELECT * FROM appointment WHERE professional_id = ? AND date >= ? ORDER BY date, start_time",
                professionalId, fromDate);
    }

    public List<Map<String, String>> findByPatientFrom(String patientId, String fromDate) {
        return Database.query("SELECT * FROM appointment WHERE patient_id = ? AND date >= ? ORDER BY date, start_time",
                patientId, fromDate);
    }

    // status is fixed to 'BOOKED' until Appointment gets a status field (Person A)
    public void insert(String id, String professionalId, String patientId, String date, String startTime, String endTime) {
        Database.execute("""
                INSERT INTO appointment (id, professional_id, patient_id, date, start_time, end_time, status)
                VALUES (?, ?, ?, ?, ?, ?, 'BOOKED')""",
                id, professionalId, patientId, date, startTime, endTime);
    }

    public int update(String id, String date, String startTime, String endTime) {
        return Database.execute("UPDATE appointment SET date = ?, start_time = ?, end_time = ? WHERE id = ?",
                date, startTime, endTime, id);
    }
}
