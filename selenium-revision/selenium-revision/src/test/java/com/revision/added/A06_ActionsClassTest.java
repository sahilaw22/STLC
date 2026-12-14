package com.revision.added;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.TestPages;

/**
 * ADDED TOPIC 6 - The rest of the Actions class (the video stops at "// other methods"):
 * moveToElement, doubleClick, contextClick, clickAndHold/release, moveByOffset,
 * dragAndDropBy, scrollToElement, scrollByAmount.
 */
public class A06_ActionsClassTest extends BaseTest {

    private String out() {
        return driver.findElement(By.id("out")).getText();
    }

    @Test(groups = {"added", "offline"})
    public void hover() {
        driver.get(TestPages.MOUSE);
        new Actions(driver).moveToElement(driver.findElement(By.id("hover"))).perform();
        Assert.assertEquals(out(), "hover");
    }

    @Test(groups = {"added", "offline"})
    public void doubleClick() {
        driver.get(TestPages.MOUSE);
        new Actions(driver).doubleClick(driver.findElement(By.id("dbl"))).perform();
        Assert.assertEquals(out(), "double");
    }

    @Test(groups = {"added", "offline"})
    public void rightClick() {
        driver.get(TestPages.MOUSE);
        new Actions(driver).contextClick(driver.findElement(By.id("ctx"))).perform();
        Assert.assertEquals(out(), "context");
    }

    @Test(groups = {"added", "offline"})
    public void clickAndHoldThenRelease() {
        driver.get(TestPages.MOUSE);
        WebElement press = driver.findElement(By.id("press"));
        Actions actions = new Actions(driver);

        actions.clickAndHold(press).perform();
        Assert.assertEquals(out(), "down");
        actions.release().perform();
        Assert.assertEquals(out(), "up");
    }

    @Test(groups = {"added", "offline"})
    public void dragWithClickHoldMoveRelease() {
        driver.get(TestPages.MOUSE);
        WebElement drag = driver.findElement(By.id("drag"));
        Point before = drag.getLocation();

        new Actions(driver)
                .clickAndHold(drag)
                .moveByOffset(100, 40)      // relative to the current mouse position
                .release()
                .perform();

        Point after = drag.getLocation();
        Assert.assertTrue(Math.abs(after.getX() - before.getX() - 100) <= 3, "dx = " + (after.getX() - before.getX()));
        Assert.assertTrue(Math.abs(after.getY() - before.getY() - 40) <= 3, "dy = " + (after.getY() - before.getY()));
    }

    @Test(groups = {"added", "offline"})
    public void dragAndDropByOffset() {
        driver.get(TestPages.MOUSE);
        WebElement drag = driver.findElement(By.id("drag"));
        Point before = drag.getLocation();

        new Actions(driver).dragAndDropBy(drag, 60, 0).perform();

        Assert.assertTrue(Math.abs(drag.getLocation().getX() - before.getX() - 60) <= 3);
    }

    @Test(groups = {"added", "offline"})
    public void scrollWithActions() {
        driver.get(TestPages.MOUSE);
        WebElement bottom = driver.findElement(By.id("bottom"));

        new Actions(driver).scrollToElement(bottom).perform();          // Selenium 4.2+
        Number y = (Number) ((JavascriptExecutor) driver).executeScript("return window.pageYOffset;");
        Assert.assertTrue(y.longValue() > 0, "page scrolled down");

        new Actions(driver).scrollByAmount(0, -5000).perform();         // scroll back up
        Number top = (Number) ((JavascriptExecutor) driver).executeScript("return window.pageYOffset;");
        Assert.assertEquals(top.longValue(), 0L);
    }
}
