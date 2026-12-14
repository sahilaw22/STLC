package com.contactlist.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page object for user registration ({@code /addUser}).
 */
public class AddUserPage extends BasePage {

    private static final By FIRST_NAME_INPUT = By.id("firstName");
    private static final By LAST_NAME_INPUT = By.id("lastName");
    private static final By EMAIL_INPUT = By.id("email");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By SUBMIT_BUTTON = By.id("submit");
    private static final By CANCEL_BUTTON = By.id("cancel");
    private static final By ERROR_BANNER = By.id("error");

    public AddUserPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Waits until the Add User form is loaded.
     */
    public void waitUntilLoaded() {
        waitUtils.waitForUrlContains("/addUser");
        waitUtils.waitForVisible(FIRST_NAME_INPUT);
    }

    /**
     * Completes and submits the user registration form.
     *
     * @param firstName user's first name
     * @param lastName  user's last name
     * @param email     user's email address
     * @param password  user's password
     */
    public void registerUser(String firstName, String lastName, String email, String password) {
        elementUtils.type(FIRST_NAME_INPUT, firstName);
        elementUtils.type(LAST_NAME_INPUT, lastName);
        elementUtils.type(EMAIL_INPUT, email);
        elementUtils.type(PASSWORD_INPUT, password);
        elementUtils.click(SUBMIT_BUTTON);
    }

    /**
     * Cancels registration and returns to the login page.
     *
     * @return {@link LoginPage}
     */
    public LoginPage clickCancel() {
        elementUtils.click(CANCEL_BUTTON);
        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitUntilLoaded();
        return loginPage;
    }

    /**
     * Waits for and returns the registration validation error message.
     *
     * @return trimmed error text
     */
    public String getErrorMessage() {
        return elementUtils.getNonEmptyText(ERROR_BANNER);
    }
}
