package mapper;

import db.Database;
import domain.Availability;
import domain.AvailabilityStatus;
import domain.HealthcareProfessional;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;

/** Data Mapper for Availability <-> availability table. */
public class AvailabilityMapper {

    private final HealthcareProfessionalMapper professionals;
    private final Map<String, Availability> identityMap = new HashMap<>();

    public AvailabilityMapper(HealthcareProfessionalMapper professionals) {
        this.professionals = professionals;
    }

    public Availability save(Availability availability) {
        String sql = """
                INSERT INTO availability (id, professional_id, date, start_time, end_time, status)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT(id) DO UPDATE SET
                    status = excluded.status""";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, availability.getId());
            ps.setString(2, availability.getProfessional().getId());
            ps.setString(3, availability.getDate().toString());
            ps.setString(4, availability.getStartTime().toString());
            ps.setString(5, availability.getEndTime().toString());
            ps.setString(6, availability.getStatus().name());   // enum -> "AVAILABLE" / "BOOKED"
            ps.executeUpdate();
            identityMap.put(availability.getId(), availability);   // saved objects count as "loaded" too
            return availability;
        } catch (SQLException e) {
            throw new RuntimeException("Could not save availability " + availability.getId(), e);
        }
    }

    public Optional<Availability> findById(String id) {
        if (identityMap.containsKey(id)) {
            return Optional.of(identityMap.get(id));   // already in memory -> skip the database
        }
        return findOne("SELECT * FROM availability WHERE id = ?", id);
    }

    public List<Availability> findAll() {
        String sql = "SELECT * FROM availability ORDER BY date, start_time";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Availability> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(load(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load availability", e);
        }
    }

    private Availability load(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        Availability cached = identityMap.get(id);
        if (cached != null) {
            return cached;
        }
        HealthcareProfessional professional = professionals.findById(rs.getString("professional_id")).orElseThrow();
        Availability availability = new Availability(
                id,
                professional,
                LocalDate.parse(rs.getString("date")),
                LocalTime.parse(rs.getString("start_time")),
                LocalTime.parse(rs.getString("end_time")),
                AvailabilityStatus.valueOf(rs.getString("status")));   // "BOOKED" -> AvailabilityStatus.BOOKED
        identityMap.put(id, availability);
        return availability;
    }

    private Optional<Availability> findOne(String sql, String param) {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(load(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load availability", e);
        }
    }
}
