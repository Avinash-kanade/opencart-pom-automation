package com.opencart.automation.dataproviders;

import org.testng.annotations.DataProvider;

/**
 * Self-contained TestNG {@link DataProvider} datasets for Store Front and Administration suites.
 */
public final class TestDataProviders {

    private TestDataProviders() {
    }

    @DataProvider(name = "validSearchTerms")
    public static Object[][] validSearchTerms() {
        return new Object[][]{
                {"MacBook", "MacBook"},
                {"iPhone", "iPhone"}
        };
    }

    @DataProvider(name = "invalidSearchTerms")
    public static Object[][] invalidSearchTerms() {
        return new Object[][]{
                {"zzznonexistentproduct99999"},
                {"!@#$%^&*()"}
        };
    }

    @DataProvider(name = "currencies")
    public static Object[][] currencies() {
        return new Object[][]{
                {"EUR", "€"},
                {"GBP", "£"},
                {"USD", "$"}
        };
    }

    @DataProvider(name = "invalidRegistrations")
    public static Object[][] invalidRegistrations() {
        return new Object[][]{
                // description, firstName, lastName, email, password, acceptPrivacy, expectedField
                {"All fields empty without privacy policy", "", "", "", "", false, "any"},
                {"Invalid email format", "Jane", "Doe", "not-an-email", "Pass1234!", true, "email"},
                {"Password too short", "Jane", "Doe", "jane.doe.qa@example.com", "12", true, "password"},
                {"Privacy policy unchecked", "Jane", "Doe", "jane.doe.qa@example.com", "Pass1234!", false, "warning"}
        };
    }

    @DataProvider(name = "invalidAdminCredentials")
    public static Object[][] invalidAdminCredentials() {
        return new Object[][]{
                {"Wrong password", "demo", "wrong_password_123"},
                {"Unknown user", "nonexistent_admin", "demo"},
                {"Empty credentials", "", ""}
        };
    }

    @DataProvider(name = "adminCatalogProducts")
    public static Object[][] adminCatalogProducts() {
        return new Object[][]{
                {"MacBook", "Enabled"},
                {"iPhone", "Enabled"}
        };
    }
}
