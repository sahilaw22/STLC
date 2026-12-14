package com.revision.base;

import java.lang.reflect.Method;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import com.revision.utils.TestListener;

/**
 * "ConfigFile" from the video: every test class extends this, so browser start/stop
 * lives in ONE place. Browser comes from testng.xml <parameter name="browser"/>,
 * else -Dbrowser, else chrome.
 */
@Listeners(TestListener.class)
public abstract class BaseTest {

    protected WebDriver driver;

    @Parameters({"browser"})
    @BeforeMethod(alwaysRun = true)
    public void setUp(@Optional("") String browserParam, Method method) {
        String browser = browserParam.isBlank() ? System.getProperty("browser", "chrome") : browserParam;
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        String testName = getClass().getSimpleName() + "." + method.getName();

        driver = DriverFactory.create(browser, headless, testName);
        DriverHolder.set(driver);
        driver.manage().window().maximize();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
        DriverHolder.remove();
    }
}
