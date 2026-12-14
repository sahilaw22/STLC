package com.revision.video;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * VIDEO TOPIC 1 - Launch a browser (first script).
 * Commands: get(), getTitle(), quit().
 */
public class T01_LaunchBrowserTest {

    @Test(groups = {"video", "internet"})
    public void launchBrowser() {
        // Video (Selenium 3 style): point Java at the driver binary manually
        //   System.setProperty("webdriver.chrome.driver", "./drivers/chromedriver.exe");
        // Selenium 4.6+: Selenium Manager downloads the right driver automatically -> not needed.
        WebDriver driver = new ChromeDriver();
        try {
            driver.get("https://www.lambdatest.com/");
            String title = driver.getTitle();
            System.out.println(title);
            Assert.assertTrue(title.toLowerCase().contains("lambdatest"), "Unexpected title: " + title);
        } finally {
            driver.quit(); // quit() closes ALL windows + ends the session; close() closes only the current window
        }
    }
}
