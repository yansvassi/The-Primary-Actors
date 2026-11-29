package repository.sqlite;

import db.Database;
import domain.Availability;
import domain.AvailabilityStatus;
import domain.HealthcareProfessional;
import repository.AvailabilityRepository;
import repository.HealthcareProfessionalRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Data Mapper for Availability <-> availability table. */
public class SqliteAvailabilityRepository implements AvailabilityRepository {

    private final HealthcareProfessionalRepository professionals;

    public SqliteAvailabilityRepository(HealthcareProfessionalRepository professionals) {
        this.professionals = professionals;
    }

    @Override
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

    @Override
    public Optional<Availability> findById(String id) {
        List<Availability> found = findMany("SELECT * FROM availability WHERE id = ?", id);
        return found.stream().findFirst();
    }

    @Override
    public List<Availability> findAll() {
        return findMany("SELECT * FROM availability ORDER BY date, start_time");
    }

    private List<Availability> findMany(String sql, String... params) {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Availability> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(load(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load availabilities", e);
        }
    }

    private Availability load(ResultSet rs) throws SQLException {
        HealthcareProfessional professional = professionals.findById(rs.getString("professional_id")).orElseThrow();
        return new Availability(
                rs.getString("id"),
                professional,
                LocalDate.parse(rs.getString("date")),
                LocalTime.parse(rs.getString("start_time")),
                LocalTime.parse(rs.getString("end_time")),
                AvailabilityStatus.valueOf(rs.getString("status")));
    }
}
