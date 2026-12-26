package com.opencart.automation.pages.storefront;

import com.opencart.automation.config.ConfigManager;
import com.opencart.automation.pages.BasePage;
import com.opencart.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object for the OpenCart 4.x Store Front Home Page.
 */
public class HomePage extends BasePage {

    private static final By LOGO = By.id("logo");
    private static final By FEATURED_CARDS = By.cssSelector("#content .product-thumb");
    private static final By FEATURED_PRICES = By.cssSelector("#content .product-thumb .price .price-new");

    private final HeaderComponent header;

    public HomePage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
    }

    public HomePage openDirect() {
        driver.get(ConfigManager.storefrontUrl());
        WaitUtils.documentReady(driver);
        assertNoBotChallenge();
        waitVisible(LOGO);
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(LOGO);
    }

    public HeaderComponent header() {
        return header;
    }

    public SearchResultsPage searchFor(String term) {
        return header.searchFor(term);
    }

    public HomePage switchCurrency(String currencyCode) {
        header.switchCurrency(currencyCode);
        return this;
    }

    public CategoryPage openCategory(String categoryName) {
        return header.openTopCategory(categoryName);
    }

    public RegisterPage goToRegister() {
        return header.navigateToRegister();
    }

    public List<String> getFeaturedProductPrices() {
        return waitAllVisible(FEATURED_PRICES).stream()
                .map(el -> el.getText().trim())
                .toList();
    }

    public ProductPage openFeaturedProduct(String productName) {
        for (WebElement card : waitAllVisible(FEATURED_CARDS)) {
            WebElement titleLink = card.findElement(By.cssSelector("h4 a"));
            if (titleLink.getText().trim().equalsIgnoreCase(productName)) {
                scrollIntoView(titleLink);
                titleLink.click();
                WaitUtils.documentReady(driver);
                return new ProductPage(driver);
            }
        }
        throw new IllegalArgumentException("Featured product not found on HomePage: " + productName);
    }
}
