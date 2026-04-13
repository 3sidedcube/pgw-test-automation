package tests;

import com.cube.qa.framework.discovery.CommunityState;
import com.cube.qa.framework.discovery.CommunityStateRegistry;
import com.cube.qa.framework.discovery.GroundwaterStatus;
import com.cube.qa.framework.discovery.Trend;
import com.cube.qa.framework.pages.CommunityHubPage;
import com.cube.qa.framework.pages.CookieBannerPage;
import com.cube.qa.framework.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * TC30496 – TC30498 : Status colour display (All Clear / Flood Alert / Flood Warning)
 * TC30503            : Info icon modal on the Groundwater Status component
 * TC14905 – TC14907  : Trend display (Increasing / Decreasing / Steady)
 *
 * Each test resolves the required community from {@link CommunityStateRegistry};
 * if no matching community is live at run time the test is skipped gracefully.
 */
public class StatesTest extends BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void setUpTest() {
        // Dismiss the cookie banner so that subsequent per-test navigations work cleanly
        driver.get(config.getBaseUrl());
        CookieBannerPage banner = new CookieBannerPage(driver);
        banner.waitForBanner();
        banner.rejectCookies();
        banner.closeMessage();
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private CommunityHubPage navigateTo(CommunityState state) {
        driver.get(config.getBaseUrl() + "/community/" + state.getCommunityId() + "/community-hub");
        CommunityHubPage hub = new CommunityHubPage(driver);
        hub.waitForPageLoad();
        return hub;
    }

    // ── Status colour tests ───────────────────────────────────────────────────

    @Test(description = "TC30496 - Validate Display - All Clear Status in Green", groups = {"regression"})
    public void TC30496() {
        CommunityState state = CommunityStateRegistry.requireStatus(GroundwaterStatus.ALL_CLEAR);
        CommunityHubPage hub  = navigateTo(state);

        String statusText = hub.getStatusText();
        Assert.assertTrue(statusText.contains("All Clear"),
                "❌ Status text should contain 'All Clear' but was: '" + statusText + "'");

        String colorToken = hub.getStatusColorClass();
        Assert.assertNotEquals(colorToken, "not-found",
                "❌ Groundwater Status h3 element not found in DOM");
        Assert.assertEquals(colorToken, "green",
                "❌ All Clear status should display with green colour. Detected token: '" + colorToken + "'");

        log("✅ TC30496: All Clear status displayed in green — community " + state.getCommunityId());
    }

    @Test(description = "TC30497 - Validate Display - Flood Alert Status in Amber", groups = {"regression"})
    public void TC30497() {
        CommunityState state = CommunityStateRegistry.requireStatus(GroundwaterStatus.FLOOD_ALERT);
        CommunityHubPage hub  = navigateTo(state);

        String statusText = hub.getStatusText();
        Assert.assertTrue(statusText.contains("Flood Alert"),
                "❌ Status text should contain 'Flood Alert' but was: '" + statusText + "'");

        String colorToken = hub.getStatusColorClass();
        Assert.assertNotEquals(colorToken, "not-found",
                "❌ Groundwater Status h3 element not found in DOM");
        Assert.assertEquals(colorToken, "amber",
                "❌ Flood Alert status should display with amber colour. Detected token: '" + colorToken + "'");

        log("✅ TC30497: Flood Alert status displayed in amber — community " + state.getCommunityId());
    }

    @Test(description = "TC30498 - Validate Display - Flood Warning Status in Red", groups = {"regression"})
    public void TC30498() {
        CommunityState state = CommunityStateRegistry.requireStatus(GroundwaterStatus.FLOOD_WARNING);
        CommunityHubPage hub  = navigateTo(state);

        String statusText = hub.getStatusText();
        Assert.assertTrue(statusText.contains("Flood Warning"),
                "❌ Status text should contain 'Flood Warning' but was: '" + statusText + "'");

        String colorToken = hub.getStatusColorClass();
        Assert.assertNotEquals(colorToken, "not-found",
                "❌ Groundwater Status h3 element not found in DOM");
        Assert.assertEquals(colorToken, "red",
                "❌ Flood Warning status should display with red colour. Detected token: '" + colorToken + "'");

        log("✅ TC30498: Flood Warning status displayed in red — community " + state.getCommunityId());
    }

    // ── Info icon modal ───────────────────────────────────────────────────────

    @Test(description = "TC30503 - Verify Modal Display - Info Icon Selection", groups = {"regression"})
    public void TC30503() {
        // Use the first available community — any status works for this UI test
        CommunityState state = CommunityStateRegistry.requireStatus(GroundwaterStatus.ALL_CLEAR);
        CommunityHubPage hub  = navigateTo(state);

        hub.clickStatusInfoIcon();

        Assert.assertTrue(hub.isStatusInfoModalDisplayed(),
                "❌ Modal did not appear after clicking the info icon on the Groundwater Status component");

        log("✅ TC30503: Info icon modal opened — community " + state.getCommunityId());
    }

    // ── Trend display ─────────────────────────────────────────────────────────

    @Test(description = "TC14905 - Community Hub - Validate Trend - Increasing", groups = {"smoke", "regression"})
    public void TC14905() {
        CommunityState state = CommunityStateRegistry.requireTrend(Trend.INCREASING);
        CommunityHubPage hub  = navigateTo(state);

        String trendText = hub.getTrendValueText();
        Assert.assertTrue(trendText.equalsIgnoreCase("Increasing"),
                "❌ Trend should be 'Increasing' but was: '" + trendText + "'");

        log("✅ TC14905: Trend 'Increasing' verified — community " + state.getCommunityId());
    }

    @Test(description = "TC14906 - Community Hub - Validate Trend - Decreasing", groups = {"regression"})
    public void TC14906() {
        CommunityState state = CommunityStateRegistry.requireTrend(Trend.DECREASING);
        CommunityHubPage hub  = navigateTo(state);

        String trendText = hub.getTrendValueText();
        Assert.assertTrue(trendText.equalsIgnoreCase("Decreasing"),
                "❌ Trend should be 'Decreasing' but was: '" + trendText + "'");

        log("✅ TC14906: Trend 'Decreasing' verified — community " + state.getCommunityId());
    }

    @Test(description = "TC14907 - Community Hub - Validate Trend - Steady", groups = {"regression"})
    public void TC14907() {
        CommunityState state = CommunityStateRegistry.requireTrend(Trend.STEADY);
        CommunityHubPage hub  = navigateTo(state);

        String trendText = hub.getTrendValueText();
        Assert.assertTrue(trendText.equalsIgnoreCase("Steady"),
                "❌ Trend should be 'Steady' but was: '" + trendText + "'");

        log("✅ TC14907: Trend 'Steady' verified — community " + state.getCommunityId());
    }

    // TC14908 - Validate Map snapshot against Flood Maps
    // EXCLUDED: requires pixel-level canvas comparison — not automatable in this suite.
}
