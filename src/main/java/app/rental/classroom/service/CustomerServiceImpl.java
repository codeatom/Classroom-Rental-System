package app.rental.classroom.service;

import app.rental.classroom.database.DatabaseConnection;
import app.rental.classroom.exception.CustomerNotFoundException;
import app.rental.classroom.model.*;
import app.rental.classroom.repository.*;
import app.rental.classroom.util.PasswordUtil;

import java.sql.Connection;
import java.util.List;

public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository,
                               UserRepository userRepository) {
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Customer register(Customer customer, String username, String password) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists.");
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }

        if (customer.getEmail() == null ||
                !customer.getEmail().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("Invalid email address.");
        }

        // Create the login and customer profile atomically.
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);

            try {
                long userId;

                try (var ps = c.prepareStatement("""
                        INSERT INTO users(username,password_hash,role)
                        VALUES(?,?,'CUSTOMER')
                        """, java.sql.Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, username);
                    ps.setString(2, PasswordUtil.hash(password));
                    ps.executeUpdate();

                    try (var rs = ps.getGeneratedKeys()) {
                        rs.next();
                        userId = rs.getLong(1);
                    }
                }

                customer.setUserId(userId);

                try (var ps = c.prepareStatement("""
                        INSERT INTO customers
                        (user_id,customer_type,name,email,phone,address)
                        VALUES(?,?,?,?,?,?)
                        """, java.sql.Statement.RETURN_GENERATED_KEYS)) {

                    ps.setLong(1, userId);
                    ps.setString(2, customer.getCustomerType().name());
                    ps.setString(3, customer.getName());
                    ps.setString(4, customer.getEmail());
                    ps.setString(5, customer.getPhone());
                    ps.setString(6, customer.getAddress());
                    ps.executeUpdate();

                    try (var rs = ps.getGeneratedKeys()) {
                        rs.next();
                        customer.setId(rs.getLong(1));
                    }
                }

                c.commit();
                return customer;

            } catch (Exception e) {
                c.rollback();
                throw e;
            }

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Customer registration failed: " + e.getMessage(), e);
        }
    }

    @Override
    public Customer findById(long id) {
        return customerRepository.findById(id)
                .orElseThrow(() ->
                        new CustomerNotFoundException("Customer not found."));
    }

    @Override
    public Customer findByUserId(long userId) {
        return customerRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new CustomerNotFoundException(
                                "Customer profile not found."));
    }

    @Override
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    @Override
    public void update(Customer customer) {
        customerRepository.update(customer);
    }

    @Override
    public void updateAccount(long userId, String username, String password) {
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found."));

        userRepository.findByUsername(username).ifPresent(existing -> {
            if (existing.getId() != userId) {
                throw new IllegalArgumentException("Username already in use.");
            }
        });

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }

        user.setUsername(username);
        user.setPasswordHash(PasswordUtil.hash(password));
        userRepository.update(user);
    }

    @Override
    public void delete(long id) {
        Customer customer = findById(id);

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                // Cancel all active bookings belonging to the customer.
                try (var ps = connection.prepareStatement("""
                    UPDATE bookings
                    SET status = 'CANCELLED'
                    WHERE customer_id = ?
                    AND status = 'CONFIRMED'
                    """)) {

                    ps.setLong(1, id);
                    ps.executeUpdate();
                }

                // Deactivate the customer profile.
                try (var ps = connection.prepareStatement("""
                    UPDATE customers
                    SET active = FALSE
                    WHERE id = ?
                    """)) {

                    ps.setLong(1, id);
                    ps.executeUpdate();
                }

                // Deactivate the associated login account.
                try (var ps = connection.prepareStatement("""
                    UPDATE users
                    SET active = FALSE
                    WHERE id = ?
                    """)) {

                    ps.setLong(1, customer.getUserId());
                    ps.executeUpdate();
                }

                connection.commit();

            } catch (Exception e) {
                connection.rollback();
                throw e;
            }

        } catch (Exception e) {
            throw new IllegalStateException("Could not delete customer account.", e);
        }
    }
}