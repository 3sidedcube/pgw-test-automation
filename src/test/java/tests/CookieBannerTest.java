package tests;

import com.cube.qa.framework.pages.CookieBannerPage;
import com.cube.qa.framework.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class CookieBannerTest extends BaseTest {

    private CookieBannerPage cookieBanner;

    @BeforeMethod(alwaysRun = true)
    public void setUpTest() {
        driver.get(config.getBaseUrl());
        cookieBanner = new CookieBannerPage(driver);
        cookieBanner.waitForBanner();
    }

    @Test(description = "TC14854 - Cookie Banner default display", groups = {"smoke", "regression"})
    public void TC14854() {
        Assert.assertEquals(cookieBanner.getBannerTitle(), "Cookies on Groundwater Flood Warnings",
                "❌ Banner title mismatch");
        Assert.assertTrue(cookieBanner.isBannerDescriptionDisplayed(),
                "❌ Banner description not visible");
        Assert.assertTrue(cookieBanner.isAcceptButtonDisplayed(),
                "❌ Accept Additional Cookies button not visible");
        Assert.assertTrue(cookieBanner.isRejectButtonDisplayed(),
                "❌ Reject Additional Cookies button not visible");
        Assert.assertTrue(cookieBanner.isCustomiseLinkDisplayed(),
                "❌ Customise Cookies link not visible");
        log("✅ TC14854: Cookie banner default state verified");
    }

    @Test(description = "TC14855 - Verify users can accept additional cookies", groups = {"smoke", "regression"})
    public void TC14855() {
        cookieBanner.acceptCookies();

        Assert.assertTrue(cookieBanner.isAcceptedMessageDisplayed(),
                "❌ Accepted message not visible");
        Assert.assertTrue(cookieBanner.isCookieSettingsLinkDisplayed(),
                "❌ Cookie settings link not visible in accepted state");
        Assert.assertTrue(cookieBanner.isCloseButtonDisplayed(),
                "❌ Close this message button not visible in accepted state");
        log("✅ TC14855: Accepted cookie banner state verified");
    }

    @Test(description = "TC14856 - Verify users can navigate to Cookie Settings from the Accepted Cookie Banner State", groups = {"regression"})
    public void TC14856() {
        cookieBanner.acceptCookies();
        cookieBanner.clickCookieSettingsLink();
        cookieBanner.waitForCookieSettingsUrl();

        Assert.assertTrue(driver.getCurrentUrl().contains("/cookie-settings"),
                "❌ Not navigated to cookie settings. Current URL: " + driver.getCurrentUrl());
        log("✅ TC14856: Navigated to cookie settings from accepted banner");
    }

    @Test(description = "TC14857 - Dismiss accepted banner", groups = {"regression"})
    public void TC14857() {
        cookieBanner.acceptCookies();
        cookieBanner.closeMessage();

        Assert.assertTrue(cookieBanner.isBannerDismissed(),
                "❌ Cookie banner was not dismissed after closing accepted state");
        log("✅ TC14857: Accepted cookie banner dismissed successfully");
    }

    @Test(description = "TC14858 - Verify users can reject additional cookies", groups = {"regression"})
    public void TC14858() {
        cookieBanner.rejectCookies();

        Assert.assertTrue(cookieBanner.isRejectedMessageDisplayed(),
                "❌ Rejected message not visible");
        Assert.assertTrue(cookieBanner.isCookieSettingsLinkDisplayed(),
                "❌ Cookie settings link not visible in rejected state");
        Assert.assertTrue(cookieBanner.isCloseButtonDisplayed(),
                "❌ Close this message button not visible in rejected state");
        log("✅ TC14858: Rejected cookie banner state verified");
    }

    // Note: TC14859 and TC14860 appear to have their titles swapped in Testiny.
    // Tests below are implemented per their steps and expected results, not their titles.

    @Test(description = "TC14859 - Dismiss rejected banner", groups = {"regression"})
    public void TC14859() {
        cookieBanner.rejectCookies();
        cookieBanner.clickCookieSettingsLink();
        cookieBanner.waitForCookieSettingsUrl();

        Assert.assertTrue(driver.getCurrentUrl().contains("/cookie-settings"),
                "❌ Not navigated to cookie settings. Current URL: " + driver.getCurrentUrl());
        log("✅ TC14859: Navigated to cookie settings from rejected banner");
    }

    @Test(description = "TC14860 - Verify users can navigate to Cookie Settings from the Rejected Cookie Banner State", groups = {"regression"})
    public void TC14860() {
        cookieBanner.rejectCookies();
        cookieBanner.closeMessage();

        Assert.assertTrue(cookieBanner.isBannerDismissed(),
                "❌ Cookie banner was not dismissed after closing rejected state");
        log("✅ TC14860: Rejected cookie banner dismissed successfully");
    }

    @Test(description = "TC14861 - Verify users can navigate to Cookie Settings from the Cookie Banner", groups = {"regression"})
    public void TC14861() {
        cookieBanner.clickCustomiseCookies();
        cookieBanner.waitForCookieSettingsUrl();

        Assert.assertTrue(driver.getCurrentUrl().contains("/cookie-settings"),
                "❌ Not navigated to cookie settings. Current URL: " + driver.getCurrentUrl());
        log("✅ TC14861: Navigated to cookie settings via Customise Cookies");
    }

    @Test(description = "TC14862 - Verify Cookie Banner will not appear upon revisiting the site", groups = {"regression"})
    public void TC14862() {
        cookieBanner.acceptCookies();
        cookieBanner.closeMessage();

        driver.get(config.getBaseUrl());

        Assert.assertTrue(cookieBanner.isBannerDismissed(),
                "❌ Cookie banner re-appeared on revisit after accepting cookies");
        log("✅ TC14862: Cookie banner did not re-appear on revisit");
    }
}
