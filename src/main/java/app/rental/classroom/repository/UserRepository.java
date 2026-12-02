package app.rental.classroom.repository;

import app.rental.classroom.model.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(long id);
    Optional<User> findByUsername(String username);
    List<User> findAll();
    void update(User user);
    void delete(long id);
}