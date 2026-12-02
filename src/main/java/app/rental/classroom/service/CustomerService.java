package app.rental.classroom.service;

import app.rental.classroom.model.Customer;
import java.util.List;

public interface CustomerService {
    Customer register(Customer customer, String username, String password);
    Customer findById(long id);
    Customer findByUserId(long userId);
    List<Customer> findAll();
    void update(Customer customer);
    void delete(long id);
    void updateAccount(long userId, String username,
                       String password);
}