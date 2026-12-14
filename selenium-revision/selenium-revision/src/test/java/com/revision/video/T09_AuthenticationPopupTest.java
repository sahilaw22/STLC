package com.revision.video;

import org.openqa.selenium.By;
import org.openqa.selenium.HasAuthentication;
import org.openqa.selenium.UsernameAndPassword;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.Augmenter;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.Sites;

/**
 * VIDEO TOPIC 9 - Browser authentication popup (HTTP Basic Auth) + cross-browser run via testng.xml.
 *
 * The popup is NOT part of the web page, so Selenium cannot locate it.
 * Fix 1 (video): put credentials in the URL  https://user:pass@host/path
 * Fix 2 (Selenium 4): HasAuthentication.register(...)
 *
 * The video also drove browsers from testng.xml parameters. Run this class on Chrome AND Firefox with:
 *   mvn test -Dsuite=testng-suites/cross-browser.xml
 * (BaseTest reads <parameter name="browser"> - that is the "ConfigFile" idea from the video.)
 */
public class T09_AuthenticationPopupTest extends BaseTest {

    private static final String EXPECTED = "Congratulations! You must have the proper credentials.";

    @Test(groups = {"video", "internet"})
    public void credentialsInUrl() {
        String username = "admin";
        String password = "admin";
        driver.get("https://" + username + ":" + password + "@" + "the-internet.herokuapp.com/basic_auth");

        String text = driver.findElement(By.cssSelector("div#content>div>p")).getText();
        System.out.println(text);
        Assert.assertEquals(text, EXPECTED);
    }

    @Test(groups = {"internet"})
    public void selenium4Authentication() {
        WebDriver augmented = new Augmenter().augment(driver);
        if (!(augmented instanceof HasAuthentication)) {
            throw new SkipException("This driver does not support HasAuthentication (Chromium based / Firefox local drivers do)");
        }
        ((HasAuthentication) augmented).register(UsernameAndPassword.of("admin", "admin"));
        driver.get(Sites.THE_INTERNET + "/basic_auth");
        Assert.assertEquals(driver.findElement(By.cssSelector("div#content>div>p")).getText(), EXPECTED);
    }
}
