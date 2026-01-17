package com.college.erp.util;

import com.college.erp.exception.ValidationException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class DateUtil {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private DateUtil() {}

    public static LocalDate parseDate(String input, String fieldName) {
        try {
            return LocalDate.parse(InputValidator.requireNonBlank(input, fieldName), DATE_FMT);
        } catch (DateTimeParseException e) {
            throw new ValidationException(fieldName + " must be in YYYY-MM-DD format.");
        }
    }

    public static LocalTime parseTime(String input, String fieldName) {
        try {
            return LocalTime.parse(InputValidator.requireNonBlank(input, fieldName), TIME_FMT);
        } catch (DateTimeParseException e) {
            throw new ValidationException(fieldName + " must be in HH:mm (24-hour) format.");
        }
    }
}
