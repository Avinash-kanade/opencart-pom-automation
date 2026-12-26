package com.opencart.automation.driver;

import com.opencart.automation.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

/**
 * Thread-safe WebDriver factory supporting Chrome, Firefox, and Edge in headed or headless mode.
 * Uses Selenium Manager (built into Selenium 4.x) so driver binaries are resolved automatically.
 */
public final class DriverFactory {

    private static final Logger LOG = LogManager.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> DRIVER_HOLDER = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static WebDriver initDriver(String browserName, boolean headless) {
        BrowserType browserType = BrowserType.from(browserName);
        int width = ConfigManager.windowWidth();
        int height = ConfigManager.windowHeight();

        LOG.info("Initializing {} WebDriver (headless={}, viewport={}x{})", browserType, headless, width, height);

        WebDriver driver = switch (browserType) {
            case CHROME -> createChromeDriver(headless, width, height);
            case FIREFOX -> createFirefoxDriver(headless, width, height);
            case EDGE -> createEdgeDriver(headless, width, height);
        };

        // Never mix implicit waits with explicit WebDriverWait.
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigManager.pageLoadTimeoutSeconds()));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(ConfigManager.explicitWaitSeconds()));

        if (headless) {
            driver.manage().window().setSize(new Dimension(width, height));
        } else {
            driver.manage().window().maximize();
        }

        DRIVER_HOLDER.set(driver);
        return driver;
    }

    private static WebDriver createChromeDriver(boolean headless, int width, int height) {
        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.NORMAL);
        options.addArguments("--disable-notifications", "--disable-gpu", "--no-sandbox", "--disable-dev-shm-usage");
        if (headless) {
            options.addArguments("--headless=new", "--window-size=" + width + "," + height);
        }
        return new ChromeDriver(options);
    }

    private static WebDriver createFirefoxDriver(boolean headless, int width, int height) {
        FirefoxOptions options = new FirefoxOptions();
        options.setPageLoadStrategy(PageLoadStrategy.NORMAL);
        if (headless) {
            options.addArguments("-headless", "--width=" + width, "--height=" + height);
        }
        return new FirefoxDriver(options);
    }

    private static WebDriver createEdgeDriver(boolean headless, int width, int height) {
        EdgeOptions options = new EdgeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.NORMAL);
        options.addArguments("--disable-notifications", "--disable-gpu", "--no-sandbox", "--disable-dev-shm-usage");
        if (headless) {
            options.addArguments("--headless=new", "--window-size=" + width + "," + height);
        }
        return new EdgeDriver(options);
    }

    public static WebDriver getDriver() {
        return DRIVER_HOLDER.get();
    }

    public static boolean hasDriver() {
        return DRIVER_HOLDER.get() != null;
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER_HOLDER.get();
        if (driver != null) {
            try {
                LOG.info("Closing WebDriver session");
                driver.quit();
            } catch (Exception e) {
                LOG.warn("Error while quitting WebDriver: {}", e.getMessage());
            } finally {
                DRIVER_HOLDER.remove();
            }
        }
    }
}
