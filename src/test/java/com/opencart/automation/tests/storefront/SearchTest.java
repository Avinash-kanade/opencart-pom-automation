package com.opencart.automation.tests.storefront;

import com.opencart.automation.base.BaseTest;
import com.opencart.automation.dataproviders.TestDataProviders;
import com.opencart.automation.pages.storefront.HomePage;
import com.opencart.automation.pages.storefront.SearchResultsPage;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Module 1 - Store Front: Search & Product Navigation.
 */
public class SearchTest extends BaseTest {

    @Test(
            dataProvider = "validSearchTerms",
            dataProviderClass = TestDataProviders.class,
            description = "Verify valid product searches return matching items"
    )
    public void verifyValidProductSearch(String searchTerm, String expectedNameFragment) {
        HomePage homePage = openStoreFront();

        step("Search for product term: " + searchTerm);
        SearchResultsPage resultsPage = homePage.searchFor(searchTerm);

        step("Verify search heading and matching product results");
        assertTrue(resultsPage.getHeading().toLowerCase().contains(searchTerm.toLowerCase()),
                "Search heading should include '" + searchTerm + "', got: " + resultsPage.getHeading());

        List<String> productNames = resultsPage.getProductNames();
        assertFalse(productNames.isEmpty(), "Expected at least one result for '" + searchTerm + "'");
        assertTrue(productNames.stream().anyMatch(name -> name.toLowerCase().contains(expectedNameFragment.toLowerCase())),
                "Expected results to contain '" + expectedNameFragment + "', actual: " + productNames);

        pass("Search for '" + searchTerm + "' returned " + productNames.size() + " product(s): " + productNames);
    }

    @Test(
            dataProvider = "invalidSearchTerms",
            dataProviderClass = TestDataProviders.class,
            description = "Verify invalid search terms show no-results message and zero product cards"
    )
    public void verifyInvalidSearchShowsNoResults(String invalidTerm) {
        HomePage homePage = openStoreFront();

        step("Search for non-matching term: " + invalidTerm);
        SearchResultsPage resultsPage = homePage.searchFor(invalidTerm);

        step("Verify zero products and empty-results message");
        assertEquals(resultsPage.getResultCount(), 0,
                "Expected zero product cards for invalid term '" + invalidTerm + "'");
        assertTrue(resultsPage.hasNoResultsMessage(),
                "Expected no-results message for '" + invalidTerm + "', got: " + resultsPage.getNoResultsMessage());

        pass("Invalid search term '" + invalidTerm + "' properly displayed no-results message.");
    }
}
