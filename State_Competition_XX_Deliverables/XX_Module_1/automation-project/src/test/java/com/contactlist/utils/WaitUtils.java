package com.contactlist.utils;

import com.contactlist.config.ConfigReader;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Reusable explicit wait utilities built on {@link WebDriverWait} and {@link ExpectedConditions}
 * to guarantee synchronization without fixed sleeps.
 */
public class WaitUtils {

    private final WebDriver driver;
    private final WebDriverWait wait;

    /**
     * Creates a wait helper bound to the provided WebDriver using the configured explicit timeout.
     *
     * @param driver active WebDriver instance
     */
    public WaitUtils(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getExplicitWaitSeconds()));
    }

    public WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public List<WebElement> waitForAllPresent(By locator) {
        return wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
    }

    public WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public void waitForUrlContains(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }

    public void waitForUrlPathEquals(String expectedPathSuffix) {
        wait.until(d -> {
            String currentUrl = d.getCurrentUrl();
            return currentUrl != null && (currentUrl.endsWith(expectedPathSuffix) || currentUrl.endsWith(expectedPathSuffix + "/"));
        });
    }

    /**
     * Waits until an element becomes visible and contains non-blank text,
     * handling asynchronous fetch-driven DOM updates such as error banners and detail spans.
     *
     * @param locator target element locator
     * @return trimmed non-blank text
     */
    public String waitForNonEmptyText(By locator) {
        return wait.until(d -> {
            WebElement el = d.findElement(locator);
            if (!el.isDisplayed()) {
                return null;
            }
            String text = el.getText();
            return (text != null && !text.isBlank()) ? text.trim() : null;
        });
    }

    /**
     * Waits until an input element has a non-empty {@code value} attribute,
     * preventing Selenium edits from racing with async {@code fetch()} form pre-population.
     *
     * @param locator input locator
     * @return current non-empty value
     */
    public String waitForNonEmptyValue(By locator) {
        return wait.until(d -> {
            WebElement el = d.findElement(locator);
            String value = el.getAttribute("value");
            return (value != null && !value.isBlank()) ? value : null;
        });
    }

    public Alert waitForAlert() {
        return wait.until(ExpectedConditions.alertIsPresent());
    }
}
