package com.opencart.automation.pages.storefront;

import com.opencart.automation.pages.BasePage;
import com.opencart.automation.utils.PriceUtils;
import com.opencart.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Shared OpenCart 4.x storefront header, currency switcher, search bar, mini-cart, and top menu.
 * Selectors verified against OpenCart 4.0.2.3 Twig templates ({@code common/header.twig},
 * {@code common/search.twig}, {@code common/currency.twig}, {@code common/cart.twig}, {@code common/menu.twig}).
 */
public class HeaderComponent extends BasePage {

    private static final By SEARCH_INPUT = By.cssSelector("#search input[name='search']");
    private static final By SEARCH_BUTTON = By.cssSelector("#search button");

    private static final By CURRENCY_FORM = By.id("form-currency");
    private static final By CURRENCY_TOGGLE = By.cssSelector("#form-currency a.dropdown-toggle");
    private static final By CURRENCY_SYMBOL = By.cssSelector("#form-currency a.dropdown-toggle strong");

    private static final By HEADER_CART_BUTTON = By.cssSelector("#header-cart button.dropdown-toggle");
    private static final By VIEW_CART_LINK = By.cssSelector("#header-cart a[href*='route=checkout/cart']");

    private static final By ACCOUNT_DROPDOWN = By.cssSelector("#top .dropdown a.dropdown-toggle[href*='route=account/account']");
    private static final By REGISTER_LINK = By.cssSelector("#top .dropdown-menu a[href*='route=account/register']");
    private static final By SHOPPING_CART_TOP_LINK = By.cssSelector("#top a[href*='route=checkout/cart']");

    public HeaderComponent(WebDriver driver) {
        super(driver);
    }

    public SearchResultsPage searchFor(String term) {
        clearAndType(SEARCH_INPUT, term);
        click(SEARCH_BUTTON);
        WaitUtils.documentReady(driver);
        return new SearchResultsPage(driver);
    }

    public SearchResultsPage searchForViaEnter(String term) {
        clearAndType(SEARCH_INPUT, term);
        waitVisible(SEARCH_INPUT).sendKeys(Keys.ENTER);
        WaitUtils.documentReady(driver);
        return new SearchResultsPage(driver);
    }

    public void switchCurrency(String currencyCode) {
        String code = currencyCode.toUpperCase();
        String expectedSymbol = PriceUtils.expectedSymbolForCode(code);
        WebElement existingForm = waitVisible(CURRENCY_FORM);

        click(CURRENCY_TOGGLE);
        By currencyOption = By.cssSelector("#form-currency ul.dropdown-menu a.dropdown-item[href='" + code + "']");
        click(currencyOption);

        WaitUtils.stalenessOf(driver, existingForm);
        WaitUtils.documentReady(driver);
        WaitUtils.textContains(driver, CURRENCY_SYMBOL, expectedSymbol);
    }

    public String getActiveCurrencySymbol() {
        return getText(CURRENCY_SYMBOL);
    }

    public String getCartBadgeText() {
        return getText(HEADER_CART_BUTTON);
    }

    public int getCartItemCount() {
        return PriceUtils.extractCartItemCount(getCartBadgeText());
    }

    public void waitForCartBadgeChange(String previousBadgeText) {
        WaitUtils.textChanges(driver, HEADER_CART_BUTTON, previousBadgeText);
    }

    public CartPage openCartFromMiniDropdown() {
        click(HEADER_CART_BUTTON);
        click(VIEW_CART_LINK);
        WaitUtils.documentReady(driver);
        return new CartPage(driver);
    }

    public CartPage openCartFromTopNav() {
        click(SHOPPING_CART_TOP_LINK);
        WaitUtils.documentReady(driver);
        return new CartPage(driver);
    }

    public RegisterPage navigateToRegister() {
        click(ACCOUNT_DROPDOWN);
        click(REGISTER_LINK);
        WaitUtils.documentReady(driver);
        return new RegisterPage(driver);
    }

    public CategoryPage openTopCategory(String categoryName) {
        By topCategory = By.xpath("//nav[@id='menu']//ul[contains(@class,'navbar-nav')]/li/a[normalize-space()='"
                + categoryName + "']");
        WebElement link = waitVisible(topCategory);
        String classes = link.getAttribute("class") == null ? "" : link.getAttribute("class");
        if (classes.contains("dropdown-toggle")) {
            link.click();
            By seeAllLink = By.xpath("//nav[@id='menu']//li[contains(@class,'dropdown')]"
                    + "[.//a[normalize-space()='" + categoryName + "']]//a[contains(@class,'see-all')]");
            click(seeAllLink);
        } else {
            link.click();
        }
        WaitUtils.documentReady(driver);
        return new CategoryPage(driver);
    }
}
