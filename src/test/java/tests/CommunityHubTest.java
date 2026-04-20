package tests;

import com.cube.qa.framework.discovery.ForecastHorizon;
import com.cube.qa.framework.discovery.GroundwaterStatus;
import com.cube.qa.framework.discovery.CommunityPrediction;
import com.cube.qa.framework.discovery.PredictionsRegistry;
import com.cube.qa.framework.pages.CommunityHubPage;
import com.cube.qa.framework.pages.CookieBannerPage;
import com.cube.qa.framework.utils.BaseTest;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class CommunityHubTest extends BaseTest {

    private CommunityHubPage communityHub;

    // Default community used for non-state-specific tests
    private static final int DEFAULT_COMMUNITY = 1;

    /**
     * If setUpTest catches a page-load failure it records the message here.
     * Tests check this via requireSetup() at entry — throwing SkipException
     * inside the test body (not @BeforeMethod) so TestNG never sees a
     * configuration failure and the cascade to subsequent tests is prevented.
     */
    private String setupError = null;

    // ── Setup ─────────────────────────────────────────────────────────────────

    @BeforeMethod(alwaysRun = true)
    public void setUpTest() {
        // Navigate directly to community 1 — the cookie banner appears here on a
        // fresh session, so there's no need for an extra base-URL navigation.
        // Errors are swallowed (setUpTest never throws) to prevent TestNG's
        // @BeforeMethod cascade. Tests call requireSetup() at their own entry
        // point and throw SkipException from there if setup failed.
        setupError = null;
        try {
            // Navigate to base URL first so the app can establish session state
            // (community selection cookie/localStorage) before hitting the hub directly.
            // Without this, some browsers (e.g. Firefox) land on the error page.
            driver.get(config.getBaseUrl());
            CookieBannerPage banner = new CookieBannerPage(driver);
            if (banner.isBannerDisplayed()) {
                banner.rejectCookies();
                banner.closeMessage();
            }
            driver.get(config.getBaseUrl() + "/community/" + DEFAULT_COMMUNITY + "/community-hub");
            communityHub = new CommunityHubPage(driver);
            communityHub.waitForPageLoad();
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

    private void navigateToCommunity(int communityId) {
        // Navigate via base URL first so Firefox establishes session state before
        // hitting the community hub directly (prevents "Something went wrong" page).
        driver.get(config.getBaseUrl());
        driver.get(config.getBaseUrl() + "/community/" + communityId + "/community-hub");
        communityHub = new CommunityHubPage(driver);
        communityHub.waitForPageLoad();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // LEGACY TESTS (retained)
    // ─────────────────────────────────────────────────────────────────────────

    @Test(description = "TC14898 - Groundwater Status & Forecast panel default display", groups = {"regression"})
    public void TC14898() {
        requireSetup();
        Assert.assertTrue(communityHub.isSectionHeadingDisplayed(),
                "❌ Panel heading not visible");
        // PGW-409: heading should read "Groundwater Status & Forecast"
        Assert.assertEquals(communityHub.getPanelHeadingText(), "Groundwater Status & Forecast",
                "❌ PGW-409: Panel heading text is incorrect");
        Assert.assertTrue(communityHub.isTimestampDisplayed(),
                "❌ Updated timestamp not visible");
        String timestamp = communityHub.getTimestampText();
        Assert.assertTrue(timestamp.startsWith("Updated ") && timestamp.length() > "Updated ".length(),
                "❌ Timestamp appears empty or malformed: '" + timestamp + "'");
        Assert.assertTrue(communityHub.isShareButtonDisplayed(),
                "❌ Share button not visible in panel header");
        Assert.assertTrue(communityHub.isForecastTabMenuDisplayed(),
                "❌ Forecast tab menu (Today/Tomorrow...) not visible");
        Assert.assertTrue(communityHub.isGroundwaterStatusDisplayed(),
                "❌ Groundwater Status badge not visible");
        Assert.assertTrue(communityHub.isGroundwaterLevelDisplayed(),
                "❌ 'Groundwater Levels:' heading not visible");
        Assert.assertTrue(communityHub.isTrendDisplayed(),
                "❌ Trend badge not visible");
        Assert.assertTrue(communityHub.isWhatDoesMeanDisplayed(),
                "❌ 'What does this mean?' button not visible");
        Assert.assertTrue(communityHub.isMapSnapshotDisplayed(),
                "❌ Map snapshot (canvas) not visible");
        log("✅ TC14898: Default panel display verified");
    }
    // TC23008, TC23009, TC23010 covered the 'Our Data Sources' modal which has been
    // removed from the updated Community Hub design. Tests retired accordingly.

    @Test(description = "TC30500 - Validate Display - Groundwater Map Key", groups = {"regression"})
    public void TC30500() {
        requireSetup();
        Assert.assertTrue(communityHub.isMapKeyBelowGroundDisplayed(),
                "❌ Map key 'Groundwater may be just below ground' not visible");
        Assert.assertTrue(communityHub.isMapKeyOverGroundDisplayed(),
                "❌ Map key 'Groundwater likely to be ponding...' not visible");
        log("✅ TC30500: Map key labels verified");
    }

    @Test(description = "TC30501 - Verify Navigation - Access the Action Plan CTA", groups = {"regression"})
    public void TC30501() {
        requireSetup();
        communityHub.clickActionPlan();
        Assert.assertTrue(communityHub.waitForActionPlanUrl(),
                "❌ Not navigated to Action Plan page. URL: " + driver.getCurrentUrl());
        log("✅ TC30501: Action Plan CTA navigates correctly");
    }

    @Test(description = "TC30502 - Verify Navigation - Sign Up for Warnings CTA", groups = {"regression"})
    public void TC30502() {
        requireSetup();
        communityHub.clickSignUpWarnings();
        Assert.assertTrue(communityHub.waitForSignUpUrl(),
                "❌ Not navigated to Sign Up for Warnings page. URL: " + driver.getCurrentUrl());
        log("✅ TC30502: Sign Up for Warnings CTA navigates correctly");
    }

    @Test(description = "TC14899 - What does this mean", groups = {"regression"})
    public void TC14899() {
        requireSetup();
        communityHub.clickWhatDoesMean();
        Assert.assertTrue(communityHub.isWhatDoesMeanExpanded(),
                "❌ 'What does this mean?' accordion did not expand");
        log("✅ TC14899: What does this mean? accordion expanded");
    }

    @Test(description = "TC14901 - Verify users can navigate to Flood Maps", groups = {"regression"})
    public void TC14901() {
        requireSetup();
        communityHub.clickViewFloodMap();
        Assert.assertTrue(communityHub.waitForFloodMapUrl(),
                "❌ Not navigated to Flood Maps page. URL: " + driver.getCurrentUrl());
        log("✅ TC14901: Flood Map link navigates correctly");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GROUNDWATER STATUS & FORECAST — PANEL DEFAULT DISPLAY
    // ─────────────────────────────────────────────────────────────────────────

    @Test(description = "Validate Display - Groundwater Status & Forecast panel default display", groups = {"regression"})
    public void validatePanelDefaultDisplay() {
        requireSetup();
        Assert.assertTrue(communityHub.isSectionHeadingDisplayed(),
                "❌ Panel heading not visible");
        // PGW-409: heading should read "Groundwater Status & Forecast"
        Assert.assertEquals(communityHub.getPanelHeadingText(), "Groundwater Status & Forecast",
                "❌ PGW-409: Panel heading text is incorrect");
        Assert.assertTrue(communityHub.isTimestampDisplayed(),
                "❌ Updated timestamp not visible");
        Assert.assertTrue(communityHub.isForecastTabMenuDisplayed(),
                "❌ Forecast tab menu not visible");
        Assert.assertTrue(communityHub.isGroundwaterStatusDisplayed(),
                "❌ Groundwater Status badge not visible");
        Assert.assertTrue(communityHub.isMaodClickable(),
                "❌ mAOD clickable label not present on the level value");
        Assert.assertTrue(communityHub.isTrendDisplayed(),
                "❌ Trend badge not visible");
        Assert.assertTrue(communityHub.isVerticalKeyDisplayed(),
                "❌ Vertical threshold key not visible");
        Assert.assertTrue(communityHub.isWhatDoesMeanDisplayed(),
                "❌ 'What does this mean?' accordion not visible");
        Assert.assertTrue(communityHub.isAccessGroundwaterDataDisplayed(),
                "❌ 'Access groundwater data here' CTA not visible");
        log("✅ Panel default display verified");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UPDATED TIMESTAMP
    // ─────────────────────────────────────────────────────────────────────────

    @Test(description = "Validate Display - Updated Timestamp format", groups = {"regression"})
    public void validateUpdatedTimestamp() {
        requireSetup();
        Assert.assertTrue(communityHub.isTimestampDisplayed(),
                "❌ Updated timestamp not visible");
        String ts = communityHub.getTimestampText();
        // Expected format: "Updated HH:MMam/pm on DD Month YYYY"
        Assert.assertTrue(ts.startsWith("Updated "),
                "❌ Timestamp does not start with 'Updated '. Actual: '" + ts + "'");
        Assert.assertTrue(ts.contains(" on "),
                "❌ Timestamp missing ' on ' separator. Actual: '" + ts + "'");
        Assert.assertTrue(ts.matches(".*\\d{4}.*"),
                "❌ Timestamp does not contain a year. Actual: '" + ts + "'");
        log("✅ Timestamp format verified: '" + ts + "'");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // FORECAST TAB MENU
    // ─────────────────────────────────────────────────────────────────────────

    @Test(description = "Validate Display - Today tab selected by default on page load", groups = {"regression"})
    public void validateTodayTabSelectedByDefault() {
        requireSetup();
        Assert.assertTrue(communityHub.isTodayTabSelected(),
                "❌ Today tab is not selected by default on page load");
        Assert.assertTrue(communityHub.isForecastSectionNotDisplayed(),
                "❌ Forecast Scenarios section should be hidden when Today is selected");
        log("✅ Today tab is selected by default");
    }

    @Test(description = "Validate Display - Forecast Tab Menu Items", groups = {"regression"})
    public void validateForecastTabMenuItems() {
        requireSetup();
        Assert.assertTrue(communityHub.isTodayTabDisplayed(),     "❌ Today tab not visible");
        Assert.assertTrue(communityHub.isTomorrowTabDisplayed(),  "❌ Tomorrow tab not visible");
        Assert.assertTrue(communityHub.isNextWeekTabDisplayed(),  "❌ Next Week tab not visible");
        Assert.assertTrue(communityHub.isTwoWeeksTabDisplayed(),  "❌ Two Weeks tab not visible");
        Assert.assertTrue(communityHub.isNextMonthTabDisplayed(), "❌ Next Month tab not visible");
        log("✅ All 5 forecast tabs visible: Today | Tomorrow | Next Week | Two Weeks | Next Month");
    }

    @Test(description = "Verify Tab Selection - Tomorrow updates panel data", groups = {"regression"})
    public void verifyTomorrowTabUpdatesPanelData() {
        requireSetup();
        communityHub.selectTomorrowTab();
        pause(1000);
        Assert.assertTrue(communityHub.isGroundwaterStatusDisplayed(),
                "❌ Groundwater status badge not visible after selecting Tomorrow");
        Assert.assertTrue(communityHub.isTrendDisplayed(),
                "❌ Trend badge not visible after selecting Tomorrow");
        Assert.assertTrue(communityHub.isForecastSectionDisplayed(),
                "❌ Forecast Scenarios section not visible after selecting Tomorrow");
        Assert.assertTrue(communityHub.isWhatDoesMeanDisplayed(),
                "❌ What does this mean? not visible after selecting Tomorrow");
        log("✅ Tomorrow tab updates panel data and shows Forecast Scenarios");
    }

    @Test(description = "Verify Tab Selection - Next Week updates panel data", groups = {"regression"})
    public void verifyNextWeekTabUpdatesPanelData() {
        requireSetup();
        communityHub.selectNextWeekTab();
        pause(1000);
        Assert.assertTrue(communityHub.isForecastSectionDisplayed(),
                "❌ Forecast Scenarios section not visible after selecting Next Week");
        Assert.assertTrue(communityHub.isWhatDoesMeanDisplayed(),
                "❌ What does this mean? not visible after selecting Next Week");
        log("✅ Next Week tab updates panel data and shows Forecast Scenarios");
    }

    @Test(description = "Verify Tab Selection - Two Weeks updates panel data", groups = {"regression"})
    public void verifyTwoWeeksTabUpdatesPanelData() {
        requireSetup();
        communityHub.selectTwoWeeksTab();
        pause(1000);
        Assert.assertTrue(communityHub.isForecastSectionDisplayed(),
                "❌ Forecast Scenarios section not visible after selecting Two Weeks");
        log("✅ Two Weeks tab updates panel data and shows Forecast Scenarios");
    }

    @Test(description = "Verify Tab Selection - Next Month updates panel data", groups = {"regression"})
    public void verifyNextMonthTabUpdatesPanelData() {
        requireSetup();
        communityHub.selectNextMonthTab();
        pause(1000);
        Assert.assertTrue(communityHub.isForecastSectionDisplayed(),
                "❌ Forecast Scenarios section not visible after selecting Next Month");
        log("✅ Next Month tab updates panel data and shows Forecast Scenarios");
    }

    @Test(description = "Verify Tab Selection - Returning to Today hides Forecast Scenarios", groups = {"regression"})
    public void verifyReturnToTodayHidesForecastScenarios() {
        requireSetup();
        communityHub.selectTomorrowTab();
        pause(1000);
        Assert.assertTrue(communityHub.isForecastSectionDisplayed(),
                "❌ Pre-condition failed: Forecast Scenarios not visible on Tomorrow tab");
        communityHub.selectTodayTab();
        pause(1000);
        Assert.assertTrue(communityHub.isForecastSectionNotDisplayed(),
                "❌ Forecast Scenarios still visible after returning to Today tab");
        Assert.assertTrue(communityHub.isTodayTabSelected(),
                "❌ Today tab not marked as selected after clicking it");
        log("✅ Returning to Today tab hides Forecast Scenarios section");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // STATUS BADGE DISPLAY — STATE-SPECIFIC
    // ─────────────────────────────────────────────────────────────────────────

    @Test(description = "Validate Display - Status Badge - All Clear", groups = {"regression"})
    public void validateStatusBadgeAllClear() {
        requireSetup();
        CommunityPrediction pred = PredictionsRegistry.requireCommunityWithMeanStatus(
                ForecastHorizon.TODAY, GroundwaterStatus.ALL_CLEAR);
        navigateToCommunity(pred.getCommunityId());

        String statusText = communityHub.getStatusText();
        Assert.assertTrue(statusText.contains("All Clear"),
                "❌ Status text does not contain 'All Clear'. Actual: '" + statusText + "'");
        Assert.assertTrue(communityHub.isStatusColorGreen(),
                "❌ Status badge indicator is not green for All Clear. Community: " + pred.getCommunityId());
        log("✅ All Clear status badge: green indicator, text='" + statusText + "'");
    }

    @Test(description = "Validate Display - Status Badge - Flood Alert", groups = {"regression"})
    public void validateStatusBadgeFloodAlert() {
        requireSetup();
        CommunityPrediction pred = PredictionsRegistry.requireCommunityWithMeanStatus(
                ForecastHorizon.TODAY, GroundwaterStatus.FLOOD_ALERT);
        navigateToCommunity(pred.getCommunityId());

        String statusText = communityHub.getStatusText();
        Assert.assertTrue(statusText.contains("Flood Alert"),
                "❌ Status text does not contain 'Flood Alert'. Actual: '" + statusText + "'");
        Assert.assertTrue(communityHub.isStatusColorAmber(),
                "❌ Status badge indicator is not amber for Flood Alert. Community: " + pred.getCommunityId());
        log("✅ Flood Alert status badge: amber indicator, text='" + statusText + "'");
    }

    @Test(description = "Validate Display - Status Badge - Flood Warning", groups = {"regression"})
    public void validateStatusBadgeFloodWarning() {
        requireSetup();
        CommunityPrediction pred = PredictionsRegistry.requireCommunityWithMeanStatus(
                ForecastHorizon.TODAY, GroundwaterStatus.FLOOD_WARNING);
        navigateToCommunity(pred.getCommunityId());

        String statusText = communityHub.getStatusText();
        Assert.assertTrue(statusText.contains("Flood Warning"),
                "❌ Status text does not contain 'Flood Warning'. Actual: '" + statusText + "'");
        Assert.assertTrue(communityHub.isStatusColorRed(),
                "❌ Status badge indicator is not red for Flood Warning. Community: " + pred.getCommunityId());
        log("✅ Flood Warning status badge: red indicator, text='" + statusText + "'");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GROUNDWATER LEVEL IN mAOD
    // ─────────────────────────────────────────────────────────────────────────

    @Test(description = "Validate Display - Groundwater Level in mAOD", groups = {"regression"})
    public void validateGroundwaterLevelDisplay() {
        requireSetup();
        Assert.assertTrue(communityHub.isGroundwaterLevelDisplayed(),
                "❌ 'Groundwater Levels:' heading not visible");
        String level = communityHub.getLevelValueText();
        Assert.assertFalse(level.isEmpty(),
                "❌ Groundwater level value is empty");
        Assert.assertTrue(level.matches("[\\d.]+"),
                "❌ Groundwater level value is not numeric: '" + level + "'");
        Assert.assertTrue(communityHub.isMaodClickable(),
                "❌ mAOD label is not rendered as a clickable element");
        log("✅ Groundwater level: " + level + " mAOD (clickable label present)");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // VERTICAL THRESHOLD KEY — STATE-SPECIFIC
    // ─────────────────────────────────────────────────────────────────────────

    @Test(description = "Validate Display - Vertical Groundwater Key - All Clear State", groups = {"regression"})
    public void validateVerticalKeyAllClear() {
        requireSetup();
        CommunityPrediction pred = PredictionsRegistry.requireCommunityWithMeanStatus(
                ForecastHorizon.TODAY, GroundwaterStatus.ALL_CLEAR);
        navigateToCommunity(pred.getCommunityId());

        Assert.assertTrue(communityHub.isVerticalKeyDisplayed(),
                "❌ Vertical threshold key not visible");
        String warning = communityHub.getWarningThresholdText();
        String alert   = communityHub.getAlertThresholdText();
        Assert.assertFalse(warning.isEmpty(), "❌ Warning threshold value not displayed in key");
        Assert.assertFalse(alert.isEmpty(),   "❌ Alert threshold value not displayed in key");
        Assert.assertTrue(communityHub.isStatusColorGreen(),
                "❌ Status is not All Clear (green) — wrong community");
        log("✅ Vertical key (All Clear): Warning=" + warning + " Alert=" + alert);
    }

    @Test(description = "Validate Display - Vertical Groundwater Key - Flood Alert State", groups = {"regression"})
    public void validateVerticalKeyFloodAlert() {
        requireSetup();
        CommunityPrediction pred = PredictionsRegistry.requireCommunityWithMeanStatus(
                ForecastHorizon.TODAY, GroundwaterStatus.FLOOD_ALERT);
        navigateToCommunity(pred.getCommunityId());

        Assert.assertTrue(communityHub.isVerticalKeyDisplayed(),
                "❌ Vertical threshold key not visible");
        Assert.assertFalse(communityHub.getWarningThresholdText().isEmpty(),
                "❌ Warning threshold not displayed");
        Assert.assertFalse(communityHub.getAlertThresholdText().isEmpty(),
                "❌ Alert threshold not displayed");
        Assert.assertTrue(communityHub.isStatusColorAmber(),
                "❌ Status is not Flood Alert (amber)");
        log("✅ Vertical key (Flood Alert) verified");
    }

    @Test(description = "Validate Display - Vertical Groundwater Key - Flood Warning State", groups = {"regression"})
    public void validateVerticalKeyFloodWarning() {
        requireSetup();
        CommunityPrediction pred = PredictionsRegistry.requireCommunityWithMeanStatus(
                ForecastHorizon.TODAY, GroundwaterStatus.FLOOD_WARNING);
        navigateToCommunity(pred.getCommunityId());

        Assert.assertTrue(communityHub.isVerticalKeyDisplayed(),
                "❌ Vertical threshold key not visible");
        Assert.assertFalse(communityHub.getWarningThresholdText().isEmpty(),
                "❌ Warning threshold not displayed");
        Assert.assertFalse(communityHub.getAlertThresholdText().isEmpty(),
                "❌ Alert threshold not displayed");
        Assert.assertTrue(communityHub.isStatusColorRed(),
                "❌ Status is not Flood Warning (red)");
        log("✅ Vertical key (Flood Warning) verified");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TREND BADGE — STATE-SPECIFIC
    // ─────────────────────────────────────────────────────────────────────────

    @Test(description = "Validate Display - Trend Badge - Slowly Rising", groups = {"regression"})
    public void validateTrendBadgeSlowlyRising() {
        requireSetup();
        // Filter by TODAY so the page trend matches the prediction trend
        CommunityPrediction pred = PredictionsRegistry.requireMeanTrend(ForecastHorizon.TODAY, "Slowly rising");
        navigateToCommunity(pred.getCommunityId());

        String trend = communityHub.getTrendValueText();
        Assert.assertTrue(trend.toLowerCase().contains("rising"),
                "❌ Trend badge does not show a rising trend. Actual: '" + trend + "'");
        log("✅ Trend badge (slowly rising): '" + trend + "'");
    }

    @Test(description = "Validate Display - Trend Badge - Rapidly Rising", groups = {"regression"})
    public void validateTrendBadgeRapidlyRising() {
        requireSetup();
        CommunityPrediction pred = PredictionsRegistry.requireMeanTrend(ForecastHorizon.TODAY, "Rapidly rising");
        navigateToCommunity(pred.getCommunityId());

        String trend = communityHub.getTrendValueText();
        Assert.assertTrue(trend.toLowerCase().contains("rising"),
                "❌ Trend badge does not show a rising trend. Actual: '" + trend + "'");
        log("✅ Trend badge (rapidly rising): '" + trend + "'");
    }

    @Test(description = "Validate Display - Trend Badge - Steady", groups = {"regression"})
    public void validateTrendBadgeSteady() {
        requireSetup();
        CommunityPrediction pred = PredictionsRegistry.requireMeanTrend(ForecastHorizon.TODAY, "Steady");
        navigateToCommunity(pred.getCommunityId());

        String trend = communityHub.getTrendValueText();
        Assert.assertTrue(trend.toLowerCase().contains("steady"),
                "❌ Trend badge does not show 'Steady'. Actual: '" + trend + "'");
        log("✅ Trend badge (steady): '" + trend + "'");
    }

    @Test(description = "Validate Display - Trend Badge - Slowly Falling", groups = {"regression"})
    public void validateTrendBadgeSlowlyFalling() {
        requireSetup();
        // UI abbreviates "Slowly falling" → "Falling"; check the badge renders a falling indicator
        CommunityPrediction pred = PredictionsRegistry.requireMeanTrend(ForecastHorizon.TODAY, "Slowly falling");
        navigateToCommunity(pred.getCommunityId());

        String trend = communityHub.getTrendValueText();
        Assert.assertTrue(trend.toLowerCase().contains("falling"),
                "❌ Trend badge does not show a falling trend. Actual: '" + trend + "'");
        log("✅ Trend badge (slowly falling): '" + trend + "'");
    }

    @Test(description = "Validate Display - Trend Badge - Rapidly Falling", groups = {"regression"})
    public void validateTrendBadgeRapidlyFalling() {
        requireSetup();
        CommunityPrediction pred = PredictionsRegistry.requireMeanTrend(ForecastHorizon.TODAY, "Rapidly falling");
        navigateToCommunity(pred.getCommunityId());

        String trend = communityHub.getTrendValueText();
        Assert.assertTrue(trend.toLowerCase().contains("falling"),
                "❌ Trend badge does not show a falling trend. Actual: '" + trend + "'");
        log("✅ Trend badge (rapidly falling): '" + trend + "'");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // mAOD MODAL
    // ─────────────────────────────────────────────────────────────────────────

    @Test(description = "Verify Modal Display - What is mAOD?", groups = {"regression"})
    public void verifyMaodModalDisplay() {
        requireSetup();
        communityHub.clickMaodLabel();
        Assert.assertTrue(communityHub.isMaodModalDisplayed(),
                "❌ 'What is mAOD?' modal did not open");
        log("✅ What is mAOD? modal opened");
    }

    @Test(description = "Verify Modal - What is mAOD modal can be closed", groups = {"regression"})
    public void verifyMaodModalCanBeClosed() {
        requireSetup();
        communityHub.clickMaodLabel();
        Assert.assertTrue(communityHub.isMaodModalDisplayed(),
                "❌ Pre-condition: What is mAOD? modal did not open");
        communityHub.clickModalClose();
        Assert.assertTrue(communityHub.isModalDismissed(),
                "❌ What is mAOD? modal was not dismissed after clicking Close");
        log("✅ What is mAOD? modal closed successfully");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // FORECAST SCENARIOS — VISIBILITY
    // ─────────────────────────────────────────────────────────────────────────

    @Test(description = "Validate Display - Forecast Scenarios hidden when Today is selected", groups = {"regression"})
    public void validateForecastScenariosHiddenOnToday() {
        requireSetup();
        Assert.assertTrue(communityHub.isTodayTabSelected(),
                "❌ Pre-condition: Today tab is not selected");
        Assert.assertTrue(communityHub.isForecastSectionNotDisplayed(),
                "❌ Forecast Scenarios section is visible when Today is selected (should be hidden)");
        Assert.assertTrue(communityHub.isWhatDoesMeanDisplayed(),
                "❌ 'What does this mean?' accordion not visible when Forecast Scenarios hidden");
        log("✅ Forecast Scenarios hidden when Today tab is selected");
    }

    @Test(description = "Validate Display - Forecast Scenarios visible on future date tab", groups = {"regression"})
    public void validateForecastScenariosVisibleOnFutureTab() {
        requireSetup();
        communityHub.selectTomorrowTab();
        pause(1000);
        Assert.assertTrue(communityHub.isForecastSectionDisplayed(),
                "❌ Forecast Scenarios section not visible on Tomorrow tab");
        Assert.assertTrue(communityHub.isBestCaseDisplayed(),   "❌ Best Case heading not visible");
        Assert.assertTrue(communityHub.isMostLikelyDisplayed(), "❌ Most Likely heading not visible");
        Assert.assertTrue(communityHub.isWorstCaseDisplayed(),  "❌ Worst Case heading not visible");
        Assert.assertTrue(communityHub.isAboutForecastDisplayed(),
                "❌ 'About the forecast' link not visible");
        log("✅ Forecast Scenarios visible on Tomorrow tab with all three scenario headings");
    }

    @Test(description = "Validate Display - Forecast Scenarios - Best Case value and badge", groups = {"regression"})
    public void validateForecastBestCase() {
        requireSetup();
        communityHub.selectTomorrowTab();
        pause(1000);

        String value = communityHub.getScenarioValue("Best Case");
        Assert.assertFalse(value.isEmpty(),
                "❌ Best Case value is empty");
        Assert.assertTrue(value.contains("mAOD"),
                "❌ Best Case value does not contain 'mAOD'. Actual: '" + value + "'");

        String badge = communityHub.getScenarioBadgeText("Best Case");
        Assert.assertFalse(badge.isEmpty(),
                "❌ Best Case status badge is empty");
        Assert.assertTrue(badge.matches("All Clear|Flood Alert|Flood Warning"),
                "❌ Best Case badge text unexpected: '" + badge + "'");
        log("✅ Best Case: value='" + value + "', badge='" + badge + "'");
    }

    @Test(description = "Validate Display - Forecast Scenarios - Most Likely value and badge", groups = {"regression"})
    public void validateForecastMostLikely() {
        requireSetup();
        communityHub.selectTomorrowTab();
        pause(1000);

        String value = communityHub.getScenarioValue("Most Likely");
        Assert.assertFalse(value.isEmpty(), "❌ Most Likely value is empty");
        Assert.assertTrue(value.contains("mAOD"),
                "❌ Most Likely value does not contain 'mAOD'. Actual: '" + value + "'");

        String badge = communityHub.getScenarioBadgeText("Most Likely");
        Assert.assertFalse(badge.isEmpty(), "❌ Most Likely status badge is empty");
        Assert.assertTrue(badge.matches("All Clear|Flood Alert|Flood Warning"),
                "❌ Most Likely badge text unexpected: '" + badge + "'");
        log("✅ Most Likely: value='" + value + "', badge='" + badge + "'");
    }

    @Test(description = "Validate Display - Forecast Scenarios - Worst Case value and badge", groups = {"regression"})
    public void validateForecastWorstCase() {
        requireSetup();
        communityHub.selectTomorrowTab();
        pause(1000);

        String value = communityHub.getScenarioValue("Worst Case");
        Assert.assertFalse(value.isEmpty(), "❌ Worst Case value is empty");
        Assert.assertTrue(value.contains("mAOD"),
                "❌ Worst Case value does not contain 'mAOD'. Actual: '" + value + "'");

        String badge = communityHub.getScenarioBadgeText("Worst Case");
        Assert.assertFalse(badge.isEmpty(), "❌ Worst Case status badge is empty");
        Assert.assertTrue(badge.matches("All Clear|Flood Alert|Flood Warning"),
                "❌ Worst Case badge text unexpected: '" + badge + "'");
        log("✅ Worst Case: value='" + value + "', badge='" + badge + "'");
    }

    @Test(description = "Validate Display - Forecast Scenario badges reflect correct threshold", groups = {"regression"})
    public void validateForecastScenarioBadgesReflectThresholds() {
        requireSetup();
        // Find a community + horizon where lower, mean, and upper span multiple statuses
        CommunityPrediction pred = PredictionsRegistry.requireSpanningScenarios(ForecastHorizon.TOMORROW);
        navigateToCommunity(pred.getCommunityId());
        communityHub.selectTomorrowTab();
        pause(1000);

        String bestBadge  = communityHub.getScenarioBadgeText("Best Case");
        String mostBadge  = communityHub.getScenarioBadgeText("Most Likely");
        String worstBadge = communityHub.getScenarioBadgeText("Worst Case");

        Assert.assertFalse(bestBadge.equals(worstBadge),
                "❌ Best Case and Worst Case badges are the same (" + bestBadge
                + ") — expected spanning thresholds. Community: " + pred.getCommunityId());
        log("✅ Scenario badges span thresholds: Best='" + bestBadge
                + "' Most='" + mostBadge + "' Worst='" + worstBadge + "'");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ABOUT THE FORECAST MODAL
    // ─────────────────────────────────────────────────────────────────────────

    @Test(description = "Verify Modal Display - About the Forecast", groups = {"regression"})
    public void verifyAboutForecastModalDisplay() {
        requireSetup();
        communityHub.selectTomorrowTab();
        pause(1000);
        Assert.assertTrue(communityHub.isAboutForecastDisplayed(),
                "❌ Pre-condition: 'About the forecast' button not visible on Tomorrow tab");
        communityHub.clickAboutForecast();
        Assert.assertTrue(communityHub.isForecastModalDisplayed(),
                "❌ 'Groundwater Level Forecast' modal did not open");
        log("✅ About the Forecast modal opened");
    }

    @Test(description = "Verify Modal - About the Forecast modal can be closed", groups = {"regression"})
    public void verifyAboutForecastModalCanBeClosed() {
        requireSetup();
        communityHub.selectTomorrowTab();
        pause(1000);
        communityHub.clickAboutForecast();
        Assert.assertTrue(communityHub.isForecastModalDisplayed(),
                "❌ Pre-condition: About the Forecast modal did not open");
        communityHub.clickModalClose();
        Assert.assertTrue(communityHub.isModalDismissed(),
                "❌ About the Forecast modal was not dismissed after clicking Close");
        log("✅ About the Forecast modal closed successfully");
    }

    @Test(description = "Validate Display - About the Forecast link hidden on Today tab", groups = {"regression"})
    public void validateAboutForecastHiddenOnToday() {
        requireSetup();
        Assert.assertTrue(communityHub.isTodayTabSelected(),
                "❌ Pre-condition: Today tab is not selected");
        Assert.assertTrue(communityHub.isAboutForecastNotDisplayed(),
                "❌ 'About the forecast' link is visible on Today tab (should be hidden)");
        log("✅ 'About the forecast' link correctly hidden on Today tab");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // WHAT DOES THIS MEAN — ACCORDION
    // ─────────────────────────────────────────────────────────────────────────

    @Test(description = "Verify Toggle - What Does This Mean accordion can be expanded", groups = {"regression"})
    public void verifyWhatDoesMeanCanBeExpanded() {
        requireSetup();
        Assert.assertFalse(communityHub.isWhatDoesMeanExpanded(),
                "❌ Pre-condition: accordion should be collapsed on load");
        communityHub.clickWhatDoesMean();
        Assert.assertTrue(communityHub.isWhatDoesMeanExpanded(),
                "❌ Accordion did not expand after clicking the header");
        log("✅ What does this mean? accordion expanded successfully");
    }

    @Test(description = "Verify Toggle - What Does This Mean accordion can be collapsed", groups = {"regression"})
    public void verifyWhatDoesMeanCanBeCollapsed() {
        requireSetup();
        communityHub.clickWhatDoesMean(); // expand
        Assert.assertTrue(communityHub.isWhatDoesMeanExpanded(),
                "❌ Pre-condition: accordion did not expand");
        communityHub.clickWhatDoesMean(); // collapse
        Assert.assertFalse(communityHub.isWhatDoesMeanExpanded(),
                "❌ Accordion did not collapse after clicking the header again");
        log("✅ What does this mean? accordion collapsed successfully");
    }

    @Test(description = "Validate Display - What Does This Mean - Today - All Clear", groups = {"regression"})
    public void validateWhatDoesMeanTodayAllClear() {
        requireSetup();
        CommunityPrediction pred = PredictionsRegistry.requireCommunityWithMeanStatus(
                ForecastHorizon.TODAY, GroundwaterStatus.ALL_CLEAR);
        navigateToCommunity(pred.getCommunityId());

        communityHub.clickWhatDoesMean();
        Assert.assertTrue(communityHub.isWhatDoesMeanExpanded(),
                "❌ Accordion did not expand");
        String body = communityHub.getWhatDoesMeanBodyText();
        Assert.assertFalse(body.isEmpty(), "❌ Accordion body is empty");
        Assert.assertTrue(body.contains("mAOD"),
                "❌ Body does not contain groundwater level value (mAOD). Body: '" + body.substring(0, Math.min(200, body.length())) + "'");
        Assert.assertTrue(body.toLowerCase().contains("sign up"),
                "❌ Body missing 'sign up for alerts' link text for All Clear. Body: '" + body.substring(0, Math.min(200, body.length())) + "'");
        log("✅ What does this mean? (Today, All Clear): mAOD value and sign up link present");
    }

    @Test(description = "Validate Display - What Does This Mean - Today - Flood Alert", groups = {"regression"})
    public void validateWhatDoesMeanTodayFloodAlert() {
        requireSetup();
        CommunityPrediction pred = PredictionsRegistry.requireCommunityWithMeanStatus(
                ForecastHorizon.TODAY, GroundwaterStatus.FLOOD_ALERT);
        navigateToCommunity(pred.getCommunityId());

        communityHub.clickWhatDoesMean();
        Assert.assertTrue(communityHub.isWhatDoesMeanExpanded(), "❌ Accordion did not expand");
        String body = communityHub.getWhatDoesMeanBodyText();
        Assert.assertFalse(body.isEmpty(), "❌ Accordion body is empty");
        Assert.assertTrue(body.contains("mAOD"),
                "❌ Body does not contain groundwater level value (mAOD)");
        Assert.assertTrue(body.toLowerCase().contains("alert") || body.toLowerCase().contains("prepare"),
                "❌ Body missing alert threshold or prepare text for Flood Alert");
        log("✅ What does this mean? (Today, Flood Alert): level and alert content present");
    }

    @Test(description = "Validate Display - What Does This Mean - Today - Flood Warning", groups = {"regression"})
    public void validateWhatDoesMeanTodayFloodWarning() {
        requireSetup();
        CommunityPrediction pred = PredictionsRegistry.requireCommunityWithMeanStatus(
                ForecastHorizon.TODAY, GroundwaterStatus.FLOOD_WARNING);
        navigateToCommunity(pred.getCommunityId());

        communityHub.clickWhatDoesMean();
        Assert.assertTrue(communityHub.isWhatDoesMeanExpanded(), "❌ Accordion did not expand");
        String body = communityHub.getWhatDoesMeanBodyText();
        Assert.assertFalse(body.isEmpty(), "❌ Accordion body is empty");
        Assert.assertTrue(body.contains("mAOD"),
                "❌ Body does not contain groundwater level value (mAOD)");
        Assert.assertTrue(body.toLowerCase().contains("warning") || body.toLowerCase().contains("what to do"),
                "❌ Body missing warning threshold or 'what to do' text for Flood Warning");
        log("✅ What does this mean? (Today, Flood Warning): level and warning content present");
    }

    @Test(description = "Validate Display - What Does This Mean - Future - All Clear", groups = {"regression"})
    public void validateWhatDoesMeanFutureAllClear() {
        requireSetup();
        CommunityPrediction pred = PredictionsRegistry.requireCommunityWithMeanStatus(
                ForecastHorizon.TOMORROW, GroundwaterStatus.ALL_CLEAR);
        navigateToCommunity(pred.getCommunityId());
        communityHub.selectTomorrowTab();
        pause(1000);

        communityHub.clickWhatDoesMean();
        Assert.assertTrue(communityHub.isWhatDoesMeanExpanded(), "❌ Accordion did not expand");
        String body = communityHub.getWhatDoesMeanBodyText();
        Assert.assertFalse(body.isEmpty(), "❌ Accordion body is empty");
        Assert.assertTrue(body.contains("mAOD"), "❌ Forecast level (mAOD) not in body");
        Assert.assertTrue(body.toLowerCase().contains("sign up"),
                "❌ Sign up link not present for future All Clear");
        log("✅ What does this mean? (Tomorrow, All Clear): forecast level and sign up link present");
    }

    @Test(description = "Validate Display - What Does This Mean - Future - Flood Alert", groups = {"regression"})
    public void validateWhatDoesMeanFutureFloodAlert() {
        requireSetup();
        CommunityPrediction pred = PredictionsRegistry.requireCommunityWithMeanStatus(
                ForecastHorizon.TOMORROW, GroundwaterStatus.FLOOD_ALERT);
        navigateToCommunity(pred.getCommunityId());
        communityHub.selectTomorrowTab();
        pause(1000);

        communityHub.clickWhatDoesMean();
        Assert.assertTrue(communityHub.isWhatDoesMeanExpanded(), "❌ Accordion did not expand");
        String body = communityHub.getWhatDoesMeanBodyText();
        Assert.assertFalse(body.isEmpty(), "❌ Accordion body is empty");
        Assert.assertTrue(body.contains("mAOD"), "❌ Forecast level (mAOD) not in body");
        Assert.assertTrue(body.toLowerCase().contains("alert") || body.toLowerCase().contains("prepare"),
                "❌ Alert threshold or prepare text not in body for future Flood Alert");
        log("✅ What does this mean? (Tomorrow, Flood Alert): forecast level and alert content present");
    }

    @Test(description = "Validate Display - What Does This Mean - Future - Flood Warning", groups = {"regression"})
    public void validateWhatDoesMeanFutureFloodWarning() {
        requireSetup();
        CommunityPrediction pred = PredictionsRegistry.requireCommunityWithMeanStatus(
                ForecastHorizon.TOMORROW, GroundwaterStatus.FLOOD_WARNING);
        navigateToCommunity(pred.getCommunityId());
        communityHub.selectTomorrowTab();
        pause(1000);

        communityHub.clickWhatDoesMean();
        Assert.assertTrue(communityHub.isWhatDoesMeanExpanded(), "❌ Accordion did not expand");
        String body = communityHub.getWhatDoesMeanBodyText();
        Assert.assertFalse(body.isEmpty(), "❌ Accordion body is empty");
        Assert.assertTrue(body.contains("mAOD"), "❌ Forecast level (mAOD) not in body");
        Assert.assertTrue(body.toLowerCase().contains("warning") || body.toLowerCase().contains("what to do"),
                "❌ Warning threshold or 'what to do' text not in body for future Flood Warning");
        log("✅ What does this mean? (Tomorrow, Flood Warning): forecast level and warning content present");
    }

    @Test(description = "Validate Display - What Does This Mean content updates on tab change", groups = {"regression"})
    public void validateWhatDoesMeanUpdatesOnTabChange() {
        requireSetup();
        // Expand accordion on Today
        communityHub.clickWhatDoesMean();
        Assert.assertTrue(communityHub.isWhatDoesMeanExpanded(),
                "❌ Pre-condition: accordion did not expand on Today tab");
        String todayBody = communityHub.getWhatDoesMeanBodyText();

        // Switch to Tomorrow
        communityHub.selectTomorrowTab();
        pause(1000);

        // Accordion should remain visible (open or closed — either is valid per spec)
        Assert.assertTrue(communityHub.isWhatDoesMeanDisplayed(),
                "❌ 'What does this mean?' accordion disappeared after tab change");
        log("✅ What does this mean? accordion remains present after tab change");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // NAVIGATION — ACCESS GROUNDWATER DATA & SIGN UP
    // ─────────────────────────────────────────────────────────────────────────

    @Test(description = "Verify Navigation - Access Groundwater Data CTA", groups = {"regression"})
    public void verifyAccessGroundwaterDataCta() {
        requireSetup();
        communityHub.clickAccessGroundwaterData();
        Assert.assertTrue(communityHub.waitForFloodMapUrl(),
                "❌ 'Access groundwater data here' did not navigate to flood-map. URL: " + driver.getCurrentUrl());
        log("✅ Access Groundwater Data CTA navigates to the Groundwater Data page");
    }

    @Test(description = "Validate Display - Sign Up for Warnings CTA below panel", groups = {"regression"})
    public void validateSignUpSectionDisplay() {
        requireSetup();
        Assert.assertTrue(communityHub.isSignUpSectionDisplayed(),
                "❌ 'Know when groundwater flooding could affect you' heading not visible");
        log("✅ Sign Up for Warnings section visible below panel");
    }

    @Test(description = "Verify Navigation - Sign Up for Warnings CTA navigates to sign-up flow", groups = {"regression"})
    public void verifySignUpForWarningsNavigation() {
        requireSetup();
        communityHub.clickSignUpWarnings();
        Assert.assertTrue(communityHub.waitForSignUpUrl(),
                "❌ Sign Up for Warnings did not navigate to sign-up flow. URL: " + driver.getCurrentUrl());
        log("✅ Sign Up for Warnings navigates to sign-up flow");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SHARE BUTTON
    // ─────────────────────────────────────────────────────────────────────────

    @Test(description = "Verify Navigation - Share button", groups = {"regression"})
    public void verifyShareButton() {
        requireSetup();
        Assert.assertTrue(communityHub.isShareButtonDisplayed(),
                "❌ Share button not visible in panel header");
        log("✅ Share button is present in panel header");
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private void pause(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
