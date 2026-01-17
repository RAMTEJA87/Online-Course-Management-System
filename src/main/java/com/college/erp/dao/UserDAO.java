package com.college.erp.dao;

import com.college.erp.model.ActivityLog;
import com.college.erp.model.User;
import com.college.erp.model.enums.Role;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface UserDAO {
    long createUser(User user);
    long createUser(Connection conn, User user);
    Optional<User> findByUsername(String username);
    Optional<User> findById(long userId);
    List<User> findAll();
    void updateActiveStatus(long userId, boolean active);
    void updatePasswordHash(long userId, String passwordHash);
    void logActivity(ActivityLog log);
    List<ActivityLog> findRecentLogs(int limit);
    long countByRole(Role role);
}
