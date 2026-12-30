package com.uniserve.facility;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class FacilityRepository {

    private final JdbcTemplate jdbc;

    private final RowMapper<Facility> facilityMapper = (rs, i) -> {
        String features = rs.getString("features");
        return new Facility(
                rs.getString("facility_id"),
                rs.getString("name"),
                rs.getString("type"),
                rs.getInt("capacity"),
                rs.getString("location"),
                features == null || features.isBlank() ? List.of() : List.of(features.split(",")),
                rs.getString("faculty"));
    };

    public FacilityRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Facility> findAll() {
        return jdbc.query("SELECT * FROM facilities ORDER BY facility_id", facilityMapper);
    }

    // The student's own faculty plus shared facilities
    public List<Facility> findByFaculty(String faculty) {
        return jdbc.query(
                "SELECT * FROM facilities WHERE faculty = ? OR faculty = 'SHARED' ORDER BY facility_id",
                facilityMapper, faculty);
    }

    public Optional<Facility> findById(String id) {
        return jdbc.query("SELECT * FROM facilities WHERE facility_id = ?", facilityMapper, id)
                .stream().findFirst();
    }

    // bookings table belongs to Member 3. Requester details stay null until login exists.
    public List<ScheduleEntry> findSchedule(Facility facility, LocalDate from, LocalDate to) {
        String sql = """
                SELECT booking_ref, booking_date, start_time, end_time, purpose, status
                FROM bookings
                WHERE facility_id = ? AND status <> 'REJECTED' AND booking_date BETWEEN ? AND ?
                ORDER BY booking_date, start_time
                """;
        return jdbc.query(sql, (rs, i) -> new ScheduleEntry(
                        rs.getString("booking_ref"),
                        facility.facilityId(),
                        facility.name(),
                        null,
                        null,
                        rs.getDate("booking_date").toLocalDate().toString(),
                        rs.getTime("start_time").toLocalTime().toString(),
                        rs.getTime("end_time").toLocalTime().toString(),
                        rs.getString("purpose"),
                        rs.getString("status")),
                facility.facilityId(), from, to);
    }
}