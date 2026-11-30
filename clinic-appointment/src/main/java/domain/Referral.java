package domain;

import java.util.UUID;

public class Referral {

    private final String id;
    private final Patient patient;
    private final HealthcareProfessional referringProfessional;
    private final MedicalSpecialty requestedSpecialty;
    private final HealthcareProfessional requestedProfessional;
    private final ReferralType referralType;

    public Referral(Patient patient, HealthcareProfessional referringProfessional,
                    MedicalSpecialty requestedSpecialty, HealthcareProfessional requestedProfessional,
                    ReferralType referralType) {
        this(UUID.randomUUID().toString(), patient, referringProfessional,
                requestedSpecialty, requestedProfessional, referralType);
    }

    public Referral(String id, Patient patient, HealthcareProfessional referringProfessional,
                    MedicalSpecialty requestedSpecialty, HealthcareProfessional requestedProfessional,
                    ReferralType referralType) {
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

    public ReferralType getReferralType() {
        return referralType;
    }
}
