# Module 1: Contact List BDD Web UI Automation Framework

Selenium 4.27.0, Cucumber 7.20.1, TestNG 7.10.2, and Maven BDD automation framework targeting the Heroku Contact List web application (`https://thinking-tester-contact-list.herokuapp.com/`).

## Directory Structure

```text
XX_Module_1/
  Test_Scenarios_Contact_List_App.xlsx
  README.md
  logs/
    automation.log
  reports/
    smoke-chrome/
      cucumber-report.html
      cucumber.json
      extent-smoke-report.html
    regression-chrome/
      cucumber-report.html
      cucumber.json
      extent-regression-report.html
  screenshots/
  testdata/
    contacts.json
    contacts.xlsx
  automation-project/
    pom.xml
    testng-smoke-chrome.xml
    testng-regression-chrome.xml
    testng-group-trigger.xml
    testng-parallel-multibrowser.xml
    src/test/resources/
      config/config.properties
      testdata/contacts.json
      testdata/contacts.xlsx
      extent.properties
      cucumber.properties
      log4j2.xml
      features/
        account_management.feature
        contact_crud.feature
    src/test/java/com/contactlist/
      config/ConfigReader.java
      driver/DriverManager.java
      models/ContactData.java
      context/TestContext.java
      utils/
        FrameworkException.java
        WaitUtils.java
        ElementUtils.java
        ScreenshotUtils.java
        TestDataReader.java
        UserBootstrapClient.java
      pages/
        BasePage.java
        LoginPage.java
        AddUserPage.java
        ContactListPage.java
        AddContactPage.java
        ContactDetailsPage.java
        EditContactPage.java
      hooks/Hooks.java
      steps/
        AccountSteps.java
        ContactSteps.java
      runners/
        BaseCucumberRunner.java
        SmokeRunner.java
        RegressionRunner.java
        GroupRunner.java
```

## Prerequisites

1. Java JDK 17 or newer (`maven.compiler.source` and `maven.compiler.target` are pinned to 17).
2. Apache Maven 3.8.5 or newer.
3. Google Chrome, Microsoft Edge, and Mozilla Firefox installed locally (Selenium Manager resolves matching browser drivers automatically).
4. Internet access to `https://thinking-tester-contact-list.herokuapp.com/`.

## Test Data Parameterization

Contact datasets are externalized in both JSON (`contacts.json`) and OOXML Excel (`contacts.xlsx`) formats under `testdata/` and `automation-project/src/test/resources/testdata/`. Each dataset supplies initial creation fields and update fields (`upd*`).

Select the active input source at runtime using `-Dtest.data.format`:

- JSON (default): `-Dtest.data.format=json`
- Excel: `-Dtest.data.format=excel`

Because the live Heroku database is periodically purged, `UserBootstrapClient` validates the configured test user via `POST /users/login` and falls back to `POST /users` registration if needed. Parallel scenarios apply a thread-scoped unique suffix generated in `TestContext` so concurrent tests never collide on contact rows.

## Cucumber Tag Taxonomy

- `@Smoke`: Core end-to-end flows (Sign Up, Login, Logout, Create Contact, View Details, Edit Contact, Delete Contact).
- `@Regression`: Negative and validation flows (Invalid password login, Duplicate email sign up, Missing `lastName`, Invalid `email`, Cancel edit).
- `@AccountSetup`: User registration, authentication, and logout scenarios.
- `@ContactCRUD`: Contact creation, detail inspection, editing, and deletion scenarios.
- `@Validation`: Input validation and error banner assertions.

## Execution Commands

Run all commands from `XX_Module_1/automation-project/`:

1. Chrome Smoke Suite:

```powershell
mvn clean test -DsuiteXmlFile=testng-smoke-chrome.xml -Dheadless=true "-Dextent.reporter.spark.out=../reports/smoke-chrome/extent-smoke-report.html"
```

2. Chrome Regression Suite:

```powershell
mvn test -DsuiteXmlFile=testng-regression-chrome.xml -Dheadless=true "-Dextent.reporter.spark.out=../reports/regression-chrome/extent-regression-report.html"
```

3. Scenario-Group Trigger (`@Smoke and @AccountSetup`):

```powershell
mvn test -DsuiteXmlFile=testng-group-trigger.xml "-Dcucumber.filter.tags=@Smoke and @AccountSetup" -Dheadless=true
```

4. Multi-Browser Parallel Execution (Chrome, Edge, and Firefox in parallel):

```powershell
mvn test -DsuiteXmlFile=testng-parallel-multibrowser.xml "-Dcucumber.filter.tags=@Smoke and @AccountSetup" -Dheadless=true
```

5. Excel Input Parameterization Override:

```powershell
mvn test -DsuiteXmlFile=testng-smoke-chrome.xml -Dtest.data.format=excel -Dheadless=true "-Dextent.reporter.spark.out=../reports/smoke-chrome/extent-smoke-report.html"
```

## Standard Scripting Practices Mapping

| Standard Practice | Implementation in Framework |
|---|---|
| Documentation and in-line comments | Javadocs on classes and public methods, targeted comments on async DOM and thread-local contracts, and this `README.md` |
| Code placement | Package separation across `config`, `driver`, `models`, `context`, `utils`, `pages`, `hooks`, `steps`, and `runners` |
| Common libraries | Shared `WaitUtils`, `ElementUtils`, `ScreenshotUtils`, `TestDataReader`, and `UserBootstrapClient` |
| Framework utility | `WebDriverWait`, `ExpectedConditions`, Cucumber `Hooks`, `Scenario Outline`, tags, and TestNG `@DataProvider(parallel = true)` |
| Test run proof | Committed outputs in `logs/`, `reports/smoke-chrome/`, `reports/regression-chrome/`, and `screenshots/` |
| Coding standards | PascalCase class names, camelCase methods and fields, private static final locator and config keys |
| Splitting | Focused page methods and granular step definitions separated into `AccountSteps` and `ContactSteps` |
| Test stability | Zero `Thread.sleep` calls; explicit `WebDriverWait` for visibility, clickability, non-empty async text, and alerts |
| Assertions | TestNG `Assert` validating URL paths, `<h1>` headings, contact table rows, detail spans, and exact `#error` text |
| Configuration | `config.properties` paired with `-D` system property overrides and TestNG XML `<parameter>` injection |
| UI element identifiers | Unique `By.id(...)` locators for form inputs, buttons, error banners, and detail spans |
| Exception handling | `FrameworkException` wrapping contextual failures in utilities and `DriverManager`, plus `finally` teardown in `Hooks` |
| Lightweight constructors | `BasePage` and all page subclasses only bind `driver`, `waitUtils`, and `elementUtils` in constructors |
| Initialization | Explicit initialization of `ThreadLocal` containers, `Properties`, `ObjectMapper`, and `HttpClient` |
| Dynamic data handling | Dynamic `List<ContactData>` loading from JSON or Excel, dynamic row iteration in `ContactListPage`, and runtime unique suffixes |
