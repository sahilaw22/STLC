package com.contactlist.driver;

import com.contactlist.config.ConfigReader;
import com.contactlist.utils.FrameworkException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeDriverService;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Thread-safe WebDriver factory and lifecycle manager backed by {@link ThreadLocal}
 * so parallel TestNG worker threads never share browser instances.
 */
public final class DriverManager {

    private static final Logger LOG = LogManager.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> DRIVER_THREAD_LOCAL = new ThreadLocal<>();
    private static final ThreadLocal<String> BROWSER_THREAD_LOCAL = new ThreadLocal<>();

    private DriverManager() {
    }

    /**
     * Binds the target browser name to the current TestNG worker thread before scenario hooks execute.
     *
     * @param browser browser identifier ({@code chrome}, {@code edge}, or {@code firefox})
     */
    public static void setBrowser(String browser) {
        if (browser != null && !browser.isBlank()) {
            BROWSER_THREAD_LOCAL.set(browser.trim().toLowerCase(Locale.ROOT));
        }
    }

    /**
     * Returns the resolved browser name for the current thread, falling back to {@link ConfigReader}.
     *
     * @return lowercase browser name
     */
    public static String getBrowserName() {
        String threadBrowser = BROWSER_THREAD_LOCAL.get();
        if (threadBrowser != null && !threadBrowser.isBlank()) {
            return threadBrowser;
        }
        return ConfigReader.getBrowser().toLowerCase(Locale.ROOT);
    }

