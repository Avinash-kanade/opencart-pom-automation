package com.opencart.automation.tests.storefront;

import com.opencart.automation.base.BaseTest;
import com.opencart.automation.pages.storefront.CartPage;
import com.opencart.automation.pages.storefront.HomePage;
import com.opencart.automation.pages.storefront.ProductPage;
import com.opencart.automation.pages.storefront.SearchResultsPage;
import org.testng.annotations.Test;

import java.math.BigDecimal;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Module 1 - Store Front: Product Details, Cart Badge/Subtotal Updates & Item Removal.
 */
public class CartTest extends BaseTest {

    private static final String PRODUCT_NAME = "MacBook";

    @Test(description = "Select product, update quantity, add to cart, verify badge & subtotal, update cart qty, and remove item")
    public void verifyAddToCartUpdateQuantityAndRemoveItem() {
        HomePage homePage = openStoreFront();

        step("Search and open product details page for: " + PRODUCT_NAME);
        SearchResultsPage resultsPage = homePage.searchFor(PRODUCT_NAME);
        ProductPage productPage = resultsPage.openProductByName(PRODUCT_NAME);
        assertEquals(productPage.getProductTitle(), PRODUCT_NAME, "Opened product title mismatch");

        int initialQty = 2;
        step("Set quantity to " + initialQty + " and add product to cart");
        productPage.setQuantity(initialQty).addToCart();
        assertFalse(productPage.hasRequiredOptionErrors(),
                "Product '" + PRODUCT_NAME + "' unexpectedly required option selection");
        assertTrue(productPage.getSuccessAlertText().toLowerCase().contains("success"),
                "Expected success toast after adding to cart, got: " + productPage.getSuccessAlertText());
        assertEquals(productPage.header().getCartItemCount(), initialQty,
                "Header cart badge count should match added quantity");

        step("Open Shopping Cart and verify line item, unit price, line total, and subtotal");
        CartPage cartPage = productPage.goToCart();
        assertEquals(cartPage.getLineItemCount(), 1, "Expected 1 line item in shopping cart");
        assertEquals(cartPage.getQuantityForProduct(PRODUCT_NAME), initialQty, "Cart item quantity mismatch");

        BigDecimal unitPrice = cartPage.getUnitPriceForProduct(PRODUCT_NAME);
        BigDecimal lineTotal = cartPage.getLineTotalForProduct(PRODUCT_NAME);
        BigDecimal expectedLineTotal = unitPrice.multiply(BigDecimal.valueOf(initialQty));
        assertEquals(lineTotal.compareTo(expectedLineTotal), 0,
                "Line total " + lineTotal + " should equal unitPrice * qty = " + expectedLineTotal);

        BigDecimal subTotal = cartPage.getSubTotal();
        assertEquals(subTotal.compareTo(lineTotal), 0,
                "Sub-Total " + subTotal + " should equal line total " + lineTotal);

        int updatedQty = 3;
        step("Update cart quantity to " + updatedQty + " and verify recalculated subtotal");
        cartPage.updateQuantity(PRODUCT_NAME, updatedQty);
        assertEquals(cartPage.getQuantityForProduct(PRODUCT_NAME), updatedQty, "Updated quantity mismatch");
        assertEquals(cartPage.header().getCartItemCount(), updatedQty, "Header badge should update to " + updatedQty);

        BigDecimal updatedLineTotal = cartPage.getLineTotalForProduct(PRODUCT_NAME);
        BigDecimal expectedUpdatedTotal = unitPrice.multiply(BigDecimal.valueOf(updatedQty));
        assertEquals(updatedLineTotal.compareTo(expectedUpdatedTotal), 0,
                "Updated line total " + updatedLineTotal + " should equal " + expectedUpdatedTotal);
        assertEquals(cartPage.getSubTotal().compareTo(updatedLineTotal), 0,
                "Updated Sub-Total should equal updated line total");

        step("Remove '" + PRODUCT_NAME + "' from cart and verify cart is empty");
        cartPage.removeProduct(PRODUCT_NAME);
        assertEquals(cartPage.header().getCartItemCount(), 0, "Header cart badge count should return to 0");
        assertTrue(cartPage.isCartEmpty(), "Shopping cart should display empty-cart message after removing item");

        pass("Complete cart lifecycle (add, subtotal check, update qty, remove) passed.");
    }
}
