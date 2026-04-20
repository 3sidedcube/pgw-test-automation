package tests;

import com.cube.qa.framework.discovery.CommunityState;
import com.cube.qa.framework.discovery.CommunityStateRegistry;
import com.cube.qa.framework.discovery.EaAlertType;
import com.cube.qa.framework.pages.CommunityHubPage;
import com.cube.qa.framework.pages.CookieBannerPage;
import com.cube.qa.framework.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Environment Agency Flood Warnings section tests.
 *
 * TC30505 : Verify Modal Display – EA Info Icon
 * TC30506 : Validate Display – Empty State
 * TC30507 : Validate Alert Card – Content and Redirection (href check)
 * TC14916 : Validate EA Alerts default display
 * TC14917 : Verify users can go to EA Alerts website (href check)
 * TC14923 : Verify display with Severe Flood Warnings
 * TC14924 : Verify display with Flood Warnings
 * TC14925 : Verify display with Flood Alerts
 *
 * Excluded:
 *   TC14918 – cross-system validation against live EA website (not automatable)
 *   TC14920 – requires exactly 1 concurrent EA alert type (not controllable)
 *   TC14921 – requires exactly 2 concurrent EA alert types (not controllable)
 *   TC14922 – requires all 3 EA alert types simultaneously (not controllable)
 */
public class EaAlertsTest extends BaseTest {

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

    // ── EA section structural tests ───────────────────────────────────────────

    @Test(description = "TC30505 - Verify Modal Display - Environment Agency Info Icon", groups = {"regression"})
    public void TC30505() {
        // Need any community where the EA section is rendered — use first EA-enabled community
        // or fall back to requireNoEaAlerts (section still renders, just in empty state)
        CommunityState state;
        try {
            state = CommunityStateRegistry.requireEaAlerts();
        } catch (org.testng.SkipException e) {
            state = CommunityStateRegistry.requireNoEaAlerts();
        }
        CommunityHubPage hub = navigateTo(state);

        Assert.assertTrue(hub.isEaSectionDisplayed(),
                "❌ Environment Agency section heading not visible");

        hub.clickEaInfoIcon();

        Assert.assertTrue(hub.isEaInfoModalDisplayed(),
                "❌ Modal did not appear after clicking the EA info icon");

        log("✅ TC30505: EA info icon modal opened — community " + state.getCommunityId());
    }

    @Test(description = "TC30506 - Validate Display - Empty State When No EA Warnings Present", groups = {"regression"})
    public void TC30506() {
        CommunityState state = CommunityStateRegistry.requireNoEaAlerts();
        CommunityHubPage hub  = navigateTo(state);

        Assert.assertTrue(hub.isEaSectionDisplayed(),
                "❌ Environment Agency section heading not visible");
        Assert.assertTrue(hub.isEaEmptyStateDisplayed(),
                "❌ EA empty-state message not displayed for a community with no EA alerts");

        log("✅ TC30506: EA empty state displayed — community " + state.getCommunityId());
    }

    @Test(description = "TC30507 - Validate Alert Card - Content and Redirection", groups = {"regression"})
    public void TC30507() {
        CommunityState state = CommunityStateRegistry.requireEaAlerts();
        CommunityHubPage hub  = navigateTo(state);

        Assert.assertTrue(hub.isEaSectionDisplayed(),
                "❌ Environment Agency section not visible");
        Assert.assertTrue(hub.isEaAlertCardDisplayed(),
                "❌ EA alert card not visible — at least one alert card expected");

        // Verify card links to EA / gov.uk — navigate away is out of scope for this suite
        String href = hub.getEaAlertCardHref();
        Assert.assertNotNull(href, "❌ EA alert card href is null");
        Assert.assertFalse(href.isBlank(), "❌ EA alert card href is blank");
        Assert.assertTrue(
                href.contains("gov.uk") || href.contains("environment") || href.contains("flood"),
                "❌ EA alert card href does not appear to point to EA / gov.uk. href: " + href);

        log("✅ TC30507: EA alert card displayed and href verified — community " + state.getCommunityId()
                + " | href: " + href);
    }

