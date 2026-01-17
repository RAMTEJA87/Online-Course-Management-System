package com.college.erp.service;

import com.college.erp.dao.UserDAO;
import com.college.erp.exception.AuthenticationException;
import com.college.erp.exception.AuthorizationException;
import com.college.erp.exception.ValidationException;
import com.college.erp.model.ActivityLog;
import com.college.erp.model.User;
import com.college.erp.model.enums.Role;
import com.college.erp.util.PasswordUtil;

import java.util.Arrays;

public class AuthService {

    private final UserDAO userDAO;

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User login(String username, String rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new AuthenticationException("Username and password are required.");
        }
        User user = userDAO.findByUsername(username.trim())
                .orElseThrow(() -> new AuthenticationException("Invalid username or password."));

        if (!user.isActive()) {
            throw new AuthenticationException("Account is deactivated. Contact an administrator.");
        }
        if (!PasswordUtil.verifyPassword(rawPassword, user.getPasswordHash())) {
            throw new AuthenticationException("Invalid username or password.");
        }

        userDAO.logActivity(new ActivityLog(null, user.getUserId(), "LOGIN", "AUTH", null, "User logged in"));
        return user;
    }

    public long createUser(User actor, String username, String rawPassword, Role role) {
        requireRole(actor, Role.ADMIN);
        if (username == null || username.isBlank()) {
            throw new ValidationException("Username cannot be blank.");
        }
        if (rawPassword == null || rawPassword.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters.");
        }
        if (role == null) {
            throw new ValidationException("Role is required.");
        }
        if (userDAO.findByUsername(username.trim()).isPresent()) {
            throw new ValidationException("Username already exists: " + username.trim());
        }

        User user = new User(null, username.trim(), PasswordUtil.hashPassword(rawPassword), role, true, null);
        long userId = userDAO.createUser(user);
        userDAO.logActivity(new ActivityLog(null, actor.getUserId(), "CREATE_USER", "AUTH", null,
                "Created user " + username.trim() + " with role " + role));
        return userId;
    }

    public void bootstrapAdminIfEmpty(String username, String rawPassword) {
        if (userDAO.countByRole(Role.ADMIN) == 0) {
            User admin = new User(null, username, PasswordUtil.hashPassword(rawPassword), Role.ADMIN, true, null);
            userDAO.createUser(admin);
        }
    }

    public void requireRole(User actor, Role... allowedRoles) {
        if (actor == null || actor.getRole() == null) {
            throw new AuthorizationException("Authentication required.");
        }
        boolean allowed = Arrays.asList(allowedRoles).contains(actor.getRole());
        if (!allowed) {
            throw new AuthorizationException("Access denied for role: " + actor.getRole());
        }
    }
}
