package com.college.erp.controller;

import com.college.erp.model.*;
import com.college.erp.model.enums.PaymentMethod;
import com.college.erp.service.*;
import com.college.erp.util.ConsoleInput;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AdminController {

    private final ConsoleInput input;
    private final AcademicService academicService;
    private final StudentService studentService;
    private final EnrollmentService enrollmentService;
    private final FacultyService facultyService;
    private final ResultService resultService;
    private final FeeService feeService;
    private final TimetableService timetableService;
    private final ReportService reportService;

    public AdminController(ConsoleInput input, AcademicService academicService, StudentService studentService,
                           EnrollmentService enrollmentService, FacultyService facultyService,
                           ResultService resultService, FeeService feeService,
                           TimetableService timetableService, ReportService reportService) {
        this.input = input;
        this.academicService = academicService;
        this.studentService = studentService;
        this.enrollmentService = enrollmentService;
        this.facultyService = facultyService;
        this.resultService = resultService;
        this.feeService = feeService;
        this.timetableService = timetableService;
        this.reportService = reportService;
    }

    public void createDepartment(User actor) {
        String code = input.readNonBlank("Department Code (e.g., MECH): ");
        String name = input.readNonBlank("Department Name: ");
        long id = academicService.createDepartment(actor, code, name);
        System.out.println("Department created with ID: " + id);
    }

    public void listDepartments() {
        List<Department> list = academicService.listDepartments();
        list.forEach(d -> System.out.printf("[%d] %s - %s%n", d.getDepartmentId(), d.getDepartmentCode(), d.getDepartmentName()));
    }

    public void createCourse(User actor) {
        listDepartments();
        long deptId = input.readLong("Department ID: ");
        String code = input.readNonBlank("Course Code: ");
        String name = input.readNonBlank("Course Name: ");
        int years = input.readInt("Duration (years): ");
        long id = academicService.createCourse(actor, deptId, code, name, years);
        System.out.println("Course created with ID: " + id);
    }

    public void listCourses() {
        academicService.listCourses().forEach(c ->
                System.out.printf("[%d] %s - %s (%d yrs)%n", c.getCourseId(), c.getCourseCode(), c.getCourseName(), c.getDurationYears()));
    }

    public void createSection(User actor) {
        long semId = input.readLong("Semester ID: ");
        String name = input.readNonBlank("Section Name (e.g., A): ");
        int cap = input.readInt("Capacity: ");
        long id = academicService.createSection(actor, semId, name, cap);
        System.out.println("Section created with ID: " + id);
    }

    public void registerStudent(User actor) {
        listCourses();
        String username = input.readNonBlank("Username: ");
        String password = input.readNonBlank("Password (min 6 chars): ");
        String roll = input.readNonBlank("Roll Number: ");
        String fullName = input.readNonBlank("Full Name: ");
        long courseId = input.readLong("Course ID: ");
        int year = input.readInt("Admission Year: ");
        long id = studentService.registerStudent(actor, username, password, roll, fullName, courseId, year);
        System.out.println("Student registered with ID: " + id);
    }

    public void enrollStudent(User actor) {
        long studentId = input.readLong("Student ID: ");
        long semId = input.readLong("Semester ID: ");
        long secId = input.readLong("Section ID: ");
        long id = enrollmentService.enrollStudent(actor, studentId, semId, secId);
        System.out.println("Student enrolled! Enrollment ID: " + id);
    }

    public void transferSection(User actor) {
        long studentId = input.readLong("Student ID: ");
        long semId = input.readLong("Semester ID: ");
        long targetSecId = input.readLong("Target Section ID: ");
        long id = enrollmentService.transferSection(actor, studentId, semId, targetSecId);
        System.out.println("Section transfer complete! New Enrollment ID: " + id);
    }

    public void registerFaculty(User actor) {
        listDepartments();
        String username = input.readNonBlank("Username: ");
        String password = input.readNonBlank("Password (min 6 chars): ");
        String empCode = input.readNonBlank("Employee Code: ");
        String fullName = input.readNonBlank("Full Name: ");
        long deptId = input.readLong("Department ID: ");
        String designation = input.readNonBlank("Designation: ");
        long id = facultyService.registerFaculty(actor, username, password, empCode, fullName, deptId, designation);
        System.out.println("Faculty registered with ID: " + id);
    }

    public void assignFaculty(User actor) {
        long facultyId = input.readLong("Faculty ID: ");
        long semSubId = input.readLong("Semester Subject ID: ");
        long secId = input.readLong("Section ID: ");
        long id = facultyService.assignFaculty(actor, facultyId, semSubId, secId);
        System.out.println("Faculty assigned! Assignment ID: " + id);
    }

    public void createFeeStructureAndInvoice(User actor) {
        long courseId = input.readLong("Course ID: ");
        long semId = input.readLong("Semester ID: ");
        String feeType = input.readNonBlank("Fee Type (e.g., Tuition): ");
        BigDecimal amount = input.readBigDecimal("Amount: ");
        LocalDate dueDate = input.readDate("Due Date");
        long fsId = feeService.createFeeStructure(actor, courseId, semId, feeType, amount, dueDate);
        System.out.println("Fee Structure created with ID: " + fsId);
        if (input.readConfirmation("Generate invoice for a student now?")) {
            long studentId = input.readLong("Student ID: ");
            long invId = feeService.generateInvoice(actor, studentId, fsId, amount);
            System.out.println("Invoice created with ID: " + invId);
        }
    }

    public void recordPayment(User actor) {
        long invoiceId = input.readLong("Invoice ID: ");
        BigDecimal amount = input.readBigDecimal("Payment Amount: ");
        System.out.println("Methods: 1. CASH  2. UPI  3. BANK_TRANSFER  4. CHEQUE");
        int m = input.readInt("Choose method: ");
        PaymentMethod method = switch (m) {
            case 1 -> PaymentMethod.CASH;
            case 2 -> PaymentMethod.UPI;
            case 3 -> PaymentMethod.BANK_TRANSFER;
            case 4 -> PaymentMethod.CHEQUE;
            default -> throw new IllegalArgumentException("Invalid payment method.");
        };
        String ref = method == PaymentMethod.CASH
                ? input.readLine("Receipt Reference (leave blank to auto-generate): ")
                : input.readNonBlank("Transaction Reference: ");
        long payId = feeService.recordPayment(actor, invoiceId, amount, method, ref);
        System.out.println("Payment recorded! Payment ID: " + payId);
    }

    public void scheduleTimetableSlot(User actor) {
        long assignId = input.readLong("Faculty Assignment ID: ");
        long roomId = input.readLong("Classroom ID: ");
        String dayStr = input.readNonBlank("Day (MONDAY..SATURDAY): ").toUpperCase();
        DayOfWeek day = DayOfWeek.valueOf(dayStr);
        LocalTime start = input.readTime("Start Time");
        LocalTime end = input.readTime("End Time");
        long slotId = timetableService.scheduleSlot(actor, assignId, roomId, day, start, end);
        System.out.println("Timetable slot scheduled! Slot ID: " + slotId);
    }

    public void exportStudentReport(User actor) {
        List<String[]> rows = reportService.getStudentListReport(actor);
        rows.forEach(r -> System.out.println(String.join(" | ", r)));
        if (input.readConfirmation("Export to CSV?")) {
            Path path = reportService.exportToCsv(actor, "student_list", rows);
            System.out.println("Exported to: " + path.toAbsolutePath());
        }
    }

    public void viewActivityLogs(User actor) {
        List<ActivityLog> logs = reportService.getRecentActivityLogs(actor, 20);
        logs.forEach(l -> System.out.printf("[%s] User=%s | %s | %s | %s%n",
                l.getActionTime(), l.getUserId(), l.getModule(), l.getAction(), l.getDetails()));
    }
}
