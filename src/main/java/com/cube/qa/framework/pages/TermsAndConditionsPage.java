package com.cube.qa.framework.pages;

import com.cube.qa.framework.utils.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class TermsAndConditionsPage extends BasePage {

    private final By pageHeading        = By.xpath("//h1[normalize-space()='Terms & Conditions']");
    private final By whatWeWillDo       = By.xpath("//h2[normalize-space()='What We Will Do']");
    private final By weDoNot            = By.xpath("//h2[normalize-space()='We Do Not']");
    private final By youAreResponsible  = By.xpath("//h2[normalize-space()='You Are Responsible For']");
    private final By personalInfo       = By.xpath("//h2[normalize-space()='How We Will Use Your Personal Information']");
    private final By backButton         = By.xpath("//button[normalize-space()='Back']");

    public TermsAndConditionsPage(WebDriver driver) {
        super(driver);
    }

    public void waitForPageLoad() {
        waitForVisibility(pageHeading);
    }

    public boolean isPageHeadingDisplayed() {
        return isVisible(pageHeading);
    }

    public boolean isWhatWeWillDoDisplayed() {
        return isVisible(whatWeWillDo);
    }

    public boolean isWeDoNotDisplayed() {
        return isVisible(weDoNot);
    }

    public boolean isYouAreResponsibleDisplayed() {
        return isVisible(youAreResponsible);
    }

    public boolean isPersonalInfoDisplayed() {
        return isVisible(personalInfo);
    }

    public void clickBack() {
        click(backButton);
    }

    public boolean waitForNavigationAwayFromTerms() {
        return waitForUrlToNotContain("/terms-and-conditions");
    }
}
