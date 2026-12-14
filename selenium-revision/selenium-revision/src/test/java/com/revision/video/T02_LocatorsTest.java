package com.revision.video;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.Sites;

/**
 * VIDEO TOPIC 2 - The 8 locators from the slide:
 * id, name, className, linkText, partialLinkText, tagName, cssSelector, xpath.
 */
public class T02_LocatorsTest extends BaseTest {

    @Test(groups = {"video", "internet"})
    public void allEightLocators() {
        driver.get(Sites.THE_INTERNET + "/login");

        WebElement byId = driver.findElement(By.id("username"));
        WebElement byName = driver.findElement(By.name("username"));
        Assert.assertEquals(byId, byName, "id and name point to the same element");

        WebElement byClass = driver.findElement(By.className("radius"));          // login button
        Assert.assertEquals(byClass.getTagName(), "button");

        WebElement byLinkText = driver.findElement(By.linkText("Elemental Selenium"));
        WebElement byPartial = driver.findElement(By.partialLinkText("Elemental"));
        Assert.assertEquals(byLinkText, byPartial);

        Assert.assertEquals(driver.findElement(By.tagName("h2")).getText(), "Login Page");

        WebElement byCss = driver.findElement(By.cssSelector("form#login input[name='password']"));
        WebElement byXpath = driver.findElement(By.xpath("//input[@type='password']"));
        Assert.assertEquals(byCss, byXpath);
    }

    @Test(groups = {"video", "internet"})
    public void findElementsReturnsList() {
        driver.get(Sites.THE_INTERNET + "/");
        List<WebElement> links = driver.findElements(By.cssSelector("#content ul li a"));
        Assert.assertTrue(links.size() > 10, "home page lists many example links");
        // findElement  -> first match or NoSuchElementException
        // findElements -> list (empty list when nothing matches, never throws)
        Assert.assertTrue(driver.findElements(By.id("does-not-exist")).isEmpty());
    }
}
