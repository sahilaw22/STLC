package com.contactlist.steps;

import com.contactlist.config.ConfigReader;
import com.contactlist.context.TestContext;
import com.contactlist.driver.DriverManager;
import com.contactlist.pages.AddUserPage;
import com.contactlist.pages.ContactListPage;
import com.contactlist.pages.LoginPage;
import com.contactlist.utils.ScreenshotUtils;
import com.contactlist.utils.UserBootstrapClient;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

/**
 * Step definitions covering user registration, authentication, logout, and account validation.
 */
public class AccountSteps {

    // Serializes only /users/login and /users/logout mutations for the shared configured account
    // because the Heroku server performs non-atomic read-modify-write on user.tokens in MongoDB.
    private static final Object SHARED_USER_AUTH_LOCK = new Object();

    @Given("a registered user account exists for login")
    public void aRegisteredUserAccountExistsForLogin() {
        UserBootstrapClient.ensureConfiguredUserExists();
    }

    @Given("the user is on the Contact List login page")
    public void theUserIsOnTheContactListLoginPage() {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver()).open();
        Assert.assertEquals(loginPage.getHeadingText(), "Contact List App",
                "Expected Contact List App heading on login page");
    }

    @Given("the user is logged into the Contact List application")
    public void theUserIsLoggedIntoTheContactListApplication() {
        UserBootstrapClient.ensureConfiguredUserExists();
        LoginPage loginPage = new LoginPage(DriverManager.getDriver()).open();
        ContactListPage contactListPage = new ContactListPage(DriverManager.getDriver());
        synchronized (SHARED_USER_AUTH_LOCK) {
            loginPage.login(ConfigReader.getTestUserEmail(), ConfigReader.getTestUserPassword());
            contactListPage.waitUntilLoaded();
        }
    }

    @Given("the user is logged into an isolated Contact List session")
    public void theUserIsLoggedIntoAnIsolatedContactListSession() {
        String isolatedEmail = "logout_" + TestContext.get().getUniqueSuffix()
                + "_" + Thread.currentThread().getId() + "@example.com";
        String password = ConfigReader.getTestUserPassword();
        UserBootstrapClient.registerIsolatedUser(isolatedEmail, password);
        TestContext.get().setGeneratedEmail(isolatedEmail);

        LoginPage loginPage = new LoginPage(DriverManager.getDriver()).open();
        loginPage.login(isolatedEmail, password);
        ContactListPage contactListPage = new ContactListPage(DriverManager.getDriver());
        contactListPage.waitUntilLoaded();
    }

    @When("the user navigates to the Sign Up page")
    public void theUserNavigatesToTheSignUpPage() {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        AddUserPage addUserPage = loginPage.clickSignUp();
        Assert.assertEquals(addUserPage.getHeadingText(), "Add User",
                "Expected Add User heading on registration page");
    }

    @And("the user submits valid registration details for a new unique account")
    public void theUserSubmitsValidRegistrationDetailsForANewUniqueAccount() {
        String uniqueEmail = "user_" + TestContext.get().getUniqueSuffix()
                + "_" + Thread.currentThread().getId() + "@example.com";
        TestContext.get().setGeneratedEmail(uniqueEmail);

        AddUserPage addUserPage = new AddUserPage(DriverManager.getDriver());
        addUserPage.registerUser(
                ConfigReader.getTestUserFirstName(),
                ConfigReader.getTestUserLastName(),
                uniqueEmail,
                ConfigReader.getTestUserPassword()
        );
    }

    @When("the user logs in with valid configured credentials")
    public void theUserLogsInWithValidConfiguredCredentials() {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        ContactListPage contactListPage = new ContactListPage(DriverManager.getDriver());
        synchronized (SHARED_USER_AUTH_LOCK) {
            loginPage.login(ConfigReader.getTestUserEmail(), ConfigReader.getTestUserPassword());
            contactListPage.waitUntilLoaded();
        }
    }

    @When("the user clicks the Logout button")
    public void theUserClicksTheLogoutButton() {
        ContactListPage contactListPage = new ContactListPage(DriverManager.getDriver());
        contactListPage.clickLogout();
    }

    @When("the user attempts to log in with a valid email and invalid password")
    public void theUserAttemptsToLogInWithAValidEmailAndInvalidPassword() {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        loginPage.login(ConfigReader.getTestUserEmail(), "InvalidPass@999");
    }

    @And("the user submits registration details using an already registered email")
    public void theUserSubmitsRegistrationDetailsUsingAnAlreadyRegisteredEmail() {
        AddUserPage addUserPage = new AddUserPage(DriverManager.getDriver());
        addUserPage.registerUser(
                ConfigReader.getTestUserFirstName(),
                ConfigReader.getTestUserLastName(),
                ConfigReader.getTestUserEmail(),
                ConfigReader.getTestUserPassword()
        );
    }

    @Then("the user should be redirected to the Contact List page")
    public void theUserShouldBeRedirectedToTheContactListPage() {
        ContactListPage contactListPage = new ContactListPage(DriverManager.getDriver());
        contactListPage.waitUntilLoaded();
        Assert.assertTrue(contactListPage.getCurrentUrl().contains("/contactList"),
                "Expected URL to contain /contactList but was " + contactListPage.getCurrentUrl());
        Assert.assertEquals(contactListPage.getHeadingText(), "Contact List",
                "Expected Contact List heading after authentication");
        ScreenshotUtils.capture("contact_list_authenticated");
    }

    @Then("the user should be returned to the Contact List login page")
    public void theUserShouldBeReturnedToTheContactListLoginPage() {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        loginPage.waitUntilLoaded();
        Assert.assertEquals(loginPage.getHeadingText(), "Contact List App",
                "Expected login page heading after logout");
        String url = loginPage.getCurrentUrl();
        Assert.assertTrue(url.endsWith("/") || url.endsWith("/login"),
                "Expected login URL after logout but was " + url);
        ScreenshotUtils.capture("logout_returned_to_login");
    }

    @Then("the login error message should display {string}")
    public void theLoginErrorMessageShouldDisplay(String expectedError) {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        String actualError = loginPage.getErrorMessage();
        Assert.assertEquals(actualError, expectedError, "Unexpected login error banner text");
        ScreenshotUtils.capture("login_error_banner");
    }

    @Then("the sign up error message should contain {string}")
    public void theSignUpErrorMessageShouldContain(String expectedFragment) {
        AddUserPage addUserPage = new AddUserPage(DriverManager.getDriver());
        String actualError = addUserPage.getErrorMessage();
        Assert.assertTrue(actualError.contains(expectedFragment),
                "Expected signup error '" + actualError + "' to contain '" + expectedFragment + "'");
        ScreenshotUtils.capture("signup_duplicate_error");
    }
}
