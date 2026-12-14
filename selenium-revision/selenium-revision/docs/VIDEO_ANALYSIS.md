# Video analysis (from the 68 screenshots)

Course: LambdaTest "Selenium Java" tutorial (Eclipse + Maven + TestNG, instructor Koushik Chatterjee).
Screenshots 1-5 (Reddit posts, REST/API slides) are unrelated and were ignored.

## Topics in order
1. Setup: selenium.dev, Eclipse project `LambdaSeleniumDemo`, Maven `pom.xml`, TestNG
2. First script: `System.setProperty(chromedriver)`, `ChromeDriver`, `get`, `getTitle`, `quit`  -> T01
3. Locators slide (id, name, className, linkText, partialLinkText, tagName, css, xpath)           -> T02
4. RemoteWebDriver + DesiredCapabilities on LambdaTest, `@BeforeTest/@AfterTest`                  -> T03
5. Simple form demo: sendKeys, getAttribute, click, getText                                        -> T04
6. Dropdown: Select (visible text / index / value, multi-select)                                   -> T05
7. Alerts: alert / confirm / prompt                                                                -> T06
8. Module slide: windows + frames; window handling                                                 -> T07
9. Frames: name, index, WebElement, nested, parentFrame, defaultContent                            -> T08
10. Refactor into base class `ConfigFile`                                                          -> base/BaseTest
11. Authentication popup (credentials in URL), TestNG `@Parameters` + `testng.xml` cross-browser   -> T09
12. Screenshots (FILE output, maximize, FileHandler.copy)                                          -> T10
13. Upload (sendKeys path, LocalFileDetector) + download (ChromeOptions prefs)                     -> T11
14. Advanced user interactions: moveToElement, dragAndDrop, dragAndDropBy, getLocation variant     -> T12

## Where the video stops (what was missing)
Last screenshot ends inside `AdvanceUserInteractions` at the placeholder comments
`// other methods`. Not covered in the video, now written (A01-A21): remaining Actions methods,
keyboard, waits, JavaScriptExecutor, cookies, tables, XPath/CSS/relative locators, POM, data driven,
TestNG features, listeners/retry, parallel, Grid, shadow DOM, broken links, console logs, Selenium 4 changes.

## Selenium 3 -> 4 differences applied
| Video (Selenium 3 style) | This project |
|---|---|
| `System.setProperty("webdriver.chrome.driver", ...)` | Selenium Manager, not needed |
| `DesiredCapabilities` + `setCapability("build", ...)` | `ChromeOptions` + `"LT:Options"` map |
| `implicitlyWait(10, TimeUnit.SECONDS)` | `implicitlyWait(Duration.ofSeconds(10))` |
| `Thread.sleep(10000)` for download | polling `FileUtil.waitForDownload` |
| Access key hard-coded in URL | env vars `LT_USERNAME` / `LT_ACCESS_KEY` |
