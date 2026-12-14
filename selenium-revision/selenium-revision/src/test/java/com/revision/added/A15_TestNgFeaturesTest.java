package com.revision.added;

import java.util.ArrayList;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

/**
 * ADDED TOPIC 15 - TestNG features you need for Selenium frameworks. No browser involved.
 *
 * Annotation order: @BeforeSuite > @BeforeTest > @BeforeClass > @BeforeMethod > @Test
 *                   > @AfterMethod > @AfterClass > @AfterTest > @AfterSuite
 */
public class A15_TestNgFeaturesTest {

    private final List<String> log = new ArrayList<>();

    @BeforeClass(alwaysRun = true)
    public void beforeClass() {
        log.add("beforeClass");
    }

    @BeforeMethod(alwaysRun = true)
    public void beforeMethod() {
        log.add("beforeMethod");
    }

    @AfterMethod(alwaysRun = true)
    public void afterMethod() {
        log.add("afterMethod");
    }

    @AfterClass(alwaysRun = true)
    public void afterClass() {
        System.out.println("Execution log: " + log);
    }

    // priority: lower number runs first (default 0)
    @Test(priority = 1, groups = {"added", "offline", "smoke"}, description = "runs first")
    public void first() {
        Assert.assertTrue(true);
    }

    @Test(priority = 2, groups = {"added", "offline", "regression"})
    public void second() {
        Assert.assertEquals(1 + 1, 2);
    }

    // dependsOnMethods: skipped automatically if 'first' fails
    @Test(dependsOnMethods = "first", groups = {"added", "offline"})
    public void runsOnlyAfterFirstPasses() {
        Assert.assertTrue(log.contains("beforeMethod"));
    }

    // expected exception
    @Test(expectedExceptions = ArithmeticException.class, groups = {"added", "offline"})
    public void divisionByZero() {
        int x = 1 / (log.size() - log.size());
    }

    // run the same test N times
    @Test(invocationCount = 3, groups = {"added", "offline"})
    public void repeated() {
        Assert.assertNotNull(log);
    }

    // fail the test if it takes longer than 2 seconds
    @Test(timeOut = 2000, groups = {"added", "offline"})
    public void mustBeFast() throws InterruptedException {
        Thread.sleep(50);
    }

    // disabled test
    @Test(enabled = false)
    public void notRunning() {
        Assert.fail("never executed");
    }

    // HardAssert stops at the first failure, SoftAssert collects them all and reports at assertAll()
    @Test(groups = {"added", "offline"})
    public void softAssertCollectsAllChecks() {
        SoftAssert soft = new SoftAssert();
        soft.assertEquals(2 * 2, 4, "multiplication");
        soft.assertTrue("selenium".startsWith("sel"), "prefix");
        soft.assertNotNull(log, "log");
        soft.assertAll();                       // MUST be called or nothing is reported
    }

    @DataProvider(name = "squares")
    public Object[][] squares() {
        return new Object[][] {{2, 4}, {3, 9}, {10, 100}};
    }

    @Test(dataProvider = "squares", groups = {"added", "offline"})
    public void square(int input, int expected) {
        Assert.assertEquals(input * input, expected);
    }
}
