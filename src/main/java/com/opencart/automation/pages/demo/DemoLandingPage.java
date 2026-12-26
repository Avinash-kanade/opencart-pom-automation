package com.opencart.automation.pages.demo;

import com.opencart.automation.config.ConfigManager;
import com.opencart.automation.pages.BasePage;
import com.opencart.automation.pages.admin.AdminLoginPage;
import com.opencart.automation.pages.storefront.HomePage;
import com.opencart.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.Set;

/**
 * Page Object for the live-verified OpenCart Demonstration landing page:
 * {@code https://www.opencart.com/index.php?route=cms/demo}.
 *
 * <p>On desktop viewports, both demo links are CSS hover overlays ({@code a.box-overlay})
 * revealed only when hovering over the {@code img.img-responsive} inside each {@code .demonstration-box}.</p>
 */
public class DemoLandingPage extends BasePage {

    private static final By PAGE_HEADING = By.cssSelector("#cms-demo .page-header h1");
    private static final By HEADER_NAV_FEATURES = By.cssSelector("#navbar-collapse-header a[href*='route=cms/feature']");
    private static final By HEADER_NAV_DEMO = By.cssSelector("#navbar-collapse-header a[href*='route=cms/demo']");
    private static final By HEADER_NAV_DOWNLOAD = By.cssSelector("#navbar-collapse-header a[href*='route=cms/download']");
    private static final By HEADER_LOGIN_BUTTON = By.cssSelector("header .navbar-right.hidden-xs a[href*='route=account/login']");
    private static final By HEADER_REGISTER_BUTTON = By.cssSelector("header .navbar-right.hidden-xs a[href*='route=account/register']");

    private static final By STORE_FRONT_IMAGE = By.cssSelector("#cms-demo .demonstration-box img[src*='store-front.png']");
    private static final By STORE_FRONT_OVERLAY_LINK = By.cssSelector("#cms-demo .demonstration-box a.box-overlay[href*='demo.opencart.com']:not([href*='TlbeVW'])");

    private static final By ADMIN_IMAGE = By.cssSelector("#cms-demo .demonstration-box img[src*='store-admin.png']");
    private static final By ADMIN_OVERLAY_LINK = By.cssSelector("#cms-demo .demonstration-box a.box-overlay[href*='demo.opencart.com/TlbeVW']");
    private static final By ADMIN_OVERLAY_TEXT = By.cssSelector("#cms-demo .demonstration-box a.box-overlay[href*='TlbeVW'] span");

    private static final By OFFICIAL_DOCS_BUTTON = By.cssSelector("#cms-demo a.btn-primary[href*='docs.opencart.com']");
    private static final By NEWSLETTER_INPUT = By.cssSelector("#newsletter input[name='newsletter']");
    private static final By NEWSLETTER_SUBSCRIBE_BUTTON = By.cssSelector("#newsletter button.subscribe");

    public DemoLandingPage(WebDriver driver) {
        super(driver);
    }

    public DemoLandingPage open() {
        driver.get(ConfigManager.demoLandingUrl());
        WaitUtils.documentReady(driver);
        waitVisible(PAGE_HEADING);
        assertNoBotChallenge();
        return this;
    }

    public String getHeading() {
        return getText(PAGE_HEADING);
    }

    public boolean isHeaderNavigationDisplayed() {
        return isDisplayed(HEADER_NAV_FEATURES)
                && isDisplayed(HEADER_NAV_DEMO)
                && isDisplayed(HEADER_NAV_DOWNLOAD)
                && isDisplayed(HEADER_LOGIN_BUTTON)
                && isDisplayed(HEADER_REGISTER_BUTTON);
    }

    public boolean isOfficialDocumentationButtonDisplayed() {
        return isDisplayed(OFFICIAL_DOCS_BUTTON);
    }

    public String getOfficialDocumentationHref() {
        return getAttribute(OFFICIAL_DOCS_BUTTON, "href");
    }

    public boolean isNewsletterSectionDisplayed() {
        return isDisplayed(NEWSLETTER_INPUT) && isDisplayed(NEWSLETTER_SUBSCRIBE_BUTTON);
    }

    public String hoverAndGetStoreFrontUrl() {
        hover(STORE_FRONT_IMAGE);
        return getAttribute(STORE_FRONT_OVERLAY_LINK, "href");
    }

    public String hoverAndGetAdminUrl() {
        hover(ADMIN_IMAGE);
        return getAttribute(ADMIN_OVERLAY_LINK, "href");
    }

    public String hoverAndGetAdminOverlayText() {
        hover(ADMIN_IMAGE);
        return getText(ADMIN_OVERLAY_TEXT);
    }

    public HomePage openStoreFrontDemo() {
        Set<String> handles = driver.getWindowHandles();
        hover(STORE_FRONT_IMAGE);
        click(STORE_FRONT_OVERLAY_LINK);
        switchToNewlyOpenedWindow(handles);
        HomePage homePage = new HomePage(driver);
        homePage.assertNoBotChallenge();
        return homePage;
    }

    public AdminLoginPage openAdministrationDemo() {
        Set<String> handles = driver.getWindowHandles();
        hover(ADMIN_IMAGE);
        click(ADMIN_OVERLAY_LINK);
        switchToNewlyOpenedWindow(handles);
        AdminLoginPage adminLoginPage = new AdminLoginPage(driver);
        adminLoginPage.assertNoBotChallenge();
        return adminLoginPage;
    }
}
