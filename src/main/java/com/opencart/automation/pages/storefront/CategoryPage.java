package com.opencart.automation.pages.storefront;

import com.opencart.automation.pages.BasePage;
import com.opencart.automation.utils.PriceUtils;
import com.opencart.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.math.BigDecimal;
import java.util.List;

/**
 * Page Object for OpenCart 4.x category listing ({@code product/category.twig}).
 */
public class CategoryPage extends BasePage {

    private static final By CATEGORY_HEADING = By.cssSelector("#product-category h2");
    private static final By SORT_SELECT = By.id("input-sort");
    private static final By PRODUCT_LIST = By.id("product-list");
    private static final By PRODUCT_CARDS = By.cssSelector("#product-list .product-thumb");
    private static final By PRODUCT_PRICES = By.cssSelector("#product-list .product-thumb .price .price-new");

    private final HeaderComponent header;

    public CategoryPage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
        waitVisible(CATEGORY_HEADING);
    }

    public HeaderComponent header() {
        return header;
    }

    public String getHeading() {
        return getText(CATEGORY_HEADING);
    }

    public CategoryPage sortBy(String visibleText) {
        WebElement oldProductList = waitVisible(PRODUCT_LIST);
        selectByVisibleText(SORT_SELECT, visibleText);
        WaitUtils.stalenessOf(driver, oldProductList);
        WaitUtils.documentReady(driver);
        waitVisible(PRODUCT_CARDS);
        return this;
    }

    public List<String> getRawPrices() {
        return waitAllVisible(PRODUCT_PRICES).stream()
                .map(el -> el.getText().trim())
                .toList();
    }

    public List<BigDecimal> getNumericPrices() {
        return getRawPrices().stream()
                .map(PriceUtils::parseAmount)
                .toList();
    }
}
