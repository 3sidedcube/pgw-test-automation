package com.cube.qa.framework.pages;

import com.cube.qa.framework.utils.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AboutPage extends BasePage {

    private final By pageHeading          = By.xpath("//h1[normalize-space()='About Groundwater Flood Warnings']");
    private final By backgroundHeading    = By.xpath("//h2[normalize-space()='Background']");
    private final By aboutProjectHeading  = By.xpath("//h2[normalize-space()='About Project Groundwater']");
    private final By ourMissionHeading    = By.xpath("//h2[normalize-space()='Our Mission']");
    private final By getInTouchHeading    = By.xpath("//h2[normalize-space()='We want to hear from you']");
    private final By contactCta           = By.cssSelector("a[href='contact-us']");
    private final By backButton           = By.xpath("//button[normalize-space()='Back']");

    public AboutPage(WebDriver driver) {
        super(driver);
    }

    public void waitForPageLoad() {
        waitForVisibility(pageHeading);
    }

    public boolean isPageHeadingDisplayed() {
        return isVisible(pageHeading);
    }

    public boolean isBackgroundDisplayed() {
        return isVisible(backgroundHeading);
    }

    public boolean isAboutProjectDisplayed() {
        return isVisible(aboutProjectHeading);
    }

    public boolean isOurMissionDisplayed() {
        return isVisible(ourMissionHeading);
    }

    public boolean isGetInTouchDisplayed() {
        return isVisible(getInTouchHeading);
    }

    public boolean isContactCtaDisplayed() {
        return isVisible(contactCta);
    }

    public void clickContactCta() {
        click(contactCta);
    }

    public void clickBack() {
        click(backButton);
    }

    public boolean waitForContactUsUrl() {
        return waitForUrlToContain("/contact-us");
    }

    public boolean waitForNavigationAwayFromAbout() {
        return waitForUrlToNotContain("/about-us");
    }
}
