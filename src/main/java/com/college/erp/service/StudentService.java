package com.college.erp.service;

import com.college.erp.config.DBConnection;
import com.college.erp.dao.StudentDAO;
import com.college.erp.dao.UserDAO;
import com.college.erp.exception.AuthorizationException;
import com.college.erp.exception.DatabaseException;
import com.college.erp.exception.ResourceNotFoundException;
import com.college.erp.exception.ValidationException;
import com.college.erp.model.ActivityLog;
import com.college.erp.model.Student;
import com.college.erp.model.User;
import com.college.erp.model.enums.Role;
import com.college.erp.util.InputValidator;
import com.college.erp.util.PasswordUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class StudentService {

    private final DBConnection dbConnection;
    private final UserDAO userDAO;
    private final StudentDAO studentDAO;
    private final AuthService authService;

    public StudentService(DBConnection dbConnection, UserDAO userDAO, StudentDAO studentDAO, AuthService authService) {
        this.dbConnection = dbConnection;
        this.userDAO = userDAO;
        this.studentDAO = studentDAO;
        this.authService = authService;
    }

    public long registerStudent(User actor, String username, String rawPassword,
                                String rollNumber, String fullName, long courseId, int admissionYear) {
        authService.requireRole(actor, Role.ADMIN);
        String cleanUser = InputValidator.requireNonBlank(username, "Username");
        String cleanRoll = InputValidator.requireNonBlank(rollNumber, "Roll number").toUpperCase();
        String cleanName = InputValidator.requireNonBlank(fullName, "Full name");
        InputValidator.requirePositiveId(courseId, "Course ID");
        InputValidator.requireIntInRange(admissionYear, 1990, 2100, "Admission year");
        if (rawPassword == null || rawPassword.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters.");
        }
        if (userDAO.findByUsername(cleanUser).isPresent()) {
            throw new ValidationException("Username already exists: " + cleanUser);
        }
        if (studentDAO.findByRollNumber(cleanRoll).isPresent()) {
            throw new ValidationException("Roll number already exists: " + cleanRoll);
        }

        try (Connection conn = dbConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                User newUser = new User(null, cleanUser, PasswordUtil.hashPassword(rawPassword), Role.STUDENT, true, null);
                long userId = userDAO.createUser(conn, newUser);
                Student student = new Student(null, userId, cleanRoll, cleanName, courseId, admissionYear, "ACTIVE");
                long studentId = studentDAO.createStudent(conn, student);
                conn.commit();

                userDAO.logActivity(new ActivityLog(null, actor.getUserId(), "REGISTER_STUDENT", "STUDENT", null,
                        "Registered student " + cleanRoll));
                return studentId;
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                if (e instanceof RuntimeException re) {
                    throw re;
                }
                throw new DatabaseException("Failed to register student.", e);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Database error during student registration.", e);
        }
    }

    public Student getStudentProfile(User actor, long studentId) {
        authService.requireRole(actor, Role.ADMIN, Role.STUDENT);
        Student student = studentDAO.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
        if (actor.getRole() == Role.STUDENT && !student.getUserId().equals(actor.getUserId())) {
            throw new AuthorizationException("Students can only view their own profile.");
        }
        return student;
    }

    public Student getStudentByUserId(long userId) {
        return studentDAO.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user: " + userId));
    }

    public List<Student> listAllStudents(User actor) {
        authService.requireRole(actor, Role.ADMIN);
        return studentDAO.findAll();
    }
}
