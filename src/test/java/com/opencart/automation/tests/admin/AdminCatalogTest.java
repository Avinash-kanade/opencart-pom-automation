package com.opencart.automation.tests.admin;

import com.opencart.automation.base.BaseTest;
import com.opencart.automation.config.ConfigManager;
import com.opencart.automation.dataproviders.TestDataProviders;
import com.opencart.automation.pages.admin.AdminDashboardPage;
import com.opencart.automation.pages.admin.AdminLoginPage;
import com.opencart.automation.pages.admin.AdminProductsPage;
import com.opencart.automation.pages.admin.AdminProductsPage.ProductRow;
import com.opencart.automation.utils.PriceUtils;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * Module 2 - Administration Panel: Read-Only Catalog -> Products Verification.
 */
public class AdminCatalogTest extends BaseTest {

    @Test(
            dataProvider = "adminCatalogProducts",
            dataProviderClass = TestDataProviders.class,
            description = "Navigate to Catalog -> Products, search for a product, and verify its status and price"
    )
    public void verifyCatalogProductStatusAndPrice(String productName, String expectedStatus) {
        AdminLoginPage loginPage = openAdminLogin();

        step("Log into Administration panel");
        AdminDashboardPage dashboard = loginPage.loginAsValidAdmin(
                ConfigManager.adminUsername(),
                ConfigManager.adminPassword()
        );

        step("Navigate to Catalog -> Products");
        AdminProductsPage productsPage = dashboard.navigateToProducts();
        assertTrue(productsPage.getHeading().contains("Products"),
                "Expected Products heading, got: " + productsPage.getHeading());

        step("Filter product catalog by name: " + productName);
        productsPage.filterByProductName(productName);

        Optional<ProductRow> match = productsPage.findProductByName(productName);
        assertTrue(match.isPresent(),
                "Expected product '" + productName + "' in filtered results, found: " + productsPage.getVisibleProducts());

        ProductRow row = match.get();
        assertEquals(row.status(), expectedStatus,
                "Unexpected status for product '" + productName + "'");
        BigDecimal price = PriceUtils.parseAmount(row.price());
        assertTrue(price.compareTo(BigDecimal.ZERO) > 0,
                "Expected positive price for '" + productName + "', got: " + row.price());

        pass("Verified catalog product " + row);
    }
}
