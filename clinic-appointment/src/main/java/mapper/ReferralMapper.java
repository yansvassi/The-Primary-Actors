package mapper;

import db.Database;
import domain.HealthcareProfessional;
import domain.MedicalSpecialty;
import domain.Patient;
import domain.Referral;
import domain.ReferralStatus;
import domain.ReferralType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Data Mapper for Referral <-> referral table. */
public class ReferralMapper {

    private final PatientMapper patients;
    private final HealthcareProfessionalMapper professionals;
    private final MedicalSpecialtyMapper specialties;
    private final Map<String, Referral> identityMap = new HashMap<>();

    public ReferralMapper(PatientMapper patients, HealthcareProfessionalMapper professionals,
                          MedicalSpecialtyMapper specialties) {
        this.patients = patients;
        this.professionals = professionals;
        this.specialties = specialties;
    }

    public Referral save(Referral referral) {
        MedicalSpecialty specialty = null;
        if (referral.getRequestedSpecialty() != null) {
            String name = referral.getRequestedSpecialty().getName();
            specialty = specialties.findByName(name)
                    .orElseThrow(() -> new IllegalArgumentException("Specialty not offered: " + name));
        }

        String sql = """
        INSERT INTO referral (id, patient_id, referring_professional_id, requested_specialty_id,
                              requested_professional_id, referral_type, priority, status)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        ON CONFLICT(id) DO UPDATE SET
            requested_specialty_id    = excluded.requested_specialty_id,
            requested_professional_id = excluded.requested_professional_id,
            referral_type             = excluded.referral_type,
            priority                  = excluded.priority,
            status                    = excluded.status""";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, referral.getId());
            ps.setString(2, referral.getPatient().getId());
            ps.setString(3, referral.getReferringProfessional().getId());
            ps.setString(4, specialty == null ? null : specialty.getId());
            ps.setString(5, referral.getRequestedProfessional() == null ? null : referral.getRequestedProfessional().getId());
            ps.setString(6, referral.getReferralType().name());
            ps.setString(7, referral.getPriority());
            ps.setString(8, referral.getStatus().name());
            ps.executeUpdate();
            identityMap.put(referral.getId(), referral);
            return referral;
        } catch (SQLException e) {
            throw new RuntimeException("Could not save referral " + referral.getId(), e);
        }
    }

    public Optional<Referral> findById(String id) {
        if (identityMap.containsKey(id)) {
            return Optional.of(identityMap.get(id));
        }
        return findOne("SELECT * FROM referral WHERE id = ?", id);
    }

    public List<Referral> findByPatient(String patientId) {
        String sql = "SELECT * FROM referral WHERE patient_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Referral> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(load(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load referrals for patient " + patientId, e);
        }
    }

    private Referral load(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        Referral cached = identityMap.get(id);
        if (cached != null) {
            return cached;
        }
        Patient patient = patients.findById(rs.getString("patient_id")).orElseThrow();
        HealthcareProfessional referring = professionals.findById(rs.getString("referring_professional_id")).orElseThrow();
        String specialtyId = rs.getString("requested_specialty_id");
        MedicalSpecialty requestedSpecialty = specialtyId == null ? null : specialties.findById(specialtyId).orElseThrow();
        String requestedProfId = rs.getString("requested_professional_id");
        HealthcareProfessional requestedProfessional = requestedProfId == null ? null : professionals.findById(requestedProfId).orElseThrow();

        Referral referral = new Referral(id, patient, referring, requestedSpecialty, requestedProfessional,
                ReferralType.valueOf(rs.getString("referral_type")),
                rs.getString("priority"),
                ReferralStatus.valueOf(rs.getString("status")));
        identityMap.put(id, referral);
        return referral;
    }

    private Optional<Referral> findOne(String sql, String param) {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(load(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load referral", e);
        }
    }
}
