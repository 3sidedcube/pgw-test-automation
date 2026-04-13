package tests;

import com.cube.qa.framework.pages.CookieBannerPage;
import com.cube.qa.framework.pages.WelcomePage;
import com.cube.qa.framework.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class WelcomeFooterTest extends BaseTest {

    private WelcomePage welcome;

    @BeforeMethod(alwaysRun = true)
    public void setUpTest() {
        driver.get(config.getBaseUrl());
        CookieBannerPage banner = new CookieBannerPage(driver);
        banner.waitForBanner();
        banner.rejectCookies();
        banner.closeMessage();
        welcome = new WelcomePage(driver);
        welcome.waitForPageLoad();
    }

    @Test(description = "TC14883 - Verify users can navigate to About", groups = {"regression"})
    public void TC14883() {
        welcome.clickFooterAbout();
        welcome.waitForUrlToContain("/about-us");

        Assert.assertTrue(driver.getCurrentUrl().contains("/about-us"),
                "❌ Not navigated to About page. Current URL: " + driver.getCurrentUrl());
        log("✅ TC14883: Navigated to About page from footer");
    }

    @Test(description = "TC14884 - Verify users can navigate to Contact Us", groups = {"regression"})
    public void TC14884() {
        welcome.clickFooterContactUs();
        welcome.waitForUrlToContain("/contact-us");

        Assert.assertTrue(driver.getCurrentUrl().contains("/contact-us"),
                "❌ Not navigated to Contact page. Current URL: " + driver.getCurrentUrl());
        log("✅ TC14884: Navigated to Contact page from footer");
    }

    @Test(description = "TC14885 - Verify users can navigate to Terms and Conditions", groups = {"regression"})
    public void TC14885() {
        welcome.clickFooterTerms();
        welcome.waitForUrlToContain("/terms-and-conditions");

        Assert.assertTrue(driver.getCurrentUrl().contains("/terms-and-conditions"),
                "❌ Not navigated to Terms and Conditions page. Current URL: " + driver.getCurrentUrl());
        log("✅ TC14885: Navigated to Terms and Conditions page from footer");
    }

    @Test(description = "TC14886 - Verify users can navigate to Cookie Settings", groups = {"regression"})
    public void TC14886() {
        welcome.clickFooterCookieSettings();
        welcome.waitForUrlToContain("/cookie-settings");

        Assert.assertTrue(driver.getCurrentUrl().contains("/cookie-settings"),
                "❌ Not navigated to Cookie Settings page. Current URL: " + driver.getCurrentUrl());
        log("✅ TC14886: Navigated to Cookie Settings page from footer");
    }

    @Test(description = "TC23006 - Verify users can navigate to Accessibility Statement", groups = {"regression"})
    public void TC23006() {
        welcome.clickFooterAccessibility();
        welcome.waitForUrlToContain("/accessibility-statement");

        Assert.assertTrue(driver.getCurrentUrl().contains("/accessibility-statement"),
                "❌ Not navigated to Accessibility Statement page. Current URL: " + driver.getCurrentUrl());
        log("✅ TC23006: Navigated to Accessibility Statement page from footer");
    }
}
