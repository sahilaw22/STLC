package com.revision.video;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.Sites;

/**
 * VIDEO TOPIC 6 - JavaScript alerts: simple alert, confirm box, prompt box.
 * driver.switchTo().alert() -> getText(), accept(), dismiss(), sendKeys().
 */
public class T06_AlertsTest extends BaseTest {

    /** Same flow as the video (LambdaTest playground). */
    @Test(groups = {"video", "internet"})
    public void handleAlertFromVideo() {
        driver.get(Sites.LAMBDATEST_PLAYGROUND + "/javascript-alert-box-demo");

        // 1) simple alert -> accept
        driver.findElement(By.xpath("//div[text()='Java Script Alert Box']/following-sibling::button")).click();
        Alert alert = driver.switchTo().alert();
        System.out.println(alert.getText());
        alert.accept();

        // 2) confirm box -> dismiss (Cancel)
        driver.findElement(By.xpath("(//button[text()='Click Me'])[2]")).click();
        driver.switchTo().alert().dismiss();

        // 3) prompt box -> type text -> accept
        driver.findElement(By.xpath("(//button[text()='Click Me'])[3]")).click();
        Alert prompt = driver.switchTo().alert();
        prompt.sendKeys("Selenium");
        prompt.accept();
    }

    /** Stable equivalent with assertions on the-internet. */
    @Test(groups = {"internet"})
    public void alertConfirmPrompt() {
        driver.get(Sites.THE_INTERNET + "/javascript_alerts");
        By result = By.id("result");

        driver.findElement(By.cssSelector("button[onclick='jsAlert()']")).click();
        Alert alert = driver.switchTo().alert();
        Assert.assertEquals(alert.getText(), "I am a JS Alert");
        alert.accept();
        Assert.assertEquals(driver.findElement(result).getText(), "You successfully clicked an alert");

        driver.findElement(By.cssSelector("button[onclick='jsConfirm()']")).click();
        driver.switchTo().alert().accept();
        Assert.assertEquals(driver.findElement(result).getText(), "You clicked: Ok");

        driver.findElement(By.cssSelector("button[onclick='jsConfirm()']")).click();
        driver.switchTo().alert().dismiss();
        Assert.assertEquals(driver.findElement(result).getText(), "You clicked: Cancel");

        driver.findElement(By.cssSelector("button[onclick='jsPrompt()']")).click();
        Alert prompt = driver.switchTo().alert();
        prompt.sendKeys("Selenium");
        prompt.accept();
        Assert.assertEquals(driver.findElement(result).getText(), "You entered: Selenium");
    }
}
