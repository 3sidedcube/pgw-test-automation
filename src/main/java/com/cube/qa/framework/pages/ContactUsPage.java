package com.cube.qa.framework.pages;

import com.cube.qa.framework.utils.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ContactUsPage extends BasePage {

    private final By pageHeading         = By.xpath("//h2[normalize-space()='Contact Us']");
    private final By shareFeedbackHeading = By.xpath("//h2[normalize-space()='Share Feedback']");
    private final By emailHeading        = By.xpath("//h2[normalize-space()='Email Address']");
    private final By socialMediaHeading  = By.xpath("//h2[normalize-space()='Social Media']");
    private final By teamImage           = By.xpath("//main//img");
    private final By feedbackFormCta     = By.xpath("//a[normalize-space()='Fill in our feedback form']");
    private final By emailLink           = By.xpath("//a[contains(@href,'mailto:')]");
    private final By facebookLink        = By.xpath("//a[@aria-label='Project Groundwater - Facebook']");
    private final By linkedinLink        = By.xpath("//a[@aria-label='Project Groundwater - LinkedIn']");
    private final By xLink               = By.xpath("//a[@aria-label='Project Groundwater - X']");

    public ContactUsPage(WebDriver driver) {
        super(driver);
    }

    public void waitForPageLoad() {
        waitForVisibility(pageHeading);
    }

    public boolean isPageHeadingDisplayed() {
        return isVisible(pageHeading);
    }

    public boolean isTeamImageDisplayed() {
        return isVisible(teamImage);
    }

    public boolean isShareFeedbackDisplayed() {
        return isVisible(shareFeedbackHeading);
    }

    public boolean isEmailHeadingDisplayed() {
        return isVisible(emailHeading);
    }

    public boolean isSocialMediaHeadingDisplayed() {
        return isVisible(socialMediaHeading);
    }

    public boolean isFeedbackFormCtaDisplayed() {
        return isVisible(feedbackFormCta);
    }

    public boolean isEmailLinkDisplayed() {
        return isVisible(emailLink);
    }

    public String getEmailLinkHref() {
        return waitForVisibility(emailLink).getAttribute("href");
    }

    public boolean isFacebookDisplayed() {
        return isVisible(facebookLink);
    }

    public boolean isLinkedInDisplayed() {
        return isVisible(linkedinLink);
    }

    public boolean isXDisplayed() {
        return isVisible(xLink);
    }

    public String getFacebookHref() {
        return waitForVisibility(facebookLink).getAttribute("href");
    }

    public String getLinkedInHref() {
        return waitForVisibility(linkedinLink).getAttribute("href");
    }

    public String getXHref() {
        return waitForVisibility(xLink).getAttribute("href");
    }

    public void clickFeedbackFormCta() {
        click(feedbackFormCta);
    }

    public boolean waitForFeedbackUrl() {
        return waitForUrlToContain("feedback");
    }
}
