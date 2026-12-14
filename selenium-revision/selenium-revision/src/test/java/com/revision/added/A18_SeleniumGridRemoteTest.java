package com.revision.added;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import com.revision.base.DriverFactory;
import com.revision.utils.TestPages;

/**
 * ADDED TOPIC 18 - Selenium Grid (RemoteWebDriver against your own hub).
 *
 *   docker compose -f docker-compose-grid.yml up -d       # hub + chrome + firefox + edge nodes
 *   open http://localhost:4444                             # grid UI
 *   mvn test -Dtest=A18_SeleniumGridRemoteTest -Dexecution=grid -DgridUrl=http://localhost:4444 -Dsuite=testng-suites/all-topics.xml
 *
 * Without -Dexecution=grid the test is skipped.
 * Grid 4 pieces: Router, Distributor, Session Map, Session Queue, Event Bus, Nodes.
 */
public class A18_SeleniumGridRemoteTest {

    @Test(groups = {"added", "grid"})
    public void runsOnTheGrid() {
        if (!"grid".equalsIgnoreCase(System.getProperty("execution"))) {
            throw new SkipException("Start the grid and pass -Dexecution=grid to run this test");
        }
        WebDriver driver = DriverFactory.create(System.getProperty("browser", "chrome"), false, "grid");
        try {
            Assert.assertTrue(driver instanceof RemoteWebDriver);
            driver.get(TestPages.FORM);
            Assert.assertEquals(driver.findElement(By.id("heading")).getText(), "Practice Form");
        } finally {
            driver.quit();
        }
    }
}
