package app.rental.classroom.service;

import app.rental.classroom.exception.UserNotFoundException;
import app.rental.classroom.model.User;
import app.rental.classroom.repository.UserRepository;

import java.util.List;

public class UserServiceImpl implements UserService {

    private final UserRepository repository;

    public UserServiceImpl(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    public User findById(long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found."));
    }

    @Override
    public List<User> findAll() {
        return repository.findAll();
    }

    @Override
    public void update(User user) {
        findById(user.getId());
        repository.update(user);
    }

    @Override
    public void deactivate(long id) {
        User user = findById(id);
        user.setActive(false);
        repository.update(user);
    }
}