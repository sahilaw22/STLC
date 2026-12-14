package com.revision.video;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * VIDEO TOPIC 3 - RemoteWebDriver + capabilities (running on the LambdaTest cloud grid).
 *
 * Video (Selenium 3 style):
 *   DesiredCapabilities capabilities = new DesiredCapabilities();
 *   capabilities.setCapability("build", "First run");
 *   capabilities.setCapability("name", "Interact with input");
 *   capabilities.setCapability("platform", "Windows 11");
 *   capabilities.setCapability("browserName", "Chrome");
 *   capabilities.setCapability("version", "97.0");
 *   driver = new RemoteWebDriver(new URL("https://USER:KEY@hub.lambdatest.com/wd/hub"), capabilities);
 *
 * Selenium 4 (below): W3C options object + vendor block "LT:Options".
 * NEVER hard-code the username/access key (the video shows them on screen) - use env vars.
 *
 * Needs: LT_USERNAME and LT_ACCESS_KEY. Without them the class is skipped.
 * (Video used @BeforeTest/@AfterTest; @BeforeClass is safer: a skip there only affects this class.)
 */
public class T03_RemoteWebDriverCapabilitiesTest {

    private RemoteWebDriver driver;

    @BeforeClass
    public void setUp() throws MalformedURLException {
        String user = System.getenv("LT_USERNAME");
        String key = System.getenv("LT_ACCESS_KEY");
        if (user == null || key == null) {
            throw new SkipException("Set LT_USERNAME and LT_ACCESS_KEY to run on LambdaTest");
        }

        ChromeOptions browserOptions = new ChromeOptions();
        browserOptions.setPlatformName("Windows 11");
        browserOptions.setBrowserVersion("latest");

        Map<String, Object> ltOptions = new HashMap<>();
        ltOptions.put("build", "First run");
        ltOptions.put("name", "Interact with input");
        ltOptions.put("w3c", true);
        ltOptions.put("plugin", "java-testNG");
        ltOptions.put("console", "true");   // capture browser console logs
        ltOptions.put("network", true);     // capture network logs
        ltOptions.put("visual", true);      // step screenshots / video
        browserOptions.setCapability("LT:Options", ltOptions);

        URL hub = URI.create("https://" + user + ":" + key + "@hub.lambdatest.com/wd/hub").toURL();
        driver = new RemoteWebDriver(hub, browserOptions);
    }

    @Test(groups = {"video", "cloud"})
    public void myTest() {
        driver.get("https://www.lambdatest.com/");
        String title = driver.getTitle();
        System.out.println("Cloud title: " + title);
        Assert.assertTrue(title.toLowerCase().contains("lambdatest"));
        Assert.assertFalse(driver.findElements(By.tagName("body")).isEmpty());
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) driver.quit();
    }
}
