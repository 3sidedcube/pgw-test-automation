package com.cube.qa.framework.discovery;

import com.cube.qa.framework.pages.CookieBannerPage;
import com.cube.qa.framework.utils.BasePage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Visits communities 1–7 in the browser and extracts the live
 * groundwater status, trend, and active EA/MET alert types from the DOM.
 *
 * Results are written to {@code target/community-states.json} and registered
 * in {@link CommunityStateRegistry} for use by state-dependent test classes.
 */
public class StateDiscoveryService extends BasePage {

    private static final int[] COMMUNITY_IDS = {1, 2, 3, 4, 5, 6, 7};

    // Discovery locators (short-circuit — use direct findElements, not BasePage wait helpers)
    private static final By STATUS_H3       = By.xpath("//h3[contains(normalize-space(),'Groundwater Status:')]");
    private static final By DATA_SOURCES_BTN = By.xpath("//button[normalize-space()='Our Data Sources']");
    private static final By TREND_LABEL_P   = By.xpath("//p[normalize-space()='Trend:']");

    // EA section detection
    private static final By EA_HEADING      = By.xpath("//h2[contains(normalize-space(),'Environment Agency')]");
    private static final By EA_EMPTY_STATE  = By.xpath("//*[contains(normalize-space(),'no Environment Agency') or contains(normalize-space(),'currently no Environment Agency')]");

    // MET section detection
    private static final By MET_HEADING     = By.xpath("//h2[contains(normalize-space(),'Met Office') or contains(normalize-space(),'MET Office')]");
    private static final By MET_EMPTY_STATE = By.xpath("//*[contains(normalize-space(),'no Met Office') or contains(normalize-space(),'There are no Met Office')]");

    public StateDiscoveryService(WebDriver driver) {
        super(driver);
    }

    // ── Public entry point ────────────────────────────────────────────────────

    /**
     * Iterates communities 1–7, reads their live state, logs a summary table,
     * writes JSON to {@code target/community-states.json}, and returns the list.
     */
    public List<CommunityState> discoverAll(String baseUrl) {
        List<CommunityState> discovered = new ArrayList<>();
        boolean firstVisit = true;

        for (int id : COMMUNITY_IDS) {
            String url = baseUrl + "/community/" + id + "/community-hub";
            log("→ Visiting community " + id + ": " + url);

            try {
                driver.get(url);

                if (firstVisit) {
                    dismissCookieBanner();
                    firstVisit = false;
                }

                if (!waitForDataLoaded()) {
                    log("⚠ Community " + id + " data section did not load within timeout — skipping");
                    continue;
                }

                GroundwaterStatus status = readStatus();
                Trend trend              = readTrend();
                List<EaAlertType> ea     = readEaAlerts();
                List<MetAlertType> met   = readMetAlerts();

                CommunityState state = new CommunityState(id, status, trend, ea, met);
                discovered.add(state);
                log("✔ " + state);

            } catch (Exception e) {
                log("⚠ Community " + id + " threw an exception during discovery: " + e.getMessage());
            }
        }

        logSummaryTable(discovered);
        writeToFile(discovered);
        return discovered;
    }

    // ── Cookie banner ─────────────────────────────────────────────────────────

    private void dismissCookieBanner() {
        try {
            CookieBannerPage banner = new CookieBannerPage(driver);
            banner.waitForBanner();
            banner.rejectCookies();
            banner.closeMessage();
            log("✔ Cookie banner dismissed");
        } catch (Exception e) {
            log("ℹ Cookie banner not found or already dismissed");
        }
    }

    // ── Page load guard ───────────────────────────────────────────────────────

