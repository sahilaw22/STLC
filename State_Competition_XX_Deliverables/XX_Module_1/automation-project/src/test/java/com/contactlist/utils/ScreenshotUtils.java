package com.contactlist.utils;

import com.contactlist.config.ConfigReader;
import com.contactlist.context.TestContext;
import com.contactlist.driver.DriverManager;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Captures PNG evidence screenshots to disk and embeds them into Cucumber and Extent reports.
 */
public final class ScreenshotUtils {

    private static final Logger LOG = LogManager.getLogger(ScreenshotUtils.class);
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtils() {
    }

    /**
     * Captures a screenshot for a passing checkpoint or failure state, writes it under
     * the configured screenshot directory, and attaches it to the active {@link Scenario}.
     *
     * @param label descriptive checkpoint label
     * @return absolute path to the saved PNG file, or {@code null} if driver is unavailable
     */
    public static Path capture(String label) {
        WebDriver driver;
        try {
            driver = DriverManager.getDriver();
        } catch (FrameworkException e) {
            LOG.warn("Skipping screenshot '{}' because no active WebDriver exists", label);
            return null;
        }

        try {
            byte[] pngBytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            String sanitized = sanitize(label);
            String browser = DriverManager.getBrowserName();
            String fileName = String.format("%s_%s_%s.png",
                    TS_FORMAT.format(LocalDateTime.now()),
                    browser,
                    sanitized);

            Path targetDir = Paths.get(ConfigReader.getScreenshotDir());
            Files.createDirectories(targetDir);
            Path outputPath = targetDir.resolve(fileName);
            Files.write(outputPath, pngBytes);
            LOG.info("Saved screenshot: {}", outputPath.toAbsolutePath());

            Scenario scenario = safeGetScenario();
            if (scenario != null) {
                scenario.attach(pngBytes, "image/png", label + " (" + browser + ")");
            }
            return outputPath;
        } catch (IOException e) {
            throw new FrameworkException("Failed writing screenshot for checkpoint: " + label, e);
        } catch (Exception e) {
            throw new FrameworkException("Failed capturing WebDriver screenshot for checkpoint: " + label, e);
        }
    }

    private static Scenario safeGetScenario() {
        try {
            return TestContext.get().getScenario();
        } catch (IllegalStateException e) {
            return null;
        }
    }

    private static String sanitize(String raw) {
        if (raw == null || raw.isBlank()) {
            return "checkpoint";
        }
        String cleaned = raw.replaceAll("[^a-zA-Z0-9_-]+", "_");
        return cleaned.length() > 60 ? cleaned.substring(0, 60) : cleaned;
    }
}
