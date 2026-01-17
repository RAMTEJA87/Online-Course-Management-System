package com.college.erp.dao.impl;

import com.college.erp.config.DBConnection;
import com.college.erp.dao.EnrollmentDAO;
import com.college.erp.exception.DatabaseException;
import com.college.erp.model.Enrollment;
import com.college.erp.model.enums.EnrollmentStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcEnrollmentDAO implements EnrollmentDAO {

    private final DBConnection dbConnection;

    public JdbcEnrollmentDAO(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public long createEnrollment(Connection conn, Enrollment enrollment) {
        String sql = "INSERT INTO enrollments (student_id, semester_id, section_id, enrollment_date, status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, enrollment.getStudentId());
            ps.setLong(2, enrollment.getSemesterId());
            ps.setLong(3, enrollment.getSectionId());
            ps.setDate(4, Date.valueOf(enrollment.getEnrollmentDate()));
            ps.setString(5, enrollment.getStatus().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new DatabaseException("Creating enrollment failed, no ID obtained.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create enrollment.", e);
        }
    }

    @Override
    public Optional<Enrollment> findActiveByStudentAndSemester(Connection conn, long studentId, long semesterId) {
        String sql = "SELECT enrollment_id, student_id, semester_id, section_id, enrollment_date, status " +
                     "FROM enrollments WHERE student_id = ? AND semester_id = ? AND status = 'ACTIVE'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setLong(2, semesterId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapEnrollment(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find active enrollment.", e);
        }
    }

    @Override
    public Optional<Enrollment> findActiveByStudentAndSemester(long studentId, long semesterId) {
        try (Connection conn = dbConnection.getConnection()) {
            return findActiveByStudentAndSemester(conn, studentId, semesterId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find active enrollment.", e);
        }
    }

    @Override
    public List<Enrollment> findByStudent(long studentId) {
        String sql = "SELECT enrollment_id, student_id, semester_id, section_id, enrollment_date, status " +
                     "FROM enrollments WHERE student_id = ? ORDER BY enrollment_date DESC, enrollment_id DESC";
        List<Enrollment> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapEnrollment(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list student enrollments.", e);
        }
    }

    @Override
    public List<Enrollment> findActiveBySection(long sectionId) {
        String sql = "SELECT enrollment_id, student_id, semester_id, section_id, enrollment_date, status " +
                     "FROM enrollments WHERE section_id = ? AND status = 'ACTIVE'";
        List<Enrollment> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sectionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapEnrollment(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list section enrollments.", e);
        }
    }

    @Override
    public int countActiveBySectionForUpdate(Connection conn, long sectionId) {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE section_id = ? AND status = 'ACTIVE' FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sectionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count section enrollments.", e);
        }
    }

    @Override
    public int getSectionCapacityForUpdate(Connection conn, long sectionId) {
        String sql = "SELECT capacity FROM sections WHERE section_id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sectionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("capacity");
                }
                throw new DatabaseException("Section not found: " + sectionId);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to lock section capacity.", e);
        }
    }

    @Override
    public void updateStatus(Connection conn, long enrollmentId, EnrollmentStatus status) {
        String sql = "UPDATE enrollments SET status = ? WHERE enrollment_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setLong(2, enrollmentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update enrollment status.", e);
        }
    }

    private Enrollment mapEnrollment(ResultSet rs) throws SQLException {
        return new Enrollment(
                rs.getLong("enrollment_id"),
                rs.getLong("student_id"),
                rs.getLong("semester_id"),
                rs.getLong("section_id"),
                rs.getDate("enrollment_date").toLocalDate(),
                EnrollmentStatus.valueOf(rs.getString("status"))
        );
    }
}
