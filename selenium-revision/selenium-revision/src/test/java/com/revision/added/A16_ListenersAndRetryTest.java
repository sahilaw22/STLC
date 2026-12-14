package com.revision.added;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.RetryAnalyzer;
import com.revision.utils.TestPages;

/**
 * ADDED TOPIC 16 - Listeners + retry.
 * - TestListener (ITestListener): prints progress and saves target/screenshots/*.png on failure.
 *   It is attached once, through @Listeners on BaseTest (or <listeners> in a suite xml).
 * - RetryAnalyzer (IRetryAnalyzer): re-runs a failed test (use sparingly: it can hide real flakiness).
 */
public class A16_ListenersAndRetryTest extends BaseTest {

    private static int flakyCounter = 0;

    /** Fails on the first run and passes on the retry. */
    @Test(retryAnalyzer = RetryAnalyzer.class, groups = {"added", "offline"})
    public void flakyTestPassesOnRetry() {
        driver.get(TestPages.FORM);
        flakyCounter++;
        Assert.assertTrue(flakyCounter >= 2, "attempt " + flakyCounter + " fails on purpose");
    }

    /**
     * Intentional failure to SEE the screenshot listener work. Excluded from every suite:
     * run it with  mvn test -Dsuite=testng-suites/failure-demo.xml
     */
    @Test(groups = "intentional-fail")
    public void failingTestTakesScreenshot() {
        driver.get(TestPages.FORM);
        Assert.assertEquals(driver.getTitle(), "this title is wrong on purpose");
    }
}
