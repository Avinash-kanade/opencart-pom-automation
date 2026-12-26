package com.opencart.automation.pages;

import com.opencart.automation.config.ConfigManager;
import com.opencart.automation.exceptions.BotChallengeDetectedException;
import com.opencart.automation.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.Select;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Base Page Object providing resilient explicit-wait interactions, scrolling, hover,
 * window switching, and passive bot-challenge detection (zero {@code Thread.sleep}).
 */
public abstract class BasePage {

    protected final Logger log = LogManager.getLogger(getClass());
    protected final WebDriver driver;

    private static final By BOT_CHALLENGE_MARKERS = By.cssSelector(
            "#challenge-running, #cf-challenge-running, #challenge-form, iframe[src*='challenges.cloudflare.com'], "
                    + "iframe[src*='hcaptcha.com'], iframe[src*='recaptcha']");

    protected BasePage(WebDriver driver) {
        this.driver = driver;
    }

    protected WebElement waitVisible(By locator) {
        return WaitUtils.visible(driver, locator);
    }

    protected List<WebElement> waitAllVisible(By locator) {
        return WaitUtils.allVisible(driver, locator);
    }

    protected WebElement waitClickable(By locator) {
        return WaitUtils.clickable(driver, locator);
    }

    protected void click(By locator) {
        WaitUtils.retryingStale(() -> {
            WebElement element = waitClickable(locator);
            scrollIntoView(element);
            element.click();
            return null;
        }, 2);
    }

    protected void type(By locator, String value) {
        WaitUtils.retryingStale(() -> {
            WebElement element = waitVisible(locator);
            scrollIntoView(element);
            element.clear();
            element.sendKeys(value);
            return null;
        }, 2);
    }

    protected void clearAndType(By locator, String value) {
        WaitUtils.retryingStale(() -> {
            WebElement element = waitVisible(locator);
            scrollIntoView(element);
            element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
            if (!element.getAttribute("value").isEmpty()) {
                element.clear();
            }
            element.sendKeys(value);
            return null;
        }, 2);
    }

    protected String getText(By locator) {
        return WaitUtils.retryingStale(() -> waitVisible(locator).getText().trim(), 2);
    }

    protected String getAttribute(By locator, String attributeName) {
        return WaitUtils.retryingStale(() -> waitVisible(locator).getAttribute(attributeName), 2);
    }

    protected boolean isDisplayed(By locator) {
        return WaitUtils.isPresentQuickly(driver, locator);
    }

    protected void hover(By locator) {
        WebElement element = waitVisible(locator);
        scrollIntoView(element);
        new Actions(driver).moveToElement(element).perform();
    }

    protected void selectByVisibleText(By locator, String visibleText) {
        WebElement element = waitVisible(locator);
        new Select(element).selectByVisibleText(visibleText);
    }

    protected void scrollIntoView(WebElement element) {
        try {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", element);
        } catch (StaleElementReferenceException ignored) {
            // Caller retry handles staleness.
        }
    }

    protected void switchToNewlyOpenedWindow(Set<String> existingHandles) {
        WaitUtils.waitForNewWindow(driver, existingHandles);
        for (String handle : driver.getWindowHandles()) {
            if (!existingHandles.contains(handle)) {
                driver.switchTo().window(handle);
                break;
            }
        }
        WaitUtils.documentReady(driver);
    }

    public String getTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Passively detects human/bot-verification challenges (e.g., Cloudflare Turnstile or CAPTCHA).
     * Never attempts to solve, wait out, or bypass the challenge.
     */
    public void assertNoBotChallenge() {
        if (!ConfigManager.botCheckFailFast()) {
            return;
        }
        String title = driver.getTitle() == null ? "" : driver.getTitle().toLowerCase(Locale.ROOT);
        boolean titleIndicatesChallenge = title.contains("just a moment")
                || title.contains("attention required")
                || title.contains("verify you are human")
                || title.contains("checking your browser")
                || title.contains("security check");

        boolean markerPresent = !driver.findElements(BOT_CHALLENGE_MARKERS).isEmpty();
        if (titleIndicatesChallenge || markerPresent) {
            String message = "Bot/human-verification challenge detected at '" + driver.getCurrentUrl()
                    + "' (title='" + driver.getTitle() + "'). Halting cleanly without attempting to bypass. "
                    + "Run against a self-hosted OpenCart 4.x instance using -Dentry.viaDemoLanding=false "
                    + "-Dstorefront.url=... -Dadmin.url=... or verify manually in a headed browser.";
            log.warn(message);
            throw new BotChallengeDetectedException(message);
        }
    }
}
