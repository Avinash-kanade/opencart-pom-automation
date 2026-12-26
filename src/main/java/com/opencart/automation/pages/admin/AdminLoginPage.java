package com.opencart.automation.pages.admin;

import com.opencart.automation.config.ConfigManager;
import com.opencart.automation.pages.BasePage;
import com.opencart.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for the OpenCart 4.x Administration Login page ({@code admin/view/template/common/login.twig}).
 */
public class AdminLoginPage extends BasePage {

    private static final By LOGIN_FORM = By.id("form-login");
    private static final By USERNAME_INPUT = By.id("input-username");
    private static final By PASSWORD_INPUT = By.id("input-password");
    private static final By LOGIN_BUTTON = By.cssSelector("#form-login button[type='submit']");
    private static final By WARNING_ALERT = By.cssSelector("#form-login .alert-danger, #alert .alert-danger");

    public AdminLoginPage(WebDriver driver) {
        super(driver);
    }

    public AdminLoginPage openDirect() {
        driver.get(ConfigManager.adminUrl());
        WaitUtils.documentReady(driver);
        assertNoBotChallenge();
        waitVisible(LOGIN_FORM);
        return this;
    }

    public boolean isDisplayed() {
        return isDisplayed(LOGIN_FORM);
    }

    public AdminLoginPage enterCredentials(String username, String password) {
        waitVisible(LOGIN_FORM);
        clearAndType(USERNAME_INPUT, username);
        clearAndType(PASSWORD_INPUT, password);
        return this;
    }

    public AdminDashboardPage loginAsValidAdmin(String username, String password) {
        enterCredentials(username, password);
        click(LOGIN_BUTTON);
        WaitUtils.urlContains(driver, "route=common/dashboard");
        WaitUtils.documentReady(driver);
        return new AdminDashboardPage(driver);
    }

    public AdminLoginPage attemptInvalidLogin(String username, String password) {
        enterCredentials(username, password);
        click(LOGIN_BUTTON);
        WaitUtils.visible(driver, WARNING_ALERT);
        return this;
    }

    public String getWarningAlertText() {
        return getText(WARNING_ALERT);
    }
}
