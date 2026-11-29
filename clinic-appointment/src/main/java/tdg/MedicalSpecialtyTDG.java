package tdg;

import db.Database;

import java.util.List;
import java.util.Map;

/** Table Data Gateway for the medical_specialty table. Holds all of its SQL; knows nothing about domain objects. */
public class MedicalSpecialtyTDG {

    public List<Map<String, String>> findById(String id) {
        return Database.query("SELECT * FROM medical_specialty WHERE id = ?", id);
    }

    public List<Map<String, String>> findByName(String name) {
        return Database.query("SELECT * FROM medical_specialty WHERE name = ? COLLATE NOCASE", name);
    }

    public void insert(String id, String name) {
        Database.execute("INSERT INTO medical_specialty (id, name) VALUES (?, ?)", id, name);
    }

    public int update(String id, String name) {
        return Database.execute("UPDATE medical_specialty SET name = ? WHERE id = ?", name, id);
    }
}
