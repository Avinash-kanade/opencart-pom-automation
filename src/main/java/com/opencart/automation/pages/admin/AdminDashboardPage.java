package com.opencart.automation.pages.admin;

import com.opencart.automation.pages.BasePage;
import com.opencart.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object for the OpenCart 4.x Admin Dashboard ({@code admin/view/template/common/dashboard.twig}
 * and dashboard tile extensions).
 */
public class AdminDashboardPage extends BasePage {

    private static final By PAGE_HEADING = By.cssSelector("#content .page-header h1");
    private static final By KPI_TILES = By.cssSelector(".tile.tile-primary");
    private static final By SECURITY_MODAL_CLOSE = By.cssSelector("#modal-security .btn-close, #modal-security button[data-bs-dismiss='modal']");
    private static final By CATALOG_MENU = By.cssSelector("#menu-catalog > a");
    private static final By PRODUCTS_SUBMENU_LINK = By.cssSelector("#menu-catalog a[href*='route=catalog/product']");

    public AdminDashboardPage(WebDriver driver) {
        super(driver);
        waitVisible(PAGE_HEADING);
        dismissSecurityModalIfPresent();
    }

    public String getHeading() {
        return getText(PAGE_HEADING);
    }

    public AdminDashboardPage dismissSecurityModalIfPresent() {
        if (WaitUtils.isPresentQuickly(driver, SECURITY_MODAL_CLOSE)) {
            log.info("Dismissing OpenCart admin security notification modal");
            click(SECURITY_MODAL_CLOSE);
            WaitUtils.invisible(driver, SECURITY_MODAL_CLOSE);
        }
        return this;
    }

    public boolean isKpiTileVisible(String expectedHeading) {
        return findKpiTile(expectedHeading) != null;
    }

    public String getKpiTileValue(String expectedHeading) {
        WebElement tile = findKpiTile(expectedHeading);
        if (tile == null) {
            throw new IllegalArgumentException("Dashboard KPI tile not found: " + expectedHeading);
        }
        return tile.findElement(By.cssSelector(".tile-body h2")).getText().trim();
    }

    public List<String> getAllKpiHeadings() {
        return waitAllVisible(KPI_TILES).stream()
                .map(tile -> tile.findElement(By.cssSelector(".tile-heading")).getText().trim())
                .toList();
    }

    public AdminProductsPage navigateToProducts() {
        click(CATALOG_MENU);
        click(PRODUCTS_SUBMENU_LINK);
        WaitUtils.urlContains(driver, "route=catalog/product");
        WaitUtils.documentReady(driver);
        return new AdminProductsPage(driver);
    }

    private WebElement findKpiTile(String expectedHeading) {
        for (WebElement tile : waitAllVisible(KPI_TILES)) {
            String heading = tile.findElement(By.cssSelector(".tile-heading")).getText().trim().toLowerCase();
            if (heading.contains(expectedHeading.toLowerCase())) {
                return tile;
            }
        }
        return null;
    }
}
