package com.college.erp.service;

import com.college.erp.dao.AttendanceDAO;
import com.college.erp.dao.EnrollmentDAO;
import com.college.erp.dao.FacultyDAO;
import com.college.erp.dao.StudentDAO;
import com.college.erp.exception.AuthorizationException;
import com.college.erp.exception.ResourceNotFoundException;
import com.college.erp.exception.ValidationException;
import com.college.erp.model.*;
import com.college.erp.model.enums.AttendanceStatus;
import com.college.erp.model.enums.Role;
import com.college.erp.util.InputValidator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

public class AttendanceService {

    private final AttendanceDAO attendanceDAO;
    private final FacultyDAO facultyDAO;
    private final EnrollmentDAO enrollmentDAO;
    private final StudentDAO studentDAO;
    private final FacultyService facultyService;
    private final AuthService authService;

    public AttendanceService(AttendanceDAO attendanceDAO, FacultyDAO facultyDAO, EnrollmentDAO enrollmentDAO,
                             StudentDAO studentDAO, FacultyService facultyService, AuthService authService) {
        this.attendanceDAO = attendanceDAO;
        this.facultyDAO = facultyDAO;
        this.enrollmentDAO = enrollmentDAO;
        this.studentDAO = studentDAO;
        this.facultyService = facultyService;
        this.authService = authService;
    }

    public long createSession(User actor, long assignmentId, LocalDate date, int periodNumber) {
        authService.requireRole(actor, Role.FACULTY);
        InputValidator.requirePositiveId(assignmentId, "Assignment ID");
        InputValidator.requireIntInRange(periodNumber, 1, 12, "Period number");
        if (date == null) {
            throw new ValidationException("Attendance date is required.");
        }
        facultyService.verifyAssignmentOwnership(actor, assignmentId);
        return attendanceDAO.createSession(new AttendanceSession(null, assignmentId, date, periodNumber));
    }

    public void markAttendance(User actor, long sessionId, long studentId, AttendanceStatus status) {
        authService.requireRole(actor, Role.FACULTY);
        InputValidator.requirePositiveId(sessionId, "Session ID");
        InputValidator.requirePositiveId(studentId, "Student ID");
        if (status == null) {
            throw new ValidationException("Attendance status is required.");
        }

        AttendanceSession session = attendanceDAO.findSessionById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance session not found: " + sessionId));
        facultyService.verifyAssignmentOwnership(actor, session.getAssignmentId());

        FacultyAssignment assignment = facultyDAO.findAssignmentById(session.getAssignmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found."));

        boolean enrolledInSection = enrollmentDAO.findActiveBySection(assignment.getSectionId())
                .stream()
                .anyMatch(e -> e.getStudentId().equals(studentId));
        if (!enrolledInSection) {
            throw new ValidationException("Student " + studentId + " is not actively enrolled in this session's section.");
        }

        attendanceDAO.saveOrUpdateRecord(new AttendanceRecord(null, sessionId, studentId, status, null));
    }

    public List<AttendanceRecord> getStudentAttendance(User actor, long studentId) {
        authService.requireRole(actor, Role.ADMIN, Role.STUDENT);
        if (actor.getRole() == Role.STUDENT) {
            Student student = studentDAO.findById(studentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
            if (!student.getUserId().equals(actor.getUserId())) {
                throw new AuthorizationException("Students can only view their own attendance.");
            }
        }
        return attendanceDAO.findRecordsByStudent(studentId);
    }

    /**
     * Calculates attendance percentage: (PRESENT + LATE) / total * 100.
     * ON_DUTY and ABSENT are in the denominator but not the numerator.
     * Returns null when total sessions == 0 to avoid division by zero.
     */
    public BigDecimal calculateAttendancePercentage(List<AttendanceRecord> records) {
        if (records == null || records.isEmpty()) {
            return null;
        }
        long attended = records.stream()
                .filter(r -> r.getStatus() == AttendanceStatus.PRESENT || r.getStatus() == AttendanceStatus.LATE)
                .count();
        return BigDecimal.valueOf(attended)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(records.size()), 2, RoundingMode.HALF_UP);
    }
}
