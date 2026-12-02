package app.rental.classroom.service;

import app.rental.classroom.exception.AuthenticationException;
import app.rental.classroom.model.User;
import app.rental.classroom.model.UserRole;
import app.rental.classroom.repository.UserRepository;
import app.rental.classroom.util.PasswordUtil;

public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;

    public AuthenticationServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new AuthenticationException("Invalid credentials."));

        if (!user.isActive() ||
                !PasswordUtil.verify(password, user.getPasswordHash())) {
            throw new AuthenticationException("Invalid credentials.");
        }

        return user;
    }

    @Override
    public void registerAdmin(String username, String password) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists.");
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }

        userRepository.save(new User(
                0,
                username,
                PasswordUtil.hash(password),
                UserRole.ADMIN,
                true
        ));
    }
}