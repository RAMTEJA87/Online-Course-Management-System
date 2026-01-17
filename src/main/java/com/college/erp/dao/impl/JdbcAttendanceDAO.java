package com.college.erp.dao.impl;

import com.college.erp.config.DBConnection;
import com.college.erp.dao.AttendanceDAO;
import com.college.erp.exception.DatabaseException;
import com.college.erp.model.AttendanceRecord;
import com.college.erp.model.AttendanceSession;
import com.college.erp.model.enums.AttendanceStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcAttendanceDAO implements AttendanceDAO {

    private final DBConnection dbConnection;

    public JdbcAttendanceDAO(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public long createSession(AttendanceSession session) {
        String sql = "INSERT INTO attendance_sessions (assignment_id, attendance_date, period_number) VALUES (?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, session.getAssignmentId());
            ps.setDate(2, Date.valueOf(session.getAttendanceDate()));
            ps.setInt(3, session.getPeriodNumber());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new DatabaseException("Creating attendance session failed, no ID obtained.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create attendance session.", e);
        }
    }

    @Override
    public Optional<AttendanceSession> findSessionById(long sessionId) {
        String sql = "SELECT session_id, assignment_id, attendance_date, period_number FROM attendance_sessions WHERE session_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapSession(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find attendance session.", e);
        }
    }

    @Override
    public List<AttendanceSession> findSessionsByAssignment(long assignmentId) {
        String sql = "SELECT session_id, assignment_id, attendance_date, period_number " +
                     "FROM attendance_sessions WHERE assignment_id = ? ORDER BY attendance_date DESC, period_number";
        List<AttendanceSession> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, assignmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapSession(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list attendance sessions.", e);
        }
    }

    @Override
    public void saveOrUpdateRecord(AttendanceRecord record) {
        String sql = "INSERT INTO attendance_records (session_id, student_id, status) VALUES (?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE status = VALUES(status), marked_at = CURRENT_TIMESTAMP";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, record.getSessionId());
            ps.setLong(2, record.getStudentId());
            ps.setString(3, record.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save attendance record.", e);
        }
    }

    @Override
    public List<AttendanceRecord> findRecordsBySession(long sessionId) {
        String sql = "SELECT record_id, session_id, student_id, status, marked_at FROM attendance_records WHERE session_id = ?";
        List<AttendanceRecord> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRecord(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list attendance records for session.", e);
        }
    }

    @Override
    public List<AttendanceRecord> findRecordsByStudent(long studentId) {
        String sql = "SELECT record_id, session_id, student_id, status, marked_at FROM attendance_records WHERE student_id = ?";
        List<AttendanceRecord> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRecord(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list attendance records for student.", e);
        }
    }

    private AttendanceSession mapSession(ResultSet rs) throws SQLException {
        return new AttendanceSession(
                rs.getLong("session_id"),
                rs.getLong("assignment_id"),
                rs.getDate("attendance_date").toLocalDate(),
                rs.getInt("period_number")
        );
    }

    private AttendanceRecord mapRecord(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("marked_at");
        return new AttendanceRecord(
                rs.getLong("record_id"),
                rs.getLong("session_id"),
                rs.getLong("student_id"),
                AttendanceStatus.valueOf(rs.getString("status")),
                ts != null ? ts.toLocalDateTime() : null
        );
    }
}
