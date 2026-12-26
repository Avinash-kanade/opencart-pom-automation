package com.opencart.automation.pages.storefront;

import com.opencart.automation.pages.BasePage;
import com.opencart.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for OpenCart 4.x Customer Registration ({@code account/register.twig}).
 * Captures both server-side AJAX {@code .invalid-feedback} errors and HTML5 native validation messages.
 */
public class RegisterPage extends BasePage {

    private static final By REGISTER_FORM = By.id("form-register");
    private static final By FIRST_NAME_INPUT = By.id("input-firstname");
    private static final By LAST_NAME_INPUT = By.id("input-lastname");
    private static final By EMAIL_INPUT = By.id("input-email");
    private static final By PASSWORD_INPUT = By.id("input-password");
    private static final By PRIVACY_POLICY_CHECKBOX = By.cssSelector("#form-register input[name='agree']");
    private static final By CONTINUE_BUTTON = By.cssSelector("#form-register button[type='submit']");

    private static final By FIRST_NAME_ERROR = By.id("error-firstname");
    private static final By LAST_NAME_ERROR = By.id("error-lastname");
    private static final By EMAIL_ERROR = By.id("error-email");
    private static final By PASSWORD_ERROR = By.id("error-password");
    private static final By WARNING_ALERT = By.cssSelector("#alert .alert-danger");

    public RegisterPage(WebDriver driver) {
        super(driver);
        waitVisible(REGISTER_FORM);
    }

    public RegisterPage fillForm(String firstName, String lastName, String email, String password, boolean acceptPrivacyPolicy) {
        clearAndType(FIRST_NAME_INPUT, firstName);
        clearAndType(LAST_NAME_INPUT, lastName);
        clearAndType(EMAIL_INPUT, email);
        clearAndType(PASSWORD_INPUT, password);

        if (isDisplayed(PRIVACY_POLICY_CHECKBOX)) {
            boolean checked = waitVisible(PRIVACY_POLICY_CHECKBOX).isSelected();
            if (checked != acceptPrivacyPolicy) {
                click(PRIVACY_POLICY_CHECKBOX);
            }
        }
        return this;
    }

    public RegisterPage submit() {
        click(CONTINUE_BUTTON);
        // Wait briefly for either an inline server validation message or a warning toast to appear.
        WaitUtils.shortWait(driver).until(d ->
                hasVisibleError(FIRST_NAME_ERROR)
                        || hasVisibleError(LAST_NAME_ERROR)
                        || hasVisibleError(EMAIL_ERROR)
                        || hasVisibleError(PASSWORD_ERROR)
                        || hasVisibleError(WARNING_ALERT)
                        || !getNativeValidationMessage(EMAIL_INPUT).isEmpty());
        return this;
    }

    public String getFirstNameError() {
        return readError(FIRST_NAME_ERROR);
    }

    public String getLastNameError() {
        return readError(LAST_NAME_ERROR);
    }

    public String getEmailError() {
        String serverError = readError(EMAIL_ERROR);
        if (!serverError.isEmpty()) {
            return serverError;
        }
        return getNativeValidationMessage(EMAIL_INPUT);
    }

    public String getPasswordError() {
        return readError(PASSWORD_ERROR);
    }

    public String getWarningAlert() {
        return readError(WARNING_ALERT);
    }

    public boolean hasAnyValidationError() {
        return !getFirstNameError().isEmpty()
                || !getLastNameError().isEmpty()
                || !getEmailError().isEmpty()
                || !getPasswordError().isEmpty()
                || !getWarningAlert().isEmpty();
    }

    private boolean hasVisibleError(By locator) {
        return driver.findElements(locator).stream()
                .anyMatch(el -> el.isDisplayed() && !el.getText().trim().isEmpty());
    }

    private String readError(By locator) {
        return driver.findElements(locator).stream()
                .filter(el -> el.isDisplayed() && !el.getText().trim().isEmpty())
                .map(el -> el.getText().trim())
                .findFirst()
                .orElse("");
    }

    private String getNativeValidationMessage(By inputLocator) {
        String message = waitVisible(inputLocator).getAttribute("validationMessage");
        return message == null ? "" : message.trim();
    }
}
