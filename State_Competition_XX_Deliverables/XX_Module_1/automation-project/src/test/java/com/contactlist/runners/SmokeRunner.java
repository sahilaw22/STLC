package com.contactlist.runners;

import io.cucumber.testng.CucumberOptions;

/**
 * TestNG runner executing all {@code @Smoke} scenarios with dedicated Chrome Smoke reports.
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.contactlist.steps", "com.contactlist.hooks"},
        tags = "@Smoke",
        plugin = {
                "pretty",
                "html:../reports/smoke-chrome/cucumber-report.html",
                "json:../reports/smoke-chrome/cucumber.json",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
        },
        monochrome = true
)
public class SmokeRunner extends BaseCucumberRunner {
}
