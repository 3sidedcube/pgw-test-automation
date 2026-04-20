package tests;

import com.cube.qa.framework.pages.AboutPage;
import com.cube.qa.framework.pages.CookieBannerPage;
import com.cube.qa.framework.pages.WelcomePage;
import com.cube.qa.framework.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class AboutTest extends BaseTest {

    private AboutPage aboutPage;

    @BeforeMethod(alwaysRun = true)
    public void setUpTest() {
        driver.get(config.getBaseUrl());
        CookieBannerPage banner = new CookieBannerPage(driver);
        banner.waitForBanner();
        banner.rejectCookies();
        banner.closeMessage();

        // Navigate via the welcome screen footer link — mirrors the real user journey
        // and gives TC15029 a clean known back destination (the welcome screen)
        WelcomePage welcomePage = new WelcomePage(driver);
        welcomePage.clickFooterAbout();
        aboutPage = new AboutPage(driver);
        aboutPage.waitForPageLoad();
    }

    @Test(description = "TC15027 - Validate the About default display", groups = {"smoke", "regression"})
    public void TC15027() {
        Assert.assertTrue(aboutPage.isPageHeadingDisplayed(),
                "❌ 'About Groundwater Flood Warnings' heading not visible");
        Assert.assertTrue(aboutPage.isBackgroundDisplayed(),
                "❌ 'Background' section not visible");
        Assert.assertTrue(aboutPage.isAboutProjectDisplayed(),
                "❌ 'About Project Groundwater' section not visible");
        Assert.assertTrue(aboutPage.isOurMissionDisplayed(),
                "❌ 'Our Mission' section not visible");
        Assert.assertTrue(aboutPage.isGetInTouchDisplayed(),
                "❌ 'We want to hear from you' section not visible");
        Assert.assertTrue(aboutPage.isContactCtaDisplayed(),
                "❌ Contact CTA not visible");
        log("✅ TC15027: About page default display verified");
    }

    @Test(description = "TC15028 - Verify users can access the contact page from the about page", groups = {"regression"})
    public void TC15028() {
        aboutPage.clickContactCta();

        Assert.assertTrue(aboutPage.waitForContactUsUrl(),
                "❌ Not navigated to Contact Us page. URL: " + driver.getCurrentUrl());
        log("✅ TC15028: Contact CTA on About page navigates to Contact Us");
    }

    @Test(description = "TC15029 - Verify users can navigate back from about page", groups = {"regression"})
    public void TC15029() {
        aboutPage.clickBack();
        aboutPage.waitForNavigationAwayFromAbout();

        Assert.assertFalse(driver.getCurrentUrl().contains("/about-us"),
                "❌ Still on About page after clicking Back. URL: " + driver.getCurrentUrl());
        log("✅ TC15029: Back button navigates away from About page");
    }
}
