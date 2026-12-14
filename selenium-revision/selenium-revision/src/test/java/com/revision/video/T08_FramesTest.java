package com.revision.video;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.Sites;

/**
 * VIDEO TOPIC 8 - iFrames and nested iFrames.
 * switchTo().frame(nameOrId | index | WebElement), parentFrame() = one level up,
 * defaultContent() = back to the main page. Elements inside a frame are invisible until you switch.
 */
public class T08_FramesTest extends BaseTest {

    @Test(groups = {"video", "internet"})
    public void framesFromVideo() {
        driver.get(Sites.LETCODE + "/frame");

        // 3 ways to enter a frame:
        // driver.switchTo().frame("firstFr");   // 1) name or id
        // driver.switchTo().frame(1);           // 2) index
        WebElement frameEle = driver.findElement(By.xpath("//iframe[@src='frameUI']")); // 3) WebElement
        driver.switchTo().frame(frameEle);
        driver.findElement(By.name("fname")).sendKeys("Koushik");
        driver.findElement(By.name("lname")).sendKeys("Chatterjee");
        Assert.assertEquals(driver.findElement(By.name("fname")).getDomProperty("value"), "Koushik");

        // nested frame (inside the first one)
        WebElement innerFrames = driver.findElement(By.cssSelector("iframe.has-background-white"));
        driver.switchTo().frame(innerFrames);
        driver.findElement(By.name("email")).sendKeys("some@some.com");

        // back one level (to the outer frame)
        driver.switchTo().parentFrame();
        driver.findElement(By.name("fname")).clear();
        driver.findElement(By.name("fname")).sendKeys("Letcode");

        // back to the main page
        driver.switchTo().defaultContent();
        Assert.assertTrue(driver.findElement(By.linkText("Log in")).isDisplayed());
    }

    /** Stable nested frames example (frameset): top > middle. */
    @Test(groups = {"internet"})
    public void nestedFramesOnTheInternet() {
        driver.get(Sites.THE_INTERNET + "/nested_frames");
        driver.switchTo().frame("frame-top");
        driver.switchTo().frame("frame-middle");
        Assert.assertEquals(driver.findElement(By.id("content")).getText(), "MIDDLE");

        driver.switchTo().defaultContent();
        driver.switchTo().frame("frame-bottom");
        Assert.assertEquals(driver.findElement(By.tagName("body")).getText(), "BOTTOM");
    }
}
