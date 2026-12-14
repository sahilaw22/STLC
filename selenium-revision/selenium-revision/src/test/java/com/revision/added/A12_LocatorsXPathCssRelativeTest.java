package com.revision.added;

import static org.openqa.selenium.support.locators.RelativeLocator.with;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.TestPages;

/** ADDED TOPIC 12 - XPath (axes, functions), CSS selectors and Selenium 4 relative locators. */
public class A12_LocatorsXPathCssRelativeTest extends BaseTest {

    private String text(String xpath) {
        return driver.findElement(By.xpath(xpath)).getText();
    }

    private String cssText(String css) {
        return driver.findElement(By.cssSelector(css)).getText();
    }

    @Test(groups = {"added", "offline"})
    public void xpath() {
        driver.get(TestPages.LOCATORS);

        Assert.assertEquals(text("//ul[@id='list']/li[2]"), "Banana");                          // by position
        Assert.assertEquals(text("(//li)[last()]"), "Cherry");                                  // last
        Assert.assertEquals(text("//li[contains(@class,'last')]"), "Cherry");                   // contains()
        Assert.assertEquals(text("//li[starts-with(@data-id,'b')]"), "Banana");                 // starts-with()
        Assert.assertEquals(text("//li[normalize-space()='Apple']"), "Apple");                  // text match
        Assert.assertEquals(driver.findElements(By.xpath("//li[text()='Apple']/following-sibling::li")).size(), 2);
        Assert.assertEquals(text("//li[text()='Cherry']/preceding-sibling::li[1]"), "Banana");  // axes
        Assert.assertEquals(text("//td[text()='Book']/following-sibling::td"), "50");           // cell next to a cell
        Assert.assertEquals(text("//button[@type='button' and contains(@class,'primary')]"), "Save"); // and / or
        Assert.assertEquals(text("//a[contains(@title,'Documentation')]"), "Docs");
        Assert.assertEquals(driver.findElement(By.xpath("//*[@id='user']/ancestor::div[1]")).getAttribute("id"), "container");
        Assert.assertEquals(driver.findElement(By.xpath("//input[@id='pass']/parent::*")).getAttribute("id"), "container");
    }

    @Test(groups = {"added", "offline"})
    public void cssSelectors() {
        driver.get(TestPages.LOCATORS);

        Assert.assertEquals(cssText("#container .title"), "Products");                // id + descendant class
        Assert.assertEquals(driver.findElements(By.cssSelector("ul#list > li.item")).size(), 3); // child combinator
        Assert.assertEquals(cssText("li.item.first"), "Apple");                         // two classes
        Assert.assertEquals(cssText("li[data-id^='a']"), "Apple");                      // starts with
        Assert.assertEquals(cssText("li[data-id$='3']"), "Cherry");                     // ends with
        Assert.assertEquals(cssText("li[data-id*='2']"), "Banana");                     // contains
        Assert.assertEquals(cssText("li:nth-of-type(2)"), "Banana");
        Assert.assertEquals(cssText("li:first-child"), "Apple");
        Assert.assertEquals(cssText("li:last-child"), "Cherry");
        Assert.assertEquals(cssText("button.btn:not(.primary)"), "Cancel");
        Assert.assertEquals(driver.findElement(By.cssSelector("label[for='user'] + input")).getAttribute("id"), "user"); // adjacent sibling
        Assert.assertEquals(driver.findElement(By.cssSelector("a[href$='.html']")).getAttribute("id"), "link1");
        Assert.assertEquals(driver.findElement(By.cssSelector("input.field.req")).getAttribute("name"), "user");
    }

    /** Selenium 4: locate by position relative to another element. */
    @Test(groups = {"added", "offline"})
    public void relativeLocators() {
        driver.get(TestPages.LOCATORS);

        WebElement below = driver.findElement(with(By.tagName("input")).below(By.id("user")));
        Assert.assertEquals(below.getAttribute("id"), "pass");

        WebElement above = driver.findElement(with(By.tagName("input")).above(By.id("pass")));
        Assert.assertEquals(above.getAttribute("id"), "user");

        WebElement rightOfLabel = driver.findElement(with(By.tagName("input")).toRightOf(By.cssSelector("label[for='user']")));
        Assert.assertEquals(rightOfLabel.getAttribute("id"), "user");

        List<WebElement> items = driver.findElements(with(By.tagName("li")).below(By.xpath("//li[text()='Apple']")));
        Assert.assertEquals(items.size(), 2);
    }
}
