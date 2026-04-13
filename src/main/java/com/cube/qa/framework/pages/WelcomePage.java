package com.cube.qa.framework.pages;

import com.cube.qa.framework.utils.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;
import java.util.stream.Collectors;

public class WelcomePage extends BasePage {

    // Page heading
    private final By pageHeading    = By.xpath("//h1[normalize-space()='Welcome to Groundwater Flood Warnings']");

    // Location section
    private final By locationLabel  = By.xpath("//label[normalize-space()='To begin, please select a location']");
    private final By allLocations   = By.xpath("//button[@data-active]");

    // Individual locations
    private final By lambournBtn    = By.xpath("//button[normalize-space()='The Lambourn Valley']");
    private final By pangValleyBtn  = By.xpath("//button[normalize-space()='The Pang Valley']");
    private final By marlowBtn      = By.xpath("//button[normalize-space()='Marlow']");
    private final By cheshamBtn     = By.xpath("//button[normalize-space()='Chesham']");
    private final By chalfontBtn    = By.xpath("//button[normalize-space()='Chalfont St Peter']");
    private final By kimptonBtn     = By.xpath("//button[normalize-space()='Kimpton']");
    private final By lutonBtn       = By.xpath("//button[normalize-space()='Luton']");

    // Continue CTA (anchor rendered as button-style link)
    private final By continueLink   = By.xpath("//a[normalize-space()='Continue']");

    // T&Cs description
    private final By tcsDescription = By.xpath("//p[contains(.,'Our Terms')]");

    // Footer links (desktop)
    private final By footerAbout          = By.cssSelector("a[href='/about-us']");
    private final By footerContact        = By.cssSelector("a[href='/contact-us']");
    private final By footerTerms          = By.cssSelector("a[href='/terms-and-conditions']");
    private final By footerCookies        = By.cssSelector("a[href='/cookie-settings']");
    private final By footerAccessibility  = By.cssSelector("a[href='/accessibility-statement']");

    public WelcomePage(WebDriver driver) {
        super(driver);
    }

    public void waitForPageLoad() {
        waitForVisibility(pageHeading);
    }

    public boolean isPageHeadingDisplayed() {
        return isVisible(pageHeading);
    }

    public boolean isLocationLabelDisplayed() {
        return isVisible(locationLabel);
    }

    public boolean isLocationListDisplayed() {
        return !driver.findElements(allLocations).isEmpty();
    }

    public List<String> getLocationNames() {
        waitForVisibility(allLocations);
        return driver.findElements(allLocations)
                .stream()
                .map(el -> el.getText().trim())
                .collect(Collectors.toList());
    }

    public boolean isContinueDisabled() {
        return "true".equals(waitForVisibility(continueLink).getAttribute("aria-disabled"));
    }

    public boolean isContinueEnabled() {
        return "false".equals(waitForVisibility(continueLink).getAttribute("aria-disabled"));
    }

    public boolean isTcsDescriptionDisplayed() {
        return isVisible(tcsDescription);
    }

    public boolean isFooterAboutDisplayed() {
        return isVisible(footerAbout);
    }

    public boolean isFooterContactUsDisplayed() {
        return isVisible(footerContact);
    }

    public boolean isFooterTermsDisplayed() {
        return isVisible(footerTerms);
    }

    public boolean isFooterCookieSettingsDisplayed() {
        return isVisible(footerCookies);
    }

    public boolean isFooterAccessibilityDisplayed() {
        return isVisible(footerAccessibility);
    }

    public void clickFooterAbout() {
        click(footerAbout);
    }

    public void clickFooterContactUs() {
        click(footerContact);
    }

    public void clickFooterTerms() {
        click(footerTerms);
    }

    public void clickFooterCookieSettings() {
        click(footerCookies);
    }

    public void clickFooterAccessibility() {
        click(footerAccessibility);
    }

    public boolean isLambournValleyDisplayed()  { return isVisible(lambournBtn); }
    public boolean isPangValleyDisplayed()       { return isVisible(pangValleyBtn); }
    public boolean isMarlowDisplayed()           { return isVisible(marlowBtn); }
    public boolean isCheshamDisplayed()          { return isVisible(cheshamBtn); }
    public boolean isChalfontStPeterDisplayed()  { return isVisible(chalfontBtn); }
    public boolean isKimptonDisplayed()          { return isVisible(kimptonBtn); }
    public boolean isLutonDisplayed()            { return isVisible(lutonBtn); }

    public void selectLocation(String locationName) {
        click(By.xpath("//button[normalize-space()='" + locationName + "']"));
    }

    public boolean isLocationActive(String locationName) {
        return "true".equals(
            driver.findElement(By.xpath("//button[normalize-space()='" + locationName + "']"))
                  .getAttribute("data-active")
        );
    }

    public void clickContinue() {
        click(continueLink);
    }

    public boolean isLocationInHeader(String locationName) {
        return isVisible(By.xpath("//header//button[normalize-space()='" + locationName + "']"));
    }

    public boolean waitForCommunityHubUrl() {
        return waitForUrlToContain("/community-hub");
    }

    public boolean waitForUrlToContain(String fragment) {
        return super.waitForUrlToContain(fragment);
    }
}
