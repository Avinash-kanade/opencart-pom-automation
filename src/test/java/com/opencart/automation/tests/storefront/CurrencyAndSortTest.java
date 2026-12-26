package com.opencart.automation.tests.storefront;

import com.opencart.automation.base.BaseTest;
import com.opencart.automation.dataproviders.TestDataProviders;
import com.opencart.automation.pages.storefront.CategoryPage;
import com.opencart.automation.pages.storefront.HomePage;
import com.opencart.automation.utils.PriceUtils;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Module 1 - Store Front: Currency Switching & Category Sorting.
 */
public class CurrencyAndSortTest extends BaseTest {

    @Test(
            dataProvider = "currencies",
            dataProviderClass = TestDataProviders.class,
            description = "Switch currency (EUR/GBP/USD) and verify displayed symbols and recalculated prices"
    )
    public void verifyCurrencySwitchUpdatesSymbolsAndPrices(String currencyCode, String expectedSymbol) {
        HomePage homePage = openStoreFront();

        step("Capture baseline USD featured product prices");
        homePage.switchCurrency("USD");
        List<BigDecimal> usdPrices = homePage.getFeaturedProductPrices().stream()
                .map(PriceUtils::parseAmount)
                .toList();
        assertFalse(usdPrices.isEmpty(), "Expected featured products to display prices");

        step("Switch currency to " + currencyCode);
        homePage.switchCurrency(currencyCode);
        assertEquals(homePage.header().getActiveCurrencySymbol(), expectedSymbol,
                "Active currency symbol in header should be " + expectedSymbol);

        List<String> updatedRawPrices = homePage.getFeaturedProductPrices();
        assertFalse(updatedRawPrices.isEmpty(), "Updated featured prices should not be empty");
        for (String rawPrice : updatedRawPrices) {
            assertEquals(PriceUtils.extractCurrencySymbol(rawPrice), expectedSymbol,
                    "Expected currency symbol '" + expectedSymbol + "' in price: " + rawPrice);
        }

        if (!"USD".equalsIgnoreCase(currencyCode)) {
            List<BigDecimal> convertedPrices = updatedRawPrices.stream()
                    .map(PriceUtils::parseAmount)
                    .toList();
            assertEquals(convertedPrices.size(), usdPrices.size(), "Featured product count changed after currency switch");
            boolean anyRecalculated = false;
            for (int i = 0; i < usdPrices.size(); i++) {
                if (convertedPrices.get(i).compareTo(usdPrices.get(i)) != 0) {
                    anyRecalculated = true;
                    break;
                }
            }
            assertTrue(anyRecalculated,
                    "Expected prices to recalculate from USD " + usdPrices + " to " + currencyCode + " " + convertedPrices);
        }

        pass("Currency switched to " + currencyCode + " (" + expectedSymbol + ") with prices verified: " + updatedRawPrices);
    }

    @Test(description = "Sort Desktops category listing by Price (Low > High) and verify ascending order")
    public void verifyCategorySortByPriceLowToHigh() {
        HomePage homePage = openStoreFront();

        step("Navigate to Desktops category listing");
        CategoryPage categoryPage = homePage.openCategory("Desktops");

        step("Sort category products by 'Price (Low > High)'");
        categoryPage.sortBy("Price (Low > High)");
        List<BigDecimal> sortedPrices = categoryPage.getNumericPrices();
        assertTrue(sortedPrices.size() >= 2,
                "Expected at least 2 products to verify sorting, got: " + sortedPrices);

        step("Verify prices are in non-decreasing ascending order");
        for (int i = 1; i < sortedPrices.size(); i++) {
            assertTrue(sortedPrices.get(i).compareTo(sortedPrices.get(i - 1)) >= 0,
                    "Prices are not sorted Low > High at index " + i + ": " + sortedPrices);
        }

        pass("Desktops category sorted ascending by price: " + sortedPrices);
    }
}
