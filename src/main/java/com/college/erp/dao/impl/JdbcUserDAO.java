package com.college.erp.dao.impl;

import com.college.erp.config.DBConnection;
import com.college.erp.dao.UserDAO;
import com.college.erp.exception.DatabaseException;
import com.college.erp.model.ActivityLog;
import com.college.erp.model.User;
import com.college.erp.model.enums.Role;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcUserDAO implements UserDAO {

    private final DBConnection dbConnection;

    public JdbcUserDAO(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public long createUser(User user) {
        try (Connection conn = dbConnection.getConnection()) {
            return createUser(conn, user);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create user.", e);
        }
    }

    @Override
    public long createUser(Connection conn, User user) {
        String sql = "INSERT INTO users (username, password_hash, role, is_active) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getRole().name());
            ps.setBoolean(4, user.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new DatabaseException("Creating user failed, no ID obtained.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create user.", e);
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT user_id, username, password_hash, role, is_active, created_at FROM users WHERE username = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapUser(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find user by username.", e);
        }
    }

    @Override
    public Optional<User> findById(long userId) {
        String sql = "SELECT user_id, username, password_hash, role, is_active, created_at FROM users WHERE user_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapUser(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find user by ID.", e);
        }
    }

    @Override
    public List<User> findAll() {
        String sql = "SELECT user_id, username, password_hash, role, is_active, created_at FROM users ORDER BY user_id";
        List<User> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapUser(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list users.", e);
        }
    }

    @Override
    public void updateActiveStatus(long userId, boolean active) {
        String sql = "UPDATE users SET is_active = ? WHERE user_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update user active status.", e);
        }
    }

    @Override
    public void updatePasswordHash(long userId, String passwordHash) {
        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update password.", e);
        }
    }

    @Override
    public void logActivity(ActivityLog log) {
        String sql = "INSERT INTO activity_logs (user_id, action, module, details) VALUES (?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (log.getUserId() != null) {
                ps.setLong(1, log.getUserId());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            ps.setString(2, log.getAction());
            ps.setString(3, log.getModule());
            ps.setString(4, log.getDetails());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to write activity log.", e);
        }
    }

    @Override
    public List<ActivityLog> findRecentLogs(int limit) {
        String sql = "SELECT log_id, user_id, action, module, action_time, details FROM activity_logs ORDER BY action_time DESC LIMIT ?";
        List<ActivityLog> logs = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long uid = rs.getLong("user_id");
                    Long userId = rs.wasNull() ? null : uid;
                    Timestamp ts = rs.getTimestamp("action_time");
                    logs.add(new ActivityLog(
                            rs.getLong("log_id"),
                            userId,
                            rs.getString("action"),
                            rs.getString("module"),
                            ts != null ? ts.toLocalDateTime() : null,
                            rs.getString("details")
                    ));
                }
            }
            return logs;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch activity logs.", e);
        }
    }

    @Override
    public long countByRole(Role role) {
        String sql = "SELECT COUNT(*) FROM users WHERE role = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, role.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count users by role.", e);
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("created_at");
        return new User(
                rs.getLong("user_id"),
                rs.getString("username"),
                rs.getString("password_hash"),
                Role.valueOf(rs.getString("role")),
                rs.getBoolean("is_active"),
                ts != null ? ts.toLocalDateTime() : null
        );
    }
}