    @Test(description = "TC14916 - Validate EA Alerts default display", groups = {"regression", "flaky"})
    public void TC14916() {
        CommunityState state = CommunityStateRegistry.requireEaAlerts();
        CommunityHubPage hub  = navigateTo(state);

        // Section heading
        Assert.assertTrue(hub.isEaSectionDisplayed(),
                "❌ Environment Agency Flood Warnings section heading not visible");

        // Updated timestamp
        Assert.assertTrue(hub.isEaTimestampDisplayed(),
                "❌ EA 'Updated at' timestamp not visible");

        // "Check for flooding in England" CTA
        Assert.assertTrue(hub.isEaGovUkCtaDisplayed(),
                "❌ 'Check for flooding in England' CTA not visible");

        // At least one alert card (section has active alerts for this community)
        Assert.assertTrue(hub.isEaAlertCardDisplayed(),
                "❌ No EA alert cards visible — expected active warnings");

        log("✅ TC14916: EA default display verified — community " + state.getCommunityId());
    }

    @Test(description = "TC14917 - Verify users can Go to EA Alerts", groups = {"regression", "flaky"})
    public void TC14917() {
        CommunityState state = CommunityStateRegistry.requireEaAlerts();
        CommunityHubPage hub  = navigateTo(state);

        Assert.assertTrue(hub.isEaGovUkCtaDisplayed(),
                "❌ 'Check for flooding in England' CTA not visible");

        String href = hub.getEaGovUkCtaHref();
        Assert.assertNotNull(href, "❌ EA CTA href is null");
        Assert.assertTrue(
                href.contains("check-for-flooding") || href.contains("environment") || href.contains("gov.uk"),
                "❌ EA CTA does not link to the expected environment/gov.uk website. href: " + href);

        log("✅ TC14917: EA 'Check for flooding' CTA href verified — " + href);
    }

    // ── Alert type display tests ───────────────────────────────────────────────

    @Test(description = "TC14923 - Verify display with Severe Flood Warnings", groups = {"smoke", "regression"})
    public void TC14923() {
        CommunityState state = CommunityStateRegistry.requireEaAlertType(EaAlertType.SEVERE_FLOOD_WARNING);
        CommunityHubPage hub  = navigateTo(state);

        Assert.assertTrue(hub.isEaSevereFloodWarningDisplayed(),
                "❌ Severe Flood Warning badge/heading not visible in EA section");

        String text = hub.getEaSevereFloodWarningText();
        Assert.assertTrue(text.contains("Severe Flood Warning"),
                "❌ Severe Flood Warning text mismatch: '" + text + "'");

        log("✅ TC14923: Severe Flood Warning displayed — community " + state.getCommunityId()
                + " | text: '" + text + "'");
    }

    @Test(description = "TC14924 - Verify display with Flood Warnings", groups = {"smoke", "regression", "flaky"})
    public void TC14924() {
        CommunityState state = CommunityStateRegistry.requireEaAlertType(EaAlertType.FLOOD_WARNING);
        CommunityHubPage hub  = navigateTo(state);

        Assert.assertTrue(hub.isEaFloodWarningDisplayed(),
                "❌ Flood Warning badge/heading not visible in EA section");

        String text = hub.getEaFloodWarningText();
        Assert.assertTrue(text.contains("Flood Warning"),
                "❌ Flood Warning text mismatch: '" + text + "'");

        log("✅ TC14924: Flood Warning displayed — community " + state.getCommunityId()
                + " | text: '" + text + "'");
    }

    @Test(description = "TC14925 - Verify display with Flood Alerts", groups = {"smoke", "regression"})
    public void TC14925() {
        CommunityState state = CommunityStateRegistry.requireEaAlertType(EaAlertType.FLOOD_ALERT);
        CommunityHubPage hub  = navigateTo(state);

        Assert.assertTrue(hub.isEaFloodAlertDisplayed(),
                "❌ Flood Alert badge/heading not visible in EA section");

        String text = hub.getEaFloodAlertText();
        Assert.assertTrue(text.contains("Flood Alert"),
                "❌ Flood Alert text mismatch: '" + text + "'");

        log("✅ TC14925: Flood Alert displayed — community " + state.getCommunityId()
                + " | text: '" + text + "'");
    }
}
