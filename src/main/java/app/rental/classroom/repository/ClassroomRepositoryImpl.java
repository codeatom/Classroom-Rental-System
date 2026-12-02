package app.rental.classroom.repository;

import app.rental.classroom.database.DatabaseConnection;
import app.rental.classroom.exception.DatabaseException;
import app.rental.classroom.model.Classroom;
import app.rental.classroom.model.Equipment;

import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class ClassroomRepositoryImpl implements ClassroomRepository {

    private String equipmentString(Classroom classroom) {
        return classroom.getEquipment() == null
                ? ""
                : classroom.getEquipment().stream()
                .map(Enum::name)
                .sorted()
                .collect(Collectors.joining(","));
    }

    @Override
    public Classroom save(Classroom classroom) {
        String sql = """
                INSERT INTO classrooms
                (name,capacity,equipment,is_accessible,active)
                VALUES(?,?,?,?,?)
                """;

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, classroom.getName());
            ps.setInt(2, classroom.getCapacity());
            ps.setString(3, equipmentString(classroom));
            ps.setBoolean(4, classroom.isAccessible());
            ps.setBoolean(5, classroom.isActive());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) classroom.setId(rs.getLong(1));
            }

            return classroom;

        } catch (SQLException e) {
            throw new DatabaseException("Could not create classroom.", e);
        }
    }

    @Override
    public Optional<Classroom> findById(long id) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM classrooms WHERE id=?")) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(map(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DatabaseException("Could not find classroom.", e);
        }
    }

    @Override
    public List<Classroom> findAll() {
        List<Classroom> rooms = new ArrayList<>();

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM classrooms ORDER BY name");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) rooms.add(map(rs));
            return rooms;

        } catch (SQLException e) {
            throw new DatabaseException("Could not retrieve classrooms.", e);
        }
    }

    @Override
    public void update(Classroom classroom) {
        String sql = """
                UPDATE classrooms
                SET name=?,capacity=?,equipment=?,is_accessible=?,active=?
                WHERE id=?
                """;

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, classroom.getName());
            ps.setInt(2, classroom.getCapacity());
            ps.setString(3, equipmentString(classroom));
            ps.setBoolean(4, classroom.isAccessible());
            ps.setBoolean(5, classroom.isActive());
            ps.setLong(6, classroom.getId());

            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException("Classroom not found.");
            }

        } catch (SQLException e) {
            throw new DatabaseException("Could not update classroom.", e);
        }
    }

    @Override
    public void delete(long id) {
        // Foreign-key constraints prevent deleting a classroom
        // that still has booking history.
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM classrooms WHERE id=?")) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Cannot delete classroom with booking history.", e);
        }
    }

    private Classroom map(ResultSet rs) throws SQLException {
        String raw = rs.getString("equipment");

        Set<Equipment> equipment = raw == null || raw.isBlank()
                ? EnumSet.noneOf(Equipment.class)
                : Arrays.stream(raw.split(","))
                .map(String::trim)
                .map(Equipment::valueOf)
                .collect(Collectors.toSet());

        return new Classroom(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getInt("capacity"),
                equipment,
                rs.getBoolean("is_accessible"),
                rs.getBoolean("active")
        );
    }
}