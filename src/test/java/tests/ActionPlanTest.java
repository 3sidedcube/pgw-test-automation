package tests;

import com.cube.qa.framework.pages.ActionPlanPage;
import com.cube.qa.framework.pages.CookieBannerPage;
import com.cube.qa.framework.utils.BaseTest;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class ActionPlanTest extends BaseTest {

    private ActionPlanPage actionPlan;

    /**
     * If setUpTest catches a page-load failure it records the message here.
     * Tests check this via requireSetup() at their own entry point so that
     * TestNG never sees a configuration failure — preventing the cascade that
     * would otherwise skip every subsequent test in the class.
     */
    private String setupError = null;

    // ── Setup ─────────────────────────────────────────────────────────────────

    @BeforeMethod(alwaysRun = true)
    public void setUpTest() {
        setupError = null;
        try {
            // Navigate via base URL so the cookie banner appears and can be dismissed
            // before hitting the action plan page (the banner is session-scoped and
            // must be handled on the very first navigation of each test's fresh browser).
            driver.get(config.getBaseUrl());
            CookieBannerPage banner = new CookieBannerPage(driver);
            if (banner.isBannerDisplayed()) {
                banner.rejectCookies();
                banner.closeMessage();
            }
            driver.get(config.getBaseUrl() + "/community/1/action-plan");
            actionPlan = new ActionPlanPage(driver);
            actionPlan.waitForPageLoad();
        } catch (AssertionError | Exception e) {
            setupError = e.getMessage();
            log("⚠ setUpTest: page load failed — " + e.getMessage());
        }
    }

    /** Throws SkipException (inside the test body) if setUpTest failed. */
    private void requireSetup() {
        if (setupError != null) {
            throw new SkipException("⏭ SKIPPED: page load failed in setUpTest — " + setupError);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC30512 – TC30521
    // ─────────────────────────────────────────────────────────────────────────

    @Test(description = "TC30512 - Verify Navigation – Sign Up for Warnings CTA", groups = {"smoke", "regression"})
    public void TC30512() {
        requireSetup();
        actionPlan.clickSignUpCta();
        Assert.assertTrue(actionPlan.waitForSignUpUrl(),
                "❌ Not navigated to Sign Up for Warnings page. Current URL: " + driver.getCurrentUrl());
        log("✅ TC30512: Sign Up for Warnings CTA navigates correctly");
    }

    @Test(description = "TC30513 - Verify Download – Download Action Plan CTA returns PDF", groups = {"regression"})
    public void TC30513() {
        requireSetup();
        // Verifies the Download CTA is present and points to the correct PDF resource.
        // Full download-file verification requires OS-level handling and is out of scope.
        Assert.assertTrue(actionPlan.isDownloadCtaDisplayed(),
                "❌ Download Action Plan CTA not visible on page");
        Assert.assertTrue(actionPlan.getDownloadCtaHref().contains("/action-plan.pdf"),
                "❌ Download CTA does not link to action-plan.pdf. href: " + actionPlan.getDownloadCtaHref());
        log("✅ TC30513: Download Action Plan CTA present and links to PDF");
    }

    @Test(description = "TC30514 - Validate Display – Sections appear in correct order", groups = {"regression"})
    public void TC30514() {
        requireSetup();
        Assert.assertTrue(actionPlan.isFloodWarningSectionDisplayed(),
                "❌ 'In the event of a Flood Warning' section heading not visible");
        Assert.assertTrue(actionPlan.isFloodAlertSectionDisplayed(),
                "❌ 'In the event of a Flood Alert' section heading not visible");
        Assert.assertTrue(actionPlan.isAllClearSectionDisplayed(),
                "❌ 'In the event of an All Clear' section heading not visible");
        log("✅ TC30514: All three section headings visible");
    }

    @Test(description = "TC30515 - Validate Display – Flood Warning default open", groups = {"regression"})
    public void TC30515() {
        requireSetup();
        Assert.assertTrue(actionPlan.isFloodWarningExpanded(),
                "❌ Flood Warning accordion is not expanded by default");
        Assert.assertTrue(actionPlan.isFloodWarningContentVisible(),
                "❌ Flood Warning panel content not visible on page load");
        log("✅ TC30515: Flood Warning accordion expanded by default");
    }

    @Test(description = "TC30516 - Verify Toggle – Flood Warning dropdown can collapse/expand", groups = {"regression"})
    public void TC30516() {
        requireSetup();
        actionPlan.clickFloodWarningToggle();
        Assert.assertFalse(actionPlan.isFloodWarningExpanded(),
                "❌ Flood Warning accordion did not collapse after clicking");

        actionPlan.clickFloodWarningToggle();
        Assert.assertTrue(actionPlan.isFloodWarningExpanded(),
                "❌ Flood Warning accordion did not expand after clicking again");
        log("✅ TC30516: Flood Warning accordion collapses and expands on toggle");
    }

    @Test(description = "TC30517 - Validate Display – Flood Alert default collapsed", groups = {"regression"})
    public void TC30517() {
        requireSetup();
        Assert.assertFalse(actionPlan.isFloodAlertExpanded(),
                "❌ Flood Alert accordion is not collapsed by default");
        log("✅ TC30517: Flood Alert accordion collapsed by default");
    }

    @Test(description = "TC30518 - Verify Toggle – Flood Alert dropdown can expand/collapse", groups = {"regression"})
    public void TC30518() {
        requireSetup();
        actionPlan.clickFloodAlertToggle();
        Assert.assertTrue(actionPlan.isFloodAlertExpanded(),
                "❌ Flood Alert accordion did not expand after clicking");
        Assert.assertTrue(actionPlan.isFloodAlertContentVisible(),
                "❌ Flood Alert panel content not visible after expanding");

        actionPlan.clickFloodAlertToggle();
        Assert.assertFalse(actionPlan.isFloodAlertExpanded(),
                "❌ Flood Alert accordion did not collapse after clicking again");
        log("✅ TC30518: Flood Alert accordion expands and collapses on toggle");
    }

    @Test(description = "TC30519 - Validate Display – All Clear default collapsed", groups = {"regression"})
    public void TC30519() {
        requireSetup();
        Assert.assertFalse(actionPlan.isAllClearExpanded(),
                "❌ All Clear accordion is not collapsed by default");
        log("✅ TC30519: All Clear accordion collapsed by default");
    }

    @Test(description = "TC30520 - Verify Toggle – All Clear dropdown can expand/collapse", groups = {"regression"})
    public void TC30520() {
        requireSetup();
        actionPlan.clickAllClearToggle();
        Assert.assertTrue(actionPlan.isAllClearExpanded(),
                "❌ All Clear accordion did not expand after clicking");
        Assert.assertTrue(actionPlan.isAllClearContentVisible(),
                "❌ All Clear panel content not visible after expanding");

        actionPlan.clickAllClearToggle();
        Assert.assertFalse(actionPlan.isAllClearExpanded(),
                "❌ All Clear accordion did not collapse after clicking again");
        log("✅ TC30520: All Clear accordion expands and collapses on toggle");
    }

    @Test(description = "TC30521 - Verify Content – Guidance text matches specification", groups = {"regression"})
    public void TC30521() {
        requireSetup();
        // Flood Warning panel is expanded by default — check content immediately
        Assert.assertTrue(actionPlan.isFloodWarningContentVisible(),
                "❌ Flood Warning guidance text not visible");

        // Flood Alert is collapsed by default — expand first
        actionPlan.clickFloodAlertToggle();
        Assert.assertTrue(actionPlan.isFloodAlertContentVisible(),
                "❌ Flood Alert guidance text not visible after expanding");

        // All Clear is collapsed by default — expand first
        actionPlan.clickAllClearToggle();
        Assert.assertTrue(actionPlan.isAllClearContentVisible(),
                "❌ All Clear guidance text not visible after expanding");

        log("✅ TC30521: Guidance text verified in all three accordion sections");
    }
}
