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
 * Alert state tests — all 9 status × trend combinations.
 *
 * TC14936 : All Clear   – Increasing
 * TC14937 : All Clear   – Steady
 * TC14938 : All Clear   – Decreasing
 * TC14939 : Flood Alert – Increasing
 * TC14940 : Flood Alert – Steady
 * TC14941 : Flood Alert – Decreasing
 * TC14942 : Flood Warning – Increasing
 * TC14943 : Flood Warning – Steady
 * TC14944 : Flood Warning – Decreasing
 *
 * Tests are skipped when the required status+trend combination is not
 * available across communities 1–7 at the time of the test run.
 */
public class AlertStatesTest extends BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void setUpTest() {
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

    /**
     * Shared assertions for all alert state tests.
     * Verifies: status text, trend value, and the correct action message.
     */
    private void assertAlertState(CommunityHubPage hub,
                                   GroundwaterStatus expectedStatus,
                                   Trend expectedTrend,
                                   int communityId) {
        // Status text
        String statusText = hub.getStatusText();
        Assert.assertTrue(statusText.contains(expectedStatus.getDisplayName()),
                "❌ Expected status '" + expectedStatus.getDisplayName()
                        + "' not found in status text: '" + statusText + "'");

        // Trend value
        String trendText = hub.getTrendValueText();
        Assert.assertTrue(trendText.equalsIgnoreCase(expectedTrend.getDisplayName()),
                "❌ Expected trend '" + expectedTrend.getDisplayName()
                        + "' but found: '" + trendText + "'");

        // Action message
        switch (expectedStatus) {
            case ALL_CLEAR:
                Assert.assertTrue(hub.isAllClearActionDisplayed(),
                        "❌ All Clear action message not found (community " + communityId + ")");
                break;
            case FLOOD_ALERT:
                Assert.assertTrue(hub.isFloodAlertActionDisplayed(),
                        "❌ Flood Alert action message not found (community " + communityId + ")");
                break;
            case FLOOD_WARNING:
                Assert.assertTrue(hub.isFloodWarningActionDisplayed(),
                        "❌ Flood Warning action message not found (community " + communityId + ")");
                break;
            default:
                break;
        }
    }

    // ── All Clear combinations ────────────────────────────────────────────────

    @Test(description = "TC14936 - All Clear - Increasing", groups = {"regression"})
    public void TC14936() {
        CommunityState state = CommunityStateRegistry.requireStatusAndTrend(
                GroundwaterStatus.ALL_CLEAR, Trend.INCREASING);
        CommunityHubPage hub = navigateTo(state);

        assertAlertState(hub, GroundwaterStatus.ALL_CLEAR, Trend.INCREASING, state.getCommunityId());
        log("✅ TC14936: All Clear / Increasing — community " + state.getCommunityId());
    }

    @Test(description = "TC14937 - All Clear - Steady", groups = {"smoke", "regression"})
    public void TC14937() {
        CommunityState state = CommunityStateRegistry.requireStatusAndTrend(
                GroundwaterStatus.ALL_CLEAR, Trend.STEADY);
        CommunityHubPage hub = navigateTo(state);

        assertAlertState(hub, GroundwaterStatus.ALL_CLEAR, Trend.STEADY, state.getCommunityId());
        log("✅ TC14937: All Clear / Steady — community " + state.getCommunityId());
    }

    @Test(description = "TC14938 - All Clear - Decreasing", groups = {"regression"})
    public void TC14938() {
        CommunityState state = CommunityStateRegistry.requireStatusAndTrend(
                GroundwaterStatus.ALL_CLEAR, Trend.DECREASING);
        CommunityHubPage hub = navigateTo(state);

        assertAlertState(hub, GroundwaterStatus.ALL_CLEAR, Trend.DECREASING, state.getCommunityId());
        log("✅ TC14938: All Clear / Decreasing — community " + state.getCommunityId());
    }

    // ── Flood Alert combinations ──────────────────────────────────────────────

    @Test(description = "TC14939 - Flood Alert - Increasing", groups = {"regression"})
    public void TC14939() {
        CommunityState state = CommunityStateRegistry.requireStatusAndTrend(
                GroundwaterStatus.FLOOD_ALERT, Trend.INCREASING);
        CommunityHubPage hub = navigateTo(state);

        assertAlertState(hub, GroundwaterStatus.FLOOD_ALERT, Trend.INCREASING, state.getCommunityId());
        log("✅ TC14939: Flood Alert / Increasing — community " + state.getCommunityId());
    }

    @Test(description = "TC14940 - Flood Alert - Steady", groups = {"regression"})
    public void TC14940() {
        CommunityState state = CommunityStateRegistry.requireStatusAndTrend(
                GroundwaterStatus.FLOOD_ALERT, Trend.STEADY);
        CommunityHubPage hub = navigateTo(state);

        assertAlertState(hub, GroundwaterStatus.FLOOD_ALERT, Trend.STEADY, state.getCommunityId());
        log("✅ TC14940: Flood Alert / Steady — community " + state.getCommunityId());
    }

    @Test(description = "TC14941 - Flood Alert - Decreasing", groups = {"smoke", "regression"})
    public void TC14941() {
        CommunityState state = CommunityStateRegistry.requireStatusAndTrend(
                GroundwaterStatus.FLOOD_ALERT, Trend.DECREASING);
        CommunityHubPage hub = navigateTo(state);

        assertAlertState(hub, GroundwaterStatus.FLOOD_ALERT, Trend.DECREASING, state.getCommunityId());
        log("✅ TC14941: Flood Alert / Decreasing — community " + state.getCommunityId());
    }

    // ── Flood Warning combinations ────────────────────────────────────────────

    @Test(description = "TC14942 - Flood Warning - Increasing", groups = {"smoke", "regression"})
    public void TC14942() {
        CommunityState state = CommunityStateRegistry.requireStatusAndTrend(
                GroundwaterStatus.FLOOD_WARNING, Trend.INCREASING);
        CommunityHubPage hub = navigateTo(state);

        assertAlertState(hub, GroundwaterStatus.FLOOD_WARNING, Trend.INCREASING, state.getCommunityId());
        log("✅ TC14942: Flood Warning / Increasing — community " + state.getCommunityId());
    }

    @Test(description = "TC14943 - Flood Warning - Steady", groups = {"regression"})
    public void TC14943() {
        CommunityState state = CommunityStateRegistry.requireStatusAndTrend(
                GroundwaterStatus.FLOOD_WARNING, Trend.STEADY);
        CommunityHubPage hub = navigateTo(state);

        assertAlertState(hub, GroundwaterStatus.FLOOD_WARNING, Trend.STEADY, state.getCommunityId());
        log("✅ TC14943: Flood Warning / Steady — community " + state.getCommunityId());
    }

    @Test(description = "TC14944 - Flood Warning - Decreasing", groups = {"regression"})
    public void TC14944() {
        CommunityState state = CommunityStateRegistry.requireStatusAndTrend(
                GroundwaterStatus.FLOOD_WARNING, Trend.DECREASING);
        CommunityHubPage hub = navigateTo(state);

        assertAlertState(hub, GroundwaterStatus.FLOOD_WARNING, Trend.DECREASING, state.getCommunityId());
        log("✅ TC14944: Flood Warning / Decreasing — community " + state.getCommunityId());
    }
}
