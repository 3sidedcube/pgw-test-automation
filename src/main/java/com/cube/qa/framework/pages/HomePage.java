package com.cube.qa.framework.pages;

import com.cube.qa.framework.utils.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    private final By aboutLink = By.cssSelector("a[href='/about']");
    private final By privacyPolicyFooterLink = By.linkText("Privacy Policy");
    private final By header = By.tagName("header");
    private final By rejectButton = By.xpath("//button[normalize-space()='Reject Additional Cookies']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void waitForPageLoad() {
        waitForVisibility(header);
    }

    public boolean isHeadingVisible() {
        return isVisible(header);
    }

    public String getHeadingText() {
        return getText(header);
    }

    public void clickAbout() {
        click(aboutLink);
    }

    // Cookies
    public void clickRejectButton() {
        scrollTo(rejectButton);
        click(rejectButton);
    }

    // Footer
    public void scrollToFooter() {
        scrollTo(privacyPolicyFooterLink);
    }

    public void clickPrivacyPolicy() {
        scrollToFooter();
        click(privacyPolicyFooterLink);
    }

}