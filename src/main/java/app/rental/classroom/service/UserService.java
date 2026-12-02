package app.rental.classroom.service;

import app.rental.classroom.model.User;
import java.util.List;

public interface UserService {
    User findById(long id);
    List<User> findAll();
    void update(User user);
    void deactivate(long id);
}