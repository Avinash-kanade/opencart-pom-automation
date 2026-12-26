package com.opencart.automation.tests.demo;

import com.opencart.automation.base.BaseTest;
import com.opencart.automation.pages.demo.DemoLandingPage;
import org.testng.annotations.Test;

import static org.testng.Assert.assertTrue;

/**
 * Live-verifiable smoke suite for the OpenCart Demonstration landing page
 * ({@code https://www.opencart.com/index.php?route=cms/demo}).
 */
public class DemoLandingTest extends BaseTest {

    @Test(description = "Verify OpenCart Demonstration page loads with heading, navigation, docs CTA, and newsletter form")
    public void verifyDemoLandingPageElements() {
        DemoLandingPage landingPage = openDemoLandingPage();

        step("Verify page title and main heading");
        assertTrue(landingPage.getTitle().contains("Demo"),
                "Expected title to contain 'Demo', got: " + landingPage.getTitle());
        assertTrue(landingPage.getHeading().contains("OpenCart Demonstration"),
                "Expected heading to contain 'OpenCart Demonstration', got: " + landingPage.getHeading());

        step("Verify header navigation, Official Documentation CTA, and newsletter controls");
        assertTrue(landingPage.isHeaderNavigationDisplayed(), "Header navigation links should be visible");
        assertTrue(landingPage.isOfficialDocumentationButtonDisplayed(), "Official Documentation button should be visible");
        assertTrue(landingPage.getOfficialDocumentationHref().startsWith("https://docs.opencart.com"),
                "Official Documentation link should point to docs.opencart.com");
        assertTrue(landingPage.isNewsletterSectionDisplayed(), "Footer newsletter controls should be visible");

        pass("All OpenCart Demonstration landing page elements verified.");
    }

    @Test(description = "Verify hovering Store Front and Administration cards reveals valid demo overlay links and credentials")
    public void verifyDemoHoverOverlayLinksAndCredentials() {
        DemoLandingPage landingPage = openDemoLandingPage();

        step("Hover over Store Front preview image and inspect overlay link");
        String storeFrontHref = landingPage.hoverAndGetStoreFrontUrl();
        assertTrue(storeFrontHref != null && storeFrontHref.startsWith("https://demo.opencart.com"),
                "Expected Store Front href to target demo.opencart.com, got: " + storeFrontHref);

        step("Hover over Administration preview image and inspect overlay link & credential hint");
        String adminHref = landingPage.hoverAndGetAdminUrl();
        String adminOverlayText = landingPage.hoverAndGetAdminOverlayText();
        assertTrue(adminHref != null && adminHref.contains("demo.opencart.com/TlbeVW"),
                "Expected Administration href to target demo.opencart.com/TlbeVW, got: " + adminHref);
        assertTrue(adminOverlayText.toLowerCase().contains("demo"),
                "Expected Administration overlay text to mention 'demo' credentials, got: " + adminOverlayText);

        pass("Store Front and Administration hover overlays verified.");
    }
}
