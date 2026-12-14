package com.contactlist.config;

import com.contactlist.utils.FrameworkException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Externalized configuration reader backed by {@code config.properties}
 * with JVM {@code -D} system property overrides taking precedence.
 */
public final class ConfigReader {

    private static final String CONFIG_PATH = "src/test/resources/config/config.properties";
    private static final String KEY_BASE_URL = "base.url";
    private static final String KEY_BROWSER = "browser";
    private static final String KEY_HEADLESS = "headless";
    private static final String KEY_EXPLICIT_WAIT = "explicit.wait.seconds";
    private static final String KEY_PAGE_LOAD_TIMEOUT = "page.load.timeout.seconds";
    private static final String KEY_TEST_DATA_FORMAT = "test.data.format";
    private static final String KEY_TEST_DATA_JSON = "test.data.json.path";
    private static final String KEY_TEST_DATA_EXCEL = "test.data.excel.path";
    private static final String KEY_SCREENSHOT_DIR = "screenshot.dir";
    private static final String KEY_USER_FIRST_NAME = "test.user.firstName";
    private static final String KEY_USER_LAST_NAME = "test.user.lastName";
    private static final String KEY_USER_EMAIL = "test.user.email";
    private static final String KEY_USER_PASSWORD = "test.user.password";

    private static final Properties PROPERTIES = loadProperties();

    private ConfigReader() {
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        Path filePath = Paths.get(CONFIG_PATH);
        if (Files.exists(filePath)) {
            try (InputStream input = Files.newInputStream(filePath)) {
                props.load(input);
                return props;
            } catch (IOException e) {
                throw new FrameworkException("Failed to read configuration file: " + filePath.toAbsolutePath(), e);
            }
        }
        try (InputStream resource = ConfigReader.class.getClassLoader().getResourceAsStream("config/config.properties")) {
            if (resource == null) {
                throw new FrameworkException("Configuration file not found at " + CONFIG_PATH + " or on classpath");
            }
            props.load(resource);
            return props;
        } catch (IOException e) {
            throw new FrameworkException("Failed to load classpath configuration resource", e);
        }
    }

    /**
     * Resolves a configuration value, giving priority to JVM system properties ({@code -Dkey=value}).
     *
     * @param key configuration property key
     * @return trimmed property value
     */
    public static String get(String key) {
        String sysVal = System.getProperty(key);
        if (sysVal != null && !sysVal.isBlank()) {
            return sysVal.trim();
        }
        String fileVal = PROPERTIES.getProperty(key);
        if (fileVal == null) {
            throw new FrameworkException("Missing required configuration key: " + key);
        }
        return fileVal.trim();
    }

    public static String getBaseUrl() {
        return get(KEY_BASE_URL);
    }

    public static String getBrowser() {
        return get(KEY_BROWSER);
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(get(KEY_HEADLESS));
    }

    public static int getExplicitWaitSeconds() {
        return Integer.parseInt(get(KEY_EXPLICIT_WAIT));
    }

    public static int getPageLoadTimeoutSeconds() {
        return Integer.parseInt(get(KEY_PAGE_LOAD_TIMEOUT));
    }

    public static String getTestDataFormat() {
        return get(KEY_TEST_DATA_FORMAT);
    }

    public static String getTestDataJsonPath() {
        return get(KEY_TEST_DATA_JSON);
    }

    public static String getTestDataExcelPath() {
        return get(KEY_TEST_DATA_EXCEL);
    }

    public static String getScreenshotDir() {
        return get(KEY_SCREENSHOT_DIR);
    }

    public static String getTestUserFirstName() {
        return get(KEY_USER_FIRST_NAME);
    }

    public static String getTestUserLastName() {
        return get(KEY_USER_LAST_NAME);
    }

    public static String getTestUserEmail() {
        return get(KEY_USER_EMAIL);
    }

    public static String getTestUserPassword() {
        return get(KEY_USER_PASSWORD);
    }
}
