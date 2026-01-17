package com.college.erp.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Scanner;

/**
 * Single console input wrapper using nextLine() to avoid Scanner newline bugs.
 */
public class ConsoleInput {

    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public String readNonBlank(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    public int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer. Please enter a valid number.");
            }
        }
    }

    public long readLong(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Long.parseLong(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid ID/number. Please enter a valid integer.");
            }
        }
    }

    public BigDecimal readBigDecimal(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return new BigDecimal(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid decimal number. Please try again.");
            }
        }
    }

    public LocalDate readDate(String prompt) {
        while (true) {
            String line = readLine(prompt + " (YYYY-MM-DD): ");
            try {
                return DateUtil.parseDate(line, "Date");
            } catch (RuntimeException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public LocalTime readTime(String prompt) {
        while (true) {
            String line = readLine(prompt + " (HH:mm): ");
            try {
                return DateUtil.parseTime(line, "Time");
            } catch (RuntimeException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public boolean readConfirmation(String prompt) {
        String ans = readLine(prompt + " (y/n): ");
        return ans.equalsIgnoreCase("y") || ans.equalsIgnoreCase("yes");
    }
}
