package com.cube.qa.framework.pages;

import com.cube.qa.framework.utils.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Header component present on all community pages.
 *
 * Confirmed DOM structure (inspected live):
 *  <header>
 *    <button>Open Menu</button>                    ← mobile hamburger
 *    <generic>Trial</generic>                      ← mobile-only trial label
 *    <generic>The Lambourn Valley</generic>        ← mobile location display
 *    <generic>Groundwater Flood Warnings</generic> ← site title
 *    <generic>Automated Service in Trial</generic> ← desktop trial badge
 *    <button>{locationName}</button>               ← location CTA (opens modal)
 *    <a href="alert-sign-up">Sign Up for Warnings</a>
 *  </header>
 *
 *  Change Location modal:
 *    <dialog>
 *      <h2>Are you sure you want to change your location?</h2>
 *      <p>Changing your location will change borehole levels…</p>
 *      <a href="/communities">Change Location</a>   ← LINK not button
 *      <button>Cancel</button>
 *    </dialog>
 */
public class HeaderPage extends BasePage {

    // ── Header ────────────────────────────────────────────────────────────────

    // Site title text confirmed on live site
    private final By siteTitle = By.xpath(
            "//header//*[normalize-space()='Groundwater Flood Warnings']");

    // Trial badge — desktop shows "Automated Service in Trial"; narrower viewports show "Trial"
    private final By trialBadge = By.xpath(
            "//header//*[contains(normalize-space(),'Automated Service in Trial')]");

    // Location button — the visible button showing the selected community name.
    // It is the only header button that is not the "Open Menu" hamburger.
    // Clicking it opens the Change Location confirmation modal.
    private final By locationBtn = By.xpath(
            "//header//button[not(normalize-space()='Open Menu')]");

    // ── Change Location modal ─────────────────────────────────────────────────

    // The modal uses a native <dialog> element (or div[role='dialog'])
    private final By modal = By.xpath(
            "//dialog | //div[@role='dialog'][@aria-modal='true']");

    private final By modalHeading = By.xpath(
            "(//dialog | //div[@role='dialog'])" +
            "//*[normalize-space()='Are you sure you want to change your location?']");

    private final By modalSubtitle = By.xpath(
            "(//dialog | //div[@role='dialog'])" +
            "//p[contains(normalize-space(),'Changing your location')]" +
            " | (//dialog | //div[@role='dialog'])" +
            "//*[contains(normalize-space(),'borehole levels')]");

    // Cancel is a <button>
    private final By modalCancelBtn = By.xpath(
            "(//dialog | //div[@role='dialog'])//button[normalize-space()='Cancel']");

    // "Change Location" confirm is an <a href="/communities"> — NOT a button
    private final By modalConfirmLink = By.xpath(
            "(//dialog | //div[@role='dialog'])//a[normalize-space()='Change Location']");

    public HeaderPage(WebDriver driver) {
        super(driver);
    }

    // ── Header assertions ─────────────────────────────────────────────────────

    public boolean isSiteTitleDisplayed() {
        return isVisible(siteTitle);
    }

    public String getSiteTitleText() {
        return getText(siteTitle);
    }

    /** True if the selected community name is visible anywhere in the header. */
    public boolean isLocationDisplayed(String locationName) {
        return isVisible(By.xpath(
                "//header//*[normalize-space()='" + locationName + "']"));
    }

    /** True if the location button (Change Location CTA) is visible. */
    public boolean isLocationButtonDisplayed() {
        return isVisible(locationBtn);
    }

    /** True if the Automated Service in Trial badge is visible. */
    public boolean isTrialBadgeDisplayed() {
        return isVisible(trialBadge);
    }

    // ── Interactions ──────────────────────────────────────────────────────────

    /** Click the location button in the header to open the Change Location modal. */
    public void clickLocationButton() {
        click(locationBtn);
    }

    /** Click the location button by specific community name. */
    public void clickLocationButton(String locationName) {
        click(By.xpath("//header//button[normalize-space()='" + locationName + "']"));
    }

    // ── Modal assertions ──────────────────────────────────────────────────────

    public boolean isModalDisplayed() {
        return isVisible(modalHeading);
    }

    public boolean isModalSubtitleDisplayed() {
        return isVisible(modalSubtitle);
    }

    public boolean isModalCancelDisplayed() {
        return isVisible(modalCancelBtn);
    }

    public boolean isModalConfirmDisplayed() {
        return isVisible(modalConfirmLink);
    }

    public boolean isModalDismissed() {
        return waitForInvisibility(modal);
    }

    // ── Modal actions ─────────────────────────────────────────────────────────

    public void clickModalCancel() {
        click(modalCancelBtn);
    }

    /** Clicks the "Change Location" link — navigates to /communities (Welcome screen). */
    public void clickModalConfirm() {
        click(modalConfirmLink);
    }

    // ── Navigation waits ──────────────────────────────────────────────────────

    public boolean waitForCommunitiesUrl() {
        return waitForUrlToContain("/communities") || waitForUrlToContain(getBaseUrl());
    }

    public boolean waitForCommunityHubUrl() {
        return waitForUrlToContain("/community-hub");
    }

    private String getBaseUrl() {
        // Fallback — used when /communities redirects to root
        return driver.getCurrentUrl().replaceAll("/community.*", "");
    }
}
