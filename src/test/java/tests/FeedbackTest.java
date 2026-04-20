package tests;

import com.cube.qa.framework.pages.ContactUsPage;
import com.cube.qa.framework.pages.CookieBannerPage;
import com.cube.qa.framework.pages.FeedbackPage;
import com.cube.qa.framework.pages.WelcomePage;
import com.cube.qa.framework.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class FeedbackTest extends BaseTest {

    private FeedbackPage feedbackPage;

    @BeforeMethod(alwaysRun = true)
    public void setUpTest() {
        driver.get(config.getBaseUrl());
        CookieBannerPage banner = new CookieBannerPage(driver);
        banner.waitForBanner();
        banner.rejectCookies();
        banner.closeMessage();

        driver.get(config.getBaseUrl() + "/community/1/feedback");
        feedbackPage = new FeedbackPage(driver);
        feedbackPage.waitForPageLoad();
    }

    @Test(description = "TC23015 - Validate the Feedback default display", groups = {"regression"})
    public void TC23015() {
        Assert.assertTrue(feedbackPage.isPageHeadingDisplayed(),
                "❌ 'We appreciate your feedback' heading not visible");
        Assert.assertTrue(feedbackPage.isNameFieldDisplayed(),
                "❌ Name field not visible");
        Assert.assertTrue(feedbackPage.isEmailFieldDisplayed(),
                "❌ Email field not visible");
        Assert.assertTrue(feedbackPage.isFeedbackFieldDisplayed(),
                "❌ Feedback textarea not visible");
        Assert.assertTrue(feedbackPage.isSubmitButtonDisplayed(),
                "❌ 'Submit Feedback' button not visible");
        log("✅ TC23015: Feedback page default display verified");
    }

    @Test(description = "TC23016 - Verify user is able to submit a feedback", groups = {"smoke", "regression"})
    public void TC23016() {
        feedbackPage.enterName("Automated Test");
        feedbackPage.enterEmail("test@automation.com");
        feedbackPage.enterFeedback("Automated test submission — please disregard.");
        feedbackPage.submit();
        feedbackPage.waitForSuccessPage();

        Assert.assertTrue(feedbackPage.isSuccessHeadingDisplayed(),
                "❌ 'Thank you for sharing your feedback.' heading not visible after submission");
        log("✅ TC23016: Feedback submitted and thank you message displayed");
    }

    @Test(description = "TC23017 - Validate the Thank you for sharing your feedback display", groups = {"regression"})
    public void TC23017() {
        feedbackPage.enterFeedback("Automated test submission — please disregard.");
        feedbackPage.submit();
        feedbackPage.waitForSuccessPage();

        Assert.assertTrue(feedbackPage.isSuccessHeadingDisplayed(),
                "❌ 'Thank you for sharing your feedback.' heading not visible");
        Assert.assertTrue(feedbackPage.isNewsletterCtaDisplayed(),
                "❌ Newsletter sign-up CTA not visible on success page");
        Assert.assertTrue(feedbackPage.isBackToHomeDisplayed(),
                "❌ 'Back to Home' CTA not visible on success page");
        log("✅ TC23017: Thank you page display verified");
    }

    @Test(description = "TC23018 - Verify user is able to signup to a newsletter", groups = {"regression", "flaky"})
    public void TC23018() {
        feedbackPage.enterFeedback("Automated test submission — please disregard.");
        feedbackPage.submit();
        feedbackPage.waitForSuccessPage();

        String newsletterHref = feedbackPage.getNewsletterCtaHref();
        Assert.assertNotNull(newsletterHref,
                "❌ Newsletter CTA has no href");
        Assert.assertFalse(newsletterHref.isEmpty(),
                "❌ Newsletter CTA href is empty");
        log("✅ TC23018: Newsletter sign-up CTA links to: " + newsletterHref);
    }

    @Test(description = "TC23019 - Verify user is able to return back to welcome page", groups = {"regression"})
    public void TC23019() {
        // Precondition: no location selected — navigate via Welcome > Contact Us > Feedback (per CSV)
        driver.get(config.getBaseUrl());
        WelcomePage welcomePage = new WelcomePage(driver);
        welcomePage.waitForPageLoad();
        welcomePage.clickFooterContactUs();

        ContactUsPage contactUsPage = new ContactUsPage(driver);
        contactUsPage.waitForPageLoad();
        contactUsPage.clickFeedbackFormCta();

        feedbackPage = new FeedbackPage(driver);
        feedbackPage.waitForPageLoad();
        feedbackPage.enterFeedback("Automated test submission — please disregard.");
        feedbackPage.submit();
        feedbackPage.waitForSuccessPage();
        feedbackPage.clickBackToHome();

        Assert.assertTrue(feedbackPage.waitForCommunitiesUrl(),
                "❌ Not directed to Welcome page after Back to Home. URL: " + driver.getCurrentUrl());
        log("✅ TC23019: Back to Home from success page directs to Welcome page");
    }

    @Test(description = "TC23020 - Verify user is able to return back to community hub", groups = {"regression", "flaky"})
    public void TC23020() {
        // Precondition: location selected — community context already established in @BeforeMethod
        feedbackPage.enterFeedback("Automated test submission — please disregard.");
        feedbackPage.submit();
        feedbackPage.waitForSuccessPage();
        feedbackPage.clickBackToHome();

        Assert.assertTrue(feedbackPage.waitForCommunityHubUrl(),
                "❌ Not directed to Community Hub after Back to Home. URL: " + driver.getCurrentUrl());
        log("✅ TC23020: Back to Home from success page directs to Community Hub");
    }
}
