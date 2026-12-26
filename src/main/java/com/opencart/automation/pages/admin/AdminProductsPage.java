package com.opencart.automation.pages.admin;

import com.opencart.automation.pages.BasePage;
import com.opencart.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.Optional;

/**
 * Read-only Page Object for OpenCart 4.x Catalog -> Products ({@code admin/view/template/catalog/product.twig}
 * and {@code product_list.twig}).
 */
public class AdminProductsPage extends BasePage {

    private static final By PAGE_HEADING = By.cssSelector("#content .page-header h1");
    private static final By FILTER_TOGGLE_BUTTON = By.cssSelector(".page-header button[onclick*='filter-product']");
    private static final By FILTER_NAME_INPUT = By.id("input-name");
    private static final By FILTER_BUTTON = By.id("button-filter");
    private static final By PRODUCT_FORM = By.id("form-product");
    private static final By PRODUCT_ROWS = By.cssSelector("#form-product table tbody tr");

    public record ProductRow(String name, String status, String model, String price, String quantity) {
    }

    public AdminProductsPage(WebDriver driver) {
        super(driver);
        waitVisible(PAGE_HEADING);
        waitVisible(PRODUCT_FORM);
    }

    public String getHeading() {
        return getText(PAGE_HEADING);
    }

    public AdminProductsPage filterByProductName(String productName) {
        ensureFilterPanelVisible();
        WebElement previousForm = waitVisible(PRODUCT_FORM);

        clearAndType(FILTER_NAME_INPUT, productName);
        click(FILTER_BUTTON);

        WaitUtils.stalenessOf(driver, previousForm);
        waitVisible(PRODUCT_FORM);
        return this;
    }

    public List<ProductRow> getVisibleProducts() {
        List<WebElement> rows = driver.findElements(PRODUCT_ROWS);
        return rows.stream()
                .filter(row -> row.findElements(By.tagName("td")).size() >= 6)
                .map(this::toProductRow)
                .toList();
    }

    public Optional<ProductRow> findProductByName(String productName) {
        return getVisibleProducts().stream()
                .filter(row -> row.name().equalsIgnoreCase(productName))
                .findFirst();
    }

    private void ensureFilterPanelVisible() {
        if (!isDisplayed(FILTER_NAME_INPUT) && isDisplayed(FILTER_TOGGLE_BUTTON)) {
            click(FILTER_TOGGLE_BUTTON);
            waitVisible(FILTER_NAME_INPUT);
        }
    }

    private ProductRow toProductRow(WebElement row) {
        List<WebElement> cells = row.findElements(By.tagName("td"));
        WebElement nameCell = cells.get(2);
        String statusText = nameCell.findElements(By.tagName("small")).stream()
                .map(el -> el.getText().trim())
                .findFirst()
                .orElse("");
        String fullNameCellText = nameCell.getText().trim();
        String nameOnly = statusText.isEmpty()
                ? fullNameCellText
                : fullNameCellText.replace(statusText, "").trim();

        String model = cells.get(3).getText().trim();
        String price = cells.get(4).getText().replaceAll("\\s+", " ").trim();
        String quantity = cells.get(5).getText().trim();

        return new ProductRow(nameOnly, statusText, model, price, quantity);
    }
}
