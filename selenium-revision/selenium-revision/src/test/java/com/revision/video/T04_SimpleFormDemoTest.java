package com.revision.video;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.Sites;

/**
 * VIDEO TOPIC 4 - Interacting with inputs: sendKeys, click, getText, getAttribute.
 * Site from the video (LambdaTest Selenium Playground). If the playground layout changed,
 * adjust the locators - the Selenium commands stay the same.
 */
public class T04_SimpleFormDemoTest extends BaseTest {

    @Test(groups = {"video", "internet"})
    public void addTwoNumbers() {
        driver.get(Sites.LAMBDATEST_PLAYGROUND + "/simple-form-demo");
        System.out.println(driver.getTitle());

        WebElement aInput = driver.findElement(By.id("sum1"));
        String placeholder = aInput.getAttribute("placeholder");       // video: getAttribute("placeholder")
        System.out.println("Placeholder value: " + placeholder);

        aInput.sendKeys("10");
        driver.findElement(By.id("sum2")).sendKeys("15");
        driver.findElement(By.xpath("//button[text()='Get values']")).click();

        String result = driver.findElement(By.id("addmessage")).getText();
        System.out.println("Result: " + result);
        Assert.assertEquals(result, "25");
    }
}