    /**
     * Waits up to 15 s for both the status h3 AND the "Our Data Sources" button to
     * appear, confirming that the API data has returned and React has rendered.
     */
    private boolean waitForDataLoaded() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.visibilityOfElementLocated(STATUS_H3));
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.visibilityOfElementLocated(DATA_SOURCES_BTN));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    // ── Groundwater status ────────────────────────────────────────────────────

    private GroundwaterStatus readStatus() {
        try {
            List<WebElement> elements = driver.findElements(STATUS_H3);
            if (elements.isEmpty()) return GroundwaterStatus.UNKNOWN;
            return GroundwaterStatus.fromText(elements.get(0).getText());
        } catch (Exception e) {
            log("⚠ Could not read status: " + e.getMessage());
            return GroundwaterStatus.UNKNOWN;
        }
    }

    // ── Trend ─────────────────────────────────────────────────────────────────

    /**
     * The trend label ("Trend:") and its value live in sibling elements.
     * Strategy 1 — nextElementSibling via JS (handles both sibling-p and sibling-span layouts).
     * Strategy 2 — parent container text fallback.
     */
    private Trend readTrend() {
        try {
            // Strategy 1: next sibling of the "Trend:" label
            String siblingText = (String) ((JavascriptExecutor) driver).executeScript(
                    "var ps = document.querySelectorAll('p');" +
                    "for (var p of ps) {" +
                    "  if (p.textContent.trim() === 'Trend:') {" +
                    "    var next = p.nextElementSibling;" +
                    "    return next ? next.textContent.trim() : '';" +
                    "  }" +
                    "}" +
                    "return '';");

            if (siblingText != null && !siblingText.isBlank()) {
                return Trend.fromText(siblingText.trim());
            }

            // Strategy 2: parent container text — parse for known trend words
            List<WebElement> labels = driver.findElements(TREND_LABEL_P);
            if (!labels.isEmpty()) {
                String parentText = labels.get(0).findElement(By.xpath("..")).getText();
                if (parentText.contains("Increasing")) return Trend.INCREASING;
                if (parentText.contains("Decreasing")) return Trend.DECREASING;
                if (parentText.contains("Steady"))     return Trend.STEADY;
            }
        } catch (Exception e) {
            log("⚠ Could not read trend: " + e.getMessage());
        }
        return Trend.UNKNOWN;
    }

    // ── EA alerts ─────────────────────────────────────────────────────────────

    private List<EaAlertType> readEaAlerts() {
        List<EaAlertType> types = new ArrayList<>();
        try {
            // EA section must exist
            if (driver.findElements(EA_HEADING).isEmpty()) return types;
            // Empty state means no alerts
            if (!driver.findElements(EA_EMPTY_STATE).isEmpty()) return types;

            String sectionText = getSectionTextByHeading("Environment Agency");
            if (sectionText.isBlank()) return types;

            // Replace "Severe Flood Warning" before checking for plain "Flood Warning"
            String textWithoutSevere = sectionText.replace("Severe Flood Warning", "SEVERE_REPLACED")
                                                   .replace("Severe Flood Warnings", "SEVERE_REPLACED");

            if (sectionText.contains("Severe Flood Warning"))   types.add(EaAlertType.SEVERE_FLOOD_WARNING);
            if (textWithoutSevere.contains("Flood Warning"))    types.add(EaAlertType.FLOOD_WARNING);
            if (sectionText.contains("Flood Alert"))            types.add(EaAlertType.FLOOD_ALERT);

        } catch (Exception e) {
            log("⚠ Could not read EA alerts: " + e.getMessage());
        }
        return types;
    }

    // ── MET alerts ────────────────────────────────────────────────────────────

    private List<MetAlertType> readMetAlerts() {
        List<MetAlertType> types = new ArrayList<>();
        try {
            if (driver.findElements(MET_HEADING).isEmpty()) return types;
            if (!driver.findElements(MET_EMPTY_STATE).isEmpty()) return types;

            String sectionText = getSectionTextByHeading("Met Office");
            if (sectionText.isBlank()) {
                sectionText = getSectionTextByHeading("MET Office");
            }
            if (sectionText.isBlank()) return types;

            if (sectionText.contains("Red Warning"))    types.add(MetAlertType.RED_WARNING);
            if (sectionText.contains("Amber Warning"))  types.add(MetAlertType.AMBER_WARNING);
            if (sectionText.contains("Yellow Warning")) types.add(MetAlertType.YELLOW_WARNING);

        } catch (Exception e) {
            log("⚠ Could not read MET alerts: " + e.getMessage());
        }
        return types;
    }

    // ── JS helper — scoped section text ──────────────────────────────────────

    /**
     * Uses JavaScript to walk up from the first h2/h3 containing
     * {@code headingFragment} until it finds an enclosing section or div,
     * then returns that container's full text content.
     */
    private String getSectionTextByHeading(String headingFragment) {
        String js =
                "var headings = Array.from(document.querySelectorAll('h2, h3'));" +
                "for (var h of headings) {" +
                "  if (h.textContent.includes('" + headingFragment + "')) {" +
                "    var el = h.parentElement;" +
                "    while (el && el !== document.body) {" +
                "      if (el.tagName === 'SECTION' || " +
                "          (el.tagName === 'DIV' && el.offsetHeight > 80)) {" +
                "        return el.textContent;" +
                "      }" +
                "      el = el.parentElement;" +
                "    }" +
                "    return h.parentElement ? h.parentElement.textContent : '';" +
                "  }" +
                "}" +
                "return '';";
        try {
            Object result = ((JavascriptExecutor) driver).executeScript(js);
            return result != null ? result.toString() : "";
        } catch (Exception e) {
            return "";
        }
    }

    // ── Logging ───────────────────────────────────────────────────────────────

    private void logSummaryTable(List<CommunityState> states) {
        String divider = "[DISCOVERY] " + "─".repeat(90);
        System.out.println();
        System.out.println("[DISCOVERY] " + "━".repeat(90));
        System.out.println("[DISCOVERY] COMMUNITY STATE DISCOVERY SUMMARY");
        System.out.println("[DISCOVERY] " + "━".repeat(90));
        System.out.printf("[DISCOVERY] %-14s | %-14s | %-10s | %-30s | %s%n",
                "Community", "Status", "Trend", "EA Alerts", "MET Alerts");
        System.out.println(divider);
        for (CommunityState s : states) {
            System.out.printf("[DISCOVERY] Community %-5d | %-14s | %-10s | %-30s | %s%n",
                    s.getCommunityId(),
                    s.getStatus(),
                    s.getTrend(),
                    s.getEaAlerts().isEmpty()  ? "none" : s.getEaAlerts().toString(),
                    s.getMetAlerts().isEmpty() ? "none" : s.getMetAlerts().toString());
        }
        System.out.println("[DISCOVERY] " + "━".repeat(90));
        System.out.println();
    }

    private void log(String message) {
        System.out.println("[DISCOVERY] " + message);
    }

    // ── JSON output ───────────────────────────────────────────────────────────

    private void writeToFile(List<CommunityState> states) {
        try {
            Path outputDir = Paths.get("target");
            Files.createDirectories(outputDir);
            Path outputFile = outputDir.resolve("community-states.json");

            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            mapper.writeValue(outputFile.toFile(), states);

            log("📄 Community states written to: " + outputFile.toAbsolutePath());
        } catch (IOException e) {
            log("⚠ Failed to write community-states.json: " + e.getMessage());
        }
    }
}
