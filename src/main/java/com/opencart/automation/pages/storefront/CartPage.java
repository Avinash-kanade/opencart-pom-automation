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
 * Page Object for OpenCart 4.x Shopping Cart ({@code checkout/cart.twig} + {@code checkout/cart_list.twig}).
 */
public class CartPage extends BasePage {

    private static final By CART_CONTAINER = By.id("checkout-cart");
    private static final By SHOPPING_CART_WRAPPER = By.id("shopping-cart");
    private static final By CART_ROWS = By.cssSelector("#shopping-cart table tbody tr");
    private static final By TOTALS_ROWS = By.cssSelector("#checkout-total tr");
    private static final By EMPTY_CART_MESSAGE = By.cssSelector("#content p");
    private static final By QUANTITY_INPUT = By.cssSelector("input[name='quantity']");
    private static final By UPDATE_BUTTON = By.cssSelector("button[formaction*='edit']");
    private static final By REMOVE_BUTTON = By.cssSelector("button[formaction*='remove']");

    private final HeaderComponent header;

    public CartPage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
        waitVisible(CART_CONTAINER);
    }

    public HeaderComponent header() {
        return header;
    }

    public int getLineItemCount() {
        return driver.findElements(CART_ROWS).size();
    }

    public List<String> getProductNames() {
        return driver.findElements(CART_ROWS).stream()
                .map(row -> row.findElement(By.cssSelector("td:nth-child(2) a")).getText().trim())
                .toList();
    }

    public int getQuantityForProduct(String productName) {
        WebElement row = findRowByProductName(productName);
        String value = row.findElement(QUANTITY_INPUT).getAttribute("value");
        return Integer.parseInt(value.trim());
    }

    public BigDecimal getUnitPriceForProduct(String productName) {
        WebElement row = findRowByProductName(productName);
        return PriceUtils.parseAmount(row.findElement(By.cssSelector("td:nth-child(5)")).getText());
    }

    public BigDecimal getLineTotalForProduct(String productName) {
        WebElement row = findRowByProductName(productName);
        return PriceUtils.parseAmount(row.findElement(By.cssSelector("td:nth-child(6)")).getText());
    }

    public BigDecimal getSubTotal() {
        for (WebElement row : waitAllVisible(TOTALS_ROWS)) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() >= 2 && cells.get(0).getText().toLowerCase().contains("sub-total")) {
                return PriceUtils.parseAmount(cells.get(cells.size() - 1).getText());
            }
        }
        throw new IllegalStateException("Sub-Total row not found in #checkout-total");
    }

    public CartPage updateQuantity(String productName, int newQuantity) {
        String previousBadge = header.getCartBadgeText();
        WebElement row = findRowByProductName(productName);
        WebElement previousTable = driver.findElement(By.cssSelector("#shopping-cart table"));

        WebElement qtyInput = row.findElement(QUANTITY_INPUT);
        qtyInput.clear();
        qtyInput.sendKeys(String.valueOf(newQuantity));
        row.findElement(UPDATE_BUTTON).click();

        WaitUtils.stalenessOf(driver, previousTable);
        header.waitForCartBadgeChange(previousBadge);
        waitVisible(SHOPPING_CART_WRAPPER);
        return this;
    }

    public CartPage removeProduct(String productName) {
        String previousBadge = header.getCartBadgeText();
        WebElement row = findRowByProductName(productName);
        WebElement previousTable = driver.findElement(By.cssSelector("#shopping-cart table"));

        row.findElement(REMOVE_BUTTON).click();

        WaitUtils.stalenessOf(driver, previousTable);
        header.waitForCartBadgeChange(previousBadge);
        return this;
    }

    public boolean isCartEmpty() {
        if (getLineItemCount() > 0) {
            return false;
        }
        return driver.findElements(EMPTY_CART_MESSAGE).stream()
                .map(el -> el.getText().trim().toLowerCase())
                .anyMatch(text -> text.contains("empty"));
    }

    private WebElement findRowByProductName(String productName) {
        for (WebElement row : waitAllVisible(CART_ROWS)) {
            String name = row.findElement(By.cssSelector("td:nth-child(2) a")).getText().trim();
            if (name.equalsIgnoreCase(productName)) {
                return row;
            }
        }
        throw new IllegalArgumentException("Product '" + productName + "' not found in cart: " + getProductNames());
    }
}
