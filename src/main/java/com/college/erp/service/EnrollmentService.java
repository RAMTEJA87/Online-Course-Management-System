package com.college.erp.service;

import com.college.erp.config.DBConnection;
import com.college.erp.dao.AcademicDAO;
import com.college.erp.dao.EnrollmentDAO;
import com.college.erp.dao.StudentDAO;
import com.college.erp.exception.AuthorizationException;
import com.college.erp.exception.DatabaseException;
import com.college.erp.exception.ResourceNotFoundException;
import com.college.erp.exception.ValidationException;
import com.college.erp.model.Enrollment;
import com.college.erp.model.Section;
import com.college.erp.model.Student;
import com.college.erp.model.User;
import com.college.erp.model.enums.EnrollmentStatus;
import com.college.erp.model.enums.Role;
import com.college.erp.util.InputValidator;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class EnrollmentService {

    private final DBConnection dbConnection;
    private final EnrollmentDAO enrollmentDAO;
    private final AcademicDAO academicDAO;
    private final StudentDAO studentDAO;
    private final AuthService authService;

    public EnrollmentService(DBConnection dbConnection, EnrollmentDAO enrollmentDAO,
                             AcademicDAO academicDAO, StudentDAO studentDAO, AuthService authService) {
        this.dbConnection = dbConnection;
        this.enrollmentDAO = enrollmentDAO;
        this.academicDAO = academicDAO;
        this.studentDAO = studentDAO;
        this.authService = authService;
    }

    public long enrollStudent(User actor, long studentId, long semesterId, long sectionId) {
        authService.requireRole(actor, Role.ADMIN);
        InputValidator.requirePositiveId(studentId, "Student ID");
        InputValidator.requirePositiveId(semesterId, "Semester ID");
        InputValidator.requirePositiveId(sectionId, "Section ID");

        Section section = academicDAO.findSectionById(sectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found: " + sectionId));
        if (!section.getSemesterId().equals(semesterId)) {
            throw new ValidationException("Selected section does not belong to semester " + semesterId + ".");
        }

        try (Connection conn = dbConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (enrollmentDAO.findActiveByStudentAndSemester(conn, studentId, semesterId).isPresent()) {
                    throw new ValidationException("Student already has an ACTIVE enrollment in this semester.");
                }
                int capacity = enrollmentDAO.getSectionCapacityForUpdate(conn, sectionId);
                int currentCount = enrollmentDAO.countActiveBySectionForUpdate(conn, sectionId);
                if (currentCount >= capacity) {
                    throw new ValidationException("Section capacity (" + capacity + ") is full.");
                }

                Enrollment enrollment = new Enrollment(null, studentId, semesterId, sectionId,
                        LocalDate.now(), EnrollmentStatus.ACTIVE);
                long enrollmentId = enrollmentDAO.createEnrollment(conn, enrollment);
                conn.commit();
                return enrollmentId;
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                if (e instanceof RuntimeException re) {
                    throw re;
                }
                throw new DatabaseException("Failed to enroll student.", e);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Database error during enrollment.", e);
        }
    }

    public long transferSection(User actor, long studentId, long semesterId, long targetSectionId) {
        authService.requireRole(actor, Role.ADMIN);
        InputValidator.requirePositiveId(studentId, "Student ID");
        InputValidator.requirePositiveId(semesterId, "Semester ID");
        InputValidator.requirePositiveId(targetSectionId, "Target Section ID");

        Section targetSection = academicDAO.findSectionById(targetSectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Target section not found: " + targetSectionId));
        if (!targetSection.getSemesterId().equals(semesterId)) {
            throw new ValidationException("Target section does not belong to semester " + semesterId + ".");
        }

        try (Connection conn = dbConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Optional<Enrollment> existingOpt = enrollmentDAO.findActiveByStudentAndSemester(conn, studentId, semesterId);
                if (existingOpt.isEmpty()) {
                    throw new ValidationException("No active enrollment found for student in semester " + semesterId + ".");
                }
                Enrollment existing = existingOpt.get();
                if (existing.getSectionId().equals(targetSectionId)) {
                    throw new ValidationException("Student is already in section " + targetSectionId + ".");
                }

                int capacity = enrollmentDAO.getSectionCapacityForUpdate(conn, targetSectionId);
                int currentCount = enrollmentDAO.countActiveBySectionForUpdate(conn, targetSectionId);
                if (currentCount >= capacity) {
                    throw new ValidationException("Target section capacity (" + capacity + ") is full.");
                }

                enrollmentDAO.updateStatus(conn, existing.getEnrollmentId(), EnrollmentStatus.TRANSFERRED);
                Enrollment newEnrollment = new Enrollment(null, studentId, semesterId, targetSectionId,
                        LocalDate.now(), EnrollmentStatus.ACTIVE);
                long newId = enrollmentDAO.createEnrollment(conn, newEnrollment);
                conn.commit();
                return newId;
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                if (e instanceof RuntimeException re) {
                    throw re;
                }
                throw new DatabaseException("Failed to transfer student section.", e);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Database error during section transfer.", e);
        }
    }

    public List<Enrollment> getStudentEnrollments(User actor, long studentId) {
        authService.requireRole(actor, Role.ADMIN, Role.STUDENT);
        if (actor.getRole() == Role.STUDENT) {
            Student student = studentDAO.findById(studentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
            if (!student.getUserId().equals(actor.getUserId())) {
                throw new AuthorizationException("Students can only view their own enrollments.");
            }
        }
        return enrollmentDAO.findByStudent(studentId);
    }
}
