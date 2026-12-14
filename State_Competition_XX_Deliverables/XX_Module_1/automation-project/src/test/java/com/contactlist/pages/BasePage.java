package com.contactlist.pages;

import com.contactlist.utils.ElementUtils;
import com.contactlist.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Lightweight base page object assigning shared driver and utility collaborators
 * without performing navigation or waits inside constructors.
 */
public abstract class BasePage {

    protected static final By HEADING = By.tagName("h1");

    protected final WebDriver driver;
    protected final WaitUtils waitUtils;
    protected final ElementUtils elementUtils;

    /**
     * Assigns WebDriver and reusable helper instances.
     *
     * @param driver active WebDriver
     */
    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
        this.elementUtils = new ElementUtils(driver, this.waitUtils);
    }

    /**
     * Returns the visible {@code <h1>} heading text for page identity verification.
     *
     * @return trimmed heading text
     */
    public String getHeadingText() {
        return elementUtils.getNonEmptyText(HEADING);
    }

    /**
     * Returns the current browser URL.
     *
     * @return current URL string
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
