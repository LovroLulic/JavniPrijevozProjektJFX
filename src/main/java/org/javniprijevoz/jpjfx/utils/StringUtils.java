package org.javniprijevoz.jpjfx.utils;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utility klasa za rad s stringovima
 */
public class StringUtils {

    private static final NumberFormat CURRENCY_FORMAT =
            DecimalFormat.getCurrencyInstance(new Locale("hr", "HR"));
    private static final NumberFormat DECIMAL_FORMAT =
            new DecimalFormat("#,##0.00");

    static {
        CURRENCY_FORMAT.setCurrency(java.util.Currency.getInstance("EUR"));
    }

    private StringUtils() {
        // Privatni konstruktor
    }

    public static String capitalizeFirst(String text) {
        if (ValidationUtils.isNullOrEmpty(text)) return text;
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }

    public static String trimToEmpty(String text) {
        return text == null ? "" : text.trim();
    }

    public static String trimToNull(String text) {
        if (text == null) return null;
        String trimmed = text.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String formatPrice(double price) {
        return CURRENCY_FORMAT.format(price);
    }

    public static String formatPrice(java.math.BigDecimal price) {
        if (price == null) return "0,00 €";
        return CURRENCY_FORMAT.format(price);
    }

    public static String formatDistance(double distance) {
        return DECIMAL_FORMAT.format(distance) + " km";
    }

    public static String formatDistance(java.math.BigDecimal distance) {
        if (distance == null) return "0,00 km";
        return DECIMAL_FORMAT.format(distance) + " km";
    }

    public static String abbreviate(String text, int maxLength) {
        if (ValidationUtils.isNullOrEmpty(text)) return text;
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }

    public static boolean containsIgnoreCase(String text, String search) {
        if (text == null || search == null) return false;
        return text.toLowerCase().contains(search.toLowerCase());
    }

    public static String normalizeWhitespace(String text) {
        if (text == null) return null;
        return text.replaceAll("\\s+", " ").trim();
    }

    public static String maskPassword(String password) {
        if (password == null) return null;
        return "*".repeat(Math.min(password.length(), 10));
    }

    public static String formatVehicleInfo(String registration, String type, String color) {
        return String.format("%s (%s) - %s", registration, type, color);
    }

    public static String formatRouteInfo(String start, String end, String distance) {
        return String.format("%s → %s (%s)", start, end, distance);
    }
}