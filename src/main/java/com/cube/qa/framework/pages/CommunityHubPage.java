package com.cube.qa.framework.pages;

import com.cube.qa.framework.utils.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class CommunityHubPage extends BasePage {

    // Page load anchor
    private final By sectionHeading      = By.xpath("//h2[normalize-space()='Groundwater Flooding Alerts & Warnings']");

    // Groundwater Alerts & Warnings section
    private final By updatedTimestamp    = By.xpath("//p[contains(normalize-space(),'Updated ')]");
    private final By dataSourcesBtn      = By.xpath("//button[normalize-space()='Our Data Sources']");
    private final By groundwaterStatus   = By.xpath("//h3[contains(normalize-space(),'Groundwater Status:')]");
    private final By groundwaterLevel    = By.xpath("//p[normalize-space()='Groundwater Level:']");
    private final By trendLabel          = By.xpath("//p[normalize-space()='Trend:']");
    private final By whatDoesMeanBtn     = By.xpath("//button[normalize-space()='What does this mean?']");
    private final By mapCanvas           = By.cssSelector("canvas.mapboxgl-canvas");
    private final By forecastHeading     = By.xpath("//span[normalize-space()='Groundwater Level Forecast']");

    // CTAs
    private final By viewHistoricalData  = By.xpath("//a[normalize-space()='View Historical Data']");
    private final By viewFloodMapLink    = By.xpath("//a[normalize-space()='Flood Map']");

    // Be Ready for Any Situation section
    private final By beReadyHeading      = By.xpath("//h3[normalize-space()='Be ready for any situation']");
    private final By actionPlanCta       = By.cssSelector("a[href='action-plan']");
    private final By signUpWarningsCta   = By.cssSelector("a[href='alert-sign-up']");

    // Map key labels — in HTML DOM (not canvas); two responsive duplicates handled by isVisible() lambda
    private final By mapKeyBelowGround   = By.xpath("//span[normalize-space()='Groundwater may be just below ground']");
    private final By mapKeyOverGround    = By.xpath("//span[normalize-space()='Groundwater likely to be ponding or flowing overground']");

    // Groundwater Status state-specific elements
    // NOTE: Action message text may live inside the status h3 or as a sibling element.
    //       The XPaths below use a broad //* match and can be scoped further if needed.
    private final By allClearActionText    = By.xpath("//*[contains(normalize-space(),'No Action is Required') or contains(normalize-space(),'no active flood')]");
    private final By floodAlertActionText  = By.xpath("//*[contains(normalize-space(),'Be Prepared') or contains(normalize-space(),'prepare for a flood')]");
    private final By floodWarningActionText = By.xpath("//*[contains(normalize-space(),'Act Now') or contains(normalize-space(),'Immediate Action Required') or contains(normalize-space(),'must act now')]");

    // ── EA (Environment Agency) Flood Warnings section ───────────────────────

    private final By eaSectionHeading   = By.xpath("//h2[contains(normalize-space(),'Environment Agency')]");
    // Info icon button adjacent to the EA section title
    private final By eaInfoIconBtn      = By.xpath("//h2[contains(normalize-space(),'Environment Agency')]/..//button[not(contains(normalize-space(),'Our Data Sources'))]");
    private final By eaInfoModal        = By.xpath("//div[@role='dialog']//h2[contains(normalize-space(),'Environment Agency')]");
    private final By eaEmptyState       = By.xpath("//*[contains(normalize-space(),'no Environment Agency') or contains(normalize-space(),'currently no Environment Agency')]");
    private final By eaTimestamp        = By.xpath("//*[self::section or self::div][.//h2[contains(normalize-space(),'Environment Agency')]]//p[contains(normalize-space(),'Updated')]");
    private final By eaGovUkCta         = By.xpath("//a[contains(normalize-space(),'Check for flooding')]");

    // EA alert-type indicators  (scoped inside the EA container to avoid collision with groundwater-status h3)
    private final By eaSevereFloodWarning   = By.xpath("//*[self::section or self::div][.//h2[contains(normalize-space(),'Environment Agency')]]//h3[contains(normalize-space(),'Severe Flood Warning')]");
    private final By eaFloodWarning         = By.xpath("//*[self::section or self::div][.//h2[contains(normalize-space(),'Environment Agency')]]//h3[contains(normalize-space(),'Flood Warning') and not(contains(normalize-space(),'Severe'))]");
    private final By eaFloodAlert           = By.xpath("//*[self::section or self::div][.//h2[contains(normalize-space(),'Environment Agency')]]//h3[contains(normalize-space(),'Flood Alert')]");

    // EA alert card — first clickable card link (redirects to EA website)
    private final By eaAlertCardLink    = By.xpath("//*[self::section or self::div][.//h2[contains(normalize-space(),'Environment Agency')]]//a[contains(@href,'flood') or contains(@href,'environment') or contains(@href,'gov.uk')]");

    // ── MET Office Weather Warnings section ──────────────────────────────────

    private final By metSectionHeading  = By.xpath("//h2[contains(normalize-space(),'Met Office') or contains(normalize-space(),'MET Office')]");
    private final By metInfoIconBtn     = By.xpath("//h2[contains(normalize-space(),'Met Office') or contains(normalize-space(),'MET Office')]/..//button[not(contains(normalize-space(),'Our Data Sources'))]");
    private final By metInfoModal       = By.xpath("//div[@role='dialog']//h2[contains(normalize-space(),'Met Office') or contains(normalize-space(),'MET Office')]");
    private final By metEmptyState      = By.xpath("//*[contains(normalize-space(),'no Met Office') or contains(normalize-space(),'There are no Met Office')]");
    private final By metTimestamp       = By.xpath("//*[self::section or self::div][.//h2[contains(normalize-space(),'Met Office') or contains(normalize-space(),'MET Office')]]//p[contains(normalize-space(),'Updated')]");
    private final By metGotoCtaLink     = By.xpath("//a[contains(normalize-space(),'MET Office') or contains(normalize-space(),'Met Office Alerts') or contains(normalize-space(),'Met Office Warnings')]");

    // MET alert-type summary cards
    private final By metRedWarning      = By.xpath("//h3[contains(normalize-space(),'Red Warning')]");
    private final By metAmberWarning    = By.xpath("//h3[contains(normalize-space(),'Amber Warning')]");
    private final By metYellowWarning   = By.xpath("//h3[contains(normalize-space(),'Yellow Warning')]");

    // MET accordion toggle (first alert card toggle button with aria-expanded)
    private final By metFirstAlertToggle = By.xpath(
            "//*[self::section or self::div][.//h2[contains(normalize-space(),'Met Office') or contains(normalize-space(),'MET Office')]]//button[@aria-expanded]");

    // Modals (Headless UI portal — role=dialog, aria-modal=true)
    private final By modal                    = By.xpath("//div[@role='dialog'][@aria-modal='true']");
    private final By dataSourcesModalTitle    = By.xpath("//div[@role='dialog']//h2[normalize-space()='Our Data Sources']");
    private final By dataSourcesModalLink     = By.xpath("//div[@role='dialog']//a[normalize-space()='Hydrology Data Explorer']");
    private final By whatDoesMeanModalTitle   = By.xpath("//div[@role='dialog']//h2[normalize-space()='Groundwater Level Explainer']");
    private final By modalCloseBtn            = By.xpath("//div[@role='dialog']//button[normalize-space()='Close']");

    public CommunityHubPage(WebDriver driver) {
        super(driver);
    }

    public void waitForPageLoad() {
        waitForVisibility(sectionHeading);
        // Wait for the data section button to confirm the API data has returned
        // and React has fully rendered the interactive section — not just the heading
        waitForVisibility(dataSourcesBtn);
    }

    // Section elements

    public boolean isSectionHeadingDisplayed() {
        return isVisible(sectionHeading);
    }

    public boolean isTimestampDisplayed() {
        return isVisible(updatedTimestamp);
    }

    public String getTimestampText() {
        return getText(updatedTimestamp);
    }

    public boolean isDataSourcesDisplayed() {
        return isVisible(dataSourcesBtn);
    }

    public boolean isGroundwaterStatusDisplayed() {
        return isVisible(groundwaterStatus);
    }

    public boolean isGroundwaterLevelDisplayed() {
        return isVisible(groundwaterLevel);
    }

    public boolean isTrendDisplayed() {
        return isVisible(trendLabel);
    }

    public boolean isWhatDoesMeanDisplayed() {
        return isVisible(whatDoesMeanBtn);
    }

    public boolean isMapSnapshotDisplayed() {
        return isVisible(mapCanvas);
    }

    public boolean isForecastDisplayed() {
        return isVisible(forecastHeading);
    }

    // CTAs

    public void clickViewHistoricalData() {
        click(viewHistoricalData);
    }

    public void clickViewFloodMap() {
        click(viewFloodMapLink);
    }

    public boolean waitForFloodMapUrl() {
        return waitForUrlToContain("/flood-map");
    }

    // Be Ready section

    public boolean isBeReadySectionDisplayed() {
        return isVisible(beReadyHeading);
    }

    public void clickActionPlan() {
        click(actionPlanCta);
    }

    public void clickSignUpWarnings() {
        click(signUpWarningsCta);
    }

    public boolean waitForActionPlanUrl() {
        return waitForUrlToContain("/action-plan");
    }

    public boolean waitForSignUpUrl() {
        return waitForUrlToContain("alert-sign-up");
    }

    // Map key

    public boolean isMapKeyBelowGroundDisplayed() {
        return isVisible(mapKeyBelowGround);
    }

    public boolean isMapKeyOverGroundDisplayed() {
        return isVisible(mapKeyOverGround);
    }

    // Our Data Sources modal

    public void clickDataSources() {
        pause(2000);
        click(dataSourcesBtn);
    }

    public boolean isDataSourcesModalDisplayed() {
        return isVisible(dataSourcesModalTitle);
    }

    public String getDataSourcesLinkHref() {
        return waitForVisibility(dataSourcesModalLink).getAttribute("href");
    }

    public void clickDataSourcesLink() {
        click(dataSourcesModalLink);
    }

    public void clickModalClose() {
        click(modalCloseBtn);
    }

    public boolean isModalDismissed() {
        return waitForInvisibility(modal);
    }

    // What does this mean modal

    public void clickWhatDoesMean() {
        pause(2000);
        click(whatDoesMeanBtn);
    }

    public boolean isWhatDoesMeanModalDisplayed() {
        return isVisible(whatDoesMeanModalTitle);
    }

    // ── Groundwater status / trend / action state ─────────────────────────────

    /**
     * Returns the full visible text of the Groundwater Status h3, e.g.
     * "Groundwater Status: All Clear".
     */
    public String getStatusText() {
        return getText(groundwaterStatus);
    }

    /**
     * Returns a normalised color token ("green", "amber", "red", or "unknown")
     * by walking up the DOM from the status h3 and checking ancestor class names.
     * Works with Tailwind utility classes (green-*, amber-*, red-*) as well as
     * custom class names containing those colour words.
     */
    public String getStatusColorClass() {
        String js =
                "var h3 = document.evaluate(\"//h3[contains(., 'Groundwater Status:')]\", " +
                "  document, null, XPathResult.FIRST_ORDERED_NODE_TYPE, null).singleNodeValue;" +
                "if (!h3) return 'not-found';" +
                "var el = h3;" +
                "for (var i = 0; i < 8; i++) {" +
                "  var c = (el.className || '').toLowerCase();" +
                "  if (/green|emerald|teal/.test(c))  return 'green';" +
                "  if (/amber|orange/.test(c))         return 'amber';" +
                "  if (/red|danger|error/.test(c))     return 'red';" +
                "  el = el.parentElement;" +
                "  if (!el) break;" +
                "}" +
                "return 'unknown';";
        try {
            Object result = ((JavascriptExecutor) driver).executeScript(js);
            return result != null ? result.toString() : "unknown";
        } catch (Exception e) {
            return "unknown";
        }
    }

    public boolean isStatusColorGreen() { return "green".equals(getStatusColorClass()); }
    public boolean isStatusColorAmber() { return "amber".equals(getStatusColorClass()); }
    public boolean isStatusColorRed()   { return "red".equals(getStatusColorClass()); }

    /**
     * Returns the trend value text (e.g. "Increasing", "Decreasing", "Steady")
     * by finding the next sibling of the "Trend:" label paragraph.
     */
    public String getTrendValueText() {
        String js =
                "var ps = document.querySelectorAll('p');" +
                "for (var p of ps) {" +
                "  if (p.textContent.trim() === 'Trend:') {" +
                "    var next = p.nextElementSibling;" +
                "    return next ? next.textContent.trim() : '';" +
                "  }" +
                "}" +
                "return '';";
        try {
            Object result = ((JavascriptExecutor) driver).executeScript(js);
            return result != null ? result.toString().trim() : "";
        } catch (Exception e) {
            return "";
        }
    }

    // Action messages — visible text that describes what the user should do

    public boolean isAllClearActionDisplayed()    { return isVisible(allClearActionText); }
    public boolean isFloodAlertActionDisplayed()  { return isVisible(floodAlertActionText); }
    public boolean isFloodWarningActionDisplayed(){ return isVisible(floodWarningActionText); }

    // ── Status info icon (TC30503) ────────────────────────────────────────────

    /**
     * Clicks the info icon on the Groundwater Status component.
     * This is assumed to be the same "What does this mean?" button used in TC14899.
     * If the platform has a separate icon button, update the locator accordingly.
     */
    public void clickStatusInfoIcon() {
        pause(2000);
        click(whatDoesMeanBtn);
    }

    public boolean isStatusInfoModalDisplayed() {
        return isVisible(whatDoesMeanModalTitle);
    }

    // ── EA Flood Warnings section ─────────────────────────────────────────────

    public boolean isEaSectionDisplayed()         { return isVisible(eaSectionHeading); }
    public boolean isEaEmptyStateDisplayed()      { return isVisible(eaEmptyState); }
    public boolean isEaTimestampDisplayed()       { return isVisible(eaTimestamp); }
    public boolean isEaGovUkCtaDisplayed()        { return isVisible(eaGovUkCta); }

    public String getEaGovUkCtaHref() {
        return waitForVisibility(eaGovUkCta).getAttribute("href");
    }

    public void clickEaInfoIcon() {
        pause(2000);
        click(eaInfoIconBtn);
    }

    public boolean isEaInfoModalDisplayed() {
        return isVisible(eaInfoModal);
    }

    // EA alert type display checks

    public boolean isEaSevereFloodWarningDisplayed() { return isVisible(eaSevereFloodWarning); }
    public boolean isEaFloodWarningDisplayed()        { return isVisible(eaFloodWarning); }
    public boolean isEaFloodAlertDisplayed()          { return isVisible(eaFloodAlert); }

    public String getEaSevereFloodWarningText() { return getText(eaSevereFloodWarning); }
    public String getEaFloodWarningText()        { return getText(eaFloodWarning); }
    public String getEaFloodAlertText()          { return getText(eaFloodAlert); }

    public boolean isEaAlertCardDisplayed() {
        return isVisible(eaAlertCardLink);
    }

    public String getEaAlertCardHref() {
        return waitForVisibility(eaAlertCardLink).getAttribute("href");
    }

    // ── MET Office Weather Warnings section ───────────────────────────────────

    public boolean isMetSectionDisplayed()        { return isVisible(metSectionHeading); }
    public boolean isMetEmptyStateDisplayed()     { return isVisible(metEmptyState); }
    public boolean isMetTimestampDisplayed()      { return isVisible(metTimestamp); }
    public boolean isMetGotoCtaDisplayed()        { return isVisible(metGotoCtaLink); }

    public String getMetGotoCtaHref() {
        return waitForVisibility(metGotoCtaLink).getAttribute("href");
    }

    public void clickMetInfoIcon() {
        pause(2000);
        click(metInfoIconBtn);
    }

    public boolean isMetInfoModalDisplayed() {
        return isVisible(metInfoModal);
    }

    // MET alert type display checks

    public boolean isMetRedWarningDisplayed()    { return isVisible(metRedWarning); }
    public boolean isMetAmberWarningDisplayed()  { return isVisible(metAmberWarning); }
    public boolean isMetYellowWarningDisplayed() { return isVisible(metYellowWarning); }

    public String getMetRedWarningText()    { return getText(metRedWarning); }
    public String getMetAmberWarningText()  { return getText(metAmberWarning); }
    public String getMetYellowWarningText() { return getText(metYellowWarning); }

    // MET accordion card (TC30510)

    public boolean isMetAlertCardDisplayed() {
        return isVisible(metFirstAlertToggle);
    }

    public boolean isFirstMetAlertExpanded() {
        try {
            WebElement btn = waitForVisibility(metFirstAlertToggle);
            return "true".equalsIgnoreCase(btn.getAttribute("aria-expanded"));
        } catch (Exception e) {
            return false;
        }
    }

    public void clickFirstMetAlertCard() {
        click(metFirstAlertToggle);
    }
}
