package com.cube.qa.framework.pages;

import com.cube.qa.framework.utils.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class CookieSettingsPage extends BasePage {

    // Page sections
    private final By pageHeading             = By.xpath("//h2[normalize-space()='Cookies on Groundwater Flood Warnings']");
    private final By analyticsCookiesHeading = By.xpath("//h2[normalize-space()='Analytics Cookies:']");
    private final By essentialCookiesHeading = By.xpath("//h2[normalize-space()='Essential Cookies:']");

    // Inline cookie policy link
    private final By cookiePolicyLink        = By.cssSelector("a[href='/cookie-policy']");

    // Analytics radio option labels
    private final By acceptAnalyticsLabel    = By.xpath("//label[normalize-space()='Use cookies that measure my website use']");
    private final By rejectAnalyticsLabel    = By.xpath("//label[normalize-space()='Do not use cookies that measure my website use']");

    // Buttons
    private final By backButton              = By.xpath("//button[normalize-space()='Back']");
    private final By saveSettingsButton      = By.xpath("//button[@type='submit'][normalize-space()='Save Settings']");

    // Save confirmation — hidden via opacity-0/aria-hidden until save is triggered
    private final By changesSavedAlert       = By.xpath("//div[@role='alert'][normalize-space()='Changes Saved']");

    public CookieSettingsPage(WebDriver driver) {
        super(driver);
    }

    public void waitForPageLoad() {
        waitForVisibility(pageHeading);
    }

    public boolean isPageHeadingDisplayed() {
        return isVisible(pageHeading);
    }

    public boolean isAnalyticsCookiesDisplayed() {
        return isVisible(analyticsCookiesHeading);
    }

    public boolean isEssentialCookiesDisplayed() {
        return isVisible(essentialCookiesHeading);
    }

    public void clickCookiePolicyLink() {
        click(cookiePolicyLink);
    }

    public void selectAcceptAnalytics() {
        click(acceptAnalyticsLabel);
    }

    public void selectRejectAnalytics() {
        click(rejectAnalyticsLabel);
    }

    public boolean isAcceptAnalyticsSelected() {
        return (Boolean) ((JavascriptExecutor) driver).executeScript(
            "const input = document.querySelector('input[name=\"analyticsCookies\"][value=\"1\"]');" +
            "return input != null && input.checked;"
        );
    }

    public boolean isRejectAnalyticsSelected() {
        return (Boolean) ((JavascriptExecutor) driver).executeScript(
            "const input = document.querySelector('input[name=\"analyticsCookies\"][value=\"2\"]');" +
            "return input != null && input.checked;"
        );
    }

    public void clickBack() {
        click(backButton);
    }

    public void saveSettings() {
        click(saveSettingsButton);
    }

    // "Changes Saved" is in the DOM but hidden via aria-hidden="true" and opacity-0 until save fires
    public boolean isChangesSavedVisible() {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(d -> !"true".equals(d.findElement(changesSavedAlert).getAttribute("aria-hidden")));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean waitForCookieSettingsUrl() {
        return waitForUrlToContain("/cookie-settings");
    }

    public boolean waitForCookiePolicyUrl() {
        return waitForUrlToContain("/cookie-policy");
    }
}
