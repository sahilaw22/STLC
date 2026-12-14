package com.revision.added;

import java.util.logging.Level;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import com.revision.utils.TestPages;

/** ADDED TOPIC 21 - Read browser console logs (Chromium drivers). Useful to catch JS errors during a test. */
public class A21_BrowserConsoleLogsTest {

    private WebDriver driver;

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) driver.quit();
    }

    @Test(groups = {"added", "offline"})
    public void captureConsoleErrors() {
        LoggingPreferences prefs = new LoggingPreferences();
        prefs.enable(LogType.BROWSER, Level.ALL);

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        if (Boolean.getBoolean("ci")) options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        options.setCapability("goog:loggingPrefs", prefs);

        driver = new ChromeDriver(options);
        driver.get(TestPages.dataUrl("<html><body><script>console.error('boom from page');</script></body></html>"));

        LogEntries logs = driver.manage().logs().get(LogType.BROWSER);
        boolean found = logs.getAll().stream().anyMatch(e -> e.getMessage().contains("boom from page"));
        Assert.assertTrue(found, "console error should be captured");
    }
}
