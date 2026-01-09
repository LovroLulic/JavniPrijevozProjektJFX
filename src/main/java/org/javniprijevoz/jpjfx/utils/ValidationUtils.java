package org.javniprijevoz.jpjfx.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Utility klasa za validaciju podataka
 */
public class ValidationUtils {

    private static final int MIN_YEAR = 1900;
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm");

    private ValidationUtils() {
        // Privatni konstruktor
    }

    public static boolean isNullOrEmpty(String text) {
        return text == null || text.trim().isEmpty();
    }

    public static boolean isValidInteger(String text) {
        if (isNullOrEmpty(text)) return false;
        try {
            Integer.parseInt(text.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidDouble(String text) {
        if (isNullOrEmpty(text)) return false;
        try {
            Double.parseDouble(text.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidBigDecimal(String text) {
        if (isNullOrEmpty(text)) return false;
        try {
            new java.math.BigDecimal(text.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidDate(String dateStr) {
        if (isNullOrEmpty(dateStr)) return false;
        try {
            LocalDate.parse(dateStr, DATE_FORMATTER);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public static boolean isValidTime(String timeStr) {
        if (isNullOrEmpty(timeStr)) return false;
        try {
            java.time.LocalTime.parse(timeStr, TIME_FORMATTER);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public static boolean isValidYear(String yearStr) {
        if (!isValidInteger(yearStr)) return false;
        int year = Integer.parseInt(yearStr.trim());
        int currentYear = LocalDate.now().getYear();
        return year >= MIN_YEAR && year <= currentYear;
    }

    public static boolean isValidRegistration(String reg) {
        if (isNullOrEmpty(reg)) return false;
        String normalized = reg.trim().toUpperCase();
        return normalized.matches("^[A-Z0-9]{2,10}$");
    }

    public static boolean isPositiveNumber(String numberStr) {
        if (!isValidDouble(numberStr)) return false;
        double number = Double.parseDouble(numberStr.trim());
        return number > 0;
    }

    public static boolean isNonNegativeNumber(String numberStr) {
        if (!isValidDouble(numberStr)) return false;
        double number = Double.parseDouble(numberStr.trim());
        return number >= 0;
    }

    public static boolean isValidEmail(String email) {
        if (isNullOrEmpty(email)) return false;
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email.matches(emailRegex) && email.contains("@");
    }

    public static boolean isValidUsername(String username) {
        if (isNullOrEmpty(username)) return false;
        return username.length() >= 3 && username.matches("^[a-zA-Z0-9_]+$");
    }

    public static boolean isValidVehicleType(String type) {
        if (isNullOrEmpty(type)) return false;
        String normalized = type.trim().toLowerCase();
        return normalized.equals("bus") || normalized.equals("tramvaj");
    }

    public static boolean isValidStationName(String station) {
        if (isNullOrEmpty(station)) return false;
        return station.length() >= 2 && station.matches("^[a-zA-ZčćšđžČĆŠĐŽ\\s-]+$");
    }
}