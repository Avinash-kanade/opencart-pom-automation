package com.opencart.automation.tests.storefront;

import com.opencart.automation.base.BaseTest;
import com.opencart.automation.dataproviders.TestDataProviders;
import com.opencart.automation.pages.storefront.HomePage;
import com.opencart.automation.pages.storefront.RegisterPage;
import org.testng.annotations.Test;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Module 1 - Store Front: Registration Form Validation Errors.
 */
public class RegistrationValidationTest extends BaseTest {

    @Test(
            dataProvider = "invalidRegistrations",
            dataProviderClass = TestDataProviders.class,
            description = "Verify validation errors when submitting empty or invalid registration fields"
    )
    public void verifyRegistrationFormValidationErrors(
            String scenario,
            String firstName,
            String lastName,
            String email,
            String password,
            boolean acceptPrivacyPolicy,
            String expectedErrorField
    ) {
        HomePage homePage = openStoreFront();

        step("Navigate to Account Register page for scenario: " + scenario);
        RegisterPage registerPage = homePage.goToRegister();

        step("Fill registration form and submit invalid data");
        registerPage.fillForm(firstName, lastName, email, password, acceptPrivacyPolicy).submit();

        step("Assert expected validation feedback for field: " + expectedErrorField);
        switch (expectedErrorField) {
            case "email" -> assertFalse(registerPage.getEmailError().isEmpty(),
                    "Expected email validation error for scenario: " + scenario);
            case "password" -> assertFalse(registerPage.getPasswordError().isEmpty(),
                    "Expected password validation error for scenario: " + scenario);
            case "warning" -> assertFalse(registerPage.getWarningAlert().isEmpty(),
                    "Expected privacy policy warning alert for scenario: " + scenario);
            default -> assertTrue(registerPage.hasAnyValidationError(),
                    "Expected validation errors on empty submission for scenario: " + scenario);
        }

        pass("Validation error properly surfaced for scenario '" + scenario + "'.");
    }
}
