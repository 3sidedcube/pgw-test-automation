package com.cube.qa.framework.pages;

import com.cube.qa.framework.utils.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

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
        waitForVisibility(nameField).sendKeys(Keys.TAB);
    }

    public void enterEmail(String email) {
        enterText(emailField, email);
        waitForVisibility(emailField).sendKeys(Keys.TAB);
    }

    public void enterFeedback(String feedback) {
        enterText(feedbackField, feedback);
        waitForVisibility(feedbackField).sendKeys(Keys.TAB);
    }

    public void submit() {
        // Use Actions to move to and click the submit button — more reliable in Firefox
        // than a direct Selenium click, which sometimes doesn't trigger React's handler.
        WebElement btn = waitToBeClickable(submitButton);
        new Actions(driver).moveToElement(btn).click().perform();
    }

    public void waitForSuccessPage() {
        // Use a 60s timeout — form submission + server round-trip is slower in Firefox
        // than Chrome, and the default 30s is not always sufficient.
        try {
            new WebDriverWait(driver, Duration.ofSeconds(60))
                    .until(d -> d.findElements(successHeading).stream().anyMatch(el -> el.isDisplayed()));
        } catch (TimeoutException e) {
            throw new AssertionError("❌ Success heading not visible after feedback submission: " + successHeading, e);
        }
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
