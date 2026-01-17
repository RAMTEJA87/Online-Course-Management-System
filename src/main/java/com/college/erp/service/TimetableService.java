package com.college.erp.service;

import com.college.erp.config.DBConnection;
import com.college.erp.dao.AcademicDAO;
import com.college.erp.dao.FacultyDAO;
import com.college.erp.dao.TimetableDAO;
import com.college.erp.exception.DatabaseException;
import com.college.erp.exception.ResourceNotFoundException;
import com.college.erp.exception.ValidationException;
import com.college.erp.model.*;
import com.college.erp.model.enums.Role;
import com.college.erp.util.InputValidator;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public class TimetableService {

    private final DBConnection dbConnection;
    private final TimetableDAO timetableDAO;
    private final FacultyDAO facultyDAO;
    private final AcademicDAO academicDAO;
    private final AuthService authService;

    public TimetableService(DBConnection dbConnection, TimetableDAO timetableDAO,
                            FacultyDAO facultyDAO, AcademicDAO academicDAO, AuthService authService) {
        this.dbConnection = dbConnection;
        this.timetableDAO = timetableDAO;
        this.facultyDAO = facultyDAO;
        this.academicDAO = academicDAO;
        this.authService = authService;
    }

    public long createClassroom(User actor, String roomNumber, String building, int capacity) {
        authService.requireRole(actor, Role.ADMIN);
        InputValidator.requireIntInRange(capacity, 1, 1000, "Classroom capacity");
        return timetableDAO.createClassroom(new Classroom(
                null,
                InputValidator.requireNonBlank(roomNumber, "Room number").toUpperCase(),
                InputValidator.requireNonBlank(building, "Building"),
                capacity
        ));
    }

    public long scheduleSlot(User actor, long assignmentId, long classroomId,
                             DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime) {
        authService.requireRole(actor, Role.ADMIN);
        InputValidator.requirePositiveId(assignmentId, "Assignment ID");
        InputValidator.requirePositiveId(classroomId, "Classroom ID");
        if (dayOfWeek == null || dayOfWeek == DayOfWeek.SUNDAY) {
            throw new ValidationException("Day of week must be MONDAY through SATURDAY.");
        }
        if (startTime == null || endTime == null || !endTime.isAfter(startTime)) {
            throw new ValidationException("End time must be after start time.");
        }

        FacultyAssignment assignment = facultyDAO.findAssignmentById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty assignment not found: " + assignmentId));
        Classroom classroom = timetableDAO.findClassroomById(classroomId)
                .orElseThrow(() -> new ResourceNotFoundException("Classroom not found: " + classroomId));
        Section section = academicDAO.findSectionById(assignment.getSectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Section not found: " + assignment.getSectionId()));

        if (classroom.getCapacity() < section.getCapacity()) {
            throw new ValidationException("Classroom capacity (" + classroom.getCapacity()
                    + ") is smaller than section capacity (" + section.getCapacity() + ").");
        }

        try (Connection conn = dbConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (timetableDAO.hasClassroomConflict(conn, classroomId, dayOfWeek, startTime, endTime)) {
                    throw new ValidationException("Classroom is already booked during this time slot.");
                }
                if (timetableDAO.hasFacultyConflict(conn, assignment.getFacultyId(), dayOfWeek, startTime, endTime)) {
                    throw new ValidationException("Faculty member already has a class during this time slot.");
                }
                if (timetableDAO.hasSectionConflict(conn, assignment.getSectionId(), dayOfWeek, startTime, endTime)) {
                    throw new ValidationException("Section already has a class during this time slot.");
                }

                long slotId = timetableDAO.createSlot(conn,
                        new TimetableSlot(null, assignmentId, classroomId, dayOfWeek, startTime, endTime));
                conn.commit();
                return slotId;
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                if (e instanceof RuntimeException re) {
                    throw re;
                }
                throw new DatabaseException("Failed to schedule timetable slot.", e);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Database error during timetable scheduling.", e);
        }
    }

    public List<TimetableSlot> getSectionTimetable(long sectionId) {
        return timetableDAO.findSlotsBySection(sectionId);
    }

    public List<TimetableSlot> getFacultyTimetable(long facultyId) {
        return timetableDAO.findSlotsByFaculty(facultyId);
    }
}
