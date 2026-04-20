package com.cube.qa.framework.utils;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class BasePage {

    protected final WebDriver driver;
    private final Duration defaultTimeout = Duration.ofSeconds(30);

    public BasePage(WebDriver driver) {
        this.driver = driver;
    }

    protected WebElement waitForVisibility(By locator) {
        try {
            return new WebDriverWait(driver, defaultTimeout)
                    .until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            throw new AssertionError("❌ Element not visible: " + locator, e);
        }
    }

    protected WebElement waitToBeClickable(By locator) {
        try {
            // Find the first element matching the locator that is both visible and enabled.
            // Using a lambda rather than elementToBeClickable(By) so that duplicate
            // elements (e.g. mobile/desktop variants) don't cause false negatives.
            return new WebDriverWait(driver, defaultTimeout)
                    .until(d -> d.findElements(locator).stream()
                            .filter(WebElement::isDisplayed)
                            .filter(WebElement::isEnabled)
                            .findFirst()
                            .orElse(null));
        } catch (TimeoutException e) {
            throw new AssertionError("❌ Element not clickable: " + locator, e);
        }
    }


    protected void click(By locator) {
        // Scroll the target element into the centre of the viewport before clicking.
        // With PageLoadStrategy.EAGER the DOM is ready but React may not have finished
        // attaching event handlers. Scrolling into view gives the browser a layout pass
        // that consistently resolves before the click fires, preventing missed clicks on
        // React-managed buttons (modals, accordions, CTAs etc.).
        WebElement el = waitToBeClickable(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'})", el);
        el.click();
    }

    protected void enterText(By locator, String text) {
        WebElement el = waitForVisibility(locator);
        el.clear();
        el.sendKeys(text);
    }

    protected boolean isVisible(By locator) {
        try {
            // Waits until any element matching the locator is visible.
            // Using a lambda rather than visibilityOfElementLocated so that duplicate
            // elements (e.g. mobile/desktop variants) don't cause false negatives.
            return new WebDriverWait(driver, defaultTimeout)
                    .until(d -> d.findElements(locator).stream().anyMatch(WebElement::isDisplayed));
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected String getText(By locator) {
        return waitForVisibility(locator).getText();
    }

    protected boolean waitForUrlToContain(String fragment) {
        try {
            return new WebDriverWait(driver, defaultTimeout)
                    .until(ExpectedConditions.urlContains(fragment));
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected boolean waitForUrlToNotContain(String fragment) {
        try {
            return new WebDriverWait(driver, defaultTimeout)
                    .until(d -> !d.getCurrentUrl().contains(fragment));
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected boolean waitForInvisibility(By locator) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.invisibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected void pause(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    protected void scrollTo(By locator) {
        WebElement element = driver.findElement(locator); // no wait
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'})", element);
    }

}
