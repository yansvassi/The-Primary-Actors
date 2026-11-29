package tdg;

import db.Database;

import java.util.List;
import java.util.Map;

/** Table Data Gateway for the patient table. */
public class PatientTDG {

    public List<Map<String, String>> findById(String id) {
        return Database.query("SELECT * FROM patient WHERE id = ?", id);
    }

    public List<Map<String, String>> findByRamq(String ramqNumber) {
        return Database.query("SELECT * FROM patient WHERE ramq_number = ?", ramqNumber);
    }

    public void insert(String id, String firstName, String lastName, String phone, String ramqNumber) {
        Database.execute("INSERT INTO patient (id, first_name, last_name, phone, ramq_number) VALUES (?, ?, ?, ?, ?)",
                id, firstName, lastName, phone, ramqNumber);
    }

    public int update(String id, String firstName, String lastName, String phone, String ramqNumber) {
        return Database.execute("UPDATE patient SET first_name = ?, last_name = ?, phone = ?, ramq_number = ? WHERE id = ?",
                firstName, lastName, phone, ramqNumber, id);
    }
}
