package com.opencart.automation.pages.storefront;

import com.opencart.automation.pages.BasePage;
import com.opencart.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object for OpenCart 4.x search results ({@code product/search.twig}).
 */
public class SearchResultsPage extends BasePage {

    private static final By SEARCH_HEADING = By.cssSelector("#product-search h1");
    private static final By PRODUCT_CARDS = By.cssSelector("#product-list .product-thumb");
    private static final By PRODUCT_TITLES = By.cssSelector("#product-list .product-thumb h4 a");
    private static final By PRODUCT_PRICES = By.cssSelector("#product-list .product-thumb .price .price-new");
    private static final By NO_RESULTS_PARAGRAPH = By.cssSelector("#content > p");
    private static final By SORT_SELECT = By.id("input-sort");

    private final HeaderComponent header;

    public SearchResultsPage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
        waitVisible(SEARCH_HEADING);
    }

    public HeaderComponent header() {
        return header;
    }

    public String getHeading() {
        return getText(SEARCH_HEADING);
    }

    public List<String> getProductNames() {
        if (driver.findElements(PRODUCT_TITLES).isEmpty()) {
            return List.of();
        }
        return driver.findElements(PRODUCT_TITLES).stream()
                .map(el -> el.getText().trim())
                .toList();
    }

    public List<String> getProductPrices() {
        if (driver.findElements(PRODUCT_PRICES).isEmpty()) {
            return List.of();
        }
        return driver.findElements(PRODUCT_PRICES).stream()
                .map(el -> el.getText().trim())
                .toList();
    }

    public int getResultCount() {
        return driver.findElements(PRODUCT_CARDS).size();
    }

    public boolean hasNoResultsMessage() {
        if (getResultCount() > 0) {
            return false;
        }
        return driver.findElements(NO_RESULTS_PARAGRAPH).stream()
                .map(el -> el.getText().trim().toLowerCase())
                .anyMatch(text -> text.contains("no product that matches"));
    }

    public String getNoResultsMessage() {
        return driver.findElements(NO_RESULTS_PARAGRAPH).stream()
                .map(el -> el.getText().trim())
                .filter(text -> text.toLowerCase().contains("no product"))
                .findFirst()
                .orElse("");
    }

    public SearchResultsPage sortBy(String visibleText) {
        WebElement oldList = waitVisible(By.id("product-list"));
        selectByVisibleText(SORT_SELECT, visibleText);
        WaitUtils.stalenessOf(driver, oldList);
        WaitUtils.documentReady(driver);
        waitVisible(PRODUCT_CARDS);
        return this;
    }

    public ProductPage openProductByName(String productName) {
        for (WebElement link : waitAllVisible(PRODUCT_TITLES)) {
            if (link.getText().trim().equalsIgnoreCase(productName)) {
                scrollIntoView(link);
                link.click();
                WaitUtils.documentReady(driver);
                return new ProductPage(driver);
            }
        }
        throw new IllegalArgumentException("Product '" + productName + "' not found in search results: " + getProductNames());
    }
}
