package com.opencart.automation.driver;

import java.util.Locale;

/**
 * Supported browsers for cross-browser execution.
 */
public enum BrowserType {
    CHROME,
    FIREFOX,
    EDGE;

    public static BrowserType from(String value) {
        if (value == null || value.isBlank()) {
            return CHROME;
        }
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "chrome", "google-chrome" -> CHROME;
            case "firefox", "ff" -> FIREFOX;
            case "edge", "msedge" -> EDGE;
            default -> throw new IllegalArgumentException(
                    "Unsupported browser: '" + value + "'. Expected one of: chrome, firefox, edge.");
        };
    }
}
