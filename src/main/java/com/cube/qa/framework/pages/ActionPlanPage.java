package com.cube.qa.framework.pages;

import com.cube.qa.framework.utils.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ActionPlanPage extends BasePage {

    // Page load anchor
    private final By pageHeading = By.xpath("//h1[normalize-space()='Action Plan']");

    // CTAs
    private final By signUpCta   = By.cssSelector("main a[href='alert-sign-up']");
    private final By downloadCta = By.cssSelector("a[href='/action-plan.pdf']");

    // Section H2 headings
    private final By floodWarningSectionHeading = By.xpath("//h2[normalize-space()='In the event of a Flood Warning']");
    private final By floodAlertSectionHeading   = By.xpath("//h2[normalize-space()='In the event of a Flood Alert']");
    private final By allClearSectionHeading     = By.xpath("//h2[normalize-space()='In the event of an All Clear']");

    // Accordion toggle buttons
    private final By floodWarningBtn = By.xpath("//button[contains(normalize-space(),'Flood Warning - Flooding is Expected')]");
    private final By floodAlertBtn   = By.xpath("//button[contains(normalize-space(),'Flood Alert - Flooding is possible')]");
    private final By allClearBtn     = By.xpath("//button[contains(normalize-space(),'All Clear')]");

    // Panel content — key phrases used to assert content is visible after expanding
    private final By floodWarningContent = By.xpath("//button[contains(normalize-space(),'Flood Warning - Flooding is Expected')]/following-sibling::*[contains(.,'flooding is expected')]");
    private final By floodAlertContent   = By.xpath("//button[contains(normalize-space(),'Flood Alert - Flooding is possible')]/following-sibling::*[contains(.,'flooding is possible')]");
    private final By allClearContent     = By.xpath("//button[contains(normalize-space(),'All Clear')]/following-sibling::*[contains(.,'Flood risk is low')]");

    public ActionPlanPage(WebDriver driver) {
        super(driver);
    }

    public void waitForPageLoad() {
        waitForVisibility(pageHeading);
    }

    // CTAs

    public void clickSignUpCta() {
        click(signUpCta);
    }

    public boolean isDownloadCtaDisplayed() {
        return isVisible(downloadCta);
    }

    public String getDownloadCtaHref() {
        return waitForVisibility(downloadCta).getAttribute("href");
    }

    // Section headings

    public boolean isFloodWarningSectionDisplayed() {
        return isVisible(floodWarningSectionHeading);
    }

    public boolean isFloodAlertSectionDisplayed() {
        return isVisible(floodAlertSectionHeading);
    }

    public boolean isAllClearSectionDisplayed() {
        return isVisible(allClearSectionHeading);
    }

    // Accordion expanded/collapsed state — uses aria-expanded on the button

    public boolean isFloodWarningExpanded() {
        return "true".equals(waitForVisibility(floodWarningBtn).getAttribute("aria-expanded"));
    }

    public boolean isFloodAlertExpanded() {
        return "true".equals(waitForVisibility(floodAlertBtn).getAttribute("aria-expanded"));
    }

    public boolean isAllClearExpanded() {
        return "true".equals(waitForVisibility(allClearBtn).getAttribute("aria-expanded"));
    }

    // Accordion toggles

    public void clickFloodWarningToggle() {
        click(floodWarningBtn);
    }

    public void clickFloodAlertToggle() {
        click(floodAlertBtn);
    }

    public void clickAllClearToggle() {
        click(allClearBtn);
    }

    // Panel content visibility

    public boolean isFloodWarningContentVisible() {
        return isVisible(floodWarningContent);
    }

    public boolean isFloodAlertContentVisible() {
        return isVisible(floodAlertContent);
    }

    public boolean isAllClearContentVisible() {
        return isVisible(allClearContent);
    }

    // Navigation

    public boolean waitForSignUpUrl() {
        return waitForUrlToContain("alert-sign-up");
    }
}
