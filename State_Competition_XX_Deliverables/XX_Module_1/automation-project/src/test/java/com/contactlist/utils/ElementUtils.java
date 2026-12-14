package com.contactlist.utils;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Common UI element interaction library wrapping explicit waits and contextual exception reporting.
 */
public class ElementUtils {

    private final WebDriver driver;
    private final WaitUtils waitUtils;

    /**
     * Creates an interaction helper for a page instance.
     *
     * @param driver    active WebDriver
     * @param waitUtils synchronized wait helper
     */
    public ElementUtils(WebDriver driver, WaitUtils waitUtils) {
        this.driver = driver;
        this.waitUtils = waitUtils;
    }

    /**
     * Clears an input field reliably and types the provided text when non-null.
     *
     * @param locator target input locator
     * @param text    value to enter
     */
    public void type(By locator, String text) {
        if (text == null) {
            return;
        }
        try {
            WebElement element = waitUtils.waitForVisible(locator);
            element.click();
            element.clear();
            // Fallback select-all clears any residual characters across Chrome, Edge, and Firefox.
            String existing = element.getAttribute("value");
            if (existing != null && !existing.isEmpty()) {
                element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
            }
            if (!text.isEmpty()) {
                element.sendKeys(text);
            }
        } catch (Exception e) {
            throw new FrameworkException("Failed to type into element " + locator, e);
        }
    }

    /**
     * Waits until an element is clickable and clicks it.
     *
     * @param locator target clickable locator
     */
    public void click(By locator) {
        try {
            WebElement element = waitUtils.waitForClickable(locator);
            element.click();
        } catch (Exception e) {
            throw new FrameworkException("Failed to click element " + locator, e);
        }
    }

    /**
     * Reads trimmed visible text from a located element.
     *
     * @param locator target element locator
     * @return trimmed visible text
     */
    public String getText(By locator) {
        try {
            return waitUtils.waitForVisible(locator).getText().trim();
        } catch (Exception e) {
            throw new FrameworkException("Failed to read text from element " + locator, e);
        }
    }

    /**
     * Waits for an element to become non-empty and returns its trimmed text.
     *
     * @param locator target element locator
     * @return non-empty trimmed text
     */
    public String getNonEmptyText(By locator) {
        try {
            return waitUtils.waitForNonEmptyText(locator);
        } catch (Exception e) {
            throw new FrameworkException("Timed out waiting for non-empty text in element " + locator, e);
        }
    }

    /**
     * Reads the current {@code value} attribute of an input field.
     *
     * @param locator input locator
     * @return input value or empty string
     */
    public String getInputValue(By locator) {
        try {
            String value = waitUtils.waitForVisible(locator).getAttribute("value");
            return value == null ? "" : value.trim();
        } catch (Exception e) {
            throw new FrameworkException("Failed to read value attribute from " + locator, e);
        }
    }

    /**
     * Accepts a JavaScript confirmation or alert dialog and returns its message text.
     *
     * @return alert dialog text
     */
    public String acceptAlert() {
        try {
            Alert alert = waitUtils.waitForAlert();
            String alertText = alert.getText();
            alert.accept();
            return alertText;
        } catch (Exception e) {
            throw new FrameworkException("Failed while accepting browser alert dialog", e);
        }
    }

    /**
     * Returns all elements currently matching the locator without failing if none exist.
     *
     * @param locator target locator
     * @return list of matching elements
     */
    public List<WebElement> findElements(By locator) {
        try {
            return driver.findElements(locator);
        } catch (Exception e) {
            throw new FrameworkException("Failed querying elements for locator " + locator, e);
        }
    }
}
