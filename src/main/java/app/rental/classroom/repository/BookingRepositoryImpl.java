package app.rental.classroom.repository;

import app.rental.classroom.database.DatabaseConnection;
import app.rental.classroom.exception.DatabaseException;
import app.rental.classroom.model.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookingRepositoryImpl implements BookingRepository {

    private static final String SELECT = """
            SELECT b.*, c.name AS classroom_name,
                   cu.name AS customer_name
            FROM bookings b
            JOIN classrooms c ON c.id=b.classroom_id
            JOIN customers cu ON cu.id=b.customer_id
            """;

    @Override
    public Booking save(Booking booking) {
        String sql = """
                INSERT INTO bookings
                (classroom_id,customer_id,created_by,start_time,
                 end_time,comments,status)
                VALUES(?,?,?,?,?,?,'CONFIRMED')
                """;

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, booking.getClassroomId());
            ps.setLong(2, booking.getCustomerId());
            ps.setLong(3, booking.getCreatedBy());
            ps.setTimestamp(4, Timestamp.valueOf(booking.getStartTime()));
            ps.setTimestamp(5, Timestamp.valueOf(booking.getEndTime()));
            ps.setString(6, booking.getComments());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) booking.setId(rs.getLong(1));
            }

            booking.setStatus(BookingStatus.CONFIRMED);
            return booking;

        } catch (SQLException e) {
            throw new DatabaseException("Could not create booking.", e);
        }
    }

    @Override
    public Optional<Booking> findById(long id) {
        return findList(SELECT + " WHERE b.id=?", id)
                .stream().findFirst();
    }

    @Override
    public List<Booking> findAll() {
        return findList(SELECT + " ORDER BY b.start_time");
    }

    @Override
    public List<Booking> findByCustomer(long customerId) {
        return findList(
                SELECT + " WHERE b.customer_id=? ORDER BY b.start_time",
                customerId);
    }

    @Override
    public List<Booking> findByClassroom(long classroomId) {
        return findList(
                SELECT + " WHERE b.classroom_id=? ORDER BY b.start_time",
                classroomId);
    }

    @Override
    public List<Booking> findUpcoming() {
        String sql = SELECT + """
                 WHERE b.start_time >= NOW()
                 AND b.status='CONFIRMED'
                 ORDER BY b.start_time
                """;
        return findList(sql);
    }

    private List<Booking> findList(String sql, long... parameters) {
        List<Booking> bookings = new ArrayList<>();

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            for (int i = 0; i < parameters.length; i++) {
                ps.setLong(i + 1, parameters[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) bookings.add(map(rs));
            }

            return bookings;

        } catch (SQLException e) {
            throw new DatabaseException("Could not retrieve bookings.", e);
        }
    }

    @Override
    public boolean hasConflict(long roomId, LocalDateTime start,
                               LocalDateTime end, long excludedId) {

        String sql = """
                SELECT COUNT(*) FROM bookings
                WHERE classroom_id=?
                AND status='CONFIRMED'
                AND start_time < ?
                AND end_time > ?
                AND id <> ?
                """;

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, roomId);
            ps.setTimestamp(2, Timestamp.valueOf(end));
            ps.setTimestamp(3, Timestamp.valueOf(start));
            ps.setLong(4, excludedId);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new DatabaseException("Could not validate booking.", e);
        }
    }

    @Override
    public void update(Booking booking) {
        String sql = """
                UPDATE bookings
                SET classroom_id=?,customer_id=?,start_time=?,
                    end_time=?,comments=?
                WHERE id=? AND status='CONFIRMED'
                """;

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, booking.getClassroomId());
            ps.setLong(2, booking.getCustomerId());
            ps.setTimestamp(3, Timestamp.valueOf(booking.getStartTime()));
            ps.setTimestamp(4, Timestamp.valueOf(booking.getEndTime()));
            ps.setString(5, booking.getComments());
            ps.setLong(6, booking.getId());

            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException(
                        "Booking not found or already cancelled.");
            }

        } catch (SQLException e) {
            throw new DatabaseException("Could not update booking.", e);
        }
    }

    @Override
    public void cancel(long id) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("""
                     UPDATE bookings SET status='CANCELLED'
                     WHERE id=? AND status='CONFIRMED'
                     """)) {

            ps.setLong(1, id);

            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException(
                        "Active booking not found.");
            }

        } catch (SQLException e) {
            throw new DatabaseException("Could not cancel booking.", e);
        }
    }

    private Booking map(ResultSet rs) throws SQLException {
        Booking b = new Booking();

        b.setId(rs.getLong("id"));
        b.setClassroomId(rs.getLong("classroom_id"));
        b.setCustomerId(rs.getLong("customer_id"));
        b.setCreatedBy(rs.getLong("created_by"));
        b.setClassroomName(rs.getString("classroom_name"));
        b.setCustomerName(rs.getString("customer_name"));

        b.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
        b.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());

        b.setComments(rs.getString("comments"));
        b.setStatus(BookingStatus.valueOf(rs.getString("status")));

        return b;
    }
}