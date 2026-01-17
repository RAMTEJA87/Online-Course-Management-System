package com.college.erp.controller;

import com.college.erp.model.FacultyAssignment;
import com.college.erp.model.User;
import com.college.erp.model.enums.AttendanceStatus;
import com.college.erp.service.AttendanceService;
import com.college.erp.service.FacultyService;
import com.college.erp.service.ResultService;
import com.college.erp.util.ConsoleInput;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class FacultyController {

    private final ConsoleInput input;
    private final FacultyService facultyService;
    private final AttendanceService attendanceService;
    private final ResultService resultService;

    public FacultyController(ConsoleInput input, FacultyService facultyService,
                             AttendanceService attendanceService, ResultService resultService) {
        this.input = input;
        this.facultyService = facultyService;
        this.attendanceService = attendanceService;
        this.resultService = resultService;
    }

    public void viewMyAssignments(User actor) {
        List<FacultyAssignment> list = facultyService.getMyAssignments(actor);
        if (list.isEmpty()) {
            System.out.println("No assignments found.");
            return;
        }
        list.forEach(a -> System.out.printf("Assignment ID=%d | Semester=%d | SemSubject=%d | Section=%d%n",
                a.getAssignmentId(), a.getSemesterId(), a.getSemesterSubjectId(), a.getSectionId()));
    }

    public void createAttendanceSession(User actor) {
        viewMyAssignments(actor);
        long assignId = input.readLong("Assignment ID: ");
        LocalDate date = input.readDate("Attendance Date");
        int period = input.readInt("Period Number (1-12): ");
        long sessionId = attendanceService.createSession(actor, assignId, date, period);
        System.out.println("Attendance session created! Session ID: " + sessionId);
    }

    public void markAttendance(User actor) {
        long sessionId = input.readLong("Session ID: ");
        long studentId = input.readLong("Student ID: ");
        System.out.println("Status: 1. PRESENT  2. ABSENT  3. LATE  4. ON_DUTY");
        int s = input.readInt("Choose status: ");
        AttendanceStatus status = switch (s) {
            case 1 -> AttendanceStatus.PRESENT;
            case 2 -> AttendanceStatus.ABSENT;
            case 3 -> AttendanceStatus.LATE;
            case 4 -> AttendanceStatus.ON_DUTY;
            default -> throw new IllegalArgumentException("Invalid attendance status.");
        };
        attendanceService.markAttendance(actor, sessionId, studentId, status);
        System.out.println("Attendance marked as " + status + ".");
    }

    public void enterMarks(User actor) {
        long examSubjectId = input.readLong("Exam Subject ID: ");
        long studentId = input.readLong("Student ID: ");
        BigDecimal marks = input.readBigDecimal("Marks Obtained: ");
        resultService.enterMark(actor, examSubjectId, studentId, marks);
        System.out.println("Marks saved successfully.");
    }
}
