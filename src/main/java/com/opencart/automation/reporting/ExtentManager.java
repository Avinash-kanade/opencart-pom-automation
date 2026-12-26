package com.opencart.automation.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.opencart.automation.config.ConfigManager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Thread-safe singleton factory for {@link ExtentReports}.
 */
public final class ExtentManager {

    private static volatile ExtentReports extent;

    private ExtentManager() {
    }

    public static ExtentReports getInstance() {
        if (extent == null) {
            synchronized (ExtentManager.class) {
                if (extent == null) {
                    extent = createInstance();
                }
            }
        }
        return extent;
    }

    private static ExtentReports createInstance() {
        Path reportDir = Paths.get(ConfigManager.extentReportDir());
        try {
            Files.createDirectories(reportDir);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to create report directory: " + reportDir, e);
        }
        Path reportPath = reportDir.resolve(ConfigManager.extentReportFile());

        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath.toString());
        spark.config().setTheme(Theme.STANDARD);
        spark.config().setDocumentTitle(ConfigManager.extentReportTitle());
        spark.config().setReportName(ConfigManager.extentReportName());
        spark.config().setEncoding("UTF-8");
        spark.config().setTimelineEnabled(true);

        ExtentReports reports = new ExtentReports();
        reports.attachReporter(spark);
        reports.setSystemInfo("Application", "OpenCart 4.x Demo");
        reports.setSystemInfo("Demo Landing URL", ConfigManager.demoLandingUrl());
        reports.setSystemInfo("Store Front URL", ConfigManager.storefrontUrl());
        reports.setSystemInfo("Admin URL", ConfigManager.adminUrl());
        reports.setSystemInfo("Browser", ConfigManager.browser());
        reports.setSystemInfo("Headless", String.valueOf(ConfigManager.headless()));
        reports.setSystemInfo("Java Version", System.getProperty("java.version"));
        reports.setSystemInfo("OS", System.getProperty("os.name"));
        return reports;
    }

    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}
