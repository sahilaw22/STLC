package com.contactlist.runners;

import com.contactlist.config.ConfigReader;
import com.contactlist.driver.DriverManager;
import io.cucumber.testng.AbstractTestNGCucumberTests;
import org.testng.ITestContext;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;

/**
 * Shared TestNG + Cucumber base runner enabling parallel scenario execution and propagating
 * TestNG {@code browser} parameters onto each {@code @DataProvider(parallel = true)} worker thread.
 */
public abstract class BaseCucumberRunner extends AbstractTestNGCucumberTests {

    @BeforeMethod(alwaysRun = true)
    public void bindBrowserForWorkerThread(ITestContext context) {
        String xmlBrowser = context.getCurrentXmlTest() != null
                ? context.getCurrentXmlTest().getParameter("browser")
                : null;
        String sysBrowser = System.getProperty("browser");
        String resolvedBrowser = (xmlBrowser != null && !xmlBrowser.isBlank())
                ? xmlBrowser
                : ((sysBrowser != null && !sysBrowser.isBlank()) ? sysBrowser : ConfigReader.getBrowser());
        DriverManager.setBrowser(resolvedBrowser);
    }

    @AfterMethod(alwaysRun = true)
    public void cleanupWorkerThread() {
        DriverManager.quitDriver();
        DriverManager.clearBrowser();
    }

    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
