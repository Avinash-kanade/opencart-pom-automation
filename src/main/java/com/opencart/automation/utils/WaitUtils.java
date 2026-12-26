package com.opencart.automation.utils;

import com.opencart.automation.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Explicit-wait utilities backed by {@link WebDriverWait}. Contains zero {@code Thread.sleep} calls.
 */
public final class WaitUtils {

    private WaitUtils() {
    }

    public static WebDriverWait defaultWait(WebDriver driver) {
        return waitFor(driver, ConfigManager.explicitWaitSeconds());
    }

    public static WebDriverWait shortWait(WebDriver driver) {
        return waitFor(driver, ConfigManager.shortWaitSeconds());
    }

    public static WebDriverWait waitFor(WebDriver driver, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
    }

    public static WebElement visible(WebDriver driver, By locator) {
        return defaultWait(driver).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement visible(WebDriver driver, By locator, int timeoutSeconds) {
        return waitFor(driver, timeoutSeconds).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static List<WebElement> allVisible(WebDriver driver, By locator) {
        return defaultWait(driver).until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    public static WebElement clickable(WebDriver driver, By locator) {
        return defaultWait(driver).until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static WebElement present(WebDriver driver, By locator) {
        return defaultWait(driver).until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public static boolean invisible(WebDriver driver, By locator) {
        return defaultWait(driver).until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public static void documentReady(WebDriver driver) {
        defaultWait(driver).until(d ->
                "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    public static void urlContains(WebDriver driver, String fragment) {
        defaultWait(driver).until(ExpectedConditions.urlContains(fragment));
    }

    public static void stalenessOf(WebDriver driver, WebElement element) {
        defaultWait(driver).until(ExpectedConditions.stalenessOf(element));
    }

    public static void textChanges(WebDriver driver, By locator, String previousText) {
        defaultWait(driver).until(d -> {
            try {
                String current = d.findElement(locator).getText().trim();
                return !Objects.equals(current, previousText.trim());
            } catch (StaleElementReferenceException e) {
                return false;
            }
        });
    }

    public static void textContains(WebDriver driver, By locator, String expectedSubstring) {
        defaultWait(driver).until(d -> {
            try {
                return d.findElement(locator).getText().contains(expectedSubstring);
            } catch (StaleElementReferenceException e) {
                return false;
            }
        });
    }

    public static void waitForNewWindow(WebDriver driver, Set<String> existingHandles) {
        defaultWait(driver).until(d -> d.getWindowHandles().size() > existingHandles.size());
    }

    public static boolean isPresentQuickly(WebDriver driver, By locator) {
        try {
            shortWait(driver).until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public static <T> T retryingStale(Supplier<T> action, int maxAttempts) {
        int attempt = 0;
        while (true) {
            try {
                return action.get();
            } catch (StaleElementReferenceException e) {
                attempt++;
                if (attempt >= maxAttempts) {
                    throw e;
                }
            }
        }
    }
}
