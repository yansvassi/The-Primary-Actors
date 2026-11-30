package domain;

import java.util.UUID;

public class MedicalSpecialty {

    private final String id;
    private final String name;

    public MedicalSpecialty(String name) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
    }

    public MedicalSpecialty(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
