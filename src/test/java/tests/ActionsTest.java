package tests;

import com.cube.qa.framework.discovery.CommunityState;
import com.cube.qa.framework.discovery.CommunityStateRegistry;
import com.cube.qa.framework.discovery.GroundwaterStatus;
import com.cube.qa.framework.pages.CommunityHubPage;
import com.cube.qa.framework.pages.CookieBannerPage;
import com.cube.qa.framework.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * TC14913 : Validate action state – All Clear
 * TC14914 : Validate action state – Flood Alert
 * TC14915 : Validate action state – Flood Warning
 *
 * Each test navigates to a community with the required groundwater status and
 * verifies that the correct action guidance is displayed to the user.
 */
public class ActionsTest extends BaseTest {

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

    // ── Action state tests ────────────────────────────────────────────────────

    @Test(description = "TC14913 - Validate action state - All Clear", groups = {"smoke", "regression"})
    public void TC14913() {
        CommunityState state = CommunityStateRegistry.requireStatus(GroundwaterStatus.ALL_CLEAR);
        CommunityHubPage hub  = navigateTo(state);

        Assert.assertTrue(hub.isGroundwaterStatusDisplayed(),
                "❌ Groundwater Status section not visible");

        // All Clear: users are informed there is no active flood alert
        Assert.assertTrue(hub.isAllClearActionDisplayed(),
                "❌ All Clear action message ('No Action is Required') not found on page");

        log("✅ TC14913: All Clear action state displayed — community " + state.getCommunityId());
    }

    @Test(description = "TC14914 - Validate action state - Flood Alert", groups = {"smoke", "regression"})
    public void TC14914() {
        CommunityState state = CommunityStateRegistry.requireStatus(GroundwaterStatus.FLOOD_ALERT);
        CommunityHubPage hub  = navigateTo(state);

        Assert.assertTrue(hub.isGroundwaterStatusDisplayed(),
                "❌ Groundwater Status section not visible");

        // Flood Alert: users are informed they need to prepare for a flood
        Assert.assertTrue(hub.isFloodAlertActionDisplayed(),
                "❌ Flood Alert action message ('Be Prepared') not found on page");

        log("✅ TC14914: Flood Alert action state displayed — community " + state.getCommunityId());
    }

    @Test(description = "TC14915 - Validate action state - Flood Warning", groups = {"smoke", "regression"})
    public void TC14915() {
        CommunityState state = CommunityStateRegistry.requireStatus(GroundwaterStatus.FLOOD_WARNING);
        CommunityHubPage hub  = navigateTo(state);

        Assert.assertTrue(hub.isGroundwaterStatusDisplayed(),
                "❌ Groundwater Status section not visible");

        // Flood Warning: users are informed they must act now
        Assert.assertTrue(hub.isFloodWarningActionDisplayed(),
                "❌ Flood Warning action message ('Immediate Action Required' / 'Act Now') not found on page");

        log("✅ TC14915: Flood Warning action state displayed — community " + state.getCommunityId());
    }
}
