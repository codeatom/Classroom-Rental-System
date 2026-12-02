package app.rental.classroom.service;

import app.rental.classroom.exception.AuthenticationException;
import app.rental.classroom.model.User;
import app.rental.classroom.model.UserRole;
import app.rental.classroom.repository.UserRepository;
import app.rental.classroom.util.PasswordUtil;

public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository users;

    public AuthenticationServiceImpl(UserRepository users) {
        this.users = users;
    }

    @Override
    public User login(String username, String password) {
        User user = users.findByUsername(username)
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
        if (users.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists.");
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }

        users.save(new User(
                0,
                username,
                PasswordUtil.hash(password),
                UserRole.ADMIN,
                true
        ));
    }
}