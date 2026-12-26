package com.opencart.automation.utils;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility for parsing OpenCart currency symbols and price strings into {@link BigDecimal}.
 * Handles formats such as {@code $602.00}, {@code 1,204.00€}, {@code €472.33}, {@code £368.73},
 * and European comma-decimal values like {@code 1.204,00€}.
 */
public final class PriceUtils {

    private static final Pattern NUMBER_PATTERN = Pattern.compile("[0-9][0-9.,]*");

    private PriceUtils() {
    }

    public static BigDecimal parseAmount(String rawPrice) {
        if (rawPrice == null || rawPrice.isBlank()) {
            throw new IllegalArgumentException("Cannot parse blank price string");
        }
        String primaryLine = rawPrice.split("(?i)ex\\s*tax")[0].trim();
        Matcher matcher = NUMBER_PATTERN.matcher(primaryLine);
        if (!matcher.find()) {
            throw new IllegalArgumentException("No numeric value found in price string: " + rawPrice);
        }

        String numeric = matcher.group();
        int lastComma = numeric.lastIndexOf(',');
        int lastDot = numeric.lastIndexOf('.');

        if (lastComma > lastDot) {
            // European decimal comma format (e.g., 1.204,50)
            numeric = numeric.replace(".", "").replace(',', '.');
        } else {
            // Standard decimal dot format (e.g., 1,204.50)
            numeric = numeric.replace(",", "");
        }
        return new BigDecimal(numeric);
    }

    public static String extractCurrencySymbol(String rawPrice) {
        if (rawPrice == null) {
            return "";
        }
        if (rawPrice.contains("€")) {
            return "€";
        }
        if (rawPrice.contains("£")) {
            return "£";
        }
        if (rawPrice.contains("$")) {
            return "$";
        }
        return "";
    }

    public static String expectedSymbolForCode(String currencyCode) {
        return switch (currencyCode.toUpperCase()) {
            case "USD" -> "$";
            case "EUR" -> "€";
            case "GBP" -> "£";
            default -> throw new IllegalArgumentException("Unsupported currency code: " + currencyCode);
        };
    }

    public static int extractCartItemCount(String cartBadgeText) {
        if (cartBadgeText == null || cartBadgeText.isBlank()) {
            return 0;
        }
        Matcher matcher = Pattern.compile("(\\d+)\\s+item").matcher(cartBadgeText);
        if (!matcher.find()) {
            throw new IllegalArgumentException("Unable to parse item count from cart badge: " + cartBadgeText);
        }
        return Integer.parseInt(matcher.group(1));
    }
}
