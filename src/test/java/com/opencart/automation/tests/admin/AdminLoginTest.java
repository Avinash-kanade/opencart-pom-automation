package com.opencart.automation.tests.admin;

import com.opencart.automation.base.BaseTest;
import com.opencart.automation.config.ConfigManager;
import com.opencart.automation.dataproviders.TestDataProviders;
import com.opencart.automation.pages.admin.AdminDashboardPage;
import com.opencart.automation.pages.admin.AdminLoginPage;
import org.testng.annotations.Test;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Module 2 - Administration Panel: Valid Login KPI Verification & Negative Login Tests.
 */
public class AdminLoginTest extends BaseTest {

    @Test(description = "Log in with demo/demo credentials and assert Total Orders, Total Sales, and Total Customers KPI tiles are visible")
    public void verifyValidAdminLoginAndDashboardKpis() {
        AdminLoginPage loginPage = openAdminLogin();

        step("Log into Administration panel as '" + ConfigManager.adminUsername() + "'");
        AdminDashboardPage dashboard = loginPage.loginAsValidAdmin(
                ConfigManager.adminUsername(),
                ConfigManager.adminPassword()
        );

        step("Assert Dashboard heading and KPI widgets are visible with non-empty values");
        assertTrue(dashboard.getHeading().contains("Dashboard"),
                "Expected Dashboard heading, got: " + dashboard.getHeading());

        for (String kpi : new String[]{"Total Orders", "Total Sales", "Total Customers"}) {
            assertTrue(dashboard.isKpiTileVisible(kpi),
                    "Expected KPI tile '" + kpi + "' to be visible. Found tiles: " + dashboard.getAllKpiHeadings());
            String value = dashboard.getKpiTileValue(kpi);
            assertFalse(value.isBlank(), "KPI tile '" + kpi + "' value should not be blank");
            step("KPI '" + kpi + "' = " + value);
        }

        pass("Admin login succeeded and all required Dashboard KPI widgets are visible.");
    }

    @Test(
            dataProvider = "invalidAdminCredentials",
            dataProviderClass = TestDataProviders.class,
            description = "Attempt admin login with invalid credentials and assert warning alert message"
    )
    public void verifyInvalidAdminLoginShowsWarningAlert(String scenario, String username, String password) {
        AdminLoginPage loginPage = openAdminLogin();

        step("Attempt invalid login (" + scenario + ") with username='" + username + "'");
        loginPage.attemptInvalidLogin(username, password);

        String warning = loginPage.getWarningAlertText();
        assertFalse(warning.isBlank(), "Expected warning alert text for scenario: " + scenario);
        assertTrue(warning.toLowerCase().contains("no match"),
                "Expected 'No match' warning alert, got: " + warning);

        pass("Negative login scenario '" + scenario + "' displayed warning alert: " + warning);
    }
}
