package com.college.erp.controller;

import com.college.erp.model.*;
import com.college.erp.service.*;
import com.college.erp.util.ConsoleInput;

import java.math.BigDecimal;
import java.util.List;

public class StudentController {

    private final ConsoleInput input;
    private final StudentService studentService;
    private final EnrollmentService enrollmentService;
    private final AttendanceService attendanceService;
    private final ResultService resultService;
    private final FeeService feeService;
    private final TimetableService timetableService;

    public StudentController(ConsoleInput input, StudentService studentService, EnrollmentService enrollmentService,
                             AttendanceService attendanceService, ResultService resultService,
                             FeeService feeService, TimetableService timetableService) {
        this.input = input;
        this.studentService = studentService;
        this.enrollmentService = enrollmentService;
        this.attendanceService = attendanceService;
        this.resultService = resultService;
        this.feeService = feeService;
        this.timetableService = timetableService;
    }

    public void viewProfile(User actor) {
        Student s = studentService.getStudentByUserId(actor.getUserId());
        System.out.printf("ID: %d | Roll: %s | Name: %s | Course ID: %d | Year: %d | Status: %s%n",
                s.getStudentId(), s.getRollNumber(), s.getFullName(), s.getCourseId(), s.getAdmissionYear(), s.getStatus());
    }

    public void viewEnrollments(User actor) {
        Student s = studentService.getStudentByUserId(actor.getUserId());
        List<Enrollment> list = enrollmentService.getStudentEnrollments(actor, s.getStudentId());
        list.forEach(e -> System.out.printf("Enrollment=%d | Semester=%d | Section=%d | Date=%s | Status=%s%n",
                e.getEnrollmentId(), e.getSemesterId(), e.getSectionId(), e.getEnrollmentDate(), e.getStatus()));
    }

    public void viewAttendanceSummary(User actor) {
        Student s = studentService.getStudentByUserId(actor.getUserId());
        List<AttendanceRecord> records = attendanceService.getStudentAttendance(actor, s.getStudentId());
        BigDecimal pct = attendanceService.calculateAttendancePercentage(records);
        System.out.println("Total Sessions: " + records.size());
        System.out.println("Attendance %: " + (pct == null ? "N/A (0 sessions)" : pct + "%"));
    }

    public void viewExamResult(User actor) {
        Student s = studentService.getStudentByUserId(actor.getUserId());
        long examId = input.readLong("Exam ID: ");
        BigDecimal sgpa = resultService.calculateSGPA(actor, s.getStudentId(), examId);
        System.out.println("SGPA: " + (sgpa == null ? "Pending / Incomplete" : sgpa));
    }

    public void viewFeeInvoices(User actor) {
        Student s = studentService.getStudentByUserId(actor.getUserId());
        List<StudentFeeInvoice> invoices = feeService.getStudentInvoices(actor, s.getStudentId());
        invoices.forEach(i -> System.out.printf("Invoice=%d | Total=%s | Paid=%s | Pending=%s | Status=%s%n",
                i.getInvoiceId(), i.getTotalAmount(), i.getPaidAmount(),
                i.getTotalAmount().subtract(i.getPaidAmount()), i.getStatus()));
    }

    public void viewTimetable(User actor) {
        long sectionId = input.readLong("Your Section ID: ");
        List<TimetableSlot> slots = timetableService.getSectionTimetable(sectionId);
        slots.forEach(sl -> System.out.printf("%s %s-%s | Room=%d | Assignment=%d%n",
                sl.getDayOfWeek(), sl.getStartTime(), sl.getEndTime(), sl.getClassroomId(), sl.getAssignmentId()));
    }
}
