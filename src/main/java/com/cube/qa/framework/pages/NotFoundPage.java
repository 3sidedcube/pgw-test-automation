package com.cube.qa.framework.pages;

import com.cube.qa.framework.utils.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class NotFoundPage extends BasePage {

    private final By pageHeading  = By.xpath("//h2[normalize-space()='Error 404 - Page Not Found']");
    private final By description  = By.xpath("//p[normalize-space()='Sorry, this page does not exist.']");
    private final By backToHome   = By.xpath("//a[normalize-space()='Back to Home']");

    public NotFoundPage(WebDriver driver) {
        super(driver);
    }

    public void waitForPageLoad() {
        waitForVisibility(pageHeading);
    }

    public boolean isPageHeadingDisplayed() {
        return isVisible(pageHeading);
    }

    public boolean isDescriptionDisplayed() {
        return isVisible(description);
    }

    public boolean isBackToHomeDisplayed() {
        return isVisible(backToHome);
    }

    public void clickBackToHome() {
        click(backToHome);
    }

    public boolean waitForCommunityHubUrl() {
        return waitForUrlToContain("/community-hub");
    }

    public boolean waitForCommunitiesUrl() {
        return waitForUrlToContain("/communities");
    }
}
