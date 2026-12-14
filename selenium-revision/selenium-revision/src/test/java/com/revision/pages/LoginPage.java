package com.revision.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.revision.utils.Sites;

/** Page Object (plain By locators): locators + actions of ONE page, no assertions. */
public class LoginPage {

    private final WebDriver driver;

    private final By username = By.id("username");
    private final By password = By.id("password");
    private final By loginButton = By.cssSelector("button[type='submit']");
    private final By flash = By.id("flash");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    public LoginPage open() {
        driver.get(Sites.THE_INTERNET + "/login");
        return this;
    }

    /** Successful login returns the NEXT page object. */
    public SecureAreaPage loginAs(String user, String pass) {
        submit(user, pass);
        return new SecureAreaPage(driver);
    }

    /** Failed login stays on the same page. */
    public LoginPage loginExpectingFailure(String user, String pass) {
        submit(user, pass);
        return this;
    }

    public String flashMessage() {
        return driver.findElement(flash).getText();
    }

    private void submit(String user, String pass) {
        driver.findElement(username).clear();
        driver.findElement(username).sendKeys(user);
        driver.findElement(password).clear();
        driver.findElement(password).sendKeys(pass);
        driver.findElement(loginButton).click();
    }
}
