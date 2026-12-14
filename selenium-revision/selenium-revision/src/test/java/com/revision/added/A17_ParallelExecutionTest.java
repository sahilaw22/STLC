package com.revision.added;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.revision.base.DriverFactory;
import com.revision.utils.TestPages;

/**
 * ADDED TOPIC 17 - Parallel execution.
 * One shared WebDriver field is NOT thread safe. The fix is a ThreadLocal<WebDriver>:
 * every thread gets its own browser. Run:  mvn test -Dsuite=testng-suites/parallel.xml
 * (suite uses parallel="methods" thread-count="3"; add -Dheadless=true on a server.)
 */
public class A17_ParallelExecutionTest {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        DRIVER.set(DriverFactory.create(System.getProperty("browser", "chrome"), headless, "parallel"));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (DRIVER.get() != null) {
            DRIVER.get().quit();
            DRIVER.remove();
        }
    }

    private void typeThreadNameAndVerify() {
        WebDriver driver = DRIVER.get();
        String marker = "thread-" + Thread.currentThread().getId();
        driver.get(TestPages.FORM);
        driver.findElement(By.id("name")).sendKeys(marker);
        System.out.println(Thread.currentThread().getName() + " typed " + marker);
        // if drivers were shared, another thread's text would end up in this field
        Assert.assertEquals(driver.findElement(By.id("name")).getDomProperty("value"), marker);
    }

    @Test(groups = {"added", "offline", "parallel"})
    public void browserOne() {
        typeThreadNameAndVerify();
    }

    @Test(groups = {"added", "offline", "parallel"})
    public void browserTwo() {
        typeThreadNameAndVerify();
    }

    @Test(groups = {"added", "offline", "parallel"})
    public void browserThree() {
        typeThreadNameAndVerify();
    }
}
