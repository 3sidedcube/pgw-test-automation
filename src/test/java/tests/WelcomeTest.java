package tests;

import com.cube.qa.framework.pages.CommunityHubPage;
import com.cube.qa.framework.pages.CookieBannerPage;
import com.cube.qa.framework.pages.WelcomePage;
import com.cube.qa.framework.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.List;

public class WelcomeTest extends BaseTest {

    private WelcomePage welcome;

    @BeforeMethod(alwaysRun = true)
    public void setUpTest() {
        driver.get(config.getBaseUrl());
        // Dismiss cookie banner so it does not intercept page interactions
        CookieBannerPage banner = new CookieBannerPage(driver);
        banner.waitForBanner();
        banner.rejectCookies();
        banner.closeMessage();
        welcome = new WelcomePage(driver);
        welcome.waitForPageLoad();
    }

    @Test(description = "TC14877 - Welcome to Groundwater Alerts default display", groups = {"smoke", "regression"})
    public void TC14877() {
        Assert.assertTrue(welcome.isPageHeadingDisplayed(),
                "❌ 'Welcome to Groundwater Flood Warnings' heading not visible");
        Assert.assertTrue(welcome.isLocationLabelDisplayed(),
                "❌ 'To begin, please select a location' label not visible");
        Assert.assertTrue(welcome.isLocationListDisplayed(),
                "❌ Location list not visible");
        Assert.assertTrue(welcome.isContinueDisabled(),
                "❌ Continue CTA should be disabled before a location is selected");
        Assert.assertTrue(welcome.isTcsDescriptionDisplayed(),
                "❌ Terms & Conditions description not visible");

        // Desktop footer
        Assert.assertTrue(welcome.isFooterAboutDisplayed(),
                "❌ Footer 'About' link not visible");
        Assert.assertTrue(welcome.isFooterContactUsDisplayed(),
                "❌ Footer 'Contact Us' link not visible");
        Assert.assertTrue(welcome.isFooterTermsDisplayed(),
                "❌ Footer 'Terms and Conditions' link not visible");
        Assert.assertTrue(welcome.isFooterCookieSettingsDisplayed(),
                "❌ Footer 'Cookie Settings' link not visible");
        log("✅ TC14877: Welcome screen default display verified");
    }

    @Test(description = "TC14878 - Verify users cannot continue without selecting a location", groups = {"regression"})
    public void TC14878() {
        Assert.assertTrue(welcome.isContinueDisabled(),
                "❌ Continue CTA should be disabled when no location is selected");
        log("✅ TC14878: Continue CTA correctly disabled without a location selection");
    }

    @Test(description = "TC14879 - Validate location options", groups = {"regression"})
    public void TC14879() {
        List<String> expectedLocations = Arrays.asList(
                "The Lambourn Valley",
                "The Pang Valley",
                "Marlow",
                "Chesham",
                "Chalfont St Peter",
                "Kimpton",
                "Luton"
        );

        Assert.assertTrue(welcome.isLambournValleyDisplayed(),   "❌ 'The Lambourn Valley' not visible");
        Assert.assertTrue(welcome.isPangValleyDisplayed(),        "❌ 'The Pang Valley' not visible");
        Assert.assertTrue(welcome.isMarlowDisplayed(),            "❌ 'Marlow' not visible");
        Assert.assertTrue(welcome.isCheshamDisplayed(),           "❌ 'Chesham' not visible");
        Assert.assertTrue(welcome.isChalfontStPeterDisplayed(),   "❌ 'Chalfont St Peter' not visible");
        Assert.assertTrue(welcome.isKimptonDisplayed(),           "❌ 'Kimpton' not visible");
        Assert.assertTrue(welcome.isLutonDisplayed(),             "❌ 'Luton' not visible");

        List<String> actualLocations = welcome.getLocationNames();
        Assert.assertEquals(actualLocations, expectedLocations,
                "❌ Location list does not match expected options");
        log("✅ TC14879: All 7 location options verified");
    }

    @Test(description = "TC14880 - Verify users can select a location", groups = {"smoke", "regression"})
    public void TC14880() {
        welcome.selectLocation("The Lambourn Valley");

        Assert.assertTrue(welcome.isLocationActive("The Lambourn Valley"),
                "❌ 'The Lambourn Valley' not marked as active after selection");
        Assert.assertTrue(welcome.isContinueEnabled(),
                "❌ Continue CTA should be enabled after selecting a location");
        log("✅ TC14880: Continue CTA enabled after selecting a location");
    }

    @Test(description = "TC14881 - Verify users can change their selection", groups = {"regression"})
    public void TC14881() {
        welcome.selectLocation("The Lambourn Valley");
        Assert.assertTrue(welcome.isLocationActive("The Lambourn Valley"),
                "❌ 'The Lambourn Valley' not active after first selection");

        welcome.selectLocation("Marlow");
        Assert.assertTrue(welcome.isLocationActive("Marlow"),
                "❌ 'Marlow' not active after changing selection");
        Assert.assertFalse(welcome.isLocationActive("The Lambourn Valley"),
                "❌ 'The Lambourn Valley' should no longer be active after changing selection");
        log("✅ TC14881: Location selection successfully changed");
    }

    @Test(description = "TC14882 - Verify users can confirm their selection", groups = {"smoke", "regression"})
    public void TC14882() {
        String selectedLocation = "The Lambourn Valley";
        welcome.selectLocation(selectedLocation);
        welcome.clickContinue();
        welcome.waitForCommunityHubUrl();
        // Wait for the community hub to fully render before asserting the header —
        // Firefox renders the panel heading slower than Chrome after routing.
        new CommunityHubPage(driver).waitForPageLoad();

        Assert.assertTrue(driver.getCurrentUrl().contains("/community-hub"),
                "❌ Not navigated to Community Hub. URL: " + driver.getCurrentUrl());
        Assert.assertFalse(driver.getCurrentUrl().contains("undefined"),
                "❌ Community Hub URL contains 'undefined' — location was not resolved");
        Assert.assertTrue(welcome.isLocationInHeader(selectedLocation),
                "❌ Selected location '" + selectedLocation + "' not visible in header");
        log("✅ TC14882: Navigated to Community Hub with '" + selectedLocation + "' in header");
    }
}
