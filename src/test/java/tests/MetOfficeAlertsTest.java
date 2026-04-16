package tests;

import com.cube.qa.framework.discovery.CommunityState;
import com.cube.qa.framework.discovery.CommunityStateRegistry;
import com.cube.qa.framework.discovery.MetAlertType;
import com.cube.qa.framework.pages.CommunityHubPage;
import com.cube.qa.framework.pages.CookieBannerPage;
import com.cube.qa.framework.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Met Office Weather Warnings section tests.
 *
 * TC30508 : Verify Modal Display – Met Office Info Icon
 * TC30509 : Validate Display – Empty State
 * TC30510 : Validate Alert Card – Display and Expand Behaviour
 * TC14926 : Validate MET Office Alerts default display
 * TC14927 : Verify users can Go to MET Office Alerts (href check)
 * TC14933 : Verify display with Red Warnings
 * TC14934 : Verify display with Amber Warnings
 * TC14935 : Verify display with Yellow Warnings
 *
 * Excluded:
 *   TC14928 – cross-system validation against live Met Office site (not automatable)
 *   TC14930 – requires exactly 1 concurrent MET alert type (not controllable)
 *   TC14931 – requires exactly 2 concurrent MET alert types (not controllable)
 *   TC14932 – requires all 3 MET alert types simultaneously (not controllable)
 */
public class MetOfficeAlertsTest extends BaseTest {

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

    // ── MET section structural tests ──────────────────────────────────────────

    @Test(description = "TC30508 - Verify Modal Display - Met Office Info Icon", groups = {"regression"})
    public void TC30508() {
        // Need any community where the MET section renders — use first MET-enabled community
        // or fall back to requireNoMetAlerts (section still renders, just in empty state)
        CommunityState state;
        try {
            state = CommunityStateRegistry.requireMetAlerts();
        } catch (org.testng.SkipException e) {
            state = CommunityStateRegistry.requireNoMetAlerts();
        }
        CommunityHubPage hub = navigateTo(state);

        Assert.assertTrue(hub.isMetSectionDisplayed(),
                "❌ Met Office Weather Warnings section heading not visible");

        hub.clickMetInfoIcon();

        Assert.assertTrue(hub.isMetInfoModalDisplayed(),
                "❌ Modal did not appear after clicking the Met Office info icon");

        log("✅ TC30508: Met Office info icon modal opened — community " + state.getCommunityId());
    }

    @Test(description = "TC30509 - Validate Display - Empty State When No MET Warnings Present", groups = {"regression"})
    public void TC30509() {
        CommunityState state = CommunityStateRegistry.requireNoMetAlerts();
        CommunityHubPage hub  = navigateTo(state);

        Assert.assertTrue(hub.isMetSectionDisplayed(),
                "❌ Met Office section heading not visible");
        Assert.assertTrue(hub.isMetEmptyStateDisplayed(),
                "❌ MET empty-state message not displayed for a community with no MET alerts");

        log("✅ TC30509: Met Office empty state displayed — community " + state.getCommunityId());
    }

    @Test(description = "TC30510 - Validate Alert Card - Display and Expand Behaviour", groups = {"regression", "flaky"})
    public void TC30510() {
        CommunityState state = CommunityStateRegistry.requireMetAlerts();
        CommunityHubPage hub  = navigateTo(state);

        Assert.assertTrue(hub.isMetSectionDisplayed(),
                "❌ Met Office section not visible");
        Assert.assertTrue(hub.isMetAlertCardDisplayed(),
                "❌ No MET alert card/toggle found — expected active warnings");

        // Card should be collapsed by default
        Assert.assertFalse(hub.isFirstMetAlertExpanded(),
                "❌ MET alert card should be collapsed by default (aria-expanded should be 'false')");

        // Expand the card
        hub.clickFirstMetAlertCard();

        Assert.assertTrue(hub.isFirstMetAlertExpanded(),
                "❌ MET alert card did not expand after clicking (aria-expanded should be 'true')");

        log("✅ TC30510: MET alert card expanded successfully — community " + state.getCommunityId());
    }

