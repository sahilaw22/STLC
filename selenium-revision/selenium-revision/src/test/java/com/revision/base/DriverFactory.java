package com.revision.base;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.SkipException;

/**
 * One place that decides HOW a browser is started.
 *
 * -Dexecution = local (default) | grid | lambdatest
 * -Dbrowser   = chrome (default) | firefox | edge
 * -Dheadless  = true | false (default)
 * -DgridUrl   = http://localhost:4444 (execution=grid)
 * env LT_USERNAME / LT_ACCESS_KEY (execution=lambdatest)
 *
 * Selenium 4.6+ ships "Selenium Manager": it downloads the matching chromedriver /
 * geckodriver / msedgedriver by itself, so System.setProperty("webdriver.chrome.driver", ...)
 * from the video is no longer needed.
 */
public final class DriverFactory {

    public static final Path DOWNLOAD_DIR = Path.of("target", "downloads").toAbsolutePath();

    private DriverFactory() {}

    public static WebDriver create(String browser, boolean headless, String testName) {
        String execution = System.getProperty("execution", "local").toLowerCase();
        switch (execution) {
            case "lambdatest":
                return lambdaTest(browser, testName);
            case "grid":
                return grid(browser, headless);
            default:
                return local(browser, headless);
        }
    }

    // ---------------------------------------------------------------- local
    public static WebDriver local(String browser, boolean headless) {
        MutableCapabilities options = options(browser, headless);
        switch (normalize(browser)) {
            case "firefox":
                return new FirefoxDriver((FirefoxOptions) options);
            case "edge":
                return new EdgeDriver((EdgeOptions) options);
            default:
                return new ChromeDriver((ChromeOptions) options);
        }
    }

    // ----------------------------------------------------------------- grid
    public static WebDriver grid(String browser, boolean headless) {
        try {
            URL url = URI.create(System.getProperty("gridUrl", "http://localhost:4444")).toURL();
            RemoteWebDriver driver = new RemoteWebDriver(url, options(browser, headless));
            driver.setFileDetector(new LocalFileDetector()); // lets sendKeys(path) upload local files
            return driver;
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Bad gridUrl", e);
        }
    }

    // ----------------------------------------------------------- LambdaTest
    /**
     * Video used Selenium-3 style DesiredCapabilities ("build", "name", "platform"...).
     * Selenium 4 is W3C only: standard keys go on the Options object, vendor keys go in "LT:Options".
     */
    public static WebDriver lambdaTest(String browser, String testName) {
        String user = System.getenv("LT_USERNAME");
        String key = System.getenv("LT_ACCESS_KEY");
        if (user == null || key == null) {
            throw new SkipException("Set env vars LT_USERNAME and LT_ACCESS_KEY to run on LambdaTest");
        }
        MutableCapabilities options = options(browser, false);
        options.setCapability("browserName", capabilityBrowserName(browser));
        options.setCapability("browserVersion", System.getProperty("browserVersion", "latest"));

        Map<String, Object> lt = new HashMap<>();
        lt.put("platformName", System.getProperty("platform", "Windows 11"));
        lt.put("build", System.getProperty("build", "Selenium Revision"));
        lt.put("name", testName);
        lt.put("w3c", true);
        lt.put("plugin", "java-testNG");
        lt.put("console", "true");
        lt.put("network", true);
        lt.put("visual", true);
        options.setCapability("LT:Options", lt);

        try {
            URL hub = URI.create("https://" + user + ":" + key + "@hub.lambdatest.com/wd/hub").toURL();
            RemoteWebDriver driver = new RemoteWebDriver(hub, options);
            driver.setFileDetector(new LocalFileDetector());
            return driver;
        } catch (MalformedURLException e) {
            throw new IllegalStateException(e);
        }
    }

    // -------------------------------------------------------------- options
    public static MutableCapabilities options(String browser, boolean headless) {
        boolean ci = Boolean.getBoolean("ci");
        switch (normalize(browser)) {
            case "firefox": {
                FirefoxOptions o = new FirefoxOptions();
                if (headless) o.addArguments("-headless");
                o.addPreference("browser.download.folderList", 2);
                o.addPreference("browser.download.dir", DOWNLOAD_DIR.toString());
                o.addPreference("browser.helperApps.neverAsk.saveToDisk",
                        "application/octet-stream,application/zip,application/pdf,text/plain,text/csv,image/png");
                return o;
            }
            case "edge": {
                EdgeOptions o = new EdgeOptions();
                if (headless) o.addArguments("--headless=new");
                if (ci) o.addArguments("--no-sandbox", "--disable-dev-shm-usage");
                o.addArguments("--window-size=1920,1080", "--disable-notifications");
                o.setExperimentalOption("prefs", downloadPrefs());
                return o;
            }
            default: {
                ChromeOptions o = new ChromeOptions();
                if (headless) o.addArguments("--headless=new");
                if (ci) o.addArguments("--no-sandbox", "--disable-dev-shm-usage");
                o.addArguments("--window-size=1920,1080", "--disable-notifications");
                o.setExperimentalOption("prefs", downloadPrefs());
                return o;
            }
        }
    }

    private static Map<String, Object> downloadPrefs() {
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", DOWNLOAD_DIR.toString());
        prefs.put("download.prompt_for_download", false); // video: disables the "Save as" dialog
        prefs.put("profile.default_content_setting_values.notifications", 2);
        return prefs;
    }

    static String normalize(String browser) {
        String b = browser == null ? "chrome" : browser.trim().toLowerCase();
        if (b.contains("firefox")) return "firefox";
        if (b.contains("edge")) return "edge";
        return "chrome";
    }

    private static String capabilityBrowserName(String browser) {
        switch (normalize(browser)) {
            case "firefox": return "Firefox";
            case "edge": return "MicrosoftEdge";
            default: return "Chrome";
        }
    }
}
