package com.college.erp.menu;

import com.college.erp.controller.FacultyController;
import com.college.erp.model.User;
import com.college.erp.util.ConsoleInput;

public class FacultyMenu {

    private final ConsoleInput input;
    private final FacultyController controller;

    public FacultyMenu(ConsoleInput input, FacultyController controller) {
        this.input = input;
        this.controller = controller;
    }

    public void show(User actor) {
        while (true) {
            System.out.println("\n=== FACULTY MENU (" + actor.getUsername() + ") ===");
            System.out.println("1. View My Assignments");
            System.out.println("2. Create Attendance Session");
            System.out.println("3. Mark / Update Attendance");
            System.out.println("4. Enter / Update Exam Marks");
            System.out.println("0. Logout");

            int choice = input.readInt("Select option: ");
            if (choice == 0) {
                return;
            }
            try {
                switch (choice) {
                    case 1 -> controller.viewMyAssignments(actor);
                    case 2 -> controller.createAttendanceSession(actor);
                    case 3 -> controller.markAttendance(actor);
                    case 4 -> controller.enterMarks(actor);
                    default -> System.out.println("Invalid option.");
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
