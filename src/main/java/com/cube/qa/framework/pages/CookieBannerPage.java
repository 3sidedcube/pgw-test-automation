package com.cube.qa.framework.pages;

import com.cube.qa.framework.utils.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class CookieBannerPage extends BasePage {

    // Banner container
    private final By banner = By.xpath("//div[contains(@class,'z-[200]')]");

    // Default state
    private final By bannerTitle       = By.xpath("//h3[normalize-space()='Cookies on Groundwater Flood Warnings']");
    private final By bannerDescription = By.xpath("//div[contains(@class,'z-[200]')]//p[contains(@class,'mt-4')]");
    private final By acceptButton      = By.xpath("//button[normalize-space()='Accept Additional Cookies']");
    private final By rejectButton      = By.xpath("//button[normalize-space()='Reject Additional Cookies']");
    private final By customiseLink     = By.xpath("//a[normalize-space()='Customise Cookies']");

    // Post-choice state (shared between accepted and rejected)
    // Note: the platform renders a non-breaking space (\u00A0) between "accepted/rejected" and
    // "additional", so a single contains() crossing that boundary never matches. Split into two
    // contains() clauses that each stay on one side of the \u00A0.
    private final By acceptedMessage   = By.xpath("//p[contains(.,'You have accepted') and contains(.,'additional cookies')]");
    private final By rejectedMessage   = By.xpath("//p[contains(.,'You have rejected') and contains(.,'additional cookies')]");
    private final By cookieSettingsLink = By.xpath("//div[contains(@class,'z-[200]')]//a[@href='/cookie-settings']");
    private final By closeButton       = By.xpath("//button[normalize-space()='Close this message']");

    public CookieBannerPage(WebDriver driver) {
        super(driver);
    }

    public void waitForBanner() {
        waitForVisibility(banner);
    }

    /**
     * Returns true only if the cookie banner is visible within 3 seconds.
     * Uses a short timeout so BeforeMethod doesn't stall for 30 s on every test
     * after the banner has already been dismissed for the session.
     */
    public boolean isBannerDisplayed() {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(d -> d.findElements(banner).stream().anyMatch(el -> el.isDisplayed()));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isBannerDismissed() {
        return waitForInvisibility(banner);
    }

    public String getBannerTitle() {
        return getText(bannerTitle);
    }

    public boolean isBannerDescriptionDisplayed() {
        return isVisible(bannerDescription);
    }

    public boolean isAcceptButtonDisplayed() {
        return isVisible(acceptButton);
    }

    public boolean isRejectButtonDisplayed() {
        return isVisible(rejectButton);
    }

    public boolean isCustomiseLinkDisplayed() {
        return isVisible(customiseLink);
    }

    public void acceptCookies() {
        click(acceptButton);
    }

    public void rejectCookies() {
        click(rejectButton);
    }

    public void clickCustomiseCookies() {
        click(customiseLink);
    }

    public boolean isAcceptedMessageDisplayed() {
        return isVisible(acceptedMessage);
    }

    public boolean isRejectedMessageDisplayed() {
        return isVisible(rejectedMessage);
    }

    public boolean isCookieSettingsLinkDisplayed() {
        return isVisible(cookieSettingsLink);
    }

    public void clickCookieSettingsLink() {
        click(cookieSettingsLink);
    }

    public boolean waitForCookieSettingsUrl() {
        return waitForUrlToContain("/cookie-settings");
    }

    public boolean isCloseButtonDisplayed() {
        return isVisible(closeButton);
    }

    public void closeMessage() {
        click(closeButton);
    }
}
