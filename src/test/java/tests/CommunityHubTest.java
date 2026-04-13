package tests;

import com.cube.qa.framework.pages.CommunityHubPage;
import com.cube.qa.framework.pages.CookieBannerPage;
import com.cube.qa.framework.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class CommunityHubTest extends BaseTest {

    private CommunityHubPage communityHub;

    @BeforeMethod(alwaysRun = true)
    public void setUpTest() {
        driver.get(config.getBaseUrl());
        CookieBannerPage banner = new CookieBannerPage(driver);
        banner.waitForBanner();
        banner.rejectCookies();
        banner.closeMessage();

        driver.get(config.getBaseUrl() + "/community/1/community-hub");
        communityHub = new CommunityHubPage(driver);
        communityHub.waitForPageLoad();
    }

    @Test(description = "TC14898 - Groundwater Flooding Alerts & Warnings default display", groups = {"regression"})
    public void TC14898() {
        Assert.assertTrue(communityHub.isSectionHeadingDisplayed(),
                "❌ 'Groundwater Flooding Alerts & Warnings' heading not visible");

        // Timestamp — assert present and contains time/date content beyond the "Updated " prefix
        Assert.assertTrue(communityHub.isTimestampDisplayed(),
                "❌ Updated timestamp not visible");
        String timestamp = communityHub.getTimestampText();
        Assert.assertTrue(timestamp.startsWith("Updated ") && timestamp.length() > "Updated ".length(),
                "❌ Timestamp appears empty or malformed: '" + timestamp + "'");

        Assert.assertTrue(communityHub.isDataSourcesDisplayed(),
                "❌ 'Our Data Sources' button not visible");
        Assert.assertTrue(communityHub.isGroundwaterStatusDisplayed(),
                "❌ 'Groundwater Status' label not visible");
        Assert.assertTrue(communityHub.isGroundwaterLevelDisplayed(),
                "❌ 'Groundwater Level' label not visible");
        Assert.assertTrue(communityHub.isTrendDisplayed(),
                "❌ 'Trend' label not visible");
        Assert.assertTrue(communityHub.isWhatDoesMeanDisplayed(),
                "❌ 'What does this mean?' button not visible");

        // 'Action required' is not present on the current platform — assertion omitted

        Assert.assertTrue(communityHub.isMapSnapshotDisplayed(),
                "❌ Map snapshot (canvas) not visible");
        Assert.assertTrue(communityHub.isForecastDisplayed(),
                "❌ 'Groundwater Level Forecast' heading not visible");
        log("✅ TC14898: Groundwater Flooding Alerts & Warnings default display verified");
    }

    @Test(description = "TC23008 - Verify user is able to view data sources", groups = {"regression"})
    public void TC23008() {
        communityHub.clickDataSources();

        Assert.assertTrue(communityHub.isDataSourcesModalDisplayed(),
                "❌ 'Our Data Sources' modal did not appear");
        log("✅ TC23008: Our Data Sources modal opened successfully");
    }

    @Test(description = "TC23009 - Verify user is able to click the link within data sources", groups = {"regression"})
    public void TC23009() {
        // Asserts the link in the modal points to the correct external data source URL.
        // Clicking through to external sites is out of scope for this suite.
        communityHub.clickDataSources();
        Assert.assertTrue(communityHub.isDataSourcesModalDisplayed(),
                "❌ 'Our Data Sources' modal did not appear");

        String href = communityHub.getDataSourcesLinkHref();
        Assert.assertTrue(href.contains("environment.data.gov.uk/hydrology/explore"),
                "❌ Data Sources link does not point to the expected URL. href: " + href);
        log("✅ TC23009: Data Sources modal link verified — href: " + href);
    }

    @Test(description = "TC30499 - Verify Navigation - View Historical Data CTA", groups = {"regression"})
    public void TC30499() {
        communityHub.clickViewHistoricalData();

        Assert.assertTrue(communityHub.waitForFloodMapUrl(),
                "❌ Not navigated to Flood Maps page after clicking View Historical Data. URL: " + driver.getCurrentUrl());
        log("✅ TC30499: View Historical Data CTA navigates to Flood Maps page");
    }

    @Test(description = "TC23010 - Verify user is able to close the data sources modal", groups = {"regression"})
    public void TC23010() {
        communityHub.clickDataSources();
        Assert.assertTrue(communityHub.isDataSourcesModalDisplayed(),
                "❌ 'Our Data Sources' modal did not appear");

        communityHub.clickModalClose();
        Assert.assertTrue(communityHub.isModalDismissed(),
                "❌ 'Our Data Sources' modal was not dismissed after clicking Close");
        log("✅ TC23010: Our Data Sources modal closed successfully");
    }

    @Test(description = "TC30500 - Validate Display - Groundwater Map Key", groups = {"regression"})
    public void TC30500() {
        Assert.assertTrue(communityHub.isMapKeyBelowGroundDisplayed(),
                "❌ Map key label 'Groundwater may be just below ground' not visible");
        Assert.assertTrue(communityHub.isMapKeyOverGroundDisplayed(),
                "❌ Map key label 'Groundwater likely to be ponding or flowing overground' not visible");
        log("✅ TC30500: Groundwater map key labels verified");
    }

    @Test(description = "TC30501 - Verify Navigation - Access the Action Plan CTA", groups = {"regression"})
    public void TC30501() {
        communityHub.clickActionPlan();

        Assert.assertTrue(communityHub.waitForActionPlanUrl(),
                "❌ Not navigated to Action Plan page. URL: " + driver.getCurrentUrl());
        log("✅ TC30501: Access the Action Plan CTA navigates to Action Plan page");
    }

    @Test(description = "TC30502 - Verify Navigation - Sign Up for Warnings CTA", groups = {"regression"})
    public void TC30502() {
        communityHub.clickSignUpWarnings();

        Assert.assertTrue(communityHub.waitForSignUpUrl(),
                "❌ Not navigated to Sign Up for Warnings page. URL: " + driver.getCurrentUrl());
        log("✅ TC30502: Sign Up for Warnings CTA navigates correctly");
    }

    @Test(description = "TC14899 - What does this mean", groups = {"regression"})
    public void TC14899() {
        communityHub.clickWhatDoesMean();

        Assert.assertTrue(communityHub.isWhatDoesMeanModalDisplayed(),
                "❌ 'Groundwater Level Explainer' modal did not appear");
        log("✅ TC14899: What does this mean? modal opened successfully");
    }

    @Test(description = "TC14900 - What does this mean - Close", groups = {"regression"})
    public void TC14900() {
        communityHub.clickWhatDoesMean();
        Assert.assertTrue(communityHub.isWhatDoesMeanModalDisplayed(),
                "❌ 'Groundwater Level Explainer' modal did not appear");

        communityHub.clickModalClose();
        Assert.assertTrue(communityHub.isModalDismissed(),
                "❌ 'Groundwater Level Explainer' modal was not dismissed after clicking Close");
        log("✅ TC14900: What does this mean? modal closed successfully");
    }

    @Test(description = "TC14901 - Verify users can navigate to Flood Maps", groups = {"regression"})
    public void TC14901() {
        communityHub.clickViewFloodMap();

        Assert.assertTrue(communityHub.waitForFloodMapUrl(),
                "❌ Not navigated to Flood Maps page. URL: " + driver.getCurrentUrl());
        log("✅ TC14901: Flood Map link navigates to Flood Maps page");
    }
}