    /**
     * Initializes a WebDriver instance for the current thread if one is not already active.
     */
    public static void initDriver() {
        if (DRIVER_THREAD_LOCAL.get() != null) {
            return;
        }
        String browser = getBrowserName();
        boolean headless = ConfigReader.isHeadless();
        LOG.info("Initializing {} WebDriver (headless={}) on thread {}", browser, headless, Thread.currentThread().getName());

        try {
            WebDriver driver = createDriver(browser, headless);
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getPageLoadTimeoutSeconds()));
            // Keep implicit wait at 0 so explicit WebDriverWait conditions remain predictable.
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            driver.manage().window().setSize(new Dimension(1920, 1080));
            DRIVER_THREAD_LOCAL.set(driver);
        } catch (Exception e) {
            throw new FrameworkException("Unable to initialize WebDriver for browser: " + browser, e);
        }
    }

    private static WebDriver createDriver(String browser, boolean headless) {
        switch (browser) {
            case "chrome":
                ChromeOptions chromeOptions = new ChromeOptions();
                if (headless) {
                    chromeOptions.addArguments("--headless=new");
                }
                chromeOptions.addArguments("--window-size=1920,1080", "--no-sandbox", "--disable-dev-shm-usage");
                return new ChromeDriver(chromeOptions);
            case "edge":
                EdgeOptions edgeOptions = new EdgeOptions();
                if (headless) {
                    edgeOptions.addArguments("--headless=new");
                }
                edgeOptions.addArguments("--window-size=1920,1080", "--no-sandbox", "--disable-dev-shm-usage");
                return createEdgeDriver(edgeOptions);
            case "firefox":
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) {
                    firefoxOptions.addArguments("-headless");
                }
                firefoxOptions.addArguments("--width=1920", "--height=1080");
                return new FirefoxDriver(firefoxOptions);
            default:
                throw new FrameworkException("Unsupported browser parameter: " + browser);
        }
    }

    private static WebDriver createEdgeDriver(EdgeOptions edgeOptions) {
        try {
            return new EdgeDriver(edgeOptions);
        } catch (Exception initialFailure) {
            // Selenium 4.27.0 Selenium Manager queries retired msedgedriver.azureedge.net;
            // fall back to Microsoft's active msedgedriver.microsoft.com host on Windows.
            LOG.warn("Default EdgeDriver resolution failed ({}); trying msedgedriver.microsoft.com fallback",
                    initialFailure.getMessage());
            Path edgeDriverExe = resolveEdgeDriverFromMicrosoft();
            EdgeDriverService service = new EdgeDriverService.Builder()
                    .usingDriverExecutable(edgeDriverExe.toFile())
                    .build();
            return new EdgeDriver(service, edgeOptions);
        }
    }

    private static synchronized Path resolveEdgeDriverFromMicrosoft() {
        try {
            String major = detectInstalledEdgeMajorVersion();
            HttpClient client = HttpClient.newBuilder()
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .connectTimeout(Duration.ofSeconds(15))
                    .build();

            HttpRequest versionReq = HttpRequest.newBuilder()
                    .uri(URI.create("https://msedgedriver.microsoft.com/LATEST_RELEASE_" + major + "_WINDOWS"))
                    .timeout(Duration.ofSeconds(20))
                    .GET()
                    .build();
            HttpResponse<byte[]> versionResp = client.send(versionReq, HttpResponse.BodyHandlers.ofByteArray());
            if (versionResp.statusCode() != 200) {
                throw new FrameworkException("EdgeDriver version lookup failed with HTTP " + versionResp.statusCode());
            }
            String version = decodeVersionResponse(versionResp.body());
            Path targetDir = Paths.get(System.getProperty("user.home"), ".cache", "selenium", "msedgedriver", "win64", version);
            Path driverPath = targetDir.resolve("msedgedriver.exe");
            if (Files.exists(driverPath)) {
                return driverPath;
            }

            Files.createDirectories(targetDir);
            HttpRequest zipReq = HttpRequest.newBuilder()
                    .uri(URI.create("https://msedgedriver.microsoft.com/" + version + "/edgedriver_win64.zip"))
                    .timeout(Duration.ofSeconds(60))
                    .GET()
                    .build();
            HttpResponse<InputStream> zipResp = client.send(zipReq, HttpResponse.BodyHandlers.ofInputStream());
            if (zipResp.statusCode() != 200) {
                throw new FrameworkException("EdgeDriver archive download failed with HTTP " + zipResp.statusCode());
            }

            try (InputStream body = zipResp.body(); ZipInputStream zis = new ZipInputStream(body)) {
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    if (!entry.isDirectory() && entry.getName().endsWith("msedgedriver.exe")) {
                        Files.copy(zis, driverPath, StandardCopyOption.REPLACE_EXISTING);
                        break;
                    }
                }
            }
            if (!Files.exists(driverPath)) {
                throw new FrameworkException("msedgedriver.exe not found inside downloaded archive for " + version);
            }
            LOG.info("Cached EdgeDriver {} at {}", version, driverPath);
            return driverPath;
        } catch (FrameworkException e) {
            throw e;
        } catch (Exception e) {
            throw new FrameworkException("Failed resolving EdgeDriver from msedgedriver.microsoft.com", e);
        }
    }

    private static String detectInstalledEdgeMajorVersion() throws Exception {
        Process process = new ProcessBuilder("reg", "query", "HKCU\\Software\\Microsoft\\Edge\\BLBeacon", "/v", "version")
                .redirectErrorStream(true)
                .start();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("REG_SZ")) {
                    String[] parts = line.trim().split("\\s+");
                    String fullVersion = parts[parts.length - 1];
                    int dot = fullVersion.indexOf('.');
                    return dot > 0 ? fullVersion.substring(0, dot) : fullVersion;
                }
            }
        } finally {
            process.waitFor();
        }
        throw new FrameworkException("Unable to detect installed Microsoft Edge version from registry");
    }

    private static String decodeVersionResponse(byte[] bytes) {
        String text;
        if (bytes.length >= 2 && (bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xFE) {
            text = new String(bytes, 2, bytes.length - 2, StandardCharsets.UTF_16LE);
        } else {
            text = new String(bytes, StandardCharsets.UTF_8);
        }
        return text.replace("\uFEFF", "").trim();
    }

    /**
     * Returns the active WebDriver bound to the current thread.
     *
     * @return current thread's {@link WebDriver}
     */
    public static WebDriver getDriver() {
        WebDriver driver = DRIVER_THREAD_LOCAL.get();
        if (driver == null) {
            throw new FrameworkException("WebDriver is not initialized for thread " + Thread.currentThread().getName());
        }
        return driver;
    }

    /**
     * Quits the active WebDriver and removes the {@link ThreadLocal} reference cleanly.
     */
    public static void quitDriver() {
        WebDriver driver = DRIVER_THREAD_LOCAL.get();
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception e) {
                LOG.warn("Error while quitting WebDriver on thread {}: {}", Thread.currentThread().getName(), e.getMessage());
            } finally {
                DRIVER_THREAD_LOCAL.remove();
            }
        }
    }

    /**
     * Clears the thread-bound browser selection after a TestNG test method completes.
     */
    public static void clearBrowser() {
        BROWSER_THREAD_LOCAL.remove();
    }
}
