package com.contactlist.runners;

import io.cucumber.testng.CucumberOptions;

/**
 * TestNG runner supporting tag-filtered scenario group execution (for example
 * {@code -Dcucumber.filter.tags="@Smoke and @AccountSetup"}) and multi-browser suites.
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.contactlist.steps", "com.contactlist.hooks"},
        tags = "@Smoke and @AccountSetup",
        plugin = {
                "pretty",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
        },
        monochrome = true
)
public class GroupRunner extends BaseCucumberRunner {
}
