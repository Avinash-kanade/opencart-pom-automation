package com.opencart.automation.base;

import com.opencart.automation.config.ConfigManager;
import com.opencart.automation.driver.DriverFactory;
import com.opencart.automation.pages.admin.AdminLoginPage;
import com.opencart.automation.pages.demo.DemoLandingPage;
import com.opencart.automation.pages.storefront.HomePage;
import com.opencart.automation.reporting.ExtentTestManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/**
 * Reusable TestNG base class managing WebDriver lifecycle, cross-browser & headless parameters,
 * ExtentReport step logging, and entry-point navigation (via the OpenCart Demo landing page or direct URL).
 */
public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(getClass());
    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    @Parameters({"browser", "headless"})
    public void setUp(@Optional String browserParam, @Optional String headlessParam) {
        String browser = (System.getProperty("browser") != null && !System.getProperty("browser").isBlank())
                ? System.getProperty("browser")
                : (browserParam != null && !browserParam.isBlank() ? browserParam : ConfigManager.browser());

        boolean headless = (System.getProperty("headless") != null && !System.getProperty("headless").isBlank())
                ? Boolean.parseBoolean(System.getProperty("headless"))
                : (headlessParam != null && !headlessParam.isBlank()
                        ? Boolean.parseBoolean(headlessParam)
                        : ConfigManager.headless());

        driver = DriverFactory.initDriver(browser, headless);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    protected void step(String message) {
        ExtentTestManager.logStep(message);
    }

    protected void pass(String message) {
        ExtentTestManager.logPass(message);
    }

    protected DemoLandingPage openDemoLandingPage() {
        step("Opening OpenCart Demonstration landing page: " + ConfigManager.demoLandingUrl());
        return new DemoLandingPage(driver).open();
    }

    protected HomePage openStoreFront() {
        if (ConfigManager.entryViaDemoLanding()) {
            step("Navigating to Store Front via OpenCart Demonstration page hover overlay");
            return openDemoLandingPage().openStoreFrontDemo();
        }
        step("Opening Store Front directly: " + ConfigManager.storefrontUrl());
        return new HomePage(driver).openDirect();
    }

    protected AdminLoginPage openAdminLogin() {
        if (ConfigManager.entryViaDemoLanding()) {
            step("Navigating to Administration Login via OpenCart Demonstration page hover overlay");
            return openDemoLandingPage().openAdministrationDemo();
        }
        step("Opening Administration Login directly: " + ConfigManager.adminUrl());
        return new AdminLoginPage(driver).openDirect();
    }
}
