package com.revision.added;

import org.openqa.selenium.WebDriver.Navigation;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.Sites;

/** ADDED TOPIC 2 - Browser navigation + page information commands. */
public class A02_NavigationCommandsTest extends BaseTest {

    @Test(groups = {"added", "internet"})
    public void navigateBackForwardRefresh() {
        driver.get(Sites.THE_INTERNET + "/");                  // get(): waits for page load
        Navigation nav = driver.navigate();
        nav.to(Sites.THE_INTERNET + "/login");                 // same as get() but keeps history semantic + accepts URL object
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/login"));

        nav.back();
        Assert.assertFalse(driver.getCurrentUrl().endsWith("/login"));

        nav.forward();
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/login"));

        nav.refresh();
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/login"));
    }

    @Test(groups = {"added", "internet"})
    public void pageInformation() {
        driver.get(Sites.THE_INTERNET + "/login");
        Assert.assertEquals(driver.getTitle(), "The Internet");
        Assert.assertTrue(driver.getCurrentUrl().contains("the-internet"));
        Assert.assertTrue(driver.getPageSource().contains("Login Page"));
    }
}
