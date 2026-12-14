package com.revision.added;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.pages.LoginPage;
import com.revision.utils.CsvReader;

/**
 * ADDED TOPIC 14 - Data driven testing with TestNG @DataProvider:
 * (a) inline data, (b) data read from a CSV file (test-data/login-data.csv).
 * The test method runs once per row; each run gets a fresh browser (BaseTest @BeforeMethod).
 * Excel works the same way: read rows with Apache POI inside the provider and return Object[][].
 */
public class A14_DataDrivenTest extends BaseTest {

    @DataProvider(name = "inlineLogins")
    public Object[][] inlineLogins() {
        return new Object[][] {
                {"tomsmith", "SuperSecretPassword!", "You logged into a secure area!"},
                {"tomsmith", "bad-password", "Your password is invalid!"},
                {"unknown", "SuperSecretPassword!", "Your username is invalid!"},
        };
    }

    @DataProvider(name = "csvLogins")
    public Object[][] csvLogins() {
        return CsvReader.read("test-data/login-data.csv");
    }

    @Test(dataProvider = "inlineLogins", groups = {"added", "internet"})
    public void loginWithInlineData(String user, String pass, String expected) {
        LoginPage login = new LoginPage(driver).open().loginExpectingFailure(user, pass);
        Assert.assertTrue(login.flashMessage().contains(expected), "got: " + login.flashMessage());
    }

    @Test(dataProvider = "csvLogins", groups = {"added", "internet"})
    public void loginWithCsvData(String user, String pass, String expected) {
        LoginPage login = new LoginPage(driver).open().loginExpectingFailure(user, pass);
        Assert.assertTrue(login.flashMessage().contains(expected), "got: " + login.flashMessage());
    }
}
