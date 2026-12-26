package com.opencart.automation.listeners;

import com.opencart.automation.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;
import org.testng.SkipException;

/**
 * Retries transient test failures (e.g., public OpenCart demo hourly database resets).
 * Skips retrying {@link SkipException} (including bot-challenge skips).
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger LOG = LogManager.getLogger(RetryAnalyzer.class);
    private int retryCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        int maxRetries = ConfigManager.maxRetryCount();
        Throwable throwable = result.getThrowable();
        if (throwable instanceof SkipException) {
            return false;
        }
        if (retryCount < maxRetries) {
            retryCount++;
            LOG.warn("Retrying test '{}' (attempt {}/{}) after failure: {}",
                    result.getMethod().getMethodName(),
                    retryCount,
                    maxRetries,
                    throwable != null ? throwable.getMessage() : "unknown");
            return true;
        }
        return false;
    }
}
