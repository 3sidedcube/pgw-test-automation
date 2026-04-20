package tests;

import com.cube.qa.framework.pages.CookieBannerPage;
import com.cube.qa.framework.pages.TermsAndConditionsPage;
import com.cube.qa.framework.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class TermsAndConditionsTest extends BaseTest {

    private TermsAndConditionsPage termsPage;

    @BeforeMethod(alwaysRun = true)
    public void setUpTest() {
        driver.get(config.getBaseUrl());
        CookieBannerPage banner = new CookieBannerPage(driver);
        banner.waitForBanner();
        banner.rejectCookies();
        banner.closeMessage();

        // Navigate via community hub first so Back button has a known destination
        driver.get(config.getBaseUrl() + "/community/1/community-hub");
        driver.get(config.getBaseUrl() + "/terms-and-conditions");
        termsPage = new TermsAndConditionsPage(driver);
        termsPage.waitForPageLoad();
    }

    @Test(description = "TC15022 - Validate the Terms and Conditions default display", groups = {"smoke", "regression"})
    public void TC15022() {
        Assert.assertTrue(termsPage.isPageHeadingDisplayed(),
                "❌ 'Terms & Conditions' heading not visible");
        Assert.assertTrue(termsPage.isWhatWeWillDoDisplayed(),
                "❌ 'What We Will Do' section not visible");
        Assert.assertTrue(termsPage.isWeDoNotDisplayed(),
                "❌ 'We Do Not' section not visible");
        Assert.assertTrue(termsPage.isYouAreResponsibleDisplayed(),
                "❌ 'You Are Responsible For' section not visible");
        Assert.assertTrue(termsPage.isPersonalInfoDisplayed(),
                "❌ 'How We Will Use Your Personal Information' section not visible");
        log("✅ TC15022: Terms & Conditions default display verified");
    }

    @Test(description = "TC15023 - Verify users can navigate back from Terms and Conditions", groups = {"regression"})
    public void TC15023() {
        termsPage.clickBack();
        termsPage.waitForNavigationAwayFromTerms();

        Assert.assertFalse(driver.getCurrentUrl().contains("/terms-and-conditions"),
                "❌ Still on Terms & Conditions page after clicking Back. URL: " + driver.getCurrentUrl());
        log("✅ TC15023: Back button navigates away from Terms & Conditions");
    }
}
