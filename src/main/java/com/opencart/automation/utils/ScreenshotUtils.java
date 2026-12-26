package com.opencart.automation.utils;

import com.opencart.automation.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Captures screenshots both to disk (under {@code target/extent-reports/screenshots}) and as Base64.
 */
public final class ScreenshotUtils {

    private static final Logger LOG = LogManager.getLogger(ScreenshotUtils.class);
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtils() {
    }

    public static String captureBase64(WebDriver driver) {
        if (!(driver instanceof TakesScreenshot ts)) {
            return null;
        }
        try {
            return ts.getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            LOG.warn("Unable to capture Base64 screenshot: {}", e.getMessage());
            return null;
        }
    }

    public static Path captureToFile(WebDriver driver, String testName) {
        if (!(driver instanceof TakesScreenshot ts)) {
            return null;
        }
        String sanitized = testName.replaceAll("[^a-zA-Z0-9._-]", "_");
        String fileName = sanitized + "_" + LocalDateTime.now().format(TS_FORMAT) + ".png";
        Path screenshotsDir = Paths.get(ConfigManager.extentReportDir(), "screenshots");
        Path destination = screenshotsDir.resolve(fileName);
        try {
            Files.createDirectories(screenshotsDir);
            byte[] bytes = ts.getScreenshotAs(OutputType.BYTES);
            Files.write(destination, bytes);
            LOG.info("Saved screenshot to {}", destination.toAbsolutePath());
            return destination;
        } catch (IOException | RuntimeException e) {
            LOG.warn("Unable to save screenshot for {}: {}", testName, e.getMessage());
            return null;
        }
    }
}
