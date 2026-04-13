package tests;

import com.cube.qa.framework.pages.CookieBannerPage;
import com.cube.qa.framework.pages.HeaderPage;
import com.cube.qa.framework.pages.WelcomePage;
import com.cube.qa.framework.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Header tests — confirmed against live DOM at
 * https://test-app.projectgroundwater.co.uk/community/1/community-hub
 *
 * Header structure:
 *   - Site title:  "Groundwater Flood Warnings"
 *   - Trial badge: "Automated Service in Trial"
 *   - Location button: shows selected community name, click opens modal
 *
 * Change Location modal:
 *   - Heading:   "Are you sure you want to change your location?"
 *   - Subtitle:  "Changing your location will change borehole levels…"
 *   - Cancel     <button>
 *   - Change Location  <a href="/communities">  (navigates to Welcome screen)
 */
public class HeaderTest extends BaseTest {

    private static final String INITIAL_COMMUNITY = "The Lambourn Valley"; // community/1
    private static final String ALT_COMMUNITY     = "The Pang Valley";     // community/2

    private HeaderPage header;

    @BeforeMethod(alwaysRun = true)
    public void setUpTest() {
        driver.get(config.getBaseUrl());
        CookieBannerPage banner = new CookieBannerPage(driver);
        banner.waitForBanner();
        banner.rejectCookies();
        banner.closeMessage();

        driver.get(config.getBaseUrl() + "/community/1/community-hub");
        header = new HeaderPage(driver);
    }

    // ── TC14887 — Default header display ─────────────────────────────────────

    @Test(description = "TC14887 - Validate the header default display", groups = {"regression"})
    public void TC14887() {
        Assert.assertTrue(header.isSiteTitleDisplayed(),
                "❌ 'Groundwater Flood Warnings' site title not visible in header");

        Assert.assertTrue(header.isLocationDisplayed(INITIAL_COMMUNITY),
                "❌ Selected location '" + INITIAL_COMMUNITY + "' not visible in header");

        Assert.assertTrue(header.isLocationButtonDisplayed(),
                "❌ Location / Change Location button not visible in header");

        log("✅ TC14887: Header default display verified — title, location, and CTA all present");
    }

    // ── TC23007 — Trial label ─────────────────────────────────────────────────

    @Test(description = "TC23007 - Verify trial label appears across the site", groups = {"regression"})
    public void TC23007() {
        Assert.assertTrue(header.isTrialBadgeDisplayed(),
                "❌ 'Automated Service in Trial' badge not visible in header");

        log("✅ TC23007: 'Automated Service in Trial' badge visible");
    }

    // ── TC14888 — Change Location modal display ───────────────────────────────

    @Test(description = "TC14888 - Validate the change location modal display", groups = {"regression"})
    public void TC14888() {
        header.clickLocationButton(INITIAL_COMMUNITY);

        Assert.assertTrue(header.isModalDisplayed(),
                "❌ Change Location modal did not appear after clicking location button");

        Assert.assertTrue(header.isModalSubtitleDisplayed(),
                "❌ Modal subtitle not visible");

        Assert.assertTrue(header.isModalCancelDisplayed(),
                "❌ 'Cancel' button not visible in modal");

        Assert.assertTrue(header.isModalConfirmDisplayed(),
                "❌ 'Change Location' confirm link not visible in modal");

        log("✅ TC14888: Change Location modal displays heading, subtitle, Cancel and Change Location");
    }

    // ── TC14889 — Cancel dismisses the modal ─────────────────────────────────

    @Test(description = "TC14889 - Verify users can cancel a location change", groups = {"regression"})
    public void TC14889() {
        header.clickLocationButton(INITIAL_COMMUNITY);
        Assert.assertTrue(header.isModalDisplayed(),
                "❌ Change Location modal did not appear");

        header.clickModalCancel();

        Assert.assertTrue(header.isModalDismissed(),
                "❌ Modal was not dismissed after clicking Cancel");

        log("✅ TC14889: Change Location modal dismissed via Cancel");
    }

    // ── TC14890 — Confirm returns to Welcome screen ───────────────────────────

    @Test(description = "TC14890 - Verify users can confirm a location change", groups = {"regression"})
    public void TC14890() {
        header.clickLocationButton(INITIAL_COMMUNITY);
        Assert.assertTrue(header.isModalDisplayed(),
                "❌ Change Location modal did not appear");

        // "Change Location" link navigates to /communities (the Welcome/location picker screen)
        header.clickModalConfirm();

        WelcomePage welcomePage = new WelcomePage(driver);
        welcomePage.waitForPageLoad();

        Assert.assertTrue(welcomePage.isPageHeadingDisplayed(),
                "❌ Not returned to Welcome screen after clicking Change Location. URL: "
                        + driver.getCurrentUrl());

        log("✅ TC14890: Clicking 'Change Location' in modal returned to Welcome screen");
    }

    // ── TC14891 — Change location end-to-end ─────────────────────────────────

    @Test(description = "TC14891 - Verify users can change their location", groups = {"regression"})
    public void TC14891() {
        // 1. Open modal and confirm → Welcome screen
        header.clickLocationButton(INITIAL_COMMUNITY);
        Assert.assertTrue(header.isModalDisplayed(),
                "❌ Change Location modal did not appear");

        header.clickModalConfirm();

        WelcomePage welcomePage = new WelcomePage(driver);
        welcomePage.waitForPageLoad();
        Assert.assertTrue(welcomePage.isPageHeadingDisplayed(),
                "❌ Not returned to Welcome screen after clicking Change Location");

        // 2. Select a different community and continue
        welcomePage.selectLocation(ALT_COMMUNITY);
        welcomePage.clickContinue();

        // 3. Should navigate to Community Hub for the new location
        Assert.assertTrue(header.waitForCommunityHubUrl(),
                "❌ Did not navigate to Community Hub after selecting new location. URL: "
                        + driver.getCurrentUrl());

        // 4. New location should appear in the header
        HeaderPage updatedHeader = new HeaderPage(driver);
        Assert.assertTrue(updatedHeader.isLocationDisplayed(ALT_COMMUNITY),
                "❌ New location '" + ALT_COMMUNITY + "' not visible in header after change. URL: "
                        + driver.getCurrentUrl());

        log("✅ TC14891: Location changed from '" + INITIAL_COMMUNITY + "' to '"
                + ALT_COMMUNITY + "' — header updated correctly");
    }
}
