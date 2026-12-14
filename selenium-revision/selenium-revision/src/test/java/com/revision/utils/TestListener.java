package com.revision.utils;

import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.revision.base.DriverHolder;

/** Prints progress and saves a screenshot when a browser test fails. */
public class TestListener implements ITestListener {

    @Override
    public void onTestStart(ITestResult r) {
        System.out.println("[START ] " + name(r));
    }

    @Override
    public void onTestSuccess(ITestResult r) {
        System.out.println("[PASS  ] " + name(r));
    }

    @Override
    public void onTestFailure(ITestResult r) {
        System.out.println("[FAIL  ] " + name(r) + " -> " + r.getThrowable());
        WebDriver driver = DriverHolder.get();
        if (driver != null) {
            try {
                System.out.println("[SHOT  ] " + ScreenshotUtil.save(driver, r.getName()));
            } catch (Exception e) {
                System.out.println("[SHOT  ] could not capture: " + e.getMessage());
            }
        }
    }

    @Override
    public void onTestSkipped(ITestResult r) {
        System.out.println("[SKIP  ] " + name(r));
    }

    private static String name(ITestResult r) {
        return r.getTestClass().getRealClass().getSimpleName() + "." + r.getName();
    }
}
