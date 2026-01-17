package com.college.erp.menu;

import com.college.erp.model.User;
import com.college.erp.service.AuthService;
import com.college.erp.util.ConsoleInput;

public class MainMenu {

    private final ConsoleInput input;
    private final AuthService authService;
    private final AdminMenu adminMenu;
    private final FacultyMenu facultyMenu;
    private final StudentMenu studentMenu;

    public MainMenu(ConsoleInput input, AuthService authService,
                    AdminMenu adminMenu, FacultyMenu facultyMenu, StudentMenu studentMenu) {
        this.input = input;
        this.authService = authService;
        this.adminMenu = adminMenu;
        this.facultyMenu = facultyMenu;
        this.studentMenu = studentMenu;
    }

    public void start() {
        while (true) {
            System.out.println("\n=== COLLEGE ERP MANAGEMENT SYSTEM ===");
            System.out.println("1. Login");
            System.out.println("0. Exit");

            int choice = input.readInt("Select option: ");
            if (choice == 0) {
                System.out.println("Goodbye!");
                return;
            }
            if (choice == 1) {
                String username = input.readNonBlank("Username: ");
                String password = input.readNonBlank("Password: ");
                try {
                    User user = authService.login(username, password);
                    switch (user.getRole()) {
                        case ADMIN -> adminMenu.show(user);
                        case FACULTY -> facultyMenu.show(user);
                        case STUDENT -> studentMenu.show(user);
                    }
                } catch (RuntimeException e) {
                    System.out.println("Login failed: " + e.getMessage());
                }
            } else {
                System.out.println("Invalid option.");
            }
        }
    }
}
