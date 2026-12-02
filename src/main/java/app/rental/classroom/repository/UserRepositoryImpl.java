package app.rental.classroom.repository;

import app.rental.classroom.database.DatabaseConnection;
import app.rental.classroom.exception.DatabaseException;
import app.rental.classroom.model.User;
import app.rental.classroom.model.UserRole;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserRepositoryImpl implements UserRepository {

    @Override
    public User save(User user) {
        String sql = """
                INSERT INTO users(username,password_hash,role,active)
                VALUES(?,?,?,?)
                """;

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getRole().name());
            ps.setBoolean(4, user.isActive());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) user.setId(rs.getLong(1));
            }
            return user;

        } catch (SQLException e) {
            throw new DatabaseException("Could not save user.", e);
        }
    }

    @Override
    public Optional<User> findById(long id) {
        return findOne("SELECT * FROM users WHERE id=?", id);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username=?";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(map(rs))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not find user.", e);
        }
    }

    private Optional<User> findOne(String sql, long id) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(map(rs))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not find user.", e);
        }
    }

    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>();

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM users ORDER BY username");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) users.add(map(rs));
            return users;

        } catch (SQLException e) {
            throw new DatabaseException("Could not retrieve users.", e);
        }
    }

    @Override
    public void update(User user) {
        String sql = """
                UPDATE users
                SET username=?,password_hash=?,role=?,active=?
                WHERE id=?
                """;

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getRole().name());
            ps.setBoolean(4, user.isActive());
            ps.setLong(5, user.getId());

            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException("User not found.");
            }

        } catch (SQLException e) {
            throw new DatabaseException("Could not update user.", e);
        }
    }

    @Override
    public void delete(long id) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM users WHERE id=?")) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException("Could not delete user.", e);
        }
    }

    private User map(ResultSet rs) throws SQLException {
        return new User(
                rs.getLong("id"),
                rs.getString("username"),
                rs.getString("password_hash"),
                UserRole.valueOf(rs.getString("role")),
                rs.getBoolean("active")
        );
    }
}