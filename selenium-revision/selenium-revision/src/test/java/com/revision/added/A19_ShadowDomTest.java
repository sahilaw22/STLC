package com.revision.added;

import org.openqa.selenium.By;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.TestPages;

/**
 * ADDED TOPIC 19 - Shadow DOM (Selenium 4): normal locators cannot see inside a shadow root.
 * getShadowRoot() returns a SearchContext; inside it only CSS selectors work (no XPath).
 */
public class A19_ShadowDomTest extends BaseTest {

    @Test(groups = {"added", "offline"})
    public void findElementsInsideShadowRoot() {
        driver.get(TestPages.SHADOW);

        Assert.assertTrue(driver.findElements(By.id("inner")).isEmpty(), "invisible to normal locators");

        WebElement host = driver.findElement(By.id("host"));
        SearchContext shadow = host.getShadowRoot();

        Assert.assertEquals(shadow.findElement(By.cssSelector("#inner")).getText(), "Inside shadow");
        WebElement input = shadow.findElement(By.cssSelector("#shadow-input"));
        input.sendKeys("typed in shadow");
        Assert.assertEquals(input.getDomProperty("value"), "typed in shadow");
    }
}
