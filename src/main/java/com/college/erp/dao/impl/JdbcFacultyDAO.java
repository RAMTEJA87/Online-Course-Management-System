package com.college.erp.dao.impl;

import com.college.erp.config.DBConnection;
import com.college.erp.dao.FacultyDAO;
import com.college.erp.exception.DatabaseException;
import com.college.erp.model.Faculty;
import com.college.erp.model.FacultyAssignment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcFacultyDAO implements FacultyDAO {

    private final DBConnection dbConnection;

    public JdbcFacultyDAO(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public long createFaculty(Connection conn, Faculty faculty) {
        String sql = "INSERT INTO faculty (user_id, employee_code, full_name, department_id, designation, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, faculty.getUserId());
            ps.setString(2, faculty.getEmployeeCode());
            ps.setString(3, faculty.getFullName());
            ps.setLong(4, faculty.getDepartmentId());
            ps.setString(5, faculty.getDesignation());
            ps.setString(6, faculty.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new DatabaseException("Creating faculty failed, no ID obtained.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create faculty.", e);
        }
    }

    @Override
    public Optional<Faculty> findById(long facultyId) {
        String sql = "SELECT faculty_id, user_id, employee_code, full_name, department_id, designation, status FROM faculty WHERE faculty_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, facultyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapFaculty(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find faculty by ID.", e);
        }
    }

    @Override
    public Optional<Faculty> findByUserId(long userId) {
        String sql = "SELECT faculty_id, user_id, employee_code, full_name, department_id, designation, status FROM faculty WHERE user_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapFaculty(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find faculty by user ID.", e);
        }
    }

    @Override
    public List<Faculty> findAll() {
        String sql = "SELECT faculty_id, user_id, employee_code, full_name, department_id, designation, status FROM faculty ORDER BY employee_code";
        List<Faculty> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapFaculty(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list faculty.", e);
        }
    }

    @Override
    public long createAssignment(FacultyAssignment assignment) {
        String sql = "INSERT INTO faculty_assignments (faculty_id, semester_id, semester_subject_id, section_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, assignment.getFacultyId());
            ps.setLong(2, assignment.getSemesterId());
            ps.setLong(3, assignment.getSemesterSubjectId());
            ps.setLong(4, assignment.getSectionId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new DatabaseException("Creating faculty assignment failed, no ID obtained.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create faculty assignment.", e);
        }
    }

    @Override
    public List<FacultyAssignment> findAssignmentsByFaculty(long facultyId) {
        String sql = "SELECT assignment_id, faculty_id, semester_id, semester_subject_id, section_id FROM faculty_assignments WHERE faculty_id = ?";
        List<FacultyAssignment> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, facultyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapAssignment(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list faculty assignments.", e);
        }
    }

    @Override
    public Optional<FacultyAssignment> findAssignmentById(long assignmentId) {
        String sql = "SELECT assignment_id, faculty_id, semester_id, semester_subject_id, section_id FROM faculty_assignments WHERE assignment_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, assignmentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapAssignment(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find faculty assignment.", e);
        }
    }

    private Faculty mapFaculty(ResultSet rs) throws SQLException {
        return new Faculty(
                rs.getLong("faculty_id"),
                rs.getLong("user_id"),
                rs.getString("employee_code"),
                rs.getString("full_name"),
                rs.getLong("department_id"),
                rs.getString("designation"),
                rs.getString("status")
        );
    }

    private FacultyAssignment mapAssignment(ResultSet rs) throws SQLException {
        return new FacultyAssignment(
                rs.getLong("assignment_id"),
                rs.getLong("faculty_id"),
                rs.getLong("semester_id"),
                rs.getLong("semester_subject_id"),
                rs.getLong("section_id")
        );
    }
}
