package app.rental.classroom.repository;

import app.rental.classroom.database.DatabaseConnection;
import app.rental.classroom.exception.DatabaseException;
import app.rental.classroom.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CustomerRepositoryImpl implements CustomerRepository {

    @Override
    public Customer save(Customer customer) {
        String sql = """
                INSERT INTO customers
                (user_id,customer_type,name,email,phone,address)
                VALUES(?,?,?,?,?,?)
                """;

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, customer.getUserId());
            ps.setString(2, customer.getCustomerType().name());
            ps.setString(3, customer.getName());
            ps.setString(4, customer.getEmail());
            ps.setString(5, customer.getPhone());
            ps.setString(6, customer.getAddress());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) customer.setId(rs.getLong(1));
            }

            return customer;

        } catch (SQLException e) {
            throw new DatabaseException("Could not save customer.", e);
        }
    }

    @Override
    public Optional<Customer> findById(long id) {
        return findOne("SELECT * FROM customers WHERE id=?", id);
    }

    @Override
    public Optional<Customer> findByUserId(long userId) {
        return findOne("SELECT * FROM customers WHERE user_id=?", userId);
    }

    private Optional<Customer> findOne(String sql, long id) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(map(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DatabaseException("Could not find customer.", e);
        }
    }

    @Override
    public List<Customer> findAll() {
        List<Customer> customers = new ArrayList<>();

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM customers ORDER BY name");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) customers.add(map(rs));
            return customers;

        } catch (SQLException e) {
            throw new DatabaseException("Could not retrieve customers.", e);
        }
    }

    @Override
    public void update(Customer customer) {
        String sql = """
                UPDATE customers
                SET name=?,email=?,phone=?,address=?
                WHERE id=?
                """;

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, customer.getName());
            ps.setString(2, customer.getEmail());
            ps.setString(3, customer.getPhone());
            ps.setString(4, customer.getAddress());
            ps.setLong(5, customer.getId());

            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException("Customer not found.");
            }

        } catch (SQLException e) {
            throw new DatabaseException("Could not update customer.", e);
        }
    }

    @Override
    public void delete(long id) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM customers WHERE id=?")) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException("Could not delete customer.", e);
        }
    }

    private Customer map(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        long userId = rs.getLong("user_id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String phone = rs.getString("phone");
        String address = rs.getString("address");

        CustomerType type =
                CustomerType.valueOf(rs.getString("customer_type"));

        return type == CustomerType.COMPANY
                ? new Company(id, userId, name, email, phone, address)
                : new Individual(id, userId, name, email, phone, address);
    }
}