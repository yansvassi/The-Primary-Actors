package domain;

import java.util.UUID;

/** A professional refers a patient to a specialty and/or a specific professional. */
public class Referral {

    private final String id;
    private final Patient patient;
    private final HealthcareProfessional referringProfessional;
    private final MedicalSpecialty requestedSpecialty;          // may be null
    private final HealthcareProfessional requestedProfessional; // may be null
    private final String referralType;

    public Referral(Patient patient, HealthcareProfessional referringProfessional,
                    MedicalSpecialty requestedSpecialty, HealthcareProfessional requestedProfessional,
                    String referralType) {
        this(UUID.randomUUID().toString(), patient, referringProfessional,
                requestedSpecialty, requestedProfessional, referralType);
    }

    public Referral(String id, Patient patient, HealthcareProfessional referringProfessional,
                    MedicalSpecialty requestedSpecialty, HealthcareProfessional requestedProfessional,
                    String referralType) {
        // Same rule as the CHECK in schema.sql: a referral must ask for a specialty or a professional
        if (requestedSpecialty == null && requestedProfessional == null) {
            throw new IllegalArgumentException("A referral needs a requested specialty or a requested professional");
        }
        this.id = id;
        this.patient = patient;
        this.referringProfessional = referringProfessional;
        this.requestedSpecialty = requestedSpecialty;
        this.requestedProfessional = requestedProfessional;
        this.referralType = referralType;
    }

    public String getId() {
        return id;
    }

    public Patient getPatient() {
        return patient;
    }

    public HealthcareProfessional getReferringProfessional() {
        return referringProfessional;
    }

    public MedicalSpecialty getRequestedSpecialty() {
        return requestedSpecialty;
    }

    public HealthcareProfessional getRequestedProfessional() {
        return requestedProfessional;
    }

    public String getReferralType() {
        return referralType;
    }
}
