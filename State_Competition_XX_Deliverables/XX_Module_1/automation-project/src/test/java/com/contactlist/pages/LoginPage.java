package com.contactlist.pages;

import com.contactlist.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page object for the Contact List login page ({@code /} and {@code /login}).
 */
public class LoginPage extends BasePage {

    private static final By EMAIL_INPUT = By.id("email");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By SUBMIT_BUTTON = By.id("submit");
    private static final By SIGNUP_BUTTON = By.id("signup");
    private static final By ERROR_BANNER = By.id("error");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Opens the configured application base URL and waits for the login form.
     *
     * @return current {@link LoginPage}
     */
    public LoginPage open() {
        driver.get(ConfigReader.getBaseUrl());
        waitUntilLoaded();
        return this;
    }

    /**
     * Waits until the login form inputs and heading are visible.
     */
    public void waitUntilLoaded() {
        waitUtils.waitForVisible(EMAIL_INPUT);
        waitUtils.waitForVisible(SUBMIT_BUTTON);
    }

    /**
     * Enters credentials and clicks Submit.
     *
     * @param email    user email
     * @param password user password
     */
    public void login(String email, String password) {
        elementUtils.type(EMAIL_INPUT, email);
        elementUtils.type(PASSWORD_INPUT, password);
        elementUtils.click(SUBMIT_BUTTON);
    }

    /**
     * Navigates to the Add User registration page.
     *
     * @return initialized {@link AddUserPage}
     */
    public AddUserPage clickSignUp() {
        elementUtils.click(SIGNUP_BUTTON);
        AddUserPage addUserPage = new AddUserPage(driver);
        addUserPage.waitUntilLoaded();
        return addUserPage;
    }

    /**
     * Waits for and returns the login validation error message.
     *
     * @return trimmed error text
     */
    public String getErrorMessage() {
        return elementUtils.getNonEmptyText(ERROR_BANNER);
    }
}
