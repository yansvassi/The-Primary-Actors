package service;

import domain.HealthcareProfessional;
import domain.MedicalSpecialty;
import domain.Patient;
import domain.Referral;
import domain.ReferralType;
import mapper.MedicalSpecialtyMapper;
import mapper.PatientMapper;
import mapper.ReferralMapper;

import java.util.List;
import java.util.Objects;

public class ReferralService {

    private final ReferralMapper referralMapper;
    private final PatientMapper patientMapper;
    private final MedicalSpecialtyMapper specialtyMapper;

    public ReferralService(ReferralMapper referralMapper, PatientMapper patientMapper,
                           MedicalSpecialtyMapper specialtyMapper) {
        this.referralMapper = referralMapper;
        this.patientMapper = patientMapper;
        this.specialtyMapper = specialtyMapper;
    }

    /** The referring professional must already be saved. Priority may be null. */
    public Referral issueReferral(Patient patient, HealthcareProfessional referringProfessional,
                                  String specialtyName, String priority) {
        Objects.requireNonNull(patient, "patient is required");
        Objects.requireNonNull(referringProfessional, "referring professional is required");

        MedicalSpecialty specialty = specialtyMapper.findByName(specialtyName)
                .orElseThrow(() -> new SpecialtyNotOfferedException(specialtyName));

        patientMapper.save(patient);
        Referral referral = new Referral(patient, referringProfessional, specialty, null,
                ReferralType.SPECIALIST, priority);
        return referralMapper.save(referral);
    }

    public List<Referral> getReferralsForPatient(String patientId) {
        return referralMapper.findByPatient(patientId);
    }
}
