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
import java.util.List;
import java.util.Optional;

/** Data Mapper for Availability <-> availability table. */
public class AvailabilityMapper {

    private final HealthcareProfessionalMapper professionals;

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
            return availability;
        } catch (SQLException e) {
            throw new RuntimeException("Could not save availability " + availability.getId(), e);
        }
    }

    public Optional<Availability> findById(String id) {
        // TODO SELECT * FROM availability WHERE id = ?
        throw new UnsupportedOperationException("TODO");
    }

    public List<Availability> findAll() {
        // TODO SELECT * FROM availability ORDER BY date, start_time
        //      loop: while (rs.next()) list.add(load(rs));
        throw new UnsupportedOperationException("TODO");
    }

    private Availability load(ResultSet rs) throws SQLException {
        // TODO professionals.findById(rs.getString("professional_id")).orElseThrow(),
        //      LocalDate.parse(...), LocalTime.parse(...), AvailabilityStatus.valueOf(...),
        //      then the Availability constructor that takes id + status
        throw new UnsupportedOperationException("TODO");
    }
}
