package com.revision.utils;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/** Re-runs a failed test up to MAX_RETRY times. Use: @Test(retryAnalyzer = RetryAnalyzer.class) */
public class RetryAnalyzer implements IRetryAnalyzer {
    private static final int MAX_RETRY = 2;
    private int attempt = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (attempt < MAX_RETRY) {
            attempt++;
            System.out.println("[RETRY " + attempt + "/" + MAX_RETRY + "] " + result.getName());
            return true;
        }
        return false;
    }
}
