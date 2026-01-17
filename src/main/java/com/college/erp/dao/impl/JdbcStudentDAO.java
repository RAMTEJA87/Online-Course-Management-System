package com.college.erp.dao.impl;

import com.college.erp.config.DBConnection;
import com.college.erp.dao.StudentDAO;
import com.college.erp.exception.DatabaseException;
import com.college.erp.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcStudentDAO implements StudentDAO {

    private final DBConnection dbConnection;

    public JdbcStudentDAO(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public long createStudent(Connection conn, Student student) {
        String sql = "INSERT INTO students (user_id, roll_number, full_name, course_id, admission_year, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, student.getUserId());
            ps.setString(2, student.getRollNumber());
            ps.setString(3, student.getFullName());
            ps.setLong(4, student.getCourseId());
            ps.setInt(5, student.getAdmissionYear());
            ps.setString(6, student.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new DatabaseException("Creating student failed, no ID obtained.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create student.", e);
        }
    }

    @Override
    public Optional<Student> findById(long studentId) {
        String sql = "SELECT student_id, user_id, roll_number, full_name, course_id, admission_year, status FROM students WHERE student_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapStudent(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find student by ID.", e);
        }
    }

    @Override
    public Optional<Student> findByUserId(long userId) {
        String sql = "SELECT student_id, user_id, roll_number, full_name, course_id, admission_year, status FROM students WHERE user_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapStudent(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find student by user ID.", e);
        }
    }

    @Override
    public Optional<Student> findByRollNumber(String rollNumber) {
        String sql = "SELECT student_id, user_id, roll_number, full_name, course_id, admission_year, status FROM students WHERE roll_number = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapStudent(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find student by roll number.", e);
        }
    }

    @Override
    public List<Student> findAll() {
        String sql = "SELECT student_id, user_id, roll_number, full_name, course_id, admission_year, status FROM students ORDER BY roll_number";
        List<Student> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapStudent(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list students.", e);
        }
    }

    @Override
    public void updateStatus(long studentId, String status) {
        String sql = "UPDATE students SET status = ? WHERE student_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, studentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update student status.", e);
        }
    }

    private Student mapStudent(ResultSet rs) throws SQLException {
        return new Student(
                rs.getLong("student_id"),
                rs.getLong("user_id"),
                rs.getString("roll_number"),
                rs.getString("full_name"),
                rs.getLong("course_id"),
                rs.getInt("admission_year"),
                rs.getString("status")
        );
    }
}
