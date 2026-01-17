package com.college.erp.menu;

import com.college.erp.controller.AdminController;
import com.college.erp.model.User;
import com.college.erp.util.ConsoleInput;

public class AdminMenu {

    private final ConsoleInput input;
    private final AdminController controller;

    public AdminMenu(ConsoleInput input, AdminController controller) {
        this.input = input;
        this.controller = controller;
    }

    public void show(User actor) {
        while (true) {
            System.out.println("\n=== ADMIN MENU (" + actor.getUsername() + ") ===");
            System.out.println("1. Create Department");
            System.out.println("2. List Departments");
            System.out.println("3. Create Course");
            System.out.println("4. Create Section");
            System.out.println("5. Register Student");
            System.out.println("6. Enroll Student in Section");
            System.out.println("7. Transfer Student Section");
            System.out.println("8. Register Faculty");
            System.out.println("9. Assign Faculty to Subject & Section");
            System.out.println("10. Create Fee Structure & Invoice");
            System.out.println("11. Record Fee Payment");
            System.out.println("12. Schedule Timetable Slot");
            System.out.println("13. Student List Report & CSV Export");
            System.out.println("14. View Recent Activity Logs");
            System.out.println("0. Logout");

            int choice = input.readInt("Select option: ");
            if (choice == 0) {
                return;
            }
            try {
                switch (choice) {
                    case 1 -> controller.createDepartment(actor);
                    case 2 -> controller.listDepartments();
                    case 3 -> controller.createCourse(actor);
                    case 4 -> controller.createSection(actor);
                    case 5 -> controller.registerStudent(actor);
                    case 6 -> controller.enrollStudent(actor);
                    case 7 -> controller.transferSection(actor);
                    case 8 -> controller.registerFaculty(actor);
                    case 9 -> controller.assignFaculty(actor);
                    case 10 -> controller.createFeeStructureAndInvoice(actor);
                    case 11 -> controller.recordPayment(actor);
                    case 12 -> controller.scheduleTimetableSlot(actor);
                    case 13 -> controller.exportStudentReport(actor);
                    case 14 -> controller.viewActivityLogs(actor);
                    default -> System.out.println("Invalid option.");
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
