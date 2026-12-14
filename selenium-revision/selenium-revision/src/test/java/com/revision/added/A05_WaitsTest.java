package com.revision.added;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.TestPages;

/**
 * ADDED TOPIC 5 - Synchronisation (the #1 cause of flaky tests).
 *
 * 1. Implicit wait  - global, applies to findElement only.
 * 2. Explicit wait  - WebDriverWait + ExpectedConditions, per condition (preferred).
 * 3. Fluent wait    - explicit wait with custom polling + ignored exceptions.
 * Don't mix implicit and explicit waits (timeouts add up unpredictably). Never use Thread.sleep.
 */
public class A05_WaitsTest extends BaseTest {

    @Test(groups = {"added", "offline"})
    public void implicitWait() {
        driver.get(TestPages.DELAYED);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));

        driver.findElement(By.id("add")).click();                       // element appears after 2 s
        WebElement late = driver.findElement(By.id("late"));            // retries for up to 5 s
        Assert.assertEquals(late.getText(), "Added late");

        driver.manage().timeouts().implicitlyWait(Duration.ZERO);       // switch it back off
    }

    @Test(groups = {"added", "offline"})
    public void explicitWaitVisibility() {
        driver.get(TestPages.DELAYED);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.findElement(By.id("show")).click();
        WebElement finish = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("finish")));
        Assert.assertEquals(finish.getText(), "Hello World!");
    }

    @Test(groups = {"added", "offline"})
    public void explicitWaitOtherConditions() {
        driver.get(TestPages.DELAYED);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // element disappears
        driver.findElement(By.id("remove")).click();
        Assert.assertTrue(wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("temp"))));

        // text changes
        driver.findElement(By.id("change")).click();
        Assert.assertTrue(wait.until(ExpectedConditions.textToBe(By.id("status"), "Done")));

        // element becomes enabled/clickable
        driver.findElement(By.id("enable")).click();
        WebElement field = wait.until(ExpectedConditions.elementToBeClickable(By.id("field")));
        field.sendKeys("typed");
        Assert.assertEquals(field.getDomProperty("value"), "typed");

        // title / url conditions exist too
        Assert.assertTrue(wait.until(ExpectedConditions.titleContains("Delayed")));
    }

    @Test(groups = {"added", "offline"})
    public void fluentWait() {
        driver.get(TestPages.DELAYED);
        driver.findElement(By.id("add")).click();

        FluentWait<org.openqa.selenium.WebDriver> wait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(10))
                .pollingEvery(Duration.ofMillis(500))
                .ignoring(NoSuchElementException.class)
                .withMessage("element #late never appeared");

        WebElement late = wait.until(d -> d.findElement(By.id("late")));
        Assert.assertEquals(late.getText(), "Added late");
    }

    @Test(groups = {"added", "offline"})
    public void customCondition() {
        driver.get(TestPages.DELAYED);
        driver.findElement(By.id("change")).click();
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(d -> d.findElement(By.id("status")).getText().equals("Done"));
    }

    @Test(groups = {"added", "offline"}, expectedExceptions = TimeoutException.class)
    public void waitTimesOut() {
        driver.get(TestPages.DELAYED);
        new WebDriverWait(driver, Duration.ofSeconds(1))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("never-there")));
    }

    /** StaleElementReferenceException: the element was replaced in the DOM; re-find it. */
    @Test(groups = {"added", "offline"})
    public void staleElement() {
        driver.get(TestPages.DELAYED);
        WebElement old = driver.findElement(By.id("item"));
        Assert.assertEquals(old.getText(), "v1");

        driver.findElement(By.id("rerender")).click();                  // DOM node is replaced
        Assert.assertThrows(StaleElementReferenceException.class, old::getText);

        WebElement fresh = driver.findElement(By.id("item"));           // fix 1: find it again
        Assert.assertEquals(fresh.getText(), "v2");

        // fix 2: ExpectedConditions.refreshed(...) retries when a stale reference is hit
        WebElement viaWait = new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.refreshed(ExpectedConditions.visibilityOfElementLocated(By.id("item"))));
        Assert.assertEquals(viaWait.getText(), "v2");
    }
}
