package org.javniprijevoz.jpjfx.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility klasa za rad s datumima i vremenima
 */
public class DateUtils {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm:ss");
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm");

    private DateUtils() {
        // Privatni konstruktor
    }

    public static String formatDate(LocalDate date) {
        if (date == null) return "";
        return date.format(DATE_FORMATTER);
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.format(DATE_TIME_FORMATTER);
    }

    public static String formatTime(LocalTime time) {
        if (time == null) return "";
        return time.format(TIME_FORMATTER);
    }

    public static LocalDate parseDate(String dateStr) {
        if (ValidationUtils.isNullOrEmpty(dateStr)) return null;
        try {
            return LocalDate.parse(dateStr, DATE_FORMATTER);
        } catch (Exception e) {
            try {
                return LocalDate.parse(dateStr);
            } catch (Exception e2) {
                return null;
            }
        }
    }

    public static LocalTime parseTime(String timeStr) {
        if (ValidationUtils.isNullOrEmpty(timeStr)) return null;
        try {
            return LocalTime.parse(timeStr, TIME_FORMATTER);
        } catch (Exception e) {
            try {
                return LocalTime.parse(timeStr);
            } catch (Exception e2) {
                return null;
            }
        }
    }

    public static boolean isFutureDate(LocalDate date) {
        if (date == null) return false;
        return date.isAfter(LocalDate.now());
    }

    public static boolean isPastDate(LocalDate date) {
        if (date == null) return false;
        return date.isBefore(LocalDate.now());
    }

    public static boolean isNightTime(String timeStr) {
        if (ValidationUtils.isNullOrEmpty(timeStr)) return false;
        try {
            LocalTime time = parseTime(timeStr);
            if (time == null) return false;

            return (time.isAfter(LocalTime.of(23, 29)) && time.isBefore(LocalTime.of(23, 59))) ||
                    (time.isAfter(LocalTime.of(0, 0)) && time.isBefore(LocalTime.of(5, 30)));
        } catch (Exception e) {
            return false;
        }
    }

    public static int getCurrentYear() {
        return LocalDate.now().getYear();
    }

    public static LocalDate getToday() {
        return LocalDate.now();
    }
}