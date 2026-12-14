package com.revision.added;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.Platform;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.TestPages;

/** ADDED TOPIC 7 - Keyboard events: Keys enum, key combinations (chord), Actions keyDown/keyUp. */
public class A07_KeyboardEventsTest extends BaseTest {

    private String lastKey() {
        return driver.findElement(By.id("key")).getText();
    }

    @Test(groups = {"added", "offline"})
    public void specialKeys() {
        driver.get(TestPages.KEYBOARD);
        WebElement input = driver.findElement(By.id("t"));

        input.sendKeys(Keys.ENTER);
        Assert.assertEquals(lastKey(), "Enter");
        input.sendKeys(Keys.ARROW_DOWN);
        Assert.assertEquals(lastKey(), "ArrowDown");
        input.sendKeys(Keys.ESCAPE);
        Assert.assertEquals(lastKey(), "Escape");
        input.sendKeys(Keys.TAB);                       // moves focus away
        Assert.assertEquals(lastKey(), "Tab");
    }

    @Test(groups = {"added", "offline"})
    public void backspaceAndSelectAll() {
        driver.get(TestPages.KEYBOARD);
        WebElement input = driver.findElement(By.id("t"));
        Keys modifier = Platform.getCurrent().is(Platform.MAC) ? Keys.COMMAND : Keys.CONTROL;

        input.sendKeys("hello");
        input.sendKeys(Keys.BACK_SPACE);
        Assert.assertEquals(input.getDomProperty("value"), "hell");

        input.sendKeys(Keys.chord(modifier, "a"), "new");     // Ctrl/Cmd + A, then type over the selection
        Assert.assertEquals(input.getDomProperty("value"), "new");
    }

    @Test(groups = {"added", "offline"})
    public void shiftWithChordAndActions() {
        driver.get(TestPages.KEYBOARD);
        WebElement input = driver.findElement(By.id("t"));

        input.sendKeys(Keys.chord(Keys.SHIFT, "abc"));         // hold SHIFT while typing
        Assert.assertEquals(input.getDomProperty("value"), "ABC");

        input.clear();
        new Actions(driver)
                .click(input)
                .keyDown(Keys.SHIFT)
                .sendKeys("xyz")
                .keyUp(Keys.SHIFT)
                .sendKeys("xyz")
                .perform();
        Assert.assertEquals(input.getDomProperty("value"), "XYZxyz");
    }
}