    @Test(description = "TC14926 - Validate MET Office Alerts default display", groups = {"regression", "flaky"})
    public void TC14926() {
        CommunityState state = CommunityStateRegistry.requireMetAlerts();
        CommunityHubPage hub  = navigateTo(state);

        // Section heading
        Assert.assertTrue(hub.isMetSectionDisplayed(),
                "❌ Met Office Weather Warnings section heading not visible");

        // Updated timestamp
        Assert.assertTrue(hub.isMetTimestampDisplayed(),
                "❌ MET 'Updated at' timestamp not visible");

        // "Go to MET Office Alerts" CTA
        Assert.assertTrue(hub.isMetGotoCtaDisplayed(),
                "❌ 'Go to MET Office Alerts' CTA not visible");

        // At least one alert card visible
        Assert.assertTrue(hub.isMetAlertCardDisplayed(),
                "❌ No MET alert cards visible — expected active warnings");

        log("✅ TC14926: MET default display verified — community " + state.getCommunityId());
    }

    @Test(description = "TC14927 - Verify users can Go to MET Office Alerts", groups = {"regression", "flaky"})
    public void TC14927() {
        CommunityState state = CommunityStateRegistry.requireMetAlerts();
        CommunityHubPage hub  = navigateTo(state);

        Assert.assertTrue(hub.isMetGotoCtaDisplayed(),
                "❌ 'Go to MET Office Alerts' CTA not visible");

        String href = hub.getMetGotoCtaHref();
        Assert.assertNotNull(href, "❌ MET CTA href is null");
        Assert.assertTrue(
                href.contains("metoffice") || href.contains("weather") || href.contains("warnings"),
                "❌ MET CTA does not point to the expected Met Office website. href: " + href);

        log("✅ TC14927: MET 'Go to MET Office Alerts' CTA href verified — " + href);
    }

    // ── Alert type display tests ───────────────────────────────────────────────

    @Test(description = "TC14933 - Verify display with Red Warnings", groups = {"smoke", "regression"})
    public void TC14933() {
        CommunityState state = CommunityStateRegistry.requireMetAlertType(MetAlertType.RED_WARNING);
        CommunityHubPage hub  = navigateTo(state);

        Assert.assertTrue(hub.isMetRedWarningDisplayed(),
                "❌ Red Warning heading/badge not visible in MET section");

        String text = hub.getMetRedWarningText();
        Assert.assertTrue(text.contains("Red Warning"),
                "❌ Red Warning text mismatch: '" + text + "'");

        log("✅ TC14933: Red Warning displayed — community " + state.getCommunityId()
                + " | text: '" + text + "'");
    }

    @Test(description = "TC14934 - Verify display with Amber Warnings", groups = {"smoke", "regression"})
    public void TC14934() {
        CommunityState state = CommunityStateRegistry.requireMetAlertType(MetAlertType.AMBER_WARNING);
        CommunityHubPage hub  = navigateTo(state);

        Assert.assertTrue(hub.isMetAmberWarningDisplayed(),
                "❌ Amber Warning heading/badge not visible in MET section");

        String text = hub.getMetAmberWarningText();
        Assert.assertTrue(text.contains("Amber Warning"),
                "❌ Amber Warning text mismatch: '" + text + "'");

        log("✅ TC14934: Amber Warning displayed — community " + state.getCommunityId()
                + " | text: '" + text + "'");
    }

    @Test(description = "TC14935 - Verify display with Yellow Warnings", groups = {"smoke", "regression"})
    public void TC14935() {
        CommunityState state = CommunityStateRegistry.requireMetAlertType(MetAlertType.YELLOW_WARNING);
        CommunityHubPage hub  = navigateTo(state);

        Assert.assertTrue(hub.isMetYellowWarningDisplayed(),
                "❌ Yellow Warning heading/badge not visible in MET section");

        String text = hub.getMetYellowWarningText();
        Assert.assertTrue(text.contains("Yellow Warning"),
                "❌ Yellow Warning text mismatch: '" + text + "'");

        log("✅ TC14935: Yellow Warning displayed — community " + state.getCommunityId()
                + " | text: '" + text + "'");
    }
}
