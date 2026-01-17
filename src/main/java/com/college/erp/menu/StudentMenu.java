package com.college.erp.menu;

import com.college.erp.controller.StudentController;
import com.college.erp.model.User;
import com.college.erp.util.ConsoleInput;

public class StudentMenu {

    private final ConsoleInput input;
    private final StudentController controller;

    public StudentMenu(ConsoleInput input, StudentController controller) {
        this.input = input;
        this.controller = controller;
    }

    public void show(User actor) {
        while (true) {
            System.out.println("\n=== STUDENT MENU (" + actor.getUsername() + ") ===");
            System.out.println("1. View My Profile");
            System.out.println("2. View My Enrollments");
            System.out.println("3. View Attendance Summary");
            System.out.println("4. View Exam Result (SGPA)");
            System.out.println("5. View Fee Invoices & Balance");
            System.out.println("6. View Section Timetable");
            System.out.println("0. Logout");

            int choice = input.readInt("Select option: ");
            if (choice == 0) {
                return;
            }
            try {
                switch (choice) {
                    case 1 -> controller.viewProfile(actor);
                    case 2 -> controller.viewEnrollments(actor);
                    case 3 -> controller.viewAttendanceSummary(actor);
                    case 4 -> controller.viewExamResult(actor);
                    case 5 -> controller.viewFeeInvoices(actor);
                    case 6 -> controller.viewTimetable(actor);
                    default -> System.out.println("Invalid option.");
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
