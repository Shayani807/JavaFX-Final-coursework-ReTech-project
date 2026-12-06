package com.retech.service;

import com.retech.dao.UserDAO;
import com.retech.model.User;
import com.retech.util.ValidationUtil;

public class AuthService {

    private final UserDAO userDAO;

    public AuthService() {
        userDAO = new UserDAO();
    }

    // 1. LOGIN AUTHENTICATION
    public User login(String username, String password) {

        // Check empty username and password
        if (!ValidationUtil.isNotEmpty(username)) {
            return null;
        }

        if (!ValidationUtil.isNotEmpty(password)) {
            return null;
        }

        // Find user from database
        User user = userDAO.getUserByUsername(username.trim());

        if (user == null) {
            return null;
        }

        // Check account status
        if (!user.isActive()) {
            return null;
        }

        // Check password
        if (!password.equals(user.getPassword())) {
            return null;
        }

        return user;
    }

    // 2. CHECK USERNAME AVAILABILITY
    public boolean isUsernameAvailable(String username) {

        if (!ValidationUtil.isNotEmpty(username)) {
            return false;
        }

        return !userDAO.usernameExists(username.trim());
    }
}