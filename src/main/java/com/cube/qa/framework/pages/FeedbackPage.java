package com.cube.qa.framework.pages;

import com.cube.qa.framework.utils.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class FeedbackPage extends BasePage {

    // Form
    private final By pageHeading    = By.xpath("//h2[normalize-space()='We appreciate your feedback']");
    private final By nameField      = By.xpath("//input[@name='name']");
    private final By emailField     = By.xpath("//input[@name='email']");
    private final By feedbackField  = By.xpath("//textarea[@name='body']");
    private final By submitButton   = By.xpath("//button[@type='submit'][normalize-space()='Submit Feedback']");

    // Success state (at /messages/feedback-success)
    private final By successHeading    = By.xpath("//h2[normalize-space()='Thank you for sharing your feedback.']");
    private final By newsletterCta     = By.xpath("//a[contains(normalize-space(),'Sign up for the Project Groundwater newsletter')]");
    private final By backToHomeLink    = By.xpath("//a[normalize-space()='Back to Home']");

    public FeedbackPage(WebDriver driver) {
        super(driver);
    }

    public void waitForPageLoad() {
        waitForVisibility(pageHeading);
    }

    public boolean isPageHeadingDisplayed() {
        return isVisible(pageHeading);
    }

    public boolean isNameFieldDisplayed() {
        return isVisible(nameField);
    }

    public boolean isEmailFieldDisplayed() {
        return isVisible(emailField);
    }

    public boolean isFeedbackFieldDisplayed() {
        return isVisible(feedbackField);
    }

    public boolean isSubmitButtonDisplayed() {
        return isVisible(submitButton);
    }

    public void enterName(String name) {
        enterText(nameField, name);
    }

    public void enterEmail(String email) {
        enterText(emailField, email);
    }

    public void enterFeedback(String feedback) {
        enterText(feedbackField, feedback);
    }

    public void submit() {
        click(submitButton);
    }

    public void waitForSuccessPage() {
        waitForVisibility(successHeading);
    }

    public boolean isSuccessHeadingDisplayed() {
        return isVisible(successHeading);
    }

    public boolean isNewsletterCtaDisplayed() {
        return isVisible(newsletterCta);
    }

    public boolean isBackToHomeDisplayed() {
        return isVisible(backToHomeLink);
    }

    public String getNewsletterCtaHref() {
        return waitForVisibility(newsletterCta).getAttribute("href");
    }

    public void clickNewsletterCta() {
        click(newsletterCta);
    }

    public void clickBackToHome() {
        click(backToHomeLink);
    }

    public boolean waitForCommunityHubUrl() {
        return waitForUrlToContain("/community-hub");
    }

    public boolean waitForCommunitiesUrl() {
        return waitForUrlToContain("/communities");
    }
}
