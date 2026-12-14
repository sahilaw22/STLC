# Selenium WebDriver - Revision Cheat Sheet (Java)

## 1. Architecture
- Test code (Java) -> language binding -> **WebDriver (W3C protocol, HTTP/JSON)** -> browser driver
  (chromedriver / geckodriver / msedgedriver) -> browser.
- Components: **WebDriver** (automation API), **IDE** (record/playback), **Grid** (parallel / remote), RC and Core are legacy.
- Selenium 4: W3C only, Selenium Manager (auto drivers), relative locators, `newWindow`, `getShadowRoot`, Duration waits, CDP/BiDi.

## 2. Driver and session
| Command | Note |
|---|---|
| `get(url)` / `navigate().to(url)` | load page |
| `navigate().back()/forward()/refresh()` | history |
| `getTitle()`, `getCurrentUrl()`, `getPageSource()` | page info |
| `close()` | current window only |
| `quit()` | all windows + ends session (use in teardown) |

## 3. Locators (fastest/most stable first)
`id` > `name` > `cssSelector` > `xpath` > `linkText/partialLinkText` > `className` > `tagName`

| XPath | CSS |
|---|---|
| `//tag[@attr='v']` | `tag[attr='v']` |
| `//*[@id='x']` | `#x` |
| `//div[@class='a']` / `contains(@class,'a')` | `div.a` |
| `starts-with(@a,'v')` / `contains(@a,'v')` | `[a^='v']` / `[a*='v']` , `[a$='v']` ends with |
| `//ul/li[2]` | `ul > li:nth-of-type(2)` |
| `following-sibling::`, `preceding-sibling::`, `parent::`, `ancestor::` | `+` adjacent sibling, `~` sibling (no parent/ancestor in CSS) |
| `//a[text()='Login']` | not possible (use linkText) |

Relative (Selenium 4): `with(By.tagName("input")).below / above / toLeftOf / toRightOf / near(...)`.
`findElement` -> `NoSuchElementException`; `findElements` -> empty list.

## 4. WebElement
`click, sendKeys, clear, submit, getText, getAttribute` ; `getDomAttribute` (HTML attr) vs `getDomProperty` (live value);
`getCssValue, getTagName, getRect/getSize/getLocation, isDisplayed, isEnabled, isSelected, findElement(s)`.
`getText()` = visible text only. Checkbox: read `isSelected()` before clicking.

## 5. Waits
| Type | Use |
|---|---|
| Implicit | `timeouts().implicitlyWait(Duration)`, global, findElement only |
| Explicit | `new WebDriverWait(driver, Duration).until(ExpectedConditions.x)` (preferred) |
| Fluent | explicit + `pollingEvery` + `ignoring(Exception)` |
Common conditions: `visibilityOfElementLocated, elementToBeClickable, presenceOfElementLocated, invisibilityOfElementLocated,
textToBe, titleContains, urlContains, alertIsPresent, numberOfWindowsToBe, frameToBeAvailableAndSwitchToIt, refreshed`.
Never mix implicit + explicit. `Thread.sleep` = last resort.

## 6. Switching
| Target | Code |
|---|---|
| Alert | `Alert a = driver.switchTo().alert(); a.getText()/accept()/dismiss()/sendKeys()` |
| Window | `getWindowHandle()` (one), `getWindowHandles()` (Set), `switchTo().window(id)`, `switchTo().newWindow(WindowType.TAB)` |
| Frame | `frame(nameOrId \| index \| WebElement)`, `parentFrame()`, `defaultContent()` |
After closing a window you MUST switch back. Basic-auth popup: `https://user:pass@host` or `HasAuthentication`.

## 7. Select / Actions / Keys / JS
- `Select`: `selectByVisibleText/Index/Value`, `getFirstSelectedOption`, `getAllSelectedOptions`, `getOptions`, `isMultiple`, `deselectAll` (multi only). Only for `<select>`.
- `Actions`: `moveToElement, click, doubleClick, contextClick, clickAndHold, release, dragAndDrop, dragAndDropBy, moveByOffset, keyDown, keyUp, sendKeys, scrollToElement, scrollByAmount` -> end with `.perform()`.
- `Keys`: `ENTER, TAB, ESCAPE, BACK_SPACE, ARROW_*, CONTROL, SHIFT`; `Keys.chord(Keys.CONTROL, "a")`.
- `JavascriptExecutor`: `executeScript("return ...", args)`, `arguments[0].click()`, `scrollIntoView(true)`, `executeAsyncScript` (callback = last argument).

## 8. Files and screenshots
- Upload: `input[type=file].sendKeys(absolutePath)`; remote: `setFileDetector(new LocalFileDetector())`.
- Download: browser prefs (`download.default_directory`, `download.prompt_for_download=false`) then poll the folder.
- Screenshot: `((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE|BASE64|BYTES)`; element shot: `element.getScreenshotAs(...)`; Firefox full page: `getFullPageScreenshotAs`.

## 9. TestNG
Order: `BeforeSuite > BeforeTest > BeforeClass > BeforeMethod > Test > AfterMethod > AfterClass > AfterTest > AfterSuite`.
`@Test(priority, groups, dependsOnMethods, enabled, invocationCount, timeOut, expectedExceptions, dataProvider, retryAnalyzer)`.
`@Parameters` + `testng.xml` `<parameter>`; `@Optional` default. `SoftAssert` needs `assertAll()`.
`parallel="methods|classes|tests"` + `thread-count`; a parallel run needs `ThreadLocal<WebDriver>`.

## 10. Framework pieces
Base class (driver setup/teardown) -> Page Objects (locators + actions, no asserts) -> Tests (asserts only) -> Utils -> Data (CSV/Excel/JSON) -> Listeners/Reports -> CI (Maven + Jenkins/GitHub Actions) -> Grid/Cloud.

## 11. Frequent interview questions
| Question | Short answer |
|---|---|
| `close()` vs `quit()` | current window vs whole session |
| `get()` vs `navigate().to()` | same effect; `navigate()` adds back/forward/refresh |
| `findElement` vs `findElements` | exception vs empty list |
| XPath absolute vs relative | `/html/...` brittle vs `//tag[...]` |
| Implicit vs explicit wait | global for find vs per condition |
| StaleElementReferenceException | DOM node replaced; re-find the element |
| ElementClickInterceptedException | overlay covers target; wait/scroll or JS click |
| How to handle a non-select dropdown | click the opener, then click the option element |
| How to run in parallel | TestNG parallel + ThreadLocal driver (or Grid) |
| Headless | `--headless=new` (Chrome/Edge), `-headless` (Firefox) |
| How to find broken links | collect `a[href]`, HTTP request each, status >= 400 |
| POM benefit | one place to fix locators, readable tests |
