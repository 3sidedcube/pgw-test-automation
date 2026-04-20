package com.cube.qa.framework.pages;

import com.cube.qa.framework.utils.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class CommunityHubPage extends BasePage {

    // ── Page load anchor ──────────────────────────────────────────────────────

    /**
     * Used ONLY as a load anchor — matches the current (buggy) heading text so
     * waitForPageLoad() succeeds regardless of PGW-409 being open.
     * Heading content is verified separately via getPanelHeadingText().
     */
    private final By panelHeading     = By.xpath("//h2[contains(normalize-space(),'Alerts & Warnings') or contains(normalize-space(),'Status & Forecast')]");

    // ── Panel header ──────────────────────────────────────────────────────────

    /** "Updated HH:MMam/pm on DD Month YYYY" — p sibling of the panel h2.
     *  Scoped via following-sibling so EA/MET section timestamps (rendered below)
     *  are never picked up when those sections carry their own "Updated" paragraphs. */
    private final By updatedTimestamp = By.xpath(
            "//h2[contains(normalize-space(),'Alerts & Warnings') or contains(normalize-space(),'Status & Forecast')]" +
            "/following-sibling::p[contains(normalize-space(),'Updated ')][1]");
    /** Share button in panel header */
    private final By shareBtn         = By.xpath("//button[normalize-space()='Share']");

    // ── Forecast tab menu (radiogroup) ────────────────────────────────────────

    private final By forecastTabGroup = By.xpath("//*[@role='radiogroup']");
    private final By tabToday         = By.xpath("//label[normalize-space()='Today']");
    private final By tabTomorrow      = By.xpath("//label[normalize-space()='Tomorrow']");
    private final By tabNextWeek      = By.xpath("//label[normalize-space()='Next Week']");
    private final By tabTwoWeeks      = By.xpath("//label[normalize-space()='Two Weeks']");
    private final By tabNextMonth     = By.xpath("//label[normalize-space()='Next Month']");

    /** Returns the radio input for Today — checked attribute indicates selected state */
    private final By radioToday       = By.xpath("//input[@type='radio'][following-sibling::label[normalize-space()='Today'] or preceding-sibling::label[normalize-space()='Today']]");

    // ── Groundwater Status badge ──────────────────────────────────────────────

    /** h3 containing "Groundwater Status: All Clear / Flood Alert / Flood Warning" */
    private final By statusHeading    = By.xpath("//h3[contains(normalize-space(),'Groundwater Status:')]");

    // ── Groundwater Levels region ─────────────────────────────────────────────

    private final By levelsHeading    = By.xpath("//h2[normalize-space()='Groundwater Levels:']");
    /** The mAOD button — clicking it opens the What is mAOD? modal */
    private final By maodBtn          = By.xpath("//button[normalize-space()='mAOD']");
    /** Vertical threshold key — aria description node */
    private final By verticalKey      = By.xpath("//*[contains(normalize-space(),'Groundwater level key')]");
    /** Warning threshold label */
    private final By warningLabel     = By.xpath("//*[normalize-space()='Warning:']");
    /** Alert threshold label */
    private final By alertLabel       = By.xpath("//*[normalize-space()='Alert:']");

    // ── What does this mean? accordion ────────────────────────────────────────

    private final By whatDoesMeanBtn  = By.xpath("//button[.//span[normalize-space()='What does this mean?']]");
    private final By whatDoesMeanBody = By.xpath("//button[.//span[normalize-space()='What does this mean?']]/following-sibling::*");

    // ── Forecast Scenarios section ────────────────────────────────────────────

    private final By forecastScenariosSection = By.xpath("//h2[normalize-space()='Forecast Scenarios']");
    private final By aboutForecastBtn  = By.xpath("//button[@aria-label='Forecast explainer']");
    private final By bestCaseHeading   = By.xpath("//h3[normalize-space()='Best Case']");
    private final By mostLikelyHeading = By.xpath("//h3[normalize-space()='Most Likely']");
    private final By worstCaseHeading  = By.xpath("//h3[normalize-space()='Worst Case']");

    // ── Map ───────────────────────────────────────────────────────────────────

    private final By mapCanvas        = By.cssSelector("canvas.mapboxgl-canvas");

    // ── CTAs ──────────────────────────────────────────────────────────────────

    private final By accessDataLink   = By.xpath("//a[normalize-space()='here' and contains(@href,'flood-map')]");
    /** Nav link to the Flood Map page.  The only "Flood Map" text link is in <nav>;
     *  the in-page flood-map reference uses link text "here" (see accessDataLink). */
    private final By viewFloodMapLink = By.xpath("//nav//a[normalize-space()='Flood Map']");
    private final By viewHistoricalData = By.xpath("//a[normalize-space()='View Historical Data']");

    // ── Sign Up for Warnings section ──────────────────────────────────────────

    /**
     * Sign-up section heading — uses contains() so it survives minor copy changes.
     * E.g. "Know when groundwater flooding could affect you" or similar phrasing.
     */
    private final By signUpHeading    = By.xpath(
            "//*[contains(normalize-space(),'groundwater flooding') and (self::h2 or self::h3 or self::h4 or self::p)]");
    /**
     * Sign-up CTA in the main page body — anchored to <main> so the nav-bar
     * "Sign Up for Warnings" button (outside <main>) is excluded.
     */
    private final By signUpWarningsCta = By.xpath(
            "//main//a[normalize-space()='Sign up for Warnings'] | " +
            "//a[normalize-space()='Sign up for Warnings'][not(ancestor::nav) and not(ancestor::aside)]");

    // ── Be Ready section ──────────────────────────────────────────────────────

    private final By beReadyHeading   = By.xpath("//h3[normalize-space()='Be ready for any situation']");
    private final By actionPlanCta    = By.cssSelector("a[href='action-plan']");

    // ── Map key labels ────────────────────────────────────────────────────────

    private final By mapKeyBelowGround = By.xpath("//span[normalize-space()='Groundwater may be just below ground']");
    private final By mapKeyOverGround  = By.xpath("//span[normalize-space()='Groundwater likely to be ponding or flowing overground']");

    // ── Our Data Sources modal ────────────────────────────────────────────────

    private final By dataSourcesBtn       = By.xpath("//button[normalize-space()='Our Data Sources']");
    private final By dataSourcesModalTitle = By.xpath("//div[@role='dialog']//h2[normalize-space()='Our Data Sources']");
    private final By dataSourcesModalLink  = By.xpath("//div[@role='dialog']//a[normalize-space()='Hydrology Data Explorer']");

    // ── Modals (generic) ─────────────────────────────────────────────────────

    private final By modal          = By.xpath("//div[@role='dialog'][@aria-modal='true'] | //dialog");
    private final By modalCloseBtn  = By.xpath("(//div[@role='dialog'] | //dialog)//button[normalize-space()='Close']");

    // ── mAOD modal ────────────────────────────────────────────────────────────

    private final By maodModalTitle = By.xpath("(//div[@role='dialog'] | //dialog)//h2[contains(normalize-space(),'mAOD')]");

    // ── About the Forecast modal ──────────────────────────────────────────────

    private final By forecastModalTitle = By.xpath("(//div[@role='dialog'] | //dialog)//h2[contains(normalize-space(),'Groundwater Level Forecast')]");

    // ── What does this mean modal (legacy) ───────────────────────────────────

    private final By whatDoesMeanModalTitle = By.xpath("//div[@role='dialog']//h2[normalize-space()='Groundwater Level Explainer']");

    // ── Groundwater Status action messages ───────────────────────────────────
    // The platform now surfaces the status directly in the h3 heading rather than
    // a separate action-guidance paragraph. Scoped to the 'Groundwater Status:' h3
    // to avoid false matches against EA/MET section headings.

    private final By allClearActionText     = By.xpath("//h3[contains(normalize-space(),'Groundwater Status:') and contains(normalize-space(),'All Clear')]");
    private final By floodAlertActionText   = By.xpath("//h3[contains(normalize-space(),'Groundwater Status:') and contains(normalize-space(),'Flood Alert')]");
    private final By floodWarningActionText = By.xpath("//h3[contains(normalize-space(),'Groundwater Status:') and contains(normalize-space(),'Flood Warning')]");

    // ── EA (Environment Agency) section ──────────────────────────────────────

    private final By eaSectionHeading  = By.xpath("//h3[contains(normalize-space(),'Environment Agency') or normalize-space()='Operational Environment Agency Flood Warnings']");
    private final By eaInfoIconBtn     = By.xpath("//button[normalize-space()='Open EA Alerts description modal' or @aria-label='Open EA Alerts description modal']");
    private final By eaInfoModal       = By.xpath("//div[@role='dialog']//h2[contains(normalize-space(),'Environment Agency')]");
    private final By eaEmptyState      = By.xpath("//*[contains(normalize-space(),'no Environment Agency') or contains(normalize-space(),'currently no Environment Agency')]");
    private final By eaTimestamp       = By.xpath("//*[self::section or self::div][.//h3[contains(normalize-space(),'Environment Agency')]]//p[contains(normalize-space(),'Updated')]");
    private final By eaGovUkCta        = By.xpath("//a[contains(normalize-space(),'Check for flooding')]");
    /** EA card type-label <p> elements — scoped to card <a> links so the section
     *  subtitle "Groundwater Flood Warnings" <p> never produces a false positive.
     *  DOM: <a href="check-for-flooding…"><div><h4>location…</h4><p>type label</p>… */
    private final By eaSevereFloodWarning = By.xpath(
            "//a[contains(@href,'check-for-flooding') or contains(@href,'gov.uk/flood')]" +
            "//p[contains(normalize-space(),'Severe flood warning') or contains(normalize-space(),'Severe Flood Warning')]");
    private final By eaFloodWarning    = By.xpath(
            "//a[contains(@href,'check-for-flooding') or contains(@href,'gov.uk/flood')]" +
            "//p[(contains(normalize-space(),'Flood warning') or contains(normalize-space(),'Flood Warning'))" +
            " and not(contains(normalize-space(),'Severe'))]");
    private final By eaFloodAlert      = By.xpath(
            "//a[contains(@href,'check-for-flooding') or contains(@href,'gov.uk/flood')]" +
            "//p[contains(normalize-space(),'Flood alert') or contains(normalize-space(),'Flood Alert')]");
    private final By eaAlertCardLink   = By.xpath(
            "//a[contains(@href,'check-for-flooding') or contains(@href,'gov.uk/flood')]");

    // ── MET Office section ────────────────────────────────────────────────────

    private final By metSectionHeading  = By.xpath("//h3[contains(normalize-space(),'Met Office') or contains(normalize-space(),'MET Office')]");
    private final By metInfoIconBtn     = By.xpath("//button[normalize-space()='Open Met Office Data description modal' or @aria-label='Open Met Office Data description modal']");
    private final By metInfoModal       = By.xpath("//div[@role='dialog']//h2[contains(normalize-space(),'Met Office') or contains(normalize-space(),'MET Office')]");
    private final By metEmptyState      = By.xpath("//*[contains(normalize-space(),'no Met Office') or contains(normalize-space(),'currently no Met Office')]");
    private final By metTimestamp       = By.xpath("//*[self::section or self::div][.//h3[contains(normalize-space(),'Met Office')]]//p[contains(normalize-space(),'Updated')]");
    private final By metGotoCtaLink     = By.xpath("//a[contains(normalize-space(),'Met Office')]");
    private final By metRedWarning      = By.xpath("//*[contains(normalize-space(),'Red Warning')]");
    private final By metAmberWarning    = By.xpath("//*[contains(normalize-space(),'Amber Warning')]");
    private final By metYellowWarning   = By.xpath("//*[contains(normalize-space(),'Yellow Warning')]");
    private final By metFirstAlertToggle = By.xpath(
            "//*[self::section or self::div][.//h3[contains(normalize-space(),'Met Office')]]//button[@aria-expanded]");

    // ─────────────────────────────────────────────────────────────────────────

    public CommunityHubPage(WebDriver driver) {
        super(driver);
    }

    // ── Page load ────────────────────────────────────────────────────────────

    public void waitForPageLoad() {
        waitForVisibility(panelHeading);
        waitForVisibility(forecastTabGroup);
    }

    // ── Panel header ─────────────────────────────────────────────────────────

    public boolean isSectionHeadingDisplayed() { return isVisible(panelHeading); }

    /**
     * Returns the actual text of the panel h2 heading.
     * Expected per spec: "Groundwater Status & Forecast" (PGW-409).
     */
    public String getPanelHeadingText() { return getText(panelHeading); }

    public boolean isTimestampDisplayed() { return isVisible(updatedTimestamp); }

    public String getTimestampText() { return getText(updatedTimestamp); }

    public boolean isShareButtonDisplayed() { return isVisible(shareBtn); }

    public void clickShare() { click(shareBtn); }

    // ── Forecast tab menu ─────────────────────────────────────────────────────

    public boolean isForecastTabMenuDisplayed() { return isVisible(forecastTabGroup); }

    public boolean isTodayTabDisplayed()     { return isVisible(tabToday); }
    public boolean isTomorrowTabDisplayed()  { return isVisible(tabTomorrow); }
    public boolean isNextWeekTabDisplayed()  { return isVisible(tabNextWeek); }
    public boolean isTwoWeeksTabDisplayed()  { return isVisible(tabTwoWeeks); }
    public boolean isNextMonthTabDisplayed() { return isVisible(tabNextMonth); }

    public void selectTodayTab()     { click(tabToday); }
    public void selectTomorrowTab()  { click(tabTomorrow); }
    public void selectNextWeekTab()  { click(tabNextWeek); }
    public void selectTwoWeeksTab()  { click(tabTwoWeeks); }
    public void selectNextMonthTab() { click(tabNextMonth); }

    /**
     * Returns true when the Today radio button is the currently selected tab.
     */
    public boolean isTodayTabSelected() {
        try {
            // Tab labels map to radio inputs; check the checked state of the underlying input
            String js =
                "var inputs = document.querySelectorAll('input[type=\"radio\"]');" +
                "for (var inp of inputs) {" +
                "  var lbl = document.querySelector('label[for=\"' + inp.id + '\"]');" +
                "  if (lbl && lbl.textContent.trim() === 'Today') return inp.checked;" +
                "}" +
                "return false;";
            Object result = ((JavascriptExecutor) driver).executeScript(js);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            return false;
        }
    }

    // ── Groundwater Status badge ──────────────────────────────────────────────

    public boolean isGroundwaterStatusDisplayed() { return isVisible(statusHeading); }

    /**
     * Full text of the status h3, e.g. "Groundwater Status: All Clear".
     */
    public String getStatusText() { return getText(statusHeading); }

    /**
     * Returns the color token ("green", "amber", "red", or "unknown") by inspecting
     * the dot element's CSS class inside the status h3.
     *
     * DOM: {@code <h3><div class="... bg-groundwater-status-all-clear-500 ..."></div>…</h3>}
     * CSS class pattern: bg-groundwater-status-{all-clear|alert|warning}-500
     */
    public String getStatusColorClass() {
        String js =
            "var h3 = document.evaluate(\"//h3[contains(.,'Groundwater Status:')]\", " +
            "  document, null, XPathResult.FIRST_ORDERED_NODE_TYPE, null).singleNodeValue;" +
            "if (!h3) return 'not-found';" +
            "var els = h3.querySelectorAll('*');" +
            "for (var el of els) {" +
            "  var c = (el.className || '').toLowerCase();" +
            "  if (c.includes('all-clear')) return 'green';" +
            "  if (c.includes('-alert-')) return 'amber';" +
            "  if (c.includes('-warning-')) return 'red';" +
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

    // ── Groundwater Levels region ─────────────────────────────────────────────

    public boolean isGroundwaterLevelDisplayed() { return isVisible(levelsHeading); }

    /** The numeric level value text, e.g. "141.4". */
    public String getLevelValueText() {
        String js =
            "var h2 = [...document.querySelectorAll('h2')].find(h => h.textContent.trim() === 'Groundwater Levels:');" +
            "if (!h2) return '';" +
            "var p = h2.nextElementSibling;" +
            "if (!p) return '';" +
            "return p.textContent.replace('mAOD','').trim();";
        try {
            Object result = ((JavascriptExecutor) driver).executeScript(js);
            return result != null ? result.toString().trim() : "";
        } catch (Exception e) {
            return "";
        }
    }

    /** True when the mAOD button (clickable label) is present on the level value. */
    public boolean isMaodClickable() { return isVisible(maodBtn); }

    /**
     * Trend badge text, e.g. "Slowly falling" — reads the span with an icon attribute
     * adjacent to the level value paragraph.
     */
    public String getTrendValueText() {
        String js =
            "var h2 = [...document.querySelectorAll('h2')].find(h => h.textContent.trim() === 'Groundwater Levels:');" +
            "if (!h2) return '';" +
            "var region = h2.closest('section') || h2.parentElement;" +
            "var spans = region.querySelectorAll('span[icon]');" +
            "if (spans.length > 0) return spans[0].textContent.trim();" +
            // fallback: look for a span sibling of the level paragraph
            "var p = h2.nextElementSibling;" +
            "if (p && p.nextElementSibling) return p.nextElementSibling.textContent.trim();" +
            "return '';";
        try {
            Object result = ((JavascriptExecutor) driver).executeScript(js);
            return result != null ? result.toString().trim() : "";
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isTrendDisplayed() {
        return !getTrendValueText().isEmpty();
    }

    /** True when the vertical threshold key is present in the DOM. */
    public boolean isVerticalKeyDisplayed() { return isVisible(verticalKey); }

    /** Warning threshold value text from the vertical key, e.g. "144.4". */
    public String getWarningThresholdText() {
        String js =
            "var labels = [...document.querySelectorAll('*')].filter(el => " +
            "  el.children.length === 0 && el.textContent.trim() === 'Warning:');" +
            "if (!labels.length) return '';" +
            "var next = labels[0].nextElementSibling;" +
            "return next ? next.textContent.trim() : '';";
        try {
            Object r = ((JavascriptExecutor) driver).executeScript(js);
            return r != null ? r.toString().trim() : "";
        } catch (Exception e) { return ""; }
    }

    /** Alert threshold value text from the vertical key, e.g. "141.79". */
    public String getAlertThresholdText() {
        String js =
            "var labels = [...document.querySelectorAll('*')].filter(el => " +
            "  el.children.length === 0 && el.textContent.trim() === 'Alert:');" +
            "if (!labels.length) return '';" +
            "var next = labels[0].nextElementSibling;" +
            "return next ? next.textContent.trim() : '';";
        try {
            Object r = ((JavascriptExecutor) driver).executeScript(js);
            return r != null ? r.toString().trim() : "";
        } catch (Exception e) { return ""; }
    }

    // ── mAOD modal ────────────────────────────────────────────────────────────

    public void clickMaodLabel() {
        pause(500);
        click(maodBtn);
    }

    public boolean isMaodModalDisplayed() { return isVisible(maodModalTitle); }

    // ── What does this mean? accordion ────────────────────────────────────────

    public boolean isWhatDoesMeanDisplayed() { return isVisible(whatDoesMeanBtn); }

    public boolean isWhatDoesMeanExpanded() {
        try {
            WebElement btn = waitForVisibility(whatDoesMeanBtn);
            return "true".equalsIgnoreCase(btn.getAttribute("aria-expanded"));
        } catch (Exception e) { return false; }
    }

    public void clickWhatDoesMean() {
        pause(500);
        click(whatDoesMeanBtn);
    }

    /** Returns the visible text content of the expanded accordion body. */
    public String getWhatDoesMeanBodyText() {
        String js =
            // Find specifically the 'What does this mean?' disclosure button (not 'Read more' etc.)
            "var btn = [...document.querySelectorAll('button[aria-expanded]')]" +
            "  .find(b => b.textContent.includes('What does this mean?'));" +
            "if (!btn) return '';" +
            // Headless UI Disclosure: panel is the next sibling div after the button
            "var panel = btn.nextElementSibling;" +
            "return panel ? panel.textContent.trim() : '';";
        try {
            Object r = ((JavascriptExecutor) driver).executeScript(js);
            return r != null ? r.toString().trim() : "";
        } catch (Exception e) { return ""; }
    }

    // ── Forecast Scenarios section ────────────────────────────────────────────

    public boolean isForecastSectionDisplayed()    { return isVisible(forecastScenariosSection); }
    public boolean isForecastSectionNotDisplayed() { return !isVisible(forecastScenariosSection); }

    public boolean isBestCaseDisplayed()   { return isVisible(bestCaseHeading); }
    public boolean isMostLikelyDisplayed() { return isVisible(mostLikelyHeading); }
    public boolean isWorstCaseDisplayed()  { return isVisible(worstCaseHeading); }

    /**
     * Returns the mAOD value text for a named scenario ("Best Case", "Most Likely", "Worst Case").
     */
    public String getScenarioValue(String scenarioLabel) {
        String js =
            "var h3 = [...document.querySelectorAll('h3')].find(h => h.textContent.trim() === '" + scenarioLabel + "');" +
            "if (!h3) return '';" +
            "var p = h3.nextElementSibling;" +
            "return p ? p.textContent.trim() : '';";
        try {
            Object r = ((JavascriptExecutor) driver).executeScript(js);
            return r != null ? r.toString().trim() : "";
        } catch (Exception e) { return ""; }
    }

    /**
     * Returns the status badge text for a named scenario ("Best Case", "Most Likely", "Worst Case").
     * e.g. "All Clear", "Flood Alert", "Flood Warning".
     *
     * DOM: h3 → parent div.flex-col → parent div.flex-row (contains sibling badge span)
     */
    public String getScenarioBadgeText(String scenarioLabel) {
        String js =
            "var h3 = [...document.querySelectorAll('h3')].find(h => h.textContent.trim() === '" + scenarioLabel + "');" +
            "if (!h3) return '';" +
            // h3 lives inside div.flex-col, which is inside div.flex-row that also contains the badge span
            "var row = h3.parentElement.parentElement;" +
            "var badge = row ? row.querySelector('span[class*=\"groundwater-status\"]') : null;" +
            "return badge ? badge.textContent.trim() : '';";
        try {
            Object r = ((JavascriptExecutor) driver).executeScript(js);
            return r != null ? r.toString().trim() : "";
        } catch (Exception e) { return ""; }
    }

    /**
     * Returns the color token of the scenario badge ("green", "amber", "red", "unknown").
     * CSS class pattern: bg-groundwater-status-{all-clear|alert|warning}-200
     */
    public String getScenarioBadgeColor(String scenarioLabel) {
        String js =
            "var h3 = [...document.querySelectorAll('h3')].find(h => h.textContent.trim() === '" + scenarioLabel + "');" +
            "if (!h3) return 'not-found';" +
            "var row = h3.parentElement.parentElement;" +
            "var badge = row ? row.querySelector('span[class*=\"groundwater-status\"]') : null;" +
            "if (!badge) return 'unknown';" +
            "var c = (badge.className || '').toLowerCase();" +
            "if (c.includes('all-clear')) return 'green';" +
            "if (c.includes('-alert-')) return 'amber';" +
            "if (c.includes('-warning-')) return 'red';" +
            "return 'unknown';";
        try {
            Object r = ((JavascriptExecutor) driver).executeScript(js);
            return r != null ? r.toString() : "unknown";
        } catch (Exception e) { return "unknown"; }
    }

    public boolean isAboutForecastDisplayed()  { return isVisible(aboutForecastBtn); }
    public boolean isAboutForecastNotDisplayed() { return !isVisible(aboutForecastBtn); }

    public void clickAboutForecast() {
        pause(500);
        click(aboutForecastBtn);
    }

    public boolean isForecastModalDisplayed() { return isVisible(forecastModalTitle); }

    // ── Our Data Sources modal ────────────────────────────────────────────────

    public boolean isDataSourcesDisplayed() { return isVisible(dataSourcesBtn); }

    public void clickDataSources() {
        pause(2000);
        click(dataSourcesBtn);
    }

    public boolean isDataSourcesModalDisplayed() { return isVisible(dataSourcesModalTitle); }

    public String getDataSourcesLinkHref() {
        return waitForVisibility(dataSourcesModalLink).getAttribute("href");
    }

    public void clickDataSourcesLink() { click(dataSourcesModalLink); }

    // ── Generic modal controls ────────────────────────────────────────────────

    public void clickModalClose() { click(modalCloseBtn); }

    public boolean isModalDismissed() { return waitForInvisibility(modal); }

    // ── What does this mean modal (legacy — kept for backward compat) ─────────

    public boolean isWhatDoesMeanModalDisplayed() { return isVisible(whatDoesMeanModalTitle); }

    public void clickStatusInfoIcon() {
        pause(2000);
        click(whatDoesMeanBtn);
    }

    public boolean isStatusInfoModalDisplayed() { return isVisible(whatDoesMeanModalTitle); }

    // ── Map ───────────────────────────────────────────────────────────────────

    public boolean isMapSnapshotDisplayed() { return isVisible(mapCanvas); }

    public boolean isForecastDisplayed() {
        // Legacy check — the panel heading itself now serves as the indicator
        return isVisible(panelHeading);
    }

    // ── CTAs ──────────────────────────────────────────────────────────────────

    public void clickViewHistoricalData() { click(viewHistoricalData); }

    public void clickViewFloodMap() { click(viewFloodMapLink); }

    public boolean waitForFloodMapUrl() { return waitForUrlToContain("/flood-map"); }

    public boolean isAccessGroundwaterDataDisplayed() { return isVisible(accessDataLink); }

    public void clickAccessGroundwaterData() { click(accessDataLink); }

    // ── Map key ───────────────────────────────────────────────────────────────

    public boolean isMapKeyBelowGroundDisplayed() { return isVisible(mapKeyBelowGround); }
    public boolean isMapKeyOverGroundDisplayed()  { return isVisible(mapKeyOverGround); }

    // ── Sign Up for Warnings section ──────────────────────────────────────────

    public boolean isSignUpSectionDisplayed() {
        // Primary: CTA link scoped to <main> — specific, unambiguous, always reliable.
        // The heading locator uses contains('groundwater flooding') which could theoretically
        // match action-panel text on Flood Warning pages, so it is the fallback only.
        try { scrollTo(signUpWarningsCta); } catch (Exception ignored) {}
        if (isVisible(signUpWarningsCta)) return true;
        try { scrollTo(signUpHeading); } catch (Exception ignored) {}
        return isVisible(signUpHeading);
    }

    public void clickSignUpWarnings() { click(signUpWarningsCta); }

    public boolean waitForSignUpUrl() { return waitForUrlToContain("alert-sign-up"); }

    // ── Be Ready section ──────────────────────────────────────────────────────

    public boolean isBeReadySectionDisplayed() { return isVisible(beReadyHeading); }

    public void clickActionPlan() { click(actionPlanCta); }

    public boolean waitForActionPlanUrl() { return waitForUrlToContain("/action-plan"); }

    // ── Action messages ───────────────────────────────────────────────────────

    public boolean isAllClearActionDisplayed()     { return isVisible(allClearActionText); }
    public boolean isFloodAlertActionDisplayed()   { return isVisible(floodAlertActionText); }
    public boolean isFloodWarningActionDisplayed() { return isVisible(floodWarningActionText); }

    // ── EA section ────────────────────────────────────────────────────────────

    public boolean isEaSectionDisplayed()       { return isVisible(eaSectionHeading); }
    public boolean isEaEmptyStateDisplayed()    { return isVisible(eaEmptyState); }
    public boolean isEaTimestampDisplayed()     { return isVisible(eaTimestamp); }
    public boolean isEaGovUkCtaDisplayed()      { return isVisible(eaGovUkCta); }

    public String getEaGovUkCtaHref() {
        return waitForVisibility(eaGovUkCta).getAttribute("href");
    }

    public void clickEaInfoIcon() { pause(2000); click(eaInfoIconBtn); }
    public boolean isEaInfoModalDisplayed() { return isVisible(eaInfoModal); }

    public boolean isEaSevereFloodWarningDisplayed() { return isVisible(eaSevereFloodWarning); }
    public boolean isEaFloodWarningDisplayed()       { return isVisible(eaFloodWarning); }
    public boolean isEaFloodAlertDisplayed()         { return isVisible(eaFloodAlert); }

    public String getEaSevereFloodWarningText() { return getText(eaSevereFloodWarning); }
    public String getEaFloodWarningText()       { return getText(eaFloodWarning); }
    public String getEaFloodAlertText()         { return getText(eaFloodAlert); }

    public boolean isEaAlertCardDisplayed()  { return isVisible(eaAlertCardLink); }

    public String getEaAlertCardHref() {
        return waitForVisibility(eaAlertCardLink).getAttribute("href");
    }

    // ── MET section ───────────────────────────────────────────────────────────

    public boolean isMetSectionDisplayed()     { return isVisible(metSectionHeading); }
    public boolean isMetEmptyStateDisplayed()  { return isVisible(metEmptyState); }
    public boolean isMetTimestampDisplayed()   { return isVisible(metTimestamp); }
    public boolean isMetGotoCtaDisplayed()     { return isVisible(metGotoCtaLink); }

    public String getMetGotoCtaHref() {
        return waitForVisibility(metGotoCtaLink).getAttribute("href");
    }

    public void clickMetInfoIcon() { pause(2000); click(metInfoIconBtn); }
    public boolean isMetInfoModalDisplayed() { return isVisible(metInfoModal); }

    public boolean isMetRedWarningDisplayed()    { return isVisible(metRedWarning); }
    public boolean isMetAmberWarningDisplayed()  { return isVisible(metAmberWarning); }
    public boolean isMetYellowWarningDisplayed() { return isVisible(metYellowWarning); }

    public String getMetRedWarningText()    { return getText(metRedWarning); }
    public String getMetAmberWarningText()  { return getText(metAmberWarning); }
    public String getMetYellowWarningText() { return getText(metYellowWarning); }

    public boolean isMetAlertCardDisplayed() { return isVisible(metFirstAlertToggle); }

    public boolean isFirstMetAlertExpanded() {
        try {
            WebElement btn = waitForVisibility(metFirstAlertToggle);
            return "true".equalsIgnoreCase(btn.getAttribute("aria-expanded"));
        } catch (Exception e) { return false; }
    }

    public void clickFirstMetAlertCard() { click(metFirstAlertToggle); }
}
