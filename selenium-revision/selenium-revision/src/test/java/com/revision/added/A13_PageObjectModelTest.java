package com.revision.added;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.pages.LoginPage;
import com.revision.pages.SecureAreaPage;

/**
 * ADDED TOPIC 13 - Page Object Model (POM).
 * Rules: one class per page, locators live in the page class, tests contain assertions only,
 * actions return the next page object.
 */
public class A13_PageObjectModelTest extends BaseTest {

    @Test(groups = {"added", "internet"})
    public void validLoginAndLogout() {
        SecureAreaPage secure = new LoginPage(driver).open().loginAs("tomsmith", "SuperSecretPassword!");
        Assert.assertEquals(secure.heading(), "Secure Area");
        Assert.assertTrue(secure.flashMessage().contains("You logged into a secure area!"));

        LoginPage login = secure.logout();
        Assert.assertTrue(login.flashMessage().contains("You logged out of the secure area!"));
    }

    @Test(groups = {"added", "internet"})
    public void invalidLoginShowsError() {
        LoginPage login = new LoginPage(driver).open().loginExpectingFailure("tomsmith", "wrong");
        Assert.assertTrue(login.flashMessage().contains("Your password is invalid!"));
    }
}
