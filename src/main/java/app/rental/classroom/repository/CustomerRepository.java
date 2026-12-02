package app.rental.classroom.repository;

import app.rental.classroom.model.Customer;
import java.util.List;
import java.util.Optional;

public interface CustomerRepository {
    Customer save(Customer customer);
    Optional<Customer> findById(long id);
    Optional<Customer> findByUserId(long userId);
    List<Customer> findAll();
    void update(Customer customer);
    void delete(long id);
}