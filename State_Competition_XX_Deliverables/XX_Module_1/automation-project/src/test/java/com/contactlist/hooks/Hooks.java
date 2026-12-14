package com.contactlist.hooks;

import com.contactlist.context.TestContext;
import com.contactlist.driver.DriverManager;
import com.contactlist.utils.ScreenshotUtils;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Cucumber lifecycle hooks initializing thread-scoped scenario context and WebDriver
 * before each scenario and guaranteeing screenshot capture and browser cleanup afterward.
 */
public class Hooks {

    private static final Logger LOG = LogManager.getLogger(Hooks.class);

    @Before(order = 0)
    public void setUpScenario(Scenario scenario) {
        TestContext.init(scenario);
        DriverManager.initDriver();
        LOG.info("Started scenario '{}' [tags={}] on browser={} thread={}",
                scenario.getName(),
                scenario.getSourceTagNames(),
                DriverManager.getBrowserName(),
                Thread.currentThread().getName());
    }

    @After(order = 0)
    public void tearDownScenario(Scenario scenario) {
        try {
            String prefix = scenario.isFailed() ? "FAILED_" : "PASSED_";
            ScreenshotUtils.capture(prefix + scenario.getName());
            LOG.info("Finished scenario '{}' with status={} on browser={}",
                    scenario.getName(),
                    scenario.getStatus(),
                    DriverManager.getBrowserName());
        } finally {
            DriverManager.quitDriver();
            TestContext.clear();
        }
    }
}
