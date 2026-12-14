package com.revision.added;

import java.util.Set;

import org.openqa.selenium.Cookie;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.Sites;

/** ADDED TOPIC 10 - Cookies: add, read, delete. (Cookies need a real http(s) page, not a data: URL.) */
public class A10_CookiesTest extends BaseTest {

    @Test(groups = {"added", "internet"})
    public void addReadDeleteCookie() {
        driver.get(Sites.THE_INTERNET + "/");                        // must be on the cookie's domain first

        driver.manage().addCookie(new Cookie("revision", "selenium"));
        Cookie cookie = driver.manage().getCookieNamed("revision");
        Assert.assertNotNull(cookie);
        Assert.assertEquals(cookie.getValue(), "selenium");

        Cookie detailed = new Cookie.Builder("theme", "dark").path("/").isHttpOnly(false).isSecure(true).build();
        driver.manage().addCookie(detailed);

        Set<Cookie> all = driver.manage().getCookies();
        Assert.assertTrue(all.stream().anyMatch(c -> c.getName().equals("theme")));

        driver.manage().deleteCookieNamed("revision");
        Assert.assertNull(driver.manage().getCookieNamed("revision"));

        driver.manage().deleteAllCookies();
        Assert.assertTrue(driver.manage().getCookies().isEmpty());
    }

    @Test(groups = {"added", "internet"})
    public void cookieSurvivesRefresh() {
        driver.get(Sites.THE_INTERNET + "/");
        driver.manage().addCookie(new Cookie("keep", "me"));
        driver.navigate().refresh();
        Assert.assertEquals(driver.manage().getCookieNamed("keep").getValue(), "me");
    }
}
