package domain;

import java.util.UUID;

public class Referral {

    private final String id;
    private final Patient patient;
    private final HealthcareProfessional referringProfessional;
    // A referral requests a specialty, a specific professional, or both: at least one is set, the other may be null
    private final MedicalSpecialty requestedSpecialty;
    private final HealthcareProfessional requestedProfessional;
    private final ReferralType referralType;
    private final String priority;
    private final ReferralStatus status;

    public Referral(Patient patient, HealthcareProfessional referringProfessional,
                    MedicalSpecialty requestedSpecialty, HealthcareProfessional requestedProfessional,
                    ReferralType referralType) {
        this(patient, referringProfessional, requestedSpecialty, requestedProfessional, referralType, null);
    }

    public Referral(Patient patient, HealthcareProfessional referringProfessional,
                    MedicalSpecialty requestedSpecialty, HealthcareProfessional requestedProfessional,
                    ReferralType referralType, String priority) {
        this(UUID.randomUUID().toString(), patient, referringProfessional,
                requestedSpecialty, requestedProfessional, referralType, priority, ReferralStatus.PENDING);
    }

    public Referral(String id, Patient patient, HealthcareProfessional referringProfessional,
                    MedicalSpecialty requestedSpecialty, HealthcareProfessional requestedProfessional,
                    ReferralType referralType) {
        this(id, patient, referringProfessional, requestedSpecialty, requestedProfessional, referralType,
                null, ReferralStatus.PENDING);
    }

    public Referral(String id, Patient patient, HealthcareProfessional referringProfessional,
                    MedicalSpecialty requestedSpecialty, HealthcareProfessional requestedProfessional,
                    ReferralType referralType, String priority, ReferralStatus status) {
        if (requestedSpecialty == null && requestedProfessional == null) {
            throw new IllegalArgumentException("A referral needs a requested specialty or a requested professional");
        }
        this.id = id;
        this.patient = patient;
        this.referringProfessional = referringProfessional;
        this.requestedSpecialty = requestedSpecialty;
        this.requestedProfessional = requestedProfessional;
        this.referralType = referralType;
        this.priority = priority;
        this.status = status;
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

    /** Null when no priority was given. */
    public String getPriority() {
        return priority;
    }

    public ReferralStatus getStatus() {
        return status;
    }
}
