package com.cube.qa.framework.pages;

import com.cube.qa.framework.utils.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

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
    private final By acceptedMessage   = By.xpath("//p[contains(.,'You have accepted additional cookies')]");
    private final By rejectedMessage   = By.xpath("//p[contains(.,'You have rejected additional cookies')]");
    private final By cookieSettingsLink = By.xpath("//div[contains(@class,'z-[200]')]//a[@href='/cookie-settings']");
    private final By closeButton       = By.xpath("//button[normalize-space()='Close this message']");

    public CookieBannerPage(WebDriver driver) {
        super(driver);
    }

    public void waitForBanner() {
        waitForVisibility(banner);
    }

    public boolean isBannerDisplayed() {
        return isVisible(banner);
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
