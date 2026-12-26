package com.opencart.automation.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;

/**
 * Centralized configuration loader.
 * Lookup precedence: JVM system property (-Dkey=val) -> environment variable (KEY_VAL) -> config.properties -> default.
 */
public final class ConfigManager {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = loadProperties();

    private ConfigManager() {
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream is = ConfigManager.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (is == null) {
                throw new IllegalStateException("Missing classpath resource: " + CONFIG_FILE);
            }
            props.load(is);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + CONFIG_FILE, e);
        }
        return props;
    }

    public static String get(String key, String defaultValue) {
        String sysVal = System.getProperty(key);
        if (sysVal != null && !sysVal.isBlank()) {
            return sysVal.trim();
        }
        String envKey = key.replace('.', '_').replace('-', '_').toUpperCase(Locale.ROOT);
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        String propVal = PROPERTIES.getProperty(key);
        if (propVal != null && !propVal.isBlank()) {
            return propVal.trim();
        }
        return defaultValue;
    }

    public static String getRequired(String key) {
        String value = get(key, "");
        if (value.isBlank()) {
            throw new IllegalStateException("Required configuration key is missing or empty: " + key);
        }
        return value;
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key, null);
        return value == null ? defaultValue : Boolean.parseBoolean(value);
    }

    public static int getInt(String key, int defaultValue) {
        String value = get(key, null);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Invalid integer for config key '" + key + "': " + value, e);
        }
    }

    public static String demoLandingUrl() {
        return getRequired("demo.landing.url");
    }

    public static String storefrontUrl() {
        return getRequired("storefront.url");
    }

    public static String adminUrl() {
        return getRequired("admin.url");
    }

    public static boolean entryViaDemoLanding() {
        return getBoolean("entry.viaDemoLanding", true);
    }

    public static String adminUsername() {
        return get("admin.username", "demo");
    }

    public static String adminPassword() {
        return get("admin.password", "demo");
    }

    public static String browser() {
        return get("browser", "chrome");
    }

    public static boolean headless() {
        return getBoolean("headless", true);
    }

    public static int windowWidth() {
        return getInt("window.width", 1440);
    }

    public static int windowHeight() {
        return getInt("window.height", 900);
    }

    public static int explicitWaitSeconds() {
        return getInt("wait.explicit.seconds", 15);
    }

    public static int shortWaitSeconds() {
        return getInt("wait.short.seconds", 4);
    }

    public static int pageLoadTimeoutSeconds() {
        return getInt("wait.pageLoad.seconds", 30);
    }

    public static int maxRetryCount() {
        return getInt("retry.maxCount", 1);
    }

    public static boolean botCheckFailFast() {
        return getBoolean("botCheck.failFast", true);
    }

    public static String extentReportDir() {
        return get("extent.report.dir", "target/extent-reports");
    }

    public static String extentReportFile() {
        return get("extent.report.file", "OpenCart-Automation-Report.html");
    }

    public static String extentReportTitle() {
        return get("extent.report.title", "OpenCart 4.x Automation Report");
    }

    public static String extentReportName() {
        return get("extent.report.name", "Store Front & Administration Suite");
    }
}
