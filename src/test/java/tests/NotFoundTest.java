package tests;

import com.cube.qa.framework.pages.CookieBannerPage;
import com.cube.qa.framework.pages.NotFoundPage;
import com.cube.qa.framework.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class NotFoundTest extends BaseTest {

    private static final String INVALID_PATH = "/this-page-does-not-exist";

    @BeforeMethod(alwaysRun = true)
    public void setUpTest() {
        driver.get(config.getBaseUrl());
        CookieBannerPage banner = new CookieBannerPage(driver);
        banner.waitForBanner();
        banner.rejectCookies();
        banner.closeMessage();
    }

    @Test(description = "TC15019 - Verify users see a 404 when Page Not Found", groups = {"regression"})
    public void TC15019() {
        driver.get(config.getBaseUrl() + INVALID_PATH);
        NotFoundPage notFound = new NotFoundPage(driver);
        notFound.waitForPageLoad();

        Assert.assertTrue(notFound.isPageHeadingDisplayed(),
                "❌ '404 - Page Not Found' heading not visible");
        Assert.assertTrue(notFound.isDescriptionDisplayed(),
                "❌ Description not visible on 404 page");
        Assert.assertTrue(notFound.isBackToHomeDisplayed(),
                "❌ 'Back to Home' CTA not visible on 404 page");
        log("✅ TC15019: 404 page displays correctly");
    }

    @Test(description = "TC15020 - Verify users can navigate back to home from 404 page", groups = {"regression"})
    public void TC15020() {
        // Establish community/location context, then navigate to an invalid URL
        driver.get(config.getBaseUrl() + "/community/1/community-hub");
        driver.get(config.getBaseUrl() + "/community/1" + INVALID_PATH);

        NotFoundPage notFound = new NotFoundPage(driver);
        notFound.waitForPageLoad();
        notFound.clickBackToHome();

        Assert.assertTrue(notFound.waitForCommunityHubUrl(),
                "❌ Not directed to Community Hub after clicking Back to Home. URL: " + driver.getCurrentUrl());
        log("✅ TC15020: Back to Home from 404 page directs to Community Hub");
    }

    @Test(description = "TC15021 - Verify users can navigate back to welcome page from 404 page", groups = {"regression"})
    public void TC15021() {
        // No location selected — navigate directly to invalid URL
        driver.get(config.getBaseUrl() + INVALID_PATH);

        NotFoundPage notFound = new NotFoundPage(driver);
        notFound.waitForPageLoad();
        notFound.clickBackToHome();

        Assert.assertTrue(notFound.waitForCommunitiesUrl(),
                "❌ Not directed to Welcome page after clicking Back to Home. URL: " + driver.getCurrentUrl());
        log("✅ TC15021: Back to Home from 404 page directs to Welcome page");
    }
}
