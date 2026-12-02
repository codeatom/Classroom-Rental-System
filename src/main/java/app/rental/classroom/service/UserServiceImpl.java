package app.rental.classroom.service;

import app.rental.classroom.exception.UserNotFoundException;
import app.rental.classroom.model.User;
import app.rental.classroom.repository.UserRepository;

import java.util.List;

public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User findById(long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found."));
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public void update(User user) {
        findById(user.getId());
        userRepository.update(user);
    }

    @Override
    public void deactivate(long id) {
        User user = findById(id);
        user.setActive(false);
        userRepository.update(user);
    }
}