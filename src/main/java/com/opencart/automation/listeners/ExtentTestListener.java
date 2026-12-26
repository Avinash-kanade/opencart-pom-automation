package com.opencart.automation.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.opencart.automation.driver.DriverFactory;
import com.opencart.automation.reporting.ExtentManager;
import com.opencart.automation.reporting.ExtentTestManager;
import com.opencart.automation.utils.ScreenshotUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.nio.file.Path;
import java.util.Arrays;

/**
 * TestNG listener connecting test lifecycle events to ExtentReports, Log4j2, and failure screenshots.
 */
public class ExtentTestListener implements ITestListener, ISuiteListener {

    private static final Logger LOG = LogManager.getLogger(ExtentTestListener.class);

    @Override
    public void onStart(ISuite suite) {
        LOG.info("Starting suite: {}", suite.getName());
        ExtentManager.getInstance();
    }

    @Override
    public void onFinish(ISuite suite) {
        LOG.info("Finishing suite: {}", suite.getName());
        ExtentManager.flush();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String displayName = buildDisplayName(result);
        String description = result.getMethod().getDescription();
        ExtentTest test = ExtentTestManager.startTest(displayName, description != null ? description : "");
        test.assignCategory(result.getTestContext().getName());
        test.assignCategory(result.getTestClass().getRealClass().getSimpleName());
        LOG.info("TEST START: {}", displayName);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = ExtentTestManager.getTest();
        if (test != null) {
            test.log(Status.PASS, "Test passed successfully.");
        }
        LOG.info("TEST PASS: {}", buildDisplayName(result));
        ExtentTestManager.remove();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String displayName = buildDisplayName(result);
        Throwable error = result.getThrowable();
        LOG.error("TEST FAIL: {} - {}", displayName, error != null ? error.getMessage() : "unknown error");

        ExtentTest test = ExtentTestManager.getTest();
        if (test != null) {
            if (error != null) {
                test.fail(error);
            } else {
                test.fail("Test failed without exception details.");
            }
            attachScreenshot(test, displayName, "Failure Screenshot");
        }
        ExtentTestManager.remove();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String displayName = buildDisplayName(result);
        Throwable error = result.getThrowable();
        String reason = error != null ? error.getMessage() : "Skipped";
        LOG.warn("TEST SKIP: {} - {}", displayName, reason);

        ExtentTest test = ExtentTestManager.getTest();
        if (test != null) {
            test.log(Status.SKIP, reason);
            attachScreenshot(test, displayName + "_skip", "Screenshot at Skip");
        }
        ExtentTestManager.remove();
    }

    private void attachScreenshot(ExtentTest test, String name, String label) {
        if (!DriverFactory.hasDriver()) {
            return;
        }
        WebDriver driver = DriverFactory.getDriver();
        Path savedPath = ScreenshotUtils.captureToFile(driver, name);
        String base64 = ScreenshotUtils.captureBase64(driver);
        if (base64 != null) {
            test.info(label, MediaEntityBuilder.createScreenCaptureFromBase64String(base64, label).build());
        } else if (savedPath != null) {
            test.info(label + ": " + savedPath.toAbsolutePath());
        }
    }

    private String buildDisplayName(ITestResult result) {
        String method = result.getMethod().getMethodName();
        Object[] params = result.getParameters();
        if (params != null && params.length > 0) {
            return method + " " + Arrays.toString(params);
        }
        return method;
    }
}
