package com.college.erp;

import com.college.erp.config.DBConnection;
import com.college.erp.config.DatabaseConfig;
import com.college.erp.controller.AdminController;
import com.college.erp.controller.FacultyController;
import com.college.erp.controller.StudentController;
import com.college.erp.dao.*;
import com.college.erp.dao.impl.*;
import com.college.erp.menu.AdminMenu;
import com.college.erp.menu.FacultyMenu;
import com.college.erp.menu.MainMenu;
import com.college.erp.menu.StudentMenu;
import com.college.erp.service.*;
import com.college.erp.service.grading.GradingStrategy;
import com.college.erp.service.grading.TenPointGradingStrategy;
import com.college.erp.util.ConsoleInput;

import java.util.Scanner;

/**
 * Entry point for the College ERP Management System console application.
 * Uses manual constructor injection to wire DAOs -> Services -> Controllers -> Menus.
 */
public class Main {

    public static void main(String[] args) {
        DatabaseConfig config = new DatabaseConfig();
        DBConnection dbConnection = new DBConnection(config);

        // DAOs
        UserDAO userDAO = new JdbcUserDAO(dbConnection);
        AcademicDAO academicDAO = new JdbcAcademicDAO(dbConnection);
        StudentDAO studentDAO = new JdbcStudentDAO(dbConnection);
        FacultyDAO facultyDAO = new JdbcFacultyDAO(dbConnection);
        EnrollmentDAO enrollmentDAO = new JdbcEnrollmentDAO(dbConnection);
        AttendanceDAO attendanceDAO = new JdbcAttendanceDAO(dbConnection);
        ExaminationDAO examinationDAO = new JdbcExaminationDAO(dbConnection);
        FeeDAO feeDAO = new JdbcFeeDAO(dbConnection);
        TimetableDAO timetableDAO = new JdbcTimetableDAO(dbConnection);
        ReportDAO reportDAO = new JdbcReportDAO(dbConnection);

        // Services
        AuthService authService = new AuthService(userDAO);
        authService.bootstrapAdminIfEmpty("admin", "admin123");

        AcademicService academicService = new AcademicService(academicDAO, authService);
        StudentService studentService = new StudentService(dbConnection, userDAO, studentDAO, authService);
        EnrollmentService enrollmentService = new EnrollmentService(dbConnection, enrollmentDAO, academicDAO, studentDAO, authService);
        FacultyService facultyService = new FacultyService(dbConnection, userDAO, facultyDAO, academicDAO, authService);
        AttendanceService attendanceService = new AttendanceService(attendanceDAO, facultyDAO, enrollmentDAO, studentDAO, facultyService, authService);
        GradingStrategy gradingStrategy = new TenPointGradingStrategy();
        ResultService resultService = new ResultService(examinationDAO, academicDAO, studentDAO, gradingStrategy, authService);
        FeeService feeService = new FeeService(dbConnection, feeDAO, studentDAO, authService);
        TimetableService timetableService = new TimetableService(dbConnection, timetableDAO, facultyDAO, academicDAO, authService);
        ReportService reportService = new ReportService(reportDAO, userDAO, authService, config.getCsvOutputDir());

        // Console & Controllers
        ConsoleInput consoleInput = new ConsoleInput(new Scanner(System.in));
        AdminController adminController = new AdminController(
                consoleInput, academicService, studentService, enrollmentService,
                facultyService, resultService, feeService, timetableService, reportService);
        FacultyController facultyController = new FacultyController(
                consoleInput, facultyService, attendanceService, resultService);
        StudentController studentController = new StudentController(
                consoleInput, studentService, enrollmentService, attendanceService,
                resultService, feeService, timetableService);

        // Menus
        AdminMenu adminMenu = new AdminMenu(consoleInput, adminController);
        FacultyMenu facultyMenu = new FacultyMenu(consoleInput, facultyController);
        StudentMenu studentMenu = new StudentMenu(consoleInput, studentController);
        MainMenu mainMenu = new MainMenu(consoleInput, authService, adminMenu, facultyMenu, studentMenu);

        mainMenu.start();
    }
}
