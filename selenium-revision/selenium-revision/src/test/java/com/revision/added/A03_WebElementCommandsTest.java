package com.revision.added;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.TestPages;

/**
 * ADDED TOPIC 3 - WebElement commands:
 * sendKeys, clear, click, submit, getText, getAttribute/getDomAttribute/getDomProperty,
 * getCssValue, getTagName, getRect/getSize/getLocation, isDisplayed/isEnabled/isSelected.
 */
public class A03_WebElementCommandsTest extends BaseTest {

    @Test(groups = {"added", "offline"})
    public void typeClearAndRead() {
        driver.get(TestPages.FORM);
        WebElement name = driver.findElement(By.id("name"));

        Assert.assertEquals(name.getTagName(), "input");
        Assert.assertEquals(name.getDomAttribute("placeholder"), "Your name");  // value written in the HTML
        name.sendKeys("Sahil");
        Assert.assertEquals(name.getDomProperty("value"), "Sahil");             // live value typed by the user
        name.clear();
        Assert.assertEquals(name.getDomProperty("value"), "");

        Assert.assertEquals(driver.findElement(By.id("heading")).getText(), "Practice Form");
    }

    @Test(groups = {"added", "offline"})
    public void cssAndSizeCommands() {
        driver.get(TestPages.FORM);
        WebElement styled = driver.findElement(By.id("styled"));

        Assert.assertEquals(styled.getCssValue("color"), "rgba(255, 0, 0, 1)");
        Assert.assertEquals(styled.getCssValue("font-size"), "20px");

        Rectangle rect = styled.getRect();                  // x, y, width, height in one call
        Assert.assertTrue(rect.getWidth() > 0 && rect.getHeight() > 0);
        Assert.assertTrue(styled.getSize().getHeight() > 0);
        Assert.assertTrue(styled.getLocation().getY() > 0);
    }

    @Test(groups = {"added", "offline"})
    public void stateChecks() {
        driver.get(TestPages.FORM);
        Assert.assertTrue(driver.findElement(By.id("heading")).isDisplayed());
        Assert.assertFalse(driver.findElement(By.id("hidden")).isDisplayed());
        Assert.assertEquals(driver.findElement(By.id("hidden")).getText(), "", "getText() of a hidden element is empty");
        Assert.assertFalse(driver.findElement(By.id("disabled")).isEnabled());
        Assert.assertTrue(driver.findElement(By.id("agree")).isSelected());
    }

    @Test(groups = {"added", "offline"})
    public void submitForm() {
        driver.get(TestPages.FORM);
        driver.findElement(By.id("name")).sendKeys("Sahil");
        driver.findElement(By.id("send")).click();
        Assert.assertEquals(driver.findElement(By.id("out")).getText(), "submitted:Sahil");
    }

    @Test(groups = {"added", "offline"})
    public void findElementVsFindElements() {
        driver.get(TestPages.FORM);
        List<WebElement> none = driver.findElements(By.id("nope"));
        Assert.assertTrue(none.isEmpty());                  // findElements never throws

        Assert.assertThrows(NoSuchElementException.class, () -> driver.findElement(By.id("nope")));
    }
}
