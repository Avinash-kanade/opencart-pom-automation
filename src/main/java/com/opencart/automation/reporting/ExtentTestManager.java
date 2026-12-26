package com.opencart.automation.reporting;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Thread-local {@link ExtentTest} holder with convenience step-logging methods mirrored to Log4j2.
 */
public final class ExtentTestManager {

    private static final Logger LOG = LogManager.getLogger(ExtentTestManager.class);
    private static final ThreadLocal<ExtentTest> TEST_HOLDER = new ThreadLocal<>();

    private ExtentTestManager() {
    }

    public static ExtentTest startTest(String testName, String description) {
        ExtentTest test = ExtentManager.getInstance().createTest(testName, description);
        TEST_HOLDER.set(test);
        return test;
    }

    public static ExtentTest getTest() {
        return TEST_HOLDER.get();
    }

    public static void logStep(String message) {
        LOG.info("[STEP] {}", message);
        ExtentTest test = TEST_HOLDER.get();
        if (test != null) {
            test.log(Status.INFO, message);
        }
    }

    public static void logPass(String message) {
        LOG.info("[PASS] {}", message);
        ExtentTest test = TEST_HOLDER.get();
        if (test != null) {
            test.log(Status.PASS, message);
        }
    }

    public static void logWarning(String message) {
        LOG.warn("[WARN] {}", message);
        ExtentTest test = TEST_HOLDER.get();
        if (test != null) {
            test.log(Status.WARNING, message);
        }
    }

    public static void remove() {
        TEST_HOLDER.remove();
    }
}
