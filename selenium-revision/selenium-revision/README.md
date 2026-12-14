# Selenium WebDriver (Java + TestNG) - Revision Project

Built from the LambdaTest "Selenium Java" video (code rebuilt from 60+ screenshots) plus every
topic the video does not reach. Selenium 4.27, TestNG 7.10, Java 17+, Maven.

## Run
```
mvn test                                              # offline suite (browser needed, internet NOT needed)
mvn test -Dsuite=testng-suites/all-topics.xml         # everything
mvn test -Dsuite=testng-suites/video-topics.xml       # only video topics
mvn test -Dsuite=testng-suites/cross-browser.xml      # Chrome + Firefox in parallel
mvn test -Dsuite=testng-suites/parallel.xml -Dheadless=true
mvn test -Dsuite=testng-suites/failure-demo.xml       # fails on purpose -> target/screenshots
```
Options: `-Dbrowser=chrome|firefox|edge`  `-Dheadless=true`  `-Dexecution=local|grid|lambdatest`
`-DgridUrl=http://localhost:4444`  `-Dci=true` (adds --no-sandbox for CI/Docker)

No chromedriver download needed: Selenium Manager (built into Selenium 4.6+) fetches drivers.
Eclipse: File > Import > Existing Maven Project.

## Cloud / grid
- LambdaTest: set env vars `LT_USERNAME`, `LT_ACCESS_KEY`, run with `-Dexecution=lambdatest`.
  The video shows a real access key on screen - never hard-code or commit keys.
- Own grid: `docker compose -f docker-compose-grid.yml up -d`, run with `-Dexecution=grid`.

## Topic index
Source column: **V** = shown in the video (rebuilt from screenshots), **A** = added by me.

| # | Class | Topic | Src | Needs |
|---|---|---|---|---|
| T01 | video/T01_LaunchBrowserTest | ChromeDriver, get, getTitle, quit | V | internet |
| T02 | video/T02_LocatorsTest | 8 locators, findElement vs findElements | V | internet |
| T03 | video/T03_RemoteWebDriverCapabilitiesTest | RemoteWebDriver + capabilities (LambdaTest) | V | LT keys |
| T04 | video/T04_SimpleFormDemoTest | sendKeys, click, getText, getAttribute | V | internet |
| T05 | video/T05_DropdownTest | Select: single + multi | V | internet |
| T06 | video/T06_AlertsTest | alert, confirm, prompt | V | internet |
| T07 | video/T07_WindowHandlingTest | window handles, switch, close | V | internet |
| T08 | video/T08_FramesTest | frame, nested frame, parentFrame, defaultContent | V | internet |
| T09 | video/T09_AuthenticationPopupTest | basic auth + testng.xml cross browser | V | internet |
| T10 | video/T10_ScreenshotsTest | TakesScreenshot FILE/BASE64/BYTES, element shot | V | internet |
| T11 | video/T11_UploadDownloadTest | upload (sendKeys), download prefs | V | internet |
| T12 | video/T12_ActionsDragDropTest | moveToElement, dragAndDrop, dragAndDropBy | V | internet |
| A01 | added/A01_BrowserOptionsAndWindowTest | options, headless, window, timeouts | A | browser |
| A02 | added/A02_NavigationCommandsTest | back, forward, refresh, to | A | internet |
| A03 | added/A03_WebElementCommandsTest | element commands + state checks | A | browser |
| A04 | added/A04_CheckboxRadioSelectTest | checkbox, radio, select state | A | browser |
| A05 | added/A05_WaitsTest | implicit, explicit, fluent, stale element | A | browser |
| A06 | added/A06_ActionsClassTest | double/right click, hold/release, offset drag, scroll | A | browser |
| A07 | added/A07_KeyboardEventsTest | Keys, chord, keyDown/keyUp | A | browser |
| A08 | added/A08_JavaScriptExecutorTest | executeScript, scroll, JS click, async | A | browser |
| A09 | added/A09_WindowsAndTabsTest | newWindow(TAB), switch by title | A | internet |
| A10 | added/A10_CookiesTest | add, get, delete cookies | A | internet |
| A11 | added/A11_WebTablesTest | rows, cells, sum, sorting | A | internet |
| A12 | added/A12_LocatorsXPathCssRelativeTest | XPath, CSS, relative locators | A | browser |
| A13 | added/A13_PageObjectModelTest (+pages/) | Page Object Model, PageFactory | A | internet |
| A14 | added/A14_DataDrivenTest | @DataProvider inline + CSV | A | internet |
| A15 | added/A15_TestNgFeaturesTest | priority, groups, soft assert, timeouts | A | none |
| A16 | added/A16_ListenersAndRetryTest | listener, screenshot on failure, retry | A | browser |
| A17 | added/A17_ParallelExecutionTest | ThreadLocal driver, parallel | A | browser |
| A18 | added/A18_SeleniumGridRemoteTest | Selenium Grid | A | grid |
| A19 | added/A19_ShadowDomTest | getShadowRoot | A | browser |
| A20 | added/A20_BrokenLinksTest | broken link checker | A | internet |
| A21 | added/A21_BrowserConsoleLogsTest | console log capture | A | Chrome |

Support code: `base/` (DriverFactory, BaseTest = the video's "ConfigFile"), `utils/`, `pages/`,
`test-data/` (logo.png, login-data.csv). Theory + cheat sheet: `REVISION_NOTES.md`, `docs/VIDEO_ANALYSIS.md`.

## Notes
- `video` tests on lambdatest.com / letcode.in use 2022 locators; those sites may have changed.
  Each such test has a stable twin on the-internet.herokuapp.com / jqueryui.com with assertions.
- "offline" tests use data: URL pages in `utils/TestPages` - deterministic, no internet.
