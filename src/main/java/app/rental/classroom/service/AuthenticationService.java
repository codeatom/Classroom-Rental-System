package app.rental.classroom.service;

import app.rental.classroom.model.User;

public interface AuthenticationService {
    User login(String username, String password);
    void registerAdmin(String username, String password);
}