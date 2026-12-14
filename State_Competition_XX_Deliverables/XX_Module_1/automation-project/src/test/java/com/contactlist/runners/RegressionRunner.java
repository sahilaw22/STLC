package com.contactlist.runners;

import io.cucumber.testng.CucumberOptions;

/**
 * TestNG runner executing all {@code @Regression} scenarios with dedicated Chrome Regression reports.
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.contactlist.steps", "com.contactlist.hooks"},
        tags = "@Regression",
        plugin = {
                "pretty",
                "html:../reports/regression-chrome/cucumber-report.html",
                "json:../reports/regression-chrome/cucumber.json",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
        },
        monochrome = true
)
public class RegressionRunner extends BaseCucumberRunner {
}
