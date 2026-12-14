package com.revision.video;

import java.io.File;
import java.io.IOException;
import java.util.Base64;

import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.io.FileHandler;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.Sites;

/**
 * VIDEO TOPIC 10 - Screenshots.
 * Why: debug failures, compare with a baseline image, evidence for reports.
 * TakesScreenshot.getScreenshotAs(OutputType.FILE | BASE64 | BYTES)
 */
public class T10_ScreenshotsTest extends BaseTest {

    @Test(groups = {"video", "internet"})
    public void viewportScreenshotToFile() throws IOException {
        driver.manage().window().maximize();                      // video: maximize before the shot
        driver.get(Sites.THE_INTERNET + "/login");

        File screenshotAs = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        File dest = new File("./snaps/img1.png");
        FileHandler.copy(screenshotAs, dest);                      // temp file -> project folder
        Assert.assertTrue(dest.exists() && dest.length() > 0);
    }

    @Test(groups = {"internet"})
    public void elementScreenshot() throws IOException {
        driver.get(Sites.THE_INTERNET + "/login");
        WebElement form = driver.findElement(By.id("login"));      // WebElement is also TakesScreenshot
        File shot = form.getScreenshotAs(OutputType.FILE);
        File dest = new File("./snaps/login-form.png");
        FileHandler.copy(shot, dest);
        Assert.assertTrue(dest.length() > 0);
    }

    @Test(groups = {"internet"})
    public void base64AndBytes() {
        driver.get(Sites.THE_INTERNET + "/login");
        TakesScreenshot ts = (TakesScreenshot) driver;
        String base64 = ts.getScreenshotAs(OutputType.BASE64);     // embed in HTML reports
        byte[] bytes = ts.getScreenshotAs(OutputType.BYTES);       // attach to reports
        Assert.assertFalse(base64.isEmpty());
        Assert.assertEquals(Base64.getDecoder().decode(base64).length, bytes.length);
    }

    @Test(groups = {"internet"})
    public void fullPageScreenshotFirefoxOnly() throws IOException {
        if (!(driver instanceof FirefoxDriver)) {
            throw new SkipException("getFullPageScreenshotAs exists on local FirefoxDriver only (run with -Dbrowser=firefox)");
        }
        driver.get(Sites.THE_INTERNET + "/");
        File full = ((FirefoxDriver) driver).getFullPageScreenshotAs(OutputType.FILE);
        FileHandler.copy(full, new File("./snaps/full-page.png"));
        Assert.assertTrue(full.length() > 0);
    }
}
