package com.college.erp.service;

import com.college.erp.config.DBConnection;
import com.college.erp.dao.AcademicDAO;
import com.college.erp.dao.FacultyDAO;
import com.college.erp.dao.UserDAO;
import com.college.erp.exception.AuthorizationException;
import com.college.erp.exception.DatabaseException;
import com.college.erp.exception.ResourceNotFoundException;
import com.college.erp.exception.ValidationException;
import com.college.erp.model.*;
import com.college.erp.model.enums.Role;
import com.college.erp.util.InputValidator;
import com.college.erp.util.PasswordUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class FacultyService {

    private final DBConnection dbConnection;
    private final UserDAO userDAO;
    private final FacultyDAO facultyDAO;
    private final AcademicDAO academicDAO;
    private final AuthService authService;

    public FacultyService(DBConnection dbConnection, UserDAO userDAO, FacultyDAO facultyDAO,
                          AcademicDAO academicDAO, AuthService authService) {
        this.dbConnection = dbConnection;
        this.userDAO = userDAO;
        this.facultyDAO = facultyDAO;
        this.academicDAO = academicDAO;
        this.authService = authService;
    }

    public long registerFaculty(User actor, String username, String rawPassword, String employeeCode,
                                String fullName, long departmentId, String designation) {
        authService.requireRole(actor, Role.ADMIN);
        String cleanUser = InputValidator.requireNonBlank(username, "Username");
        String cleanEmp = InputValidator.requireNonBlank(employeeCode, "Employee code").toUpperCase();
        String cleanName = InputValidator.requireNonBlank(fullName, "Full name");
        String cleanDesig = InputValidator.requireNonBlank(designation, "Designation");
        InputValidator.requirePositiveId(departmentId, "Department ID");
        if (rawPassword == null || rawPassword.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters.");
        }
        if (userDAO.findByUsername(cleanUser).isPresent()) {
            throw new ValidationException("Username already exists: " + cleanUser);
        }

        try (Connection conn = dbConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                User newUser = new User(null, cleanUser, PasswordUtil.hashPassword(rawPassword), Role.FACULTY, true, null);
                long userId = userDAO.createUser(conn, newUser);
                Faculty faculty = new Faculty(null, userId, cleanEmp, cleanName, departmentId, cleanDesig, "ACTIVE");
                long facultyId = facultyDAO.createFaculty(conn, faculty);
                conn.commit();
                return facultyId;
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                if (e instanceof RuntimeException re) {
                    throw re;
                }
                throw new DatabaseException("Failed to register faculty.", e);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Database error during faculty registration.", e);
        }
    }

    public long assignFaculty(User actor, long facultyId, long semesterSubjectId, long sectionId) {
        authService.requireRole(actor, Role.ADMIN);
        InputValidator.requirePositiveId(facultyId, "Faculty ID");
        InputValidator.requirePositiveId(semesterSubjectId, "Semester Subject ID");
        InputValidator.requirePositiveId(sectionId, "Section ID");

        facultyDAO.findById(facultyId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found: " + facultyId));
        SemesterSubject semSub = academicDAO.findSemesterSubjectById(semesterSubjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Semester subject not found: " + semesterSubjectId));
        Section section = academicDAO.findSectionById(sectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found: " + sectionId));

        if (!semSub.getSemesterId().equals(section.getSemesterId())) {
            throw new ValidationException("Semester subject and section must belong to the same semester.");
        }

        return facultyDAO.createAssignment(
                new FacultyAssignment(null, facultyId, section.getSemesterId(), semesterSubjectId, sectionId));
    }

    public List<Faculty> listAllFaculty(User actor) {
        authService.requireRole(actor, Role.ADMIN);
        return facultyDAO.findAll();
    }

    public Faculty getFacultyByUserId(long userId) {
        return facultyDAO.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty profile not found for user: " + userId));
    }

    public List<FacultyAssignment> getMyAssignments(User actor) {
        authService.requireRole(actor, Role.FACULTY);
        Faculty faculty = getFacultyByUserId(actor.getUserId());
        return facultyDAO.findAssignmentsByFaculty(faculty.getFacultyId());
    }

    public void verifyAssignmentOwnership(User actor, long assignmentId) {
        authService.requireRole(actor, Role.FACULTY);
        Faculty faculty = getFacultyByUserId(actor.getUserId());
        FacultyAssignment assignment = facultyDAO.findAssignmentById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found: " + assignmentId));
        if (!assignment.getFacultyId().equals(faculty.getFacultyId())) {
            throw new AuthorizationException("You are not assigned to this section/subject.");
        }
    }
}
