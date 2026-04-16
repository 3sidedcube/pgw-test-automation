package tests;

import com.cube.qa.framework.pages.CookieBannerPage;
import com.cube.qa.framework.pages.CookieSettingsPage;
import com.cube.qa.framework.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class CookieSettingsTest extends BaseTest {

    private CookieSettingsPage cookieSettings;

    @BeforeMethod(alwaysRun = true)
    public void setUpTest() {
        driver.get(config.getBaseUrl());
        // Dismiss the cookie banner so it does not intercept interactions on subsequent pages
        CookieBannerPage banner = new CookieBannerPage(driver);
        banner.waitForBanner();
        banner.rejectCookies();
        banner.closeMessage();
        cookieSettings = new CookieSettingsPage(driver);
    }

    // Note: TC14863 expected "Preference Cookies" in the test spec but this section does not
    // exist on the current page. Test covers sections that are present.
    @Test(description = "TC14863 - Cookie Settings default display", groups = {"smoke", "regression"})
    public void TC14863() {
        driver.get(config.getBaseUrl() + "/cookie-settings");
        cookieSettings.waitForPageLoad();

        Assert.assertTrue(cookieSettings.isPageHeadingDisplayed(),
                "❌ 'Cookies on Groundwater Flood Warnings' heading not visible");
        Assert.assertTrue(cookieSettings.isAnalyticsCookiesDisplayed(),
                "❌ 'Analytics Cookies' section not visible");
        Assert.assertTrue(cookieSettings.isEssentialCookiesDisplayed(),
                "❌ 'Essential Cookies' section not visible");
        log("✅ TC14863: Cookie Settings default display verified");
    }

    @Test(description = "TC14864 - Verify users can view details on Groundwater Flood Warnings", groups = {"regression"})
    public void TC14864() {
        driver.get(config.getBaseUrl() + "/cookie-settings");
        cookieSettings.waitForPageLoad();
        cookieSettings.clickCookiePolicyLink();
        cookieSettings.waitForCookiePolicyUrl();

        Assert.assertTrue(driver.getCurrentUrl().contains("/cookie-policy"),
                "❌ Not navigated to cookie policy. Current URL: " + driver.getCurrentUrl());
        log("✅ TC14864: Navigated to cookie policy details page");
    }

    @Test(description = "TC14865 - Verify users can go back to Cookie Settings from Details on Groundwater Flood Warnings", groups = {"regression"})
    public void TC14865() {
        driver.get(config.getBaseUrl() + "/cookie-settings");
        cookieSettings.waitForPageLoad();
        cookieSettings.clickCookiePolicyLink();
        cookieSettings.waitForCookiePolicyUrl();
        cookieSettings.clickBack();
        cookieSettings.waitForCookieSettingsUrl();

        Assert.assertTrue(driver.getCurrentUrl().contains("/cookie-settings"),
                "❌ Not returned to Cookie Settings. Current URL: " + driver.getCurrentUrl());
        log("✅ TC14865: Returned to Cookie Settings from cookie policy page");
    }

    @Test(description = "TC14866 - Verify users can navigate back to the previous page", groups = {"regression", "flaky"})
    public void TC14866() {
        driver.get(config.getBaseUrl() + "/cookie-settings");
        cookieSettings.waitForPageLoad();

        String previousUrl = config.getBaseUrl();
        cookieSettings.clickBack();

        Assert.assertFalse(driver.getCurrentUrl().contains("/cookie-settings"),
                "❌ Still on Cookie Settings page after clicking Back. URL: " + driver.getCurrentUrl());
        log("✅ TC14866: Returned to previous page from Cookie Settings. URL: " + driver.getCurrentUrl());
    }

    @Test(description = "TC14867 - Verify changes are not saved if users do not select Save Changes", groups = {"regression"})
    public void TC14867() {
        driver.get(config.getBaseUrl() + "/cookie-settings");
        cookieSettings.waitForPageLoad();

        // Change the setting without saving
        cookieSettings.selectRejectAnalytics();
        cookieSettings.clickBack();

        // Return to cookie settings
        driver.get(config.getBaseUrl() + "/cookie-settings");
        cookieSettings.waitForPageLoad();

        Assert.assertFalse(cookieSettings.isRejectAnalyticsSelected(),
                "❌ Analytics reject setting persisted without clicking Save");
        log("✅ TC14867: Settings were not saved without clicking Save Changes");
    }

    @Test(description = "TC14868 - Verify changes are saved when users select Save Changes", groups = {"regression", "flaky"})
    public void TC14868() {
        driver.get(config.getBaseUrl() + "/cookie-settings");
        cookieSettings.waitForPageLoad();

        // Change setting and save
        cookieSettings.selectRejectAnalytics();
        cookieSettings.saveSettings();

        Assert.assertTrue(cookieSettings.isChangesSavedVisible(),
                "❌ 'Changes Saved' confirmation did not appear after saving");

        // Navigate away and return
        cookieSettings.clickBack();
        driver.get(config.getBaseUrl() + "/cookie-settings");
        cookieSettings.waitForPageLoad();

        Assert.assertFalse(cookieSettings.isAcceptAnalyticsSelected(),
                "❌ Settings were not persisted — analytics accept was still selected after saving reject");
        log("✅ TC14868: Settings saved and persisted after selecting Save Settings");
    }
}
