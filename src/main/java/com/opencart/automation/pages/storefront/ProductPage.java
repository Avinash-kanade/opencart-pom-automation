package com.opencart.automation.pages.storefront;

import com.opencart.automation.pages.BasePage;
import com.opencart.automation.utils.PriceUtils;
import com.opencart.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.math.BigDecimal;

/**
 * Page Object for OpenCart 4.x product details ({@code product/product.twig}).
 */
public class ProductPage extends BasePage {

    private static final By PRODUCT_TITLE = By.cssSelector("#product-info h1");
    private static final By PRICE_NEW = By.cssSelector("#product-info span.price-new");
    private static final By QUANTITY_INPUT = By.id("input-quantity");
    private static final By ADD_TO_CART_BUTTON = By.id("button-cart");
    private static final By SUCCESS_ALERT = By.cssSelector("#alert .alert-success");
    private static final By REQUIRED_OPTION_ERRORS = By.cssSelector("#form-product .invalid-feedback.d-block");

    private final HeaderComponent header;

    public ProductPage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
        waitVisible(PRODUCT_TITLE);
    }

    public HeaderComponent header() {
        return header;
    }

    public String getProductTitle() {
        return getText(PRODUCT_TITLE);
    }

    public String getRawPrice() {
        return getText(PRICE_NEW);
    }

    public BigDecimal getNumericPrice() {
        return PriceUtils.parseAmount(getRawPrice());
    }

    public ProductPage setQuantity(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be >= 1, got: " + quantity);
        }
        clearAndType(QUANTITY_INPUT, String.valueOf(quantity));
        return this;
    }

    public ProductPage addToCart() {
        String previousBadge = header.getCartBadgeText();
        click(ADD_TO_CART_BUTTON);
        WaitUtils.visible(driver, SUCCESS_ALERT);
        header.waitForCartBadgeChange(previousBadge);
        return this;
    }

    public String getSuccessAlertText() {
        return getText(SUCCESS_ALERT);
    }

    public boolean hasRequiredOptionErrors() {
        return !driver.findElements(REQUIRED_OPTION_ERRORS).isEmpty();
    }

    public CartPage goToCart() {
        return header.openCartFromMiniDropdown();
    }
}
