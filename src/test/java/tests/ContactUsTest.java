package tests;

import com.cube.qa.framework.pages.ContactUsPage;
import com.cube.qa.framework.pages.CookieBannerPage;
import com.cube.qa.framework.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class ContactUsTest extends BaseTest {

    private ContactUsPage contactUsPage;

    @BeforeMethod(alwaysRun = true)
    public void setUpTest() {
        driver.get(config.getBaseUrl());
        CookieBannerPage banner = new CookieBannerPage(driver);
        banner.waitForBanner();
        banner.rejectCookies();
        banner.closeMessage();

        driver.get(config.getBaseUrl() + "/contact-us");
        contactUsPage = new ContactUsPage(driver);
        contactUsPage.waitForPageLoad();
    }

    @Test(description = "TC15024 - Validate the Contact Us default display", groups = {"smoke", "regression"})
    public void TC15024() {
        Assert.assertTrue(contactUsPage.isTeamImageDisplayed(),
                "❌ PGW team image not visible");
        Assert.assertTrue(contactUsPage.isPageHeadingDisplayed(),
                "❌ 'Contact Us' heading not visible");
        Assert.assertTrue(contactUsPage.isShareFeedbackDisplayed(),
                "❌ 'Share Feedback' heading not visible");
        Assert.assertTrue(contactUsPage.isFeedbackFormCtaDisplayed(),
                "❌ 'Fill in our feedback form' CTA not visible");
        Assert.assertTrue(contactUsPage.isEmailHeadingDisplayed(),
                "❌ 'Email Address' heading not visible");
        Assert.assertTrue(contactUsPage.isEmailLinkDisplayed(),
                "❌ Email link not visible");
        Assert.assertTrue(contactUsPage.isSocialMediaHeadingDisplayed(),
                "❌ 'Social Media' heading not visible");
        Assert.assertTrue(contactUsPage.isFacebookDisplayed(),
                "❌ Facebook link not visible");
        Assert.assertTrue(contactUsPage.isLinkedInDisplayed(),
                "❌ LinkedIn link not visible");
        Assert.assertTrue(contactUsPage.isXDisplayed(),
                "❌ X link not visible");
        log("✅ TC15024: Contact Us default display verified");
    }

    @Test(description = "TC15025 - Verify users can send an email", groups = {"regression"})
    public void TC15025() {
        // Full mail client verification is outside browser automation scope.
        // Asserts the email link uses the correct mailto: href.
        String href = contactUsPage.getEmailLinkHref();
        Assert.assertTrue(href.startsWith("mailto:"),
                "❌ Email link does not use mailto: protocol. href: " + href);
        Assert.assertTrue(href.contains("hello@projectgroundwater.co.uk"),
                "❌ Email link does not contain expected address. href: " + href);
        log("✅ TC15025: Email link has correct mailto: href");
    }

    @Test(description = "TC15026 - Verify users can navigate to Groundwater social media", groups = {"regression"})
    public void TC15026() {
        // Asserts each social link points to the correct Groundwater social media URL.
        // Clicking through to external sites is out of scope for this suite.
        Assert.assertTrue(contactUsPage.getFacebookHref().contains("facebook.com/projectgroundwater"),
                "❌ Facebook link does not point to Groundwater Facebook. href: " + contactUsPage.getFacebookHref());
        Assert.assertTrue(contactUsPage.getLinkedInHref().contains("linkedin.com/company/project-groundwater"),
                "❌ LinkedIn link does not point to Groundwater LinkedIn. href: " + contactUsPage.getLinkedInHref());
        Assert.assertTrue(contactUsPage.getXHref().contains("twitter.com/ProjGroundwater"),
                "❌ X link does not point to Groundwater X. href: " + contactUsPage.getXHref());
        log("✅ TC15026: Social media links verified for Facebook, LinkedIn and X");
    }

    @Test(description = "TC23014 - Verify user can navigate to the feedback form", groups = {"regression"})
    public void TC23014() {
        contactUsPage.clickFeedbackFormCta();

        Assert.assertTrue(contactUsPage.waitForFeedbackUrl(),
                "❌ Not navigated to Feedback page. URL: " + driver.getCurrentUrl());
        log("✅ TC23014: 'Fill in our feedback form' CTA navigates to Feedback page");
    }
}
