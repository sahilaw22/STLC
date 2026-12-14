package com.revision.added;

import java.time.Duration;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import com.revision.utils.TestPages;

/**
 * ADDED TOPIC 1 - Browser options, headless mode, window commands, timeouts, capabilities.
 * No internet needed (uses a data: page).
 */
public class A01_BrowserOptionsAndWindowTest {

    private WebDriver driver;

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) driver.quit();
    }

    @Test(groups = {"added", "offline"})
    public void headlessChromeWithOptions() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1366,768", "--disable-notifications", "--incognito");
        options.setAcceptInsecureCerts(true);                  // ignore SSL certificate errors
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);   // NORMAL (default) | EAGER | NONE
        if (Boolean.getBoolean("ci")) options.addArguments("--no-sandbox", "--disable-dev-shm-usage");

        driver = new ChromeDriver(options);                    // Selenium Manager fetches chromedriver
        driver.get(TestPages.FORM);
        Assert.assertEquals(driver.getTitle(), "Practice Form");
    }

    @Test(groups = {"added", "offline"})
    public void windowAndTimeoutCommands() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        if (Boolean.getBoolean("ci")) options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        driver = new ChromeDriver(options);

        driver.manage().window().setSize(new Dimension(900, 700));
        driver.manage().window().setPosition(new Point(0, 0));
        Dimension size = driver.manage().window().getSize();
        Assert.assertTrue(Math.abs(size.getWidth() - 900) < 60, "width is " + size.getWidth());

        driver.manage().window().maximize();       // also: minimize(), fullscreen()

        // Timeouts (all Duration based in Selenium 4)
        driver.manage().timeouts()
                .implicitlyWait(Duration.ofSeconds(5))      // wait applied to every findElement
                .pageLoadTimeout(Duration.ofSeconds(30))    // max time for page load
                .scriptTimeout(Duration.ofSeconds(10));     // max time for executeAsyncScript

        Assert.assertEquals(driver.manage().timeouts().getImplicitWaitTimeout(), Duration.ofSeconds(5));

        // What am I running on?
        var caps = ((RemoteWebDriver) driver).getCapabilities();
        System.out.println(caps.getBrowserName() + " " + caps.getBrowserVersion() + " on " + caps.getPlatformName());
        Assert.assertEquals(caps.getBrowserName(), "chrome");
    }

    /** Options objects for the other browsers (built only - nothing is launched). */
    @Test(groups = {"added", "offline"})
    public void optionsForOtherBrowsers() {
        FirefoxOptions firefox = new FirefoxOptions();
        firefox.addArguments("-headless");
        firefox.addPreference("intl.accept_languages", "en-US");
        Assert.assertEquals(firefox.getBrowserName(), "firefox");

        EdgeOptions edge = new EdgeOptions();
        edge.addArguments("--headless=new", "--inprivate");
        Assert.assertEquals(edge.getBrowserName(), "MicrosoftEdge");
    }
}
