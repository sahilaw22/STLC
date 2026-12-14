# Module 1 Guide: Selenium, Cucumber, TestNG, and Maven BDD Framework

## 1. Objective, Environment, and Prerequisite Setup

### 1.1 Objective and Scope

This guide documents how to build, execute, verify, and adapt the Module 1 Web UI automation deliverable under `State_Competition_XX_Deliverables\XX_Module_1\`. The framework automates the Contact List web application (`https://thinking-tester-contact-list.herokuapp.com/`) using Java 17, Selenium WebDriver 4.27.0, Cucumber 7.20.1, TestNG 7.10.2, Apache POI 5.3.0, Jackson 2.18.2, Log4j2 2.24.3, and ExtentReports 5.1.2.

Every scenario traces back to `Test_Scenarios_Contact_List_App.xlsx` (`TC_01` through `TC_14`), runs in parallel through TestNG `@DataProvider(parallel = true)`, reads externalized data from either JSON or Excel (`-Dtest.data.format=json|excel`), captures checkpoint and end-of-scenario PNG screenshots, and writes separate Cucumber and Extent HTML reports for Smoke and Regression runs.

### 1.2 Verified Local Toolchain and Versions

Verify all required tools in Windows PowerShell before creating project files. The versions below were verified directly on the build machine.

| Tool | Verified Version / Path | Purpose |
|---|---|---|
| JDK 17 (required for builds) | `openjdk 17.0.17` (`C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot`) | Compiles and runs Maven without JDK 26 restricted-method warnings |
| Default system JDK (optional) | Oracle Java `26.0.1` (`build 26.0.1+8-34`) | Allowed only when `pom.xml` sets `<release>17</release>`, though JDK 17 is cleaner |
| Apache Maven | `3.8.5` (`C:\Users\HP\.m2\wrapper\dists\apache-maven-3.8.5-bin\5i5jha092a3i37g0paqnfr15e0\apache-maven-3.8.5\bin\mvn.cmd`) | Dependency management, compilation, and Surefire/TestNG execution |
| Google Chrome | `150.0.7871.114` (`C:\Program Files\Google\Chrome\Application\chrome.exe`) | Primary Smoke, Regression, Group, and Multi-Browser target |
| Microsoft Edge | `159.0.4402.55` (`C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe`) | Multi-Browser parallel target |
| Mozilla Firefox | `162.0` (`C:\Program Files\Mozilla Firefox\firefox.exe`) | Multi-Browser parallel target |
| Excel or LibreOffice Calc | Any OOXML `.xlsx` viewer | Inspects `Test_Scenarios_Contact_List_App.xlsx` and `contacts.xlsx` |
| IDE | IntelliJ IDEA, Eclipse, or VS Code with Java + Cucumber plugins | Edits Java classes, Gherkin `.feature` files, and TestNG XML suites |

Run these PowerShell commands to verify Java, Maven, and browser binaries on Windows:

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot"
& "$env:JAVA_HOME\bin\java.exe" -version
$mvn = "C:\Users\HP\.m2\wrapper\dists\apache-maven-3.8.5-bin\5i5jha092a3i37g0paqnfr15e0\apache-maven-3.8.5\bin\mvn.cmd"
& $mvn -version
(Get-Item "C:\Program Files\Google\Chrome\Application\chrome.exe").VersionInfo.ProductVersion
(Get-Item "C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe").VersionInfo.ProductVersion
(Get-Item "C:\Program Files\Mozilla Firefox\firefox.exe").VersionInfo.ProductVersion
```

### 1.3 JDK 17 vs JDK 26 Bytecode Target Note

On a machine where `java -version` defaults to JDK 26 (`26.0.1`), running Maven without setting `JAVA_HOME` triggers JVM warnings about restricted native access in Jansi and final field mutation in Guice/Plexus. Pointing `JAVA_HOME` to Eclipse Adoptium JDK 17 (`17.0.17`) avoids those warnings. At the same time, `pom.xml` configures `maven-compiler-plugin` `3.13.0` with `<release>17</release>` along with `<maven.compiler.source>17</maven.compiler.source>` and `<maven.compiler.target>17</maven.compiler.target>`, so compiled bytecode stays pinned to Java 17 even if an evaluator invokes Maven under a newer JDK.

### 1.4 Selenium 4.27.0 EdgeDriver Resolution Detail

Selenium 4.27.0 bundles Selenium Manager, which resolves ChromeDriver and GeckoDriver automatically. For Microsoft Edge, however, Selenium 4.27.0 Selenium Manager still queries the retired `msedgedriver.azureedge.net` host, which fails when no matching EdgeDriver is cached locally.

`DriverManager.java` handles this cleanly with a two-stage strategy in `createEdgeDriver(EdgeOptions)`:

1. First, `DriverManager` attempts `new EdgeDriver(edgeOptions)` using Selenium Manager and any local cache.
2. If that fails, `DriverManager` calls `resolveEdgeDriverFromMicrosoft()`, which queries the Windows registry key `HKCU\Software\Microsoft\Edge\BLBeacon` (`version`) to extract the installed Edge major version (for example `159`), downloads `https://msedgedriver.microsoft.com/LATEST_RELEASE_<major>_WINDOWS`, decodes UTF-16LE/UTF-8 BOM responses, downloads `https://msedgedriver.microsoft.com/<version>/edgedriver_win64.zip`, extracts `msedgedriver.exe` into `%USERPROFILE%\.cache\selenium\msedgedriver\win64\<version>\`, and starts `EdgeDriverService` from that binary.

### 1.5 Verified Target Application Surface

The live Contact List web application enforces specific DOM, routing, and persistence behaviors that directly shape page objects and step definitions:

| Route | `<title>` | `<h1>` | Element IDs / Selectors | Verified Behavior |
|---|---|---|---|---|
| `/` and `/login` | `Contact List App` | `Contact List App` | `#email`, `#password`, `#submit`, `#signup`, `#error` | Submits `POST /users/login`; sets `#error` to `Incorrect username or password` on 401; navigates to `/contactList` on 200. |
| `/addUser` | `Add User` | `Add User` | `#firstName`, `#lastName`, `#email`, `#password`, `#submit`, `#cancel`, `#error` | Submits `POST /users`; sets `#error` to validation text or `Email address is already in use` on 400; navigates to `/contactList` on 201. |
| `/contactList` | `My Contacts` | `Contact List` | `#logout`, `#add-contact`, `table.contactTable`, `tr.contactTableBodyRow` | Fetches `GET /contacts`; renders a hidden `_id` cell followed by visible columns; clicking a row navigates to `/contactDetails`. |
| `/addContact` | `Add Contact` | `Add Contact` | `#firstName`, `#lastName`, `#birthdate`, `#email`, `#phone`, `#street1`, `#street2`, `#city`, `#stateProvince`, `#postalCode`, `#country`, `#submit`, `#cancel`, `#error` | Submits `POST /contacts`; displays validation message in `#error` on 400; navigates to `/contactList` on 201. |
| `/contactDetails` | *(empty)* | `Contact Details` | `#edit-contact`, `#delete`, `#return`, `#logout`, `#firstName` .. `#country` spans | Renders an empty `<title>`; verify `<h1>` instead of `driver.getTitle()`. Clicking `#delete` opens a JavaScript `confirm(...)` dialog that must be accepted via `Alert.accept()`. |
| `/editContact` | *(empty)* | `Edit Contact` | `#firstName`, `#lastName`, `#birthdate`, `#email`, `#phone`, `#street1`, `#street2`, `#city`, `#stateProvince`, `#postalCode`, `#country`, `#submit`, `#cancel`, `#error` | Renders an empty `<title>`; pre-populates inputs asynchronously via `GET /contacts/:id`. Wait for a non-empty `value` attribute before typing edits. |

Two server constraints matter during automated parallel runs. First, the Heroku application purges its database periodically, so `UserBootstrapClient` verifies the configured user with `POST /users/login` and registers it with `POST /users` whenever missing. Second, the server performs non-atomic updates to `user.tokens` in MongoDB, so `AccountSteps` synchronizes shared-user browser login calls with `SHARED_USER_AUTH_LOCK` and gives the logout scenario its own isolated user account. In addition, `ContactData.withUniqueSuffix(...)` appends a 6-character thread-scoped suffix while truncating `firstName` and `lastName` to 20 characters because the backend enforces a 20-character limit on both name fields.

---

## 2. Sequential Build Sequence (Step 1 through Final Packaging)

Follow Steps 1 through 14 in sequence to assemble the complete Module 1 framework from an empty folder.

### Step 1: Create the Deliverable Directory Layout

Create the module root, evidence folders, test data folders, and Maven test source tree inside `State_Competition_XX_Deliverables\XX_Module_1\`:

```powershell
$root = "c:\Program Files (x86)\sahilaw\STLC\State_Competition_XX_Deliverables\XX_Module_1"
$dirs = @(
    "$root\logs",
    "$root\reports\smoke-chrome",
    "$root\reports\regression-chrome",
    "$root\reports\group-trigger",
    "$root\reports\multibrowser-parallel",
    "$root\screenshots",
    "$root\testdata",
    "$root\automation-project\src\test\resources\config",
    "$root\automation-project\src\test\resources\testdata",
    "$root\automation-project\src\test\resources\features",
    "$root\automation-project\src\test\java\com\contactlist\config",
    "$root\automation-project\src\test\java\com\contactlist\driver",
    "$root\automation-project\src\test\java\com\contactlist\models",
    "$root\automation-project\src\test\java\com\contactlist\context",
    "$root\automation-project\src\test\java\com\contactlist\utils",
    "$root\automation-project\src\test\java\com\contactlist\pages",
    "$root\automation-project\src\test\java\com\contactlist\hooks",
    "$root\automation-project\src\test\java\com\contactlist\steps",
    "$root\automation-project\src\test\java\com\contactlist\runners"
)
$dirs | ForEach-Object { New-Item -ItemType Directory -Force -Path $_ | Out-Null }
```

### Step 2: Create the Excel Scenario Workbook (`Test_Scenarios_Contact_List_App.xlsx`)

Create `XX_Module_1\Test_Scenarios_Contact_List_App.xlsx` with one worksheet named `Test_Scenarios` and six columns: `Test Case ID`, `Title`, `Folder`, `Steps`, `Test Type`, and `Tags`. Populate all 14 scenarios (`TC_01` through `TC_14`) using hierarchical `Folder` values (`Account > ...` and `Contacts > ...`) and numbered `Given / When / Then` steps.

| Test Case ID | Title | Folder | Steps | Test Type | Tags |
|---|---|---|---|---|---|
| `TC_01` | Verify user can sign up a new account and reach Contact List | `Account > Create Account` | `1. Given the user is on the Contact List login page`<br>`2. When the user navigates to the Sign Up page`<br>`3. And the user submits valid registration details for a new unique account`<br>`4. Then the user should be redirected to the Contact List page` | `Smoke` | `@Smoke @AccountSetup` |
| `TC_02` | Verify user can log in with valid configured credentials | `Account > Login` | `1. Given a registered user account exists for login`<br>`2. And the user is on the Contact List login page`<br>`3. When the user logs in with valid configured credentials`<br>`4. Then the user should be redirected to the Contact List page` | `Smoke` | `@Smoke @AccountSetup` |
| `TC_03` | Verify authenticated user can log out and return to login page | `Account > Logout` | `1. Given the user is logged into an isolated Contact List session`<br>`2. When the user clicks the Logout button`<br>`3. Then the user should be returned to the Contact List login page` | `Smoke` | `@Smoke @AccountSetup` |
| `TC_04` | Verify invalid password login displays error message | `Account > Validation` | `1. Given a registered user account exists for login`<br>`2. And the user is on the Contact List login page`<br>`3. When the user attempts to log in with a valid email and invalid password`<br>`4. Then the login error message should display "Incorrect username or password"` | `Regression` | `@Regression @AccountSetup @Validation` |
| `TC_05` | Verify duplicate email registration is rejected with validation message | `Account > Validation` | `1. Given a registered user account exists for login`<br>`2. And the user is on the Contact List login page`<br>`3. When the user navigates to the Sign Up page`<br>`4. And the user submits registration details using an already registered email`<br>`5. Then the sign up error message should contain "Email address is already in use"` | `Regression` | `@Regression @AccountSetup @Validation` |
| `TC_06` | Verify creating a new contact from parameterized dataset 0 | `Contacts > Create` | `1. Given the user is logged into the Contact List application`<br>`2. When the user creates a contact using dataset 0`<br>`3. Then the created contact should appear in the contact list` | `Smoke` | `@Smoke @ContactCRUD` |
| `TC_07` | Verify creating a new contact from parameterized dataset 1 | `Contacts > Create` | `1. Given the user is logged into the Contact List application`<br>`2. When the user creates a contact using dataset 1`<br>`3. Then the created contact should appear in the contact list` | `Smoke` | `@Smoke @ContactCRUD` |
| `TC_08` | Verify created contact row appears dynamically in Contact List table | `Contacts > List` | `1. Given the user is logged into the Contact List application`<br>`2. When the user creates a contact using dataset 0`<br>`3. Then the Contact List table displays the matching contact name and email` | `Smoke` | `@Smoke @ContactCRUD` |
| `TC_09` | Verify user can open and view full Contact Details | `Contacts > Details` | `1. Given the user has created a contact using dataset 0`<br>`2. When the user opens the created contact from the contact list`<br>`3. Then the contact details page should display the created contact information` | `Smoke` | `@Smoke @ContactCRUD` |
| `TC_10` | Verify user can edit an existing contact with parameterized update data | `Contacts > Edit` | `1. Given the user has created a contact using dataset 0`<br>`2. And the user opens the created contact from the contact list`<br>`3. When the user edits the contact using updated fields from dataset 0`<br>`4. Then the contact details page should display the updated contact information` | `Smoke` | `@Smoke @ContactCRUD` |
| `TC_11` | Verify user can delete an existing contact and confirm removal | `Contacts > Delete` | `1. Given the user has created a contact using dataset 1`<br>`2. And the user opens the created contact from the contact list`<br>`3. When the user deletes the contact and confirms the alert`<br>`4. Then the deleted contact should no longer appear in the contact list` | `Smoke` | `@Smoke @ContactCRUD` |
| `TC_12` | Verify creating a contact without required lastName shows validation error | `Contacts > Validation` | `1. Given the user is logged into the Contact List application`<br>`2. When the user attempts to create a contact from dataset 0 without a last name`<br>`3. Then the contact form error message should contain "Path \`lastName\` is required."` | `Regression` | `@Regression @ContactCRUD @Validation` |
| `TC_13` | Verify creating a contact with invalid email shows validation error | `Contacts > Validation` | `1. Given the user is logged into the Contact List application`<br>`2. When the user attempts to create a contact from dataset 0 with invalid email "invalid-email-format"`<br>`3. Then the contact form error message should contain "Email is invalid"` | `Regression` | `@Regression @ContactCRUD @Validation` |
| `TC_14` | Verify cancelling Edit Contact preserves original contact details | `Contacts > Validation` | `1. Given the user has created a contact using dataset 1`<br>`2. And the user opens the created contact from the contact list`<br>`3. When the user starts editing the contact, modifies the first name, and cancels`<br>`4. Then the contact details page should still display the created contact information` | `Regression` | `@Regression @ContactCRUD @Validation` |

You can build this workbook manually in Excel or generate it with Apache POI using `GenerateScenarioWorkbook.java` in Section 3.1 (either by running `main` in your IDE or from PowerShell via `mvn test-compile` and `java -cp` once `pom.xml` is created in Step 3).

### Step 3: Create `pom.xml`

Create `automation-project\pom.xml` with pinned versions (`selenium-java` 4.27.0, `cucumber-java` and `cucumber-testng` 7.20.1, `testng` 7.10.2, `jackson-databind` 2.18.2, `poi-ooxml` 5.3.0, `log4j-core`/`log4j-api` 2.24.3, `extentreports` 5.1.2, and `extentreports-cucumber7-adapter` 1.14.0). Configure `maven-surefire-plugin` 3.5.2 to read `${suiteXmlFile}`, set `dataproviderthreadcount=${threadCount}`, and forward `-Dheadless`, `-Dtest.data.format`, and `-Dextent.reporter.spark.out` to the forked JVM. See Section 3.3 for the full XML.

### Step 4: Configure Properties and Log4j2

Create the four resource files under `automation-project\src\test\resources\` (Section 3.5):

1. `config\config.properties` defines `base.url`, default `browser`, `headless`, timeouts (`explicit.wait.seconds=20`, `page.load.timeout.seconds=30`), `test.data.format=json`, paths to `contacts.json` and `contacts.xlsx`, `screenshot.dir=../screenshots`, and baseline `test.user.*` credentials.
2. `extent.properties` enables Spark reporting (`extent.reporter.spark.start=true`), points screenshot output to `../screenshots/` with relative link prefix `../../screenshots/`, and orders tabs `dashboard,test,category,exception,author,device,log`.
3. `cucumber.properties` sets `cucumber.publish.quiet=true` to suppress banner noise.
4. `log4j2.xml` sends INFO-level logs to both `Console` and `../logs/automation.log`.

### Step 5: Create Parameterized Test Data (`contacts.json` and `contacts.xlsx`)

Create `contacts.json` and `contacts.xlsx` in both `XX_Module_1\testdata\` and `automation-project\src\test\resources\testdata\`. Each record defines initial creation fields (`datasetKey`, `firstName`, `lastName`, `birthdate`, `email`, `phone`, `street1`, `street2`, `city`, `stateProvince`, `postalCode`, `country`) and update fields (`updFirstName`, `updLastName`, `updBirthdate`, `updEmail`, `updPhone`, `updStreet1`, `updStreet2`, `updCity`, `updStateProvince`, `updPostalCode`, `updCountry`). Use the JSON file and `GenerateContactsExcel.java` in Section 3.2, then run the PowerShell CLI commands shown there (or run `main` in your IDE) to write both `.xlsx` files.

### Step 6: Implement Config, Driver, Model, and Context Classes

Create the foundational Java classes in `src\test\java\com\contactlist\`:

1. `utils\FrameworkException.java` provides an unchecked exception carrying failure context.
2. `config\ConfigReader.java` loads `config.properties` from disk or classpath and gives `-D` system properties higher precedence in `ConfigReader.get(key)`.
3. `driver\DriverManager.java` manages `ThreadLocal<WebDriver>` and `ThreadLocal<String>` browser bindings, configures `pageLoadTimeout` and zero implicit wait, sets a 1920x1080 window size for Chrome, Edge, and Firefox, and implements the `msedgedriver.microsoft.com` fallback.
4. `models\ContactData.java` models every JSON/Excel field and implements `withUniqueSuffix(String)` to isolate parallel contact creation and edits while keeping names within the 20-character server limit.
5. `context\TestContext.java` stores the per-thread 6-character UUID suffix, active `Scenario`, `ContactData`, and `generatedEmail`.

### Step 7: Implement Shared Utility Libraries

Create the remaining utility classes in `src\test\java\com\contactlist\utils\`:

1. `WaitUtils.java` wraps `WebDriverWait` for visibility, clickability, URL substrings, URL suffix checks, non-empty async text (`waitForNonEmptyText`), non-empty input attributes (`waitForNonEmptyValue`), and browser alerts (`waitForAlert`).
2. `ElementUtils.java` provides `type` (with `CTRL+A` + `BACK_SPACE` fallback clearing across all three browsers), `click`, `getText`, `getNonEmptyText`, `getInputValue`, `acceptAlert`, and `findElements`.
3. `ScreenshotUtils.java` writes timestamped PNG files (`yyyyMMdd_HHmmss_SSS_<browser>_<label>.png`) into `../screenshots/` and attaches the bytes to the active Cucumber `Scenario`.
4. `TestDataReader.java` switches dynamically between Jackson JSON loading (`contacts.json`) and Apache POI Excel loading (`contacts.xlsx`) based on `test.data.format`.
5. `UserBootstrapClient.java` uses Java's `HttpClient` to verify or register the configured baseline user via `/users/login` and `/users`, and provisions isolated users for the logout scenario.

### Step 8: Implement the Page Object Model Layer

Create seven lightweight page classes in `src\test\java\com\contactlist\pages\`. Every constructor only binds `driver`, `waitUtils`, and `elementUtils` without navigating or waiting:

1. `BasePage.java` holds the shared `By.tagName("h1")` locator, `getHeadingText()`, and `getCurrentUrl()`.
2. `LoginPage.java` opens the base URL, logs in with `#email`, `#password`, and `#submit`, clicks `#signup`, and reads `#error`.
3. `AddUserPage.java` fills `#firstName`, `#lastName`, `#email`, `#password`, submits `#submit`, cancels with `#cancel`, and reads `#error`.
4. `ContactListPage.java` waits for `/contactList` and `table.contactTable`, clicks `#add-contact` or `#logout`, and dynamically iterates `tr.contactTableBodyRow` cells (`td[1]` name and `td[3]` email) in `isContactPresent(...)` and `openContactDetails(...)`.
5. `AddContactPage.java` populates all 11 contact fields, submits or cancels, and reads `#error`.
6. `ContactDetailsPage.java` waits for `#firstName` span text on `/contactDetails`, navigates to `EditContactPage`, deletes a contact and accepts the confirmation alert via `deleteAndConfirm()`, and exposes getters for all 11 span fields.
7. `EditContactPage.java` waits for async `GET /contacts/:id` pre-population via `waitForNonEmptyValue(FIRST_NAME_INPUT)`, submits `upd*` fields, or modifies `firstName` and clicks `#cancel`.

### Step 9: Implement Lifecycle Hooks, Step Definitions, and Feature Files

Create `hooks\Hooks.java`, `steps\AccountSteps.java`, `steps\ContactSteps.java`, `features\account_management.feature`, and `features\contact_crud.feature`:

1. `Hooks.java` initializes `TestContext` and `DriverManager` in `@Before(order = 0)`, captures a final `PASSED_` or `FAILED_` screenshot in `@After(order = 0)`, and always quits the driver and clears `TestContext` inside `finally`.
2. `AccountSteps.java` implements Sign Up, Valid Login, Isolated Logout, Invalid Password Login, and Duplicate Email Sign Up steps, capturing checkpoint screenshots and asserting `<h1>`, URLs, and exact `#error` banners with TestNG `Assert`.
3. `ContactSteps.java` loads parameterized `ContactData` records by index via `TestDataReader.getContactDataset(datasetIndex)`, applies `TestContext.get().getUniqueSuffix()`, drives all CRUD and validation flows, asserts every detail span, and captures checkpoint screenshots.
4. `account_management.feature` and `contact_crud.feature` organize the scenarios with `@Smoke`, `@Regression`, `@AccountSetup`, `@ContactCRUD`, and `@Validation` tags.

### Step 10: Implement TestNG Runners and XML Suites

Create the four runner classes (`BaseCucumberRunner`, `SmokeRunner`, `RegressionRunner`, `GroupRunner`) and four TestNG XML suites (`testng-smoke-chrome.xml`, `testng-regression-chrome.xml`, `testng-group-trigger.xml`, `testng-parallel-multibrowser.xml`). `BaseCucumberRunner` overrides `scenarios()` with `@DataProvider(parallel = true)` and binds the TestNG `<parameter name="browser">` onto each worker thread inside `@BeforeMethod(alwaysRun = true)`.

### Step 11: Add `XX_Module_1\README.md`

Create `XX_Module_1\README.md` documenting directory layout, prerequisites, JSON/Excel data parameterization, Cucumber tag taxonomy, execution commands, and the 15 scripting practices mapping table (Section 3.7).

### Step 12: Execute All Required Maven Test Suites

Run the suites from `XX_Module_1\automation-project\` using JDK 17 and Maven 3.8.5 (exact commands and verified results are in Section 4). Run Smoke (`8/8`), Regression (`5/5`), Group Trigger (`3/3`), Multi-Browser Parallel (`9/9`), and Smoke with `-Dtest.data.format=excel` (`8/8`).

### Step 13: Verify Reports, Logs, and Screenshots

Confirm that `XX_Module_1\reports\smoke-chrome\`, `XX_Module_1\reports\regression-chrome\`, `XX_Module_1\reports\group-trigger\`, `XX_Module_1\reports\multibrowser-parallel\`, `XX_Module_1\logs\`, and `XX_Module_1\screenshots\` all contain non-empty artifacts from passing runs.

### Step 14: Package Final Deliverables into `XX_Deliverables.zip`

After completing Modules 1, 2, and 3, create `State_Competition_XX_Deliverables\XX_Deliverables.zip` containing `XX_Module_1\`, `XX_Module_2\`, and `XX_Module_3\` at the archive root while excluding compiled `automation-project\target\classes\` and `automation-project\target\test-classes\` directories:

```powershell
python -c "
import os, zipfile
root = r'c:\Program Files (x86)\sahilaw\STLC\State_Competition_XX_Deliverables'
zip_path = os.path.join(root, 'XX_Deliverables.zip')
with zipfile.ZipFile(zip_path, 'w', zipfile.ZIP_DEFLATED) as zf:
    for mod in ['XX_Module_1', 'XX_Module_2', 'XX_Module_3']:
        mod_dir = os.path.join(root, mod)
        for dirpath, dirnames, filenames in os.walk(mod_dir):
            rel_dir = os.path.relpath(dirpath, root)
            if rel_dir.endswith(os.path.join('target', 'classes')) or rel_dir.endswith(os.path.join('target', 'test-classes')) or (os.path.sep + 'target' + os.path.sep + 'classes') in rel_dir or (os.path.sep + 'target' + os.path.sep + 'test-classes') in rel_dir:
                continue
            for fn in filenames:
                full = os.path.join(dirpath, fn)
                zf.write(full, os.path.relpath(full, root))
with zipfile.ZipFile(zip_path, 'r') as zf:
    assert zf.testzip() is None
print('Verified:', zip_path)
"
```

---

## 3. Complete A-to-Z Copy-Pasteable Source Files

Every file listing below matches the finalized files under `State_Competition_XX_Deliverables\XX_Module_1\` character for character.

### 3.1 Excel Scenario Workbook Generator (`Test_Scenarios_Contact_List_App.xlsx`)

Use this standalone Java class with Apache POI `5.3.0` (`poi-ooxml`) from `automation-project` dependencies if you want to generate `XX_Module_1\Test_Scenarios_Contact_List_App.xlsx` programmatically with all 14 scenarios (`TC_01` through `TC_14`):

```java
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;

public class GenerateScenarioWorkbook {
    public static void main(String[] args) throws Exception {
        String[][] rows = {
            {"Test Case ID", "Title", "Folder", "Steps", "Test Type", "Tags"},
            {"TC_01", "Verify user can sign up a new account and reach Contact List", "Account > Create Account",
                "1. Given the user is on the Contact List login page\n2. When the user navigates to the Sign Up page\n3. And the user submits valid registration details for a new unique account\n4. Then the user should be redirected to the Contact List page",
                "Smoke", "@Smoke @AccountSetup"},
            {"TC_02", "Verify user can log in with valid configured credentials", "Account > Login",
                "1. Given a registered user account exists for login\n2. And the user is on the Contact List login page\n3. When the user logs in with valid configured credentials\n4. Then the user should be redirected to the Contact List page",
                "Smoke", "@Smoke @AccountSetup"},
            {"TC_03", "Verify authenticated user can log out and return to login page", "Account > Logout",
                "1. Given the user is logged into an isolated Contact List session\n2. When the user clicks the Logout button\n3. Then the user should be returned to the Contact List login page",
                "Smoke", "@Smoke @AccountSetup"},
            {"TC_04", "Verify invalid password login displays error message", "Account > Validation",
                "1. Given a registered user account exists for login\n2. And the user is on the Contact List login page\n3. When the user attempts to log in with a valid email and invalid password\n4. Then the login error message should display \"Incorrect username or password\"",
                "Regression", "@Regression @AccountSetup @Validation"},
            {"TC_05", "Verify duplicate email registration is rejected with validation message", "Account > Validation",
                "1. Given a registered user account exists for login\n2. And the user is on the Contact List login page\n3. When the user navigates to the Sign Up page\n4. And the user submits registration details using an already registered email\n5. Then the sign up error message should contain \"Email address is already in use\"",
                "Regression", "@Regression @AccountSetup @Validation"},
            {"TC_06", "Verify creating a new contact from parameterized dataset 0", "Contacts > Create",
                "1. Given the user is logged into the Contact List application\n2. When the user creates a contact using dataset 0\n3. Then the created contact should appear in the contact list",
                "Smoke", "@Smoke @ContactCRUD"},
            {"TC_07", "Verify creating a new contact from parameterized dataset 1", "Contacts > Create",
                "1. Given the user is logged into the Contact List application\n2. When the user creates a contact using dataset 1\n3. Then the created contact should appear in the contact list",
                "Smoke", "@Smoke @ContactCRUD"},
            {"TC_08", "Verify created contact row appears dynamically in Contact List table", "Contacts > List",
                "1. Given the user is logged into the Contact List application\n2. When the user creates a contact using dataset 0\n3. Then the Contact List table displays the matching contact name and email",
                "Smoke", "@Smoke @ContactCRUD"},
            {"TC_09", "Verify user can open and view full Contact Details", "Contacts > Details",
                "1. Given the user has created a contact using dataset 0\n2. When the user opens the created contact from the contact list\n3. Then the contact details page should display the created contact information",
                "Smoke", "@Smoke @ContactCRUD"},
            {"TC_10", "Verify user can edit an existing contact with parameterized update data", "Contacts > Edit",
                "1. Given the user has created a contact using dataset 0\n2. And the user opens the created contact from the contact list\n3. When the user edits the contact using updated fields from dataset 0\n4. Then the contact details page should display the updated contact information",
                "Smoke", "@Smoke @ContactCRUD"},
            {"TC_11", "Verify user can delete an existing contact and confirm removal", "Contacts > Delete",
                "1. Given the user has created a contact using dataset 1\n2. And the user opens the created contact from the contact list\n3. When the user deletes the contact and confirms the alert\n4. Then the deleted contact should no longer appear in the contact list",
                "Smoke", "@Smoke @ContactCRUD"},
            {"TC_12", "Verify creating a contact without required lastName shows validation error", "Contacts > Validation",
                "1. Given the user is logged into the Contact List application\n2. When the user attempts to create a contact from dataset 0 without a last name\n3. Then the contact form error message should contain \"Path `lastName` is required.\"",
                "Regression", "@Regression @ContactCRUD @Validation"},
            {"TC_13", "Verify creating a contact with invalid email shows validation error", "Contacts > Validation",
                "1. Given the user is logged into the Contact List application\n2. When the user attempts to create a contact from dataset 0 with invalid email \"invalid-email-format\"\n3. Then the contact form error message should contain \"Email is invalid\"",
                "Regression", "@Regression @ContactCRUD @Validation"},
            {"TC_14", "Verify cancelling Edit Contact preserves original contact details", "Contacts > Validation",
                "1. Given the user has created a contact using dataset 1\n2. And the user opens the created contact from the contact list\n3. When the user starts editing the contact, modifies the first name, and cancels\n4. Then the contact details page should still display the created contact information",
                "Regression", "@Regression @ContactCRUD @Validation"}
        };

        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Test_Scenarios");
            CellStyle wrapStyle = wb.createCellStyle();
            wrapStyle.setWrapText(true);
            for (int r = 0; r < rows.length; r++) {
                Row row = sheet.createRow(r);
                for (int c = 0; c < rows[r].length; c++) {
                    Cell cell = row.createCell(c);
                    cell.setCellValue(rows[r][c]);
                    cell.setCellStyle(wrapStyle);
                }
            }
            for (int c = 0; c < 6; c++) {
                sheet.autoSizeColumn(c);
            }
            try (FileOutputStream fos = new FileOutputStream("../Test_Scenarios_Contact_List_App.xlsx")) {
                wb.write(fos);
            }
        }
    }
}
```

Save that class temporarily outside `src\test\java` (for example `$env:TEMP\GenerateScenarioWorkbook.java`) and run it from PowerShell inside `XX_Module_1\automation-project\` after creating `pom.xml`:

```powershell
$mvn = "C:\Users\HP\.m2\wrapper\dists\apache-maven-3.8.5-bin\5i5jha092a3i37g0paqnfr15e0\apache-maven-3.8.5\bin\mvn.cmd"
cd "c:\Program Files (x86)\sahilaw\STLC\State_Competition_XX_Deliverables\XX_Module_1\automation-project"
& $mvn -q test-compile dependency:build-classpath "-Dmdep.outputFile=$env:TEMP\m1_cp.txt"
$cp = Get-Content "$env:TEMP\m1_cp.txt"
java -cp $cp "$env:TEMP\GenerateScenarioWorkbook.java"
Remove-Item "$env:TEMP\m1_cp.txt" -ErrorAction SilentlyContinue
```

### 3.2 Parameterized Test Data (`contacts.json` and `contacts.xlsx` Generator)

Save `contacts.json` in both `XX_Module_1\testdata\contacts.json` and `XX_Module_1\automation-project\src\test\resources\testdata\contacts.json`:

```json
[
  {
    "datasetKey": "contact_one",
    "firstName": "Aarav",
    "lastName": "Sharma",
    "birthdate": "1994-05-14",
    "email": "aarav.sharma@example.com",
    "phone": "9876543210",
    "street1": "12 MG Road",
    "street2": "Suite 4B",
    "city": "Bengaluru",
    "stateProvince": "Karnataka",
    "postalCode": "560001",
    "country": "India",
    "updFirstName": "Aarav",
    "updLastName": "Verma",
    "updBirthdate": "1994-05-15",
    "updEmail": "aarav.verma@example.com",
    "updPhone": "9876501234",
    "updStreet1": "45 Indiranagar",
    "updStreet2": "Floor 2",
    "updCity": "Bengaluru",
    "updStateProvince": "Karnataka",
    "updPostalCode": "560038",
    "updCountry": "India"
  },
  {
    "datasetKey": "contact_two",
    "firstName": "Meera",
    "lastName": "Nair",
    "birthdate": "1996-11-22",
    "email": "meera.nair@example.com",
    "phone": "9123456789",
    "street1": "88 Marine Drive",
    "street2": "Apt 7C",
    "city": "Kochi",
    "stateProvince": "Kerala",
    "postalCode": "682011",
    "country": "India",
    "updFirstName": "Meera",
    "updLastName": "Menon",
    "updBirthdate": "1996-11-23",
    "updEmail": "meera.menon@example.com",
    "updPhone": "9123409876",
    "updStreet1": "102 Panampilly Nagar",
    "updStreet2": "Block A",
    "updCity": "Kochi",
    "updStateProvince": "Kerala",
    "updPostalCode": "682036",
    "updCountry": "India"
  }
]
```

Generate `contacts.xlsx` (sheet `Contacts`) in `XX_Module_1\testdata\contacts.xlsx` and `XX_Module_1\automation-project\src\test\resources\testdata\contacts.xlsx` using the exact 23 columns read by `TestDataReader.java`:

```java
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;

public class GenerateContactsExcel {
    public static void main(String[] args) throws Exception {
        String[] headers = {
            "datasetKey", "firstName", "lastName", "birthdate", "email", "phone",
            "street1", "street2", "city", "stateProvince", "postalCode", "country",
            "updFirstName", "updLastName", "updBirthdate", "updEmail", "updPhone",
            "updStreet1", "updStreet2", "updCity", "updStateProvince", "updPostalCode", "updCountry"
        };
        String[][] data = {
            {"contact_one", "Aarav", "Sharma", "1994-05-14", "aarav.sharma@example.com", "9876543210",
                "12 MG Road", "Suite 4B", "Bengaluru", "Karnataka", "560001", "India",
                "Aarav", "Verma", "1994-05-15", "aarav.verma@example.com", "9876501234",
                "45 Indiranagar", "Floor 2", "Bengaluru", "Karnataka", "560038", "India"},
            {"contact_two", "Meera", "Nair", "1996-11-22", "meera.nair@example.com", "9123456789",
                "88 Marine Drive", "Apt 7C", "Kochi", "Kerala", "682011", "India",
                "Meera", "Menon", "1996-11-23", "meera.menon@example.com", "9123409876",
                "102 Panampilly Nagar", "Block A", "Kochi", "Kerala", "682036", "India"}
        };

        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Contacts");
            Row headerRow = sheet.createRow(0);
            for (int c = 0; c < headers.length; c++) {
                headerRow.createCell(c).setCellValue(headers[c]);
            }
            for (int r = 0; r < data.length; r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < data[r].length; c++) {
                    row.createCell(c).setCellValue(data[r][c]);
                }
            }
            try (FileOutputStream fos1 = new FileOutputStream("../testdata/contacts.xlsx");
                 FileOutputStream fos2 = new FileOutputStream("src/test/resources/testdata/contacts.xlsx")) {
                wb.write(fos1);
                wb.write(fos2);
            }
        }
    }
}
```

Save that class temporarily outside `src\test\java` (for example `$env:TEMP\GenerateContactsExcel.java`) and run it from PowerShell inside `XX_Module_1\automation-project\`:

```powershell
$mvn = "C:\Users\HP\.m2\wrapper\dists\apache-maven-3.8.5-bin\5i5jha092a3i37g0paqnfr15e0\apache-maven-3.8.5\bin\mvn.cmd"
cd "c:\Program Files (x86)\sahilaw\STLC\State_Competition_XX_Deliverables\XX_Module_1\automation-project"
& $mvn -q test-compile dependency:build-classpath "-Dmdep.outputFile=$env:TEMP\m1_cp.txt"
$cp = Get-Content "$env:TEMP\m1_cp.txt"
java -cp $cp "$env:TEMP\GenerateContactsExcel.java"
Remove-Item "$env:TEMP\m1_cp.txt" -ErrorAction SilentlyContinue
```

### 3.3 Maven Project Object Model (`automation-project/pom.xml`)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.contactlist</groupId>
    <artifactId>contact-list-bdd-framework</artifactId>
    <version>1.0.0</version>
    <name>Contact List BDD Automation Framework</name>

    <properties>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <selenium.version>4.27.0</selenium.version>
        <cucumber.version>7.20.1</cucumber.version>
        <testng.version>7.10.2</testng.version>
        <jackson.version>2.18.2</jackson.version>
        <poi.version>5.3.0</poi.version>
        <log4j.version>2.24.3</log4j.version>
        <extentreports.version>5.1.2</extentreports.version>
        <extent.cucumber.adapter.version>1.14.0</extent.cucumber.adapter.version>
        <suiteXmlFile>testng-smoke-chrome.xml</suiteXmlFile>
        <threadCount>2</threadCount>
        <headless>true</headless>
        <test.data.format>json</test.data.format>
        <extent.reporter.spark.out>../reports/extent-report.html</extent.reporter.spark.out>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.seleniumhq.selenium</groupId>
            <artifactId>selenium-java</artifactId>
            <version>${selenium.version}</version>
        </dependency>
        <dependency>
            <groupId>io.cucumber</groupId>
            <artifactId>cucumber-java</artifactId>
            <version>${cucumber.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>io.cucumber</groupId>
            <artifactId>cucumber-testng</artifactId>
            <version>${cucumber.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.testng</groupId>
            <artifactId>testng</artifactId>
            <version>${testng.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
            <version>${jackson.version}</version>
        </dependency>
        <dependency>
            <groupId>org.apache.poi</groupId>
            <artifactId>poi-ooxml</artifactId>
            <version>${poi.version}</version>
        </dependency>
        <dependency>
            <groupId>org.apache.logging.log4j</groupId>
            <artifactId>log4j-core</artifactId>
            <version>${log4j.version}</version>
        </dependency>
        <dependency>
            <groupId>org.apache.logging.log4j</groupId>
            <artifactId>log4j-api</artifactId>
            <version>${log4j.version}</version>
        </dependency>
        <dependency>
            <groupId>com.aventstack</groupId>
            <artifactId>extentreports</artifactId>
            <version>${extentreports.version}</version>
        </dependency>
        <dependency>
            <groupId>tech.grasshopper</groupId>
            <artifactId>extentreports-cucumber7-adapter</artifactId>
            <version>${extent.cucumber.adapter.version}</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.13.0</version>
                <configuration>
                    <release>17</release>
                </configuration>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.5.2</version>
                <configuration>
                    <suiteXmlFiles>
                        <suiteXmlFile>${suiteXmlFile}</suiteXmlFile>
                    </suiteXmlFiles>
                    <properties>
                        <property>
                            <name>dataproviderthreadcount</name>
                            <value>${threadCount}</value>
                        </property>
                    </properties>
                    <systemPropertyVariables>
                        <headless>${headless}</headless>
                        <test.data.format>${test.data.format}</test.data.format>
                        <extent.reporter.spark.out>${extent.reporter.spark.out}</extent.reporter.spark.out>
                    </systemPropertyVariables>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

### 3.4 TestNG Suite XML Files

#### `automation-project/testng-smoke-chrome.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="SmokeChromeSuite" parallel="methods" data-provider-thread-count="2">
    <parameter name="browser" value="chrome"/>
    <test name="ChromeSmokeTests">
        <classes>
            <class name="com.contactlist.runners.SmokeRunner"/>
        </classes>
    </test>
</suite>
```

#### `automation-project/testng-regression-chrome.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="RegressionChromeSuite" parallel="methods" data-provider-thread-count="2">
    <parameter name="browser" value="chrome"/>
    <test name="ChromeRegressionTests">
        <classes>
            <class name="com.contactlist.runners.RegressionRunner"/>
        </classes>
    </test>
</suite>
```

#### `automation-project/testng-group-trigger.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="GroupTriggerSuite" parallel="methods" data-provider-thread-count="2">
    <parameter name="browser" value="chrome"/>
    <test name="GroupTriggerTests">
        <classes>
            <class name="com.contactlist.runners.GroupRunner"/>
        </classes>
    </test>
</suite>
```

#### `automation-project/testng-parallel-multibrowser.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="MultiBrowserParallelSuite" parallel="tests" thread-count="3" data-provider-thread-count="1">
    <test name="ChromeTests">
        <parameter name="browser" value="chrome"/>
        <classes>
            <class name="com.contactlist.runners.GroupRunner"/>
        </classes>
    </test>
    <test name="EdgeTests">
        <parameter name="browser" value="edge"/>
        <classes>
            <class name="com.contactlist.runners.GroupRunner"/>
        </classes>
    </test>
    <test name="FirefoxTests">
        <parameter name="browser" value="firefox"/>
        <classes>
            <class name="com.contactlist.runners.GroupRunner"/>
        </classes>
    </test>
</suite>
```

### 3.5 Resource Configuration and Feature Files

#### `automation-project/src/test/resources/config/config.properties`

```properties
base.url=https://thinking-tester-contact-list.herokuapp.com
browser=chrome
headless=true
explicit.wait.seconds=20
page.load.timeout.seconds=30
test.data.format=json
test.data.json.path=src/test/resources/testdata/contacts.json
test.data.excel.path=src/test/resources/testdata/contacts.xlsx
screenshot.dir=../screenshots
test.user.firstName=State
test.user.lastName=Competitor
test.user.email=indiskills_ui_2025_xx@example.com
test.user.password=SkillPass@2025
```

#### `automation-project/src/test/resources/extent.properties`

```properties
extent.reporter.spark.start=true
screenshot.dir=../screenshots/
screenshot.rel.path=../../screenshots/
extent.reporter.spark.vieworder=dashboard,test,category,exception,author,device,log
```

#### `automation-project/src/test/resources/cucumber.properties`

```properties
cucumber.publish.quiet=true
```

#### `automation-project/src/test/resources/log4j2.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<Configuration status="WARN">
    <Appenders>
        <Console name="Console" target="SYSTEM_OUT">
            <PatternLayout pattern="%d{yyyy-MM-dd HH:mm:ss.SSS} [%t] %-5level %logger{36} - %msg%n"/>
        </Console>
        <File name="FileLogger" fileName="../logs/automation.log" append="true">
            <PatternLayout pattern="%d{yyyy-MM-dd HH:mm:ss.SSS} [%t] %-5level %logger{36} - %msg%n"/>
        </File>
    </Appenders>
    <Loggers>
        <Root level="info">
            <AppenderRef ref="Console"/>
            <AppenderRef ref="FileLogger"/>
        </Root>
    </Loggers>
</Configuration>
```

#### `automation-project/src/test/resources/features/account_management.feature`

```gherkin
@AccountSetup
Feature: User Account Management
  As a Contact List user
  I want to sign up, log in, log out, and receive validation errors for invalid account operations
  So that my contact workspace remains accessible and protected

  @Smoke @AccountSetup
  Scenario: Sign up a new user account and reach the contact list
    Given the user is on the Contact List login page
    When the user navigates to the Sign Up page
    And the user submits valid registration details for a new unique account
    Then the user should be redirected to the Contact List page

  @Smoke @AccountSetup
  Scenario: Log in with valid user credentials
    Given a registered user account exists for login
    And the user is on the Contact List login page
    When the user logs in with valid configured credentials
    Then the user should be redirected to the Contact List page

  @Smoke @AccountSetup
  Scenario: Log out from the Contact List page returns to the login page
    Given the user is logged into an isolated Contact List session
    When the user clicks the Logout button
    Then the user should be returned to the Contact List login page

  @Regression @AccountSetup @Validation
  Scenario: Reject login with an invalid password
    Given a registered user account exists for login
    And the user is on the Contact List login page
    When the user attempts to log in with a valid email and invalid password
    Then the login error message should display "Incorrect username or password"

  @Regression @AccountSetup @Validation
  Scenario: Reject sign up when email address is already in use
    Given a registered user account exists for login
    And the user is on the Contact List login page
    When the user navigates to the Sign Up page
    And the user submits registration details using an already registered email
    Then the sign up error message should contain "Email address is already in use"
```

#### `automation-project/src/test/resources/features/contact_crud.feature`

```gherkin
@ContactCRUD
Feature: Contact List CRUD Operations and Validation
  As an authenticated Contact List user
  I want to create, view, edit, delete, and validate contacts using parameterized test data
  So that my address book stays accurate across all workflows

  Background:
    Given the user is logged into the Contact List application

  @Smoke @ContactCRUD
  Scenario Outline: Create a new contact from parameterized dataset
    When the user creates a contact using dataset <datasetIndex>
    Then the created contact should appear in the contact list

    Examples:
      | datasetIndex |
      | 0            |
      | 1            |

  @Smoke @ContactCRUD
  Scenario: View existing contact details from the contact list
    Given the user has created a contact using dataset 0
    When the user opens the created contact from the contact list
    Then the contact details page should display the created contact information

  @Smoke @ContactCRUD
  Scenario: Edit an existing contact using parameterized update fields
    Given the user has created a contact using dataset 0
    And the user opens the created contact from the contact list
    When the user edits the contact using updated fields from dataset 0
    Then the contact details page should display the updated contact information

  @Smoke @ContactCRUD
  Scenario: Delete an existing contact and verify removal
    Given the user has created a contact using dataset 1
    And the user opens the created contact from the contact list
    When the user deletes the contact and confirms the alert
    Then the deleted contact should no longer appear in the contact list

  @Regression @ContactCRUD @Validation
  Scenario: Reject creating a contact without a required last name
    When the user attempts to create a contact from dataset 0 without a last name
    Then the contact form error message should contain "Path `lastName` is required."

  @Regression @ContactCRUD @Validation
  Scenario: Reject creating a contact with an invalid email format
    When the user attempts to create a contact from dataset 0 with invalid email "invalid-email-format"
    Then the contact form error message should contain "Email is invalid"

  @Regression @ContactCRUD @Validation
  Scenario: Cancel editing a contact preserves original details
    Given the user has created a contact using dataset 1
    And the user opens the created contact from the contact list
    When the user starts editing the contact, modifies the first name, and cancels
    Then the contact details page should still display the created contact information
```

### 3.6 Core Java Classes: Config, Driver, Model, Context, and Utilities

#### `automation-project/src/test/java/com/contactlist/config/ConfigReader.java`

```java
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
```

#### `automation-project/src/test/java/com/contactlist/driver/DriverManager.java`

```java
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
```

#### `automation-project/src/test/java/com/contactlist/models/ContactData.java`

```java
package com.contactlist.models;

/**
 * Strongly typed model representing a parameterized contact dataset with
 * initial creation values and update values.
 */
public class ContactData {

    private String datasetKey;
    private String firstName;
    private String lastName;
    private String birthdate;
    private String email;
    private String phone;
    private String street1;
    private String street2;
    private String city;
    private String stateProvince;
    private String postalCode;
    private String country;

    private String updFirstName;
    private String updLastName;
    private String updBirthdate;
    private String updEmail;
    private String updPhone;
    private String updStreet1;
    private String updStreet2;
    private String updCity;
    private String updStateProvince;
    private String updPostalCode;
    private String updCountry;

    /**
     * Default constructor required by Jackson deserialization.
     */
    public ContactData() {
    }

    /**
     * Creates an isolated copy with a runtime-unique suffix applied to names and emails
     * so parallel scenarios sharing an account never match each other's rows.
     *
     * @param suffix short alphanumeric suffix
     * @return new isolated {@link ContactData} instance
     */
    public ContactData withUniqueSuffix(String suffix) {
        ContactData copy = new ContactData();
        copy.datasetKey = this.datasetKey;
        copy.firstName = appendSuffix(this.firstName, suffix);
        copy.lastName = appendSuffix(this.lastName, suffix);
        copy.birthdate = this.birthdate;
        copy.email = injectEmailSuffix(this.email, suffix);
        copy.phone = this.phone;
        copy.street1 = this.street1;
        copy.street2 = this.street2;
        copy.city = this.city;
        copy.stateProvince = this.stateProvince;
        copy.postalCode = this.postalCode;
        copy.country = this.country;

        copy.updFirstName = appendSuffix(this.updFirstName, suffix);
        copy.updLastName = appendSuffix(this.updLastName, suffix);
        copy.updBirthdate = this.updBirthdate;
        copy.updEmail = injectEmailSuffix(this.updEmail, suffix);
        copy.updPhone = this.updPhone;
        copy.updStreet1 = this.updStreet1;
        copy.updStreet2 = this.updStreet2;
        copy.updCity = this.updCity;
        copy.updStateProvince = this.updStateProvince;
        copy.updPostalCode = this.updPostalCode;
        copy.updCountry = this.updCountry;
        return copy;
    }

    private static String appendSuffix(String value, String suffix) {
        if (value == null || value.isBlank()) {
            return value;
        }
        // Contact List API enforces a 20-character maximum on firstName and lastName.
        String candidate = value + "_" + suffix;
        return candidate.length() <= 20 ? candidate : candidate.substring(0, 20);
    }

    private static String injectEmailSuffix(String emailValue, String suffix) {
        if (emailValue == null || !emailValue.contains("@")) {
            return emailValue;
        }
        int atIndex = emailValue.indexOf('@');
        return emailValue.substring(0, atIndex) + "+" + suffix + emailValue.substring(atIndex);
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getUpdatedFullName() {
        return updFirstName + " " + updLastName;
    }

    public String getDatasetKey() {
        return datasetKey;
    }

    public void setDatasetKey(String datasetKey) {
        this.datasetKey = datasetKey;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getBirthdate() {
        return birthdate;
    }

    public void setBirthdate(String birthdate) {
        this.birthdate = birthdate;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getStreet1() {
        return street1;
    }

    public void setStreet1(String street1) {
        this.street1 = street1;
    }

    public String getStreet2() {
        return street2;
    }

    public void setStreet2(String street2) {
        this.street2 = street2;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getStateProvince() {
        return stateProvince;
    }

    public void setStateProvince(String stateProvince) {
        this.stateProvince = stateProvince;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getUpdFirstName() {
        return updFirstName;
    }

    public void setUpdFirstName(String updFirstName) {
        this.updFirstName = updFirstName;
    }

    public String getUpdLastName() {
        return updLastName;
    }

    public void setUpdLastName(String updLastName) {
        this.updLastName = updLastName;
    }

    public String getUpdBirthdate() {
        return updBirthdate;
    }

    public void setUpdBirthdate(String updBirthdate) {
        this.updBirthdate = updBirthdate;
    }

    public String getUpdEmail() {
        return updEmail;
    }

    public void setUpdEmail(String updEmail) {
        this.updEmail = updEmail;
    }

    public String getUpdPhone() {
        return updPhone;
    }

    public void setUpdPhone(String updPhone) {
        this.updPhone = updPhone;
    }

    public String getUpdStreet1() {
        return updStreet1;
    }

    public void setUpdStreet1(String updStreet1) {
        this.updStreet1 = updStreet1;
    }

    public String getUpdStreet2() {
        return updStreet2;
    }

    public void setUpdStreet2(String updStreet2) {
        this.updStreet2 = updStreet2;
    }

    public String getUpdCity() {
        return updCity;
    }

    public void setUpdCity(String updCity) {
        this.updCity = updCity;
    }

    public String getUpdStateProvince() {
        return updStateProvince;
    }

    public void setUpdStateProvince(String updStateProvince) {
        this.updStateProvince = updStateProvince;
    }

    public String getUpdPostalCode() {
        return updPostalCode;
    }

    public void setUpdPostalCode(String updPostalCode) {
        this.updPostalCode = updPostalCode;
    }

    public String getUpdCountry() {
        return updCountry;
    }

    public void setUpdCountry(String updCountry) {
        this.updCountry = updCountry;
    }
}
```

#### `automation-project/src/test/java/com/contactlist/context/TestContext.java`

```java
package com.contactlist.context;

import com.contactlist.models.ContactData;
import io.cucumber.java.Scenario;

import java.util.UUID;

/**
 * Thread-scoped scenario state container holding runtime-isolated contact data,
 * generated credentials, and the active Cucumber {@link Scenario} reference.
 */
public class TestContext {

    private static final ThreadLocal<TestContext> CONTEXT_THREAD_LOCAL = new ThreadLocal<>();

    private final String uniqueSuffix;
    private Scenario scenario;
    private ContactData activeContact;
    private String generatedEmail;

    private TestContext() {
        this.uniqueSuffix = UUID.randomUUID().toString().replace("-", "").substring(0, 6);
    }

    /**
     * Initializes a fresh {@link TestContext} bound to the current worker thread.
     *
     * @param scenario active Cucumber scenario
     */
    public static void init(Scenario scenario) {
        TestContext ctx = new TestContext();
        ctx.scenario = scenario;
        CONTEXT_THREAD_LOCAL.set(ctx);
    }

    /**
     * Returns the {@link TestContext} associated with the current worker thread.
     *
     * @return current scenario context
     */
    public static TestContext get() {
        TestContext ctx = CONTEXT_THREAD_LOCAL.get();
        if (ctx == null) {
            throw new IllegalStateException("TestContext is not initialized for thread " + Thread.currentThread().getName());
        }
        return ctx;
    }

    /**
     * Removes the thread-bound context after scenario teardown.
     */
    public static void clear() {
        CONTEXT_THREAD_LOCAL.remove();
    }

    public String getUniqueSuffix() {
        return uniqueSuffix;
    }

    public Scenario getScenario() {
        return scenario;
    }

    public ContactData getActiveContact() {
        return activeContact;
    }

    public void setActiveContact(ContactData activeContact) {
        this.activeContact = activeContact;
    }

    public String getGeneratedEmail() {
        return generatedEmail;
    }

    public void setGeneratedEmail(String generatedEmail) {
        this.generatedEmail = generatedEmail;
    }
}
```

#### `automation-project/src/test/java/com/contactlist/utils/FrameworkException.java`

```java
package com.contactlist.utils;

/**
 * Unchecked framework exception used to surface contextual failures across
 * configuration loading, WebDriver lifecycle, test data parsing, and page interactions.
 */
public class FrameworkException extends RuntimeException {

    /**
     * Creates a framework exception with a descriptive context message.
     *
     * @param message failure context description
     */
    public FrameworkException(String message) {
        super(message);
    }

    /**
     * Creates a framework exception wrapping an underlying cause.
     *
     * @param message failure context description
     * @param cause   root exception
     */
    public FrameworkException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

#### `automation-project/src/test/java/com/contactlist/utils/WaitUtils.java`

```java
package com.contactlist.utils;

import com.contactlist.config.ConfigReader;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Reusable explicit wait utilities built on {@link WebDriverWait} and {@link ExpectedConditions}
 * to guarantee synchronization without fixed sleeps.
 */
public class WaitUtils {

    private final WebDriver driver;
    private final WebDriverWait wait;

    /**
     * Creates a wait helper bound to the provided WebDriver using the configured explicit timeout.
     *
     * @param driver active WebDriver instance
     */
    public WaitUtils(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getExplicitWaitSeconds()));
    }

    public WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public List<WebElement> waitForAllPresent(By locator) {
        return wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
    }

    public WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public void waitForUrlContains(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }

    public void waitForUrlPathEquals(String expectedPathSuffix) {
        wait.until(d -> {
            String currentUrl = d.getCurrentUrl();
            return currentUrl != null && (currentUrl.endsWith(expectedPathSuffix) || currentUrl.endsWith(expectedPathSuffix + "/"));
        });
    }

    /**
     * Waits until an element becomes visible and contains non-blank text,
     * handling asynchronous fetch-driven DOM updates such as error banners and detail spans.
     *
     * @param locator target element locator
     * @return trimmed non-blank text
     */
    public String waitForNonEmptyText(By locator) {
        return wait.until(d -> {
            WebElement el = d.findElement(locator);
            if (!el.isDisplayed()) {
                return null;
            }
            String text = el.getText();
            return (text != null && !text.isBlank()) ? text.trim() : null;
        });
    }

    /**
     * Waits until an input element has a non-empty {@code value} attribute,
     * preventing Selenium edits from racing with async {@code fetch()} form pre-population.
     *
     * @param locator input locator
     * @return current non-empty value
     */
    public String waitForNonEmptyValue(By locator) {
        return wait.until(d -> {
            WebElement el = d.findElement(locator);
            String value = el.getAttribute("value");
            return (value != null && !value.isBlank()) ? value : null;
        });
    }

    public Alert waitForAlert() {
        return wait.until(ExpectedConditions.alertIsPresent());
    }
}
```

#### `automation-project/src/test/java/com/contactlist/utils/ElementUtils.java`

```java
package com.contactlist.utils;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Common UI element interaction library wrapping explicit waits and contextual exception reporting.
 */
public class ElementUtils {

    private final WebDriver driver;
    private final WaitUtils waitUtils;

    /**
     * Creates an interaction helper for a page instance.
     *
     * @param driver    active WebDriver
     * @param waitUtils synchronized wait helper
     */
    public ElementUtils(WebDriver driver, WaitUtils waitUtils) {
        this.driver = driver;
        this.waitUtils = waitUtils;
    }

    /**
     * Clears an input field reliably and types the provided text when non-null.
     *
     * @param locator target input locator
     * @param text    value to enter
     */
    public void type(By locator, String text) {
        if (text == null) {
            return;
        }
        try {
            WebElement element = waitUtils.waitForVisible(locator);
            element.click();
            element.clear();
            // Fallback select-all clears any residual characters across Chrome, Edge, and Firefox.
            String existing = element.getAttribute("value");
            if (existing != null && !existing.isEmpty()) {
                element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
            }
            if (!text.isEmpty()) {
                element.sendKeys(text);
            }
        } catch (Exception e) {
            throw new FrameworkException("Failed to type into element " + locator, e);
        }
    }

    /**
     * Waits until an element is clickable and clicks it.
     *
     * @param locator target clickable locator
     */
    public void click(By locator) {
        try {
            WebElement element = waitUtils.waitForClickable(locator);
            element.click();
        } catch (Exception e) {
            throw new FrameworkException("Failed to click element " + locator, e);
        }
    }

    /**
     * Reads trimmed visible text from a located element.
     *
     * @param locator target element locator
     * @return trimmed visible text
     */
    public String getText(By locator) {
        try {
            return waitUtils.waitForVisible(locator).getText().trim();
        } catch (Exception e) {
            throw new FrameworkException("Failed to read text from element " + locator, e);
        }
    }

    /**
     * Waits for an element to become non-empty and returns its trimmed text.
     *
     * @param locator target element locator
     * @return non-empty trimmed text
     */
    public String getNonEmptyText(By locator) {
        try {
            return waitUtils.waitForNonEmptyText(locator);
        } catch (Exception e) {
            throw new FrameworkException("Timed out waiting for non-empty text in element " + locator, e);
        }
    }

    /**
     * Reads the current {@code value} attribute of an input field.
     *
     * @param locator input locator
     * @return input value or empty string
     */
    public String getInputValue(By locator) {
        try {
            String value = waitUtils.waitForVisible(locator).getAttribute("value");
            return value == null ? "" : value.trim();
        } catch (Exception e) {
            throw new FrameworkException("Failed to read value attribute from " + locator, e);
        }
    }

    /**
     * Accepts a JavaScript confirmation or alert dialog and returns its message text.
     *
     * @return alert dialog text
     */
    public String acceptAlert() {
        try {
            Alert alert = waitUtils.waitForAlert();
            String alertText = alert.getText();
            alert.accept();
            return alertText;
        } catch (Exception e) {
            throw new FrameworkException("Failed while accepting browser alert dialog", e);
        }
    }

    /**
     * Returns all elements currently matching the locator without failing if none exist.
     *
     * @param locator target locator
     * @return list of matching elements
     */
    public List<WebElement> findElements(By locator) {
        try {
            return driver.findElements(locator);
        } catch (Exception e) {
            throw new FrameworkException("Failed querying elements for locator " + locator, e);
        }
    }
}
```

#### `automation-project/src/test/java/com/contactlist/utils/ScreenshotUtils.java`

```java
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
```

#### `automation-project/src/test/java/com/contactlist/utils/TestDataReader.java`

```java
package com.contactlist.utils;

import com.contactlist.config.ConfigReader;
import com.contactlist.models.ContactData;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Dynamic test data reader supporting both JSON and Excel ({@code .xlsx}) contact datasets,
 * selectable via {@code test.data.format=json|excel}.
 */
public final class TestDataReader {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final DataFormatter DATA_FORMATTER = new DataFormatter();

    private TestDataReader() {
    }

    /**
     * Loads all contact datasets using the configured format ({@code json} or {@code excel}).
     *
     * @return non-empty list of {@link ContactData} records
     */
    public static List<ContactData> loadContactDatasets() {
        String format = ConfigReader.getTestDataFormat().toLowerCase(Locale.ROOT);
        switch (format) {
            case "json":
                return readFromJson(ConfigReader.getTestDataJsonPath());
            case "excel":
            case "xlsx":
                return readFromExcel(ConfigReader.getTestDataExcelPath());
            default:
                throw new FrameworkException("Unsupported test.data.format: " + format);
        }
    }

    /**
     * Retrieves a single contact dataset by zero-based index.
     *
     * @param index zero-based dataset index
     * @return matching {@link ContactData}
     */
    public static ContactData getContactDataset(int index) {
        List<ContactData> datasets = loadContactDatasets();
        if (index < 0 || index >= datasets.size()) {
            throw new FrameworkException("Contact dataset index " + index + " out of bounds (size=" + datasets.size() + ")");
        }
        return datasets.get(index);
    }

    private static List<ContactData> readFromJson(String jsonPath) {
        Path path = Paths.get(jsonPath);
        if (!Files.exists(path)) {
            throw new FrameworkException("JSON test data file not found: " + path.toAbsolutePath());
        }
        try (InputStream in = Files.newInputStream(path)) {
            List<ContactData> data = OBJECT_MAPPER.readValue(in, new TypeReference<>() {
            });
            if (data == null || data.isEmpty()) {
                throw new FrameworkException("JSON test data file contains no records: " + path);
            }
            return data;
        } catch (IOException e) {
            throw new FrameworkException("Failed reading JSON test data from " + path, e);
        }
    }

    private static List<ContactData> readFromExcel(String excelPath) {
        Path path = Paths.get(excelPath);
        if (!Files.exists(path)) {
            throw new FrameworkException("Excel test data file not found: " + path.toAbsolutePath());
        }
        try (InputStream in = Files.newInputStream(path); Workbook workbook = new XSSFWorkbook(in)) {
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new FrameworkException("Excel test data sheet has no header row: " + path);
            }

            Map<String, Integer> headers = new HashMap<>();
            for (int c = 0; c < headerRow.getLastCellNum(); c++) {
                String name = DATA_FORMATTER.formatCellValue(headerRow.getCell(c)).trim();
                if (!name.isEmpty()) {
                    headers.put(name, c);
                }
            }

            List<ContactData> records = new ArrayList<>();
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null || cell(row, headers, "firstName").isEmpty()) {
                    continue;
                }
                ContactData item = new ContactData();
                item.setDatasetKey(cell(row, headers, "datasetKey"));
                item.setFirstName(cell(row, headers, "firstName"));
                item.setLastName(cell(row, headers, "lastName"));
                item.setBirthdate(cell(row, headers, "birthdate"));
                item.setEmail(cell(row, headers, "email"));
                item.setPhone(cell(row, headers, "phone"));
                item.setStreet1(cell(row, headers, "street1"));
                item.setStreet2(cell(row, headers, "street2"));
                item.setCity(cell(row, headers, "city"));
                item.setStateProvince(cell(row, headers, "stateProvince"));
                item.setPostalCode(cell(row, headers, "postalCode"));
                item.setCountry(cell(row, headers, "country"));
                item.setUpdFirstName(cell(row, headers, "updFirstName"));
                item.setUpdLastName(cell(row, headers, "updLastName"));
                item.setUpdBirthdate(cell(row, headers, "updBirthdate"));
                item.setUpdEmail(cell(row, headers, "updEmail"));
                item.setUpdPhone(cell(row, headers, "updPhone"));
                item.setUpdStreet1(cell(row, headers, "updStreet1"));
                item.setUpdStreet2(cell(row, headers, "updStreet2"));
                item.setUpdCity(cell(row, headers, "updCity"));
                item.setUpdStateProvince(cell(row, headers, "updStateProvince"));
                item.setUpdPostalCode(cell(row, headers, "updPostalCode"));
                item.setUpdCountry(cell(row, headers, "updCountry"));
                records.add(item);
            }

            if (records.isEmpty()) {
                throw new FrameworkException("Excel test data sheet contains no rows: " + path);
            }
            return records;
        } catch (IOException e) {
            throw new FrameworkException("Failed reading Excel test data from " + path, e);
        }
    }

    private static String cell(Row row, Map<String, Integer> headers, String columnName) {
        Integer idx = headers.get(columnName);
        if (idx == null) {
            return "";
        }
        return DATA_FORMATTER.formatCellValue(row.getCell(idx)).trim();
    }
}
```

#### `automation-project/src/test/java/com/contactlist/utils/UserBootstrapClient.java`

```java
package com.contactlist.utils;

import com.contactlist.config.ConfigReader;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

/**
 * Ensures the configured baseline user exists on the live Heroku Contact List application
 * even after periodic database purges.
 */
public final class UserBootstrapClient {

    private static final Logger LOG = LogManager.getLogger(UserBootstrapClient.class);
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();
    private static volatile boolean userVerified = false;

    private UserBootstrapClient() {
    }

    /**
     * Verifies via {@code POST /users/login} that the configured test user can authenticate,
     * falling back to {@code POST /users} registration if the database was purged.
     */
    public static synchronized void ensureConfiguredUserExists() {
        if (userVerified) {
            return;
        }
        String baseUrl = ConfigReader.getBaseUrl();
        String email = ConfigReader.getTestUserEmail();
        String password = ConfigReader.getTestUserPassword();

        try {
            int loginStatus = postJson(baseUrl + "/users/login", Map.of(
                    "email", email,
                    "password", password
            ));
            if (loginStatus == 200) {
                LOG.info("Configured test user verified via /users/login: {}", email);
                userVerified = true;
                return;
            }

            LOG.info("Login check returned {} for {}; registering configured test user", loginStatus, email);
            int createStatus = postJson(baseUrl + "/users", Map.of(
                    "firstName", ConfigReader.getTestUserFirstName(),
                    "lastName", ConfigReader.getTestUserLastName(),
                    "email", email,
                    "password", password
            ));
            if (createStatus == 201) {
                LOG.info("Registered configured test user: {}", email);
                userVerified = true;
                return;
            }
            throw new FrameworkException("Unable to bootstrap configured test user (login="
                    + loginStatus + ", signup=" + createStatus + ")");
        } catch (FrameworkException e) {
            throw e;
        } catch (Exception e) {
            throw new FrameworkException("Failed bootstrapping configured test user: " + email, e);
        }
    }

    /**
     * Registers a fresh unique user via {@code POST /users} for isolated session tests such as logout.
     *
     * @param email    unique email address
     * @param password account password
     */
    public static void registerIsolatedUser(String email, String password) {
        try {
            int createStatus = postJson(ConfigReader.getBaseUrl() + "/users", Map.of(
                    "firstName", ConfigReader.getTestUserFirstName(),
                    "lastName", ConfigReader.getTestUserLastName(),
                    "email", email,
                    "password", password
            ));
            if (createStatus != 201) {
                throw new FrameworkException("Unable to register isolated user " + email + " (status=" + createStatus + ")");
            }
            LOG.info("Provisioned isolated session user: {}", email);
        } catch (FrameworkException e) {
            throw e;
        } catch (Exception e) {
            throw new FrameworkException("Failed registering isolated user: " + email, e);
        }
    }

    private static int postJson(String url, Map<String, String> payload) throws Exception {
        String body = OBJECT_MAPPER.writeValueAsString(payload);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        return response.statusCode();
    }
}
```

### 3.7 Page Object Classes (`pages/`)

#### `automation-project/src/test/java/com/contactlist/pages/BasePage.java`

```java
package com.contactlist.pages;

import com.contactlist.utils.ElementUtils;
import com.contactlist.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Lightweight base page object assigning shared driver and utility collaborators
 * without performing navigation or waits inside constructors.
 */
public abstract class BasePage {

    protected static final By HEADING = By.tagName("h1");

    protected final WebDriver driver;
    protected final WaitUtils waitUtils;
    protected final ElementUtils elementUtils;

    /**
     * Assigns WebDriver and reusable helper instances.
     *
     * @param driver active WebDriver
     */
    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
        this.elementUtils = new ElementUtils(driver, this.waitUtils);
    }

    /**
     * Returns the visible {@code <h1>} heading text for page identity verification.
     *
     * @return trimmed heading text
     */
    public String getHeadingText() {
        return elementUtils.getNonEmptyText(HEADING);
    }

    /**
     * Returns the current browser URL.
     *
     * @return current URL string
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
```

#### `automation-project/src/test/java/com/contactlist/pages/LoginPage.java`

```java
package com.contactlist.pages;

import com.contactlist.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page object for the Contact List login page ({@code /} and {@code /login}).
 */
public class LoginPage extends BasePage {

    private static final By EMAIL_INPUT = By.id("email");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By SUBMIT_BUTTON = By.id("submit");
    private static final By SIGNUP_BUTTON = By.id("signup");
    private static final By ERROR_BANNER = By.id("error");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Opens the configured application base URL and waits for the login form.
     *
     * @return current {@link LoginPage}
     */
    public LoginPage open() {
        driver.get(ConfigReader.getBaseUrl());
        waitUntilLoaded();
        return this;
    }

    /**
     * Waits until the login form inputs and heading are visible.
     */
    public void waitUntilLoaded() {
        waitUtils.waitForVisible(EMAIL_INPUT);
        waitUtils.waitForVisible(SUBMIT_BUTTON);
    }

    /**
     * Enters credentials and clicks Submit.
     *
     * @param email    user email
     * @param password user password
     */
    public void login(String email, String password) {
        elementUtils.type(EMAIL_INPUT, email);
        elementUtils.type(PASSWORD_INPUT, password);
        elementUtils.click(SUBMIT_BUTTON);
    }

    /**
     * Navigates to the Add User registration page.
     *
     * @return initialized {@link AddUserPage}
     */
    public AddUserPage clickSignUp() {
        elementUtils.click(SIGNUP_BUTTON);
        AddUserPage addUserPage = new AddUserPage(driver);
        addUserPage.waitUntilLoaded();
        return addUserPage;
    }

    /**
     * Waits for and returns the login validation error message.
     *
     * @return trimmed error text
     */
    public String getErrorMessage() {
        return elementUtils.getNonEmptyText(ERROR_BANNER);
    }
}
```

#### `automation-project/src/test/java/com/contactlist/pages/AddUserPage.java`

```java
package com.contactlist.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page object for user registration ({@code /addUser}).
 */
public class AddUserPage extends BasePage {

    private static final By FIRST_NAME_INPUT = By.id("firstName");
    private static final By LAST_NAME_INPUT = By.id("lastName");
    private static final By EMAIL_INPUT = By.id("email");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By SUBMIT_BUTTON = By.id("submit");
    private static final By CANCEL_BUTTON = By.id("cancel");
    private static final By ERROR_BANNER = By.id("error");

    public AddUserPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Waits until the Add User form is loaded.
     */
    public void waitUntilLoaded() {
        waitUtils.waitForUrlContains("/addUser");
        waitUtils.waitForVisible(FIRST_NAME_INPUT);
    }

    /**
     * Completes and submits the user registration form.
     *
     * @param firstName user's first name
     * @param lastName  user's last name
     * @param email     user's email address
     * @param password  user's password
     */
    public void registerUser(String firstName, String lastName, String email, String password) {
        elementUtils.type(FIRST_NAME_INPUT, firstName);
        elementUtils.type(LAST_NAME_INPUT, lastName);
        elementUtils.type(EMAIL_INPUT, email);
        elementUtils.type(PASSWORD_INPUT, password);
        elementUtils.click(SUBMIT_BUTTON);
    }

    /**
     * Cancels registration and returns to the login page.
     *
     * @return {@link LoginPage}
     */
    public LoginPage clickCancel() {
        elementUtils.click(CANCEL_BUTTON);
        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitUntilLoaded();
        return loginPage;
    }

    /**
     * Waits for and returns the registration validation error message.
     *
     * @return trimmed error text
     */
    public String getErrorMessage() {
        return elementUtils.getNonEmptyText(ERROR_BANNER);
    }
}
```

#### `automation-project/src/test/java/com/contactlist/pages/ContactListPage.java`

```java
package com.contactlist.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page object for the authenticated Contact List table view ({@code /contactList}).
 */
public class ContactListPage extends BasePage {

    private static final By LOGOUT_BUTTON = By.id("logout");
    private static final By ADD_CONTACT_BUTTON = By.id("add-contact");
    private static final By CONTACT_TABLE = By.cssSelector("table.contactTable");
    private static final By CONTACT_ROWS = By.cssSelector("tr.contactTableBodyRow");

    public ContactListPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Waits for navigation to {@code /contactList} and completion of the async {@code GET /contacts} table render.
     */
    public void waitUntilLoaded() {
        waitUtils.waitForUrlContains("/contactList");
        waitUtils.waitForVisible(ADD_CONTACT_BUTTON);
        // contactList.js appends table.contactTable once GET /contacts resolves even when 0 rows exist.
        waitUtils.waitForVisible(CONTACT_TABLE);
    }

    /**
     * Opens the Add Contact form.
     *
     * @return initialized {@link AddContactPage}
     */
    public AddContactPage clickAddContact() {
        elementUtils.click(ADD_CONTACT_BUTTON);
        AddContactPage addContactPage = new AddContactPage(driver);
        addContactPage.waitUntilLoaded();
        return addContactPage;
    }

    /**
     * Clicks Logout and waits for redirection back to the login page.
     *
     * @return {@link LoginPage}
     */
    public LoginPage clickLogout() {
        elementUtils.click(LOGOUT_BUTTON);
        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitUntilLoaded();
        return loginPage;
    }

    /**
     * Dynamically searches the rendered contact table for a row matching the given full name and email.
     *
     * @param fullName expected {@code firstName + " " + lastName}
     * @param email    expected contact email
     * @return {@code true} if a matching row is present
     */
    public boolean isContactPresent(String fullName, String email) {
        waitUntilLoaded();
        List<WebElement> rows = elementUtils.findElements(CONTACT_ROWS);
        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() >= 4) {
                String rowName = cells.get(1).getText().trim();
                String rowEmail = cells.get(3).getText().trim();
                if (rowName.equals(fullName) && (email == null || email.isBlank() || rowEmail.equalsIgnoreCase(email))) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Opens the Contact Details view by dynamically locating and clicking the matching row.
     *
     * @param fullName expected {@code firstName + " " + lastName}
     * @param email    expected contact email
     * @return initialized {@link ContactDetailsPage}
     */
    public ContactDetailsPage openContactDetails(String fullName, String email) {
        waitUntilLoaded();
        List<WebElement> rows = elementUtils.findElements(CONTACT_ROWS);
        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() >= 4) {
                String rowName = cells.get(1).getText().trim();
                String rowEmail = cells.get(3).getText().trim();
                if (rowName.equals(fullName) && (email == null || email.isBlank() || rowEmail.equalsIgnoreCase(email))) {
                    row.click();
                    ContactDetailsPage detailsPage = new ContactDetailsPage(driver);
                    detailsPage.waitUntilLoaded();
                    return detailsPage;
                }
            }
        }
        throw new IllegalStateException("Contact row not found for name='" + fullName + "', email='" + email + "'");
    }
}
```

#### `automation-project/src/test/java/com/contactlist/pages/AddContactPage.java`

```java
package com.contactlist.pages;

import com.contactlist.models.ContactData;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page object for adding a new contact ({@code /addContact}).
 */
public class AddContactPage extends BasePage {

    private static final By FIRST_NAME_INPUT = By.id("firstName");
    private static final By LAST_NAME_INPUT = By.id("lastName");
    private static final By BIRTHDATE_INPUT = By.id("birthdate");
    private static final By EMAIL_INPUT = By.id("email");
    private static final By PHONE_INPUT = By.id("phone");
    private static final By STREET1_INPUT = By.id("street1");
    private static final By STREET2_INPUT = By.id("street2");
    private static final By CITY_INPUT = By.id("city");
    private static final By STATE_PROVINCE_INPUT = By.id("stateProvince");
    private static final By POSTAL_CODE_INPUT = By.id("postalCode");
    private static final By COUNTRY_INPUT = By.id("country");
    private static final By SUBMIT_BUTTON = By.id("submit");
    private static final By CANCEL_BUTTON = By.id("cancel");
    private static final By ERROR_BANNER = By.id("error");

    public AddContactPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Waits until the Add Contact form is visible.
     */
    public void waitUntilLoaded() {
        waitUtils.waitForUrlContains("/addContact");
        waitUtils.waitForVisible(FIRST_NAME_INPUT);
    }

    /**
     * Fills all contact fields from {@link ContactData} and submits the form.
     *
     * @param contact parameterized contact payload
     */
    public void fillAndSubmit(ContactData contact) {
        populateForm(contact);
        elementUtils.click(SUBMIT_BUTTON);
    }

    /**
     * Populates form fields without submitting, allowing validation tests to override individual values.
     *
     * @param contact contact data model
     */
    public void populateForm(ContactData contact) {
        elementUtils.type(FIRST_NAME_INPUT, contact.getFirstName());
        elementUtils.type(LAST_NAME_INPUT, contact.getLastName());
        elementUtils.type(BIRTHDATE_INPUT, contact.getBirthdate());
        elementUtils.type(EMAIL_INPUT, contact.getEmail());
        elementUtils.type(PHONE_INPUT, contact.getPhone());
        elementUtils.type(STREET1_INPUT, contact.getStreet1());
        elementUtils.type(STREET2_INPUT, contact.getStreet2());
        elementUtils.type(CITY_INPUT, contact.getCity());
        elementUtils.type(STATE_PROVINCE_INPUT, contact.getStateProvince());
        elementUtils.type(POSTAL_CODE_INPUT, contact.getPostalCode());
        elementUtils.type(COUNTRY_INPUT, contact.getCountry());
    }

    /**
     * Cancels contact creation and navigates back to the contact list.
     *
     * @return {@link ContactListPage}
     */
    public ContactListPage clickCancel() {
        elementUtils.click(CANCEL_BUTTON);
        ContactListPage listPage = new ContactListPage(driver);
        listPage.waitUntilLoaded();
        return listPage;
    }

    /**
     * Waits for and returns the form validation error text.
     *
     * @return trimmed validation error
     */
    public String getErrorMessage() {
        return elementUtils.getNonEmptyText(ERROR_BANNER);
    }
}
```

#### `automation-project/src/test/java/com/contactlist/pages/ContactDetailsPage.java`

```java
package com.contactlist.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page object for viewing a single contact's details ({@code /contactDetails}).
 * The live page renders an empty {@code <title>}, so verification relies on {@code <h1>} and span fields.
 */
public class ContactDetailsPage extends BasePage {

    private static final By EDIT_CONTACT_BUTTON = By.id("edit-contact");
    private static final By DELETE_BUTTON = By.id("delete");
    private static final By RETURN_BUTTON = By.id("return");
    private static final By FIRST_NAME_SPAN = By.id("firstName");
    private static final By LAST_NAME_SPAN = By.id("lastName");
    private static final By BIRTHDATE_SPAN = By.id("birthdate");
    private static final By EMAIL_SPAN = By.id("email");
    private static final By PHONE_SPAN = By.id("phone");
    private static final By STREET1_SPAN = By.id("street1");
    private static final By STREET2_SPAN = By.id("street2");
    private static final By CITY_SPAN = By.id("city");
    private static final By STATE_PROVINCE_SPAN = By.id("stateProvince");
    private static final By POSTAL_CODE_SPAN = By.id("postalCode");
    private static final By COUNTRY_SPAN = By.id("country");

    public ContactDetailsPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Waits until {@code /contactDetails} loads and async {@code GET /contacts/:id} populates the name span.
     */
    public void waitUntilLoaded() {
        waitUtils.waitForUrlContains("/contactDetails");
        waitUtils.waitForVisible(EDIT_CONTACT_BUTTON);
        waitUtils.waitForNonEmptyText(FIRST_NAME_SPAN);
    }

    /**
     * Navigates to the Edit Contact page.
     *
     * @return initialized {@link EditContactPage}
     */
    public EditContactPage clickEditContact() {
        elementUtils.click(EDIT_CONTACT_BUTTON);
        EditContactPage editPage = new EditContactPage(driver);
        editPage.waitUntilLoaded();
        return editPage;
    }

    /**
     * Clicks Delete Contact, accepts the confirmation alert, and waits for redirection to {@code /contactList}.
     *
     * @return {@link ContactListPage}
     */
    public ContactListPage deleteAndConfirm() {
        elementUtils.click(DELETE_BUTTON);
        elementUtils.acceptAlert();
        ContactListPage listPage = new ContactListPage(driver);
        listPage.waitUntilLoaded();
        return listPage;
    }

    /**
     * Returns to the contact list without modifying the contact.
     *
     * @return {@link ContactListPage}
     */
    public ContactListPage clickReturnToList() {
        elementUtils.click(RETURN_BUTTON);
        ContactListPage listPage = new ContactListPage(driver);
        listPage.waitUntilLoaded();
        return listPage;
    }

    public String getFirstName() {
        return elementUtils.getText(FIRST_NAME_SPAN);
    }

    public String getLastName() {
        return elementUtils.getText(LAST_NAME_SPAN);
    }

    public String getBirthdate() {
        return elementUtils.getText(BIRTHDATE_SPAN);
    }

    public String getEmail() {
        return elementUtils.getText(EMAIL_SPAN);
    }

    public String getPhone() {
        return elementUtils.getText(PHONE_SPAN);
    }

    public String getStreet1() {
        return elementUtils.getText(STREET1_SPAN);
    }

    public String getStreet2() {
        return elementUtils.getText(STREET2_SPAN);
    }

    public String getCity() {
        return elementUtils.getText(CITY_SPAN);
    }

    public String getStateProvince() {
        return elementUtils.getText(STATE_PROVINCE_SPAN);
    }

    public String getPostalCode() {
        return elementUtils.getText(POSTAL_CODE_SPAN);
    }

    public String getCountry() {
        return elementUtils.getText(COUNTRY_SPAN);
    }
}
```

#### `automation-project/src/test/java/com/contactlist/pages/EditContactPage.java`

```java
package com.contactlist.pages;

import com.contactlist.models.ContactData;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page object for editing an existing contact ({@code /editContact}).
 */
public class EditContactPage extends BasePage {

    private static final By FIRST_NAME_INPUT = By.id("firstName");
    private static final By LAST_NAME_INPUT = By.id("lastName");
    private static final By BIRTHDATE_INPUT = By.id("birthdate");
    private static final By EMAIL_INPUT = By.id("email");
    private static final By PHONE_INPUT = By.id("phone");
    private static final By STREET1_INPUT = By.id("street1");
    private static final By STREET2_INPUT = By.id("street2");
    private static final By CITY_INPUT = By.id("city");
    private static final By STATE_PROVINCE_INPUT = By.id("stateProvince");
    private static final By POSTAL_CODE_INPUT = By.id("postalCode");
    private static final By COUNTRY_INPUT = By.id("country");
    private static final By SUBMIT_BUTTON = By.id("submit");
    private static final By CANCEL_BUTTON = By.id("cancel");
    private static final By ERROR_BANNER = By.id("error");

    public EditContactPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Waits until {@code /editContact} loads and async {@code GET /contacts/:id} populates {@code #firstName}.
     */
    public void waitUntilLoaded() {
        waitUtils.waitForUrlContains("/editContact");
        waitUtils.waitForNonEmptyValue(FIRST_NAME_INPUT);
    }

    /**
     * Updates all editable contact fields using {@code upd*} properties and submits the form.
     *
     * @param contact dataset holding update values
     * @return redirected {@link ContactDetailsPage}
     */
    public ContactDetailsPage updateAndSubmit(ContactData contact) {
        elementUtils.type(FIRST_NAME_INPUT, contact.getUpdFirstName());
        elementUtils.type(LAST_NAME_INPUT, contact.getUpdLastName());
        elementUtils.type(BIRTHDATE_INPUT, contact.getUpdBirthdate());
        elementUtils.type(EMAIL_INPUT, contact.getUpdEmail());
        elementUtils.type(PHONE_INPUT, contact.getUpdPhone());
        elementUtils.type(STREET1_INPUT, contact.getUpdStreet1());
        elementUtils.type(STREET2_INPUT, contact.getUpdStreet2());
        elementUtils.type(CITY_INPUT, contact.getUpdCity());
        elementUtils.type(STATE_PROVINCE_INPUT, contact.getUpdStateProvince());
        elementUtils.type(POSTAL_CODE_INPUT, contact.getUpdPostalCode());
        elementUtils.type(COUNTRY_INPUT, contact.getUpdCountry());
        elementUtils.click(SUBMIT_BUTTON);

        ContactDetailsPage detailsPage = new ContactDetailsPage(driver);
        detailsPage.waitUntilLoaded();
        return detailsPage;
    }

    /**
     * Types a temporary first name without submitting so cancel behavior can be verified.
     *
     * @param temporaryFirstName unsubmitted value
     */
    public void editFirstNameOnly(String temporaryFirstName) {
        elementUtils.type(FIRST_NAME_INPUT, temporaryFirstName);
    }

    /**
     * Clicks Cancel and returns to {@link ContactDetailsPage}.
     *
     * @return {@link ContactDetailsPage}
     */
    public ContactDetailsPage clickCancel() {
        elementUtils.click(CANCEL_BUTTON);
        ContactDetailsPage detailsPage = new ContactDetailsPage(driver);
        detailsPage.waitUntilLoaded();
        return detailsPage;
    }

    /**
     * Waits for and returns any edit validation error message.
     *
     * @return trimmed error message
     */
    public String getErrorMessage() {
        return elementUtils.getNonEmptyText(ERROR_BANNER);
    }
}
```

### 3.8 Hooks, Step Definitions, and TestNG Runners

#### `automation-project/src/test/java/com/contactlist/hooks/Hooks.java`

```java
package com.contactlist.hooks;

import com.contactlist.context.TestContext;
import com.contactlist.driver.DriverManager;
import com.contactlist.utils.ScreenshotUtils;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Cucumber lifecycle hooks initializing thread-scoped scenario context and WebDriver
 * before each scenario and guaranteeing screenshot capture and browser cleanup afterward.
 */
public class Hooks {

    private static final Logger LOG = LogManager.getLogger(Hooks.class);

    @Before(order = 0)
    public void setUpScenario(Scenario scenario) {
        TestContext.init(scenario);
        DriverManager.initDriver();
        LOG.info("Started scenario '{}' [tags={}] on browser={} thread={}",
                scenario.getName(),
                scenario.getSourceTagNames(),
                DriverManager.getBrowserName(),
                Thread.currentThread().getName());
    }

    @After(order = 0)
    public void tearDownScenario(Scenario scenario) {
        try {
            String prefix = scenario.isFailed() ? "FAILED_" : "PASSED_";
            ScreenshotUtils.capture(prefix + scenario.getName());
            LOG.info("Finished scenario '{}' with status={} on browser={}",
                    scenario.getName(),
                    scenario.getStatus(),
                    DriverManager.getBrowserName());
        } finally {
            DriverManager.quitDriver();
            TestContext.clear();
        }
    }
}
```

#### `automation-project/src/test/java/com/contactlist/steps/AccountSteps.java`

```java
package com.contactlist.steps;

import com.contactlist.config.ConfigReader;
import com.contactlist.context.TestContext;
import com.contactlist.driver.DriverManager;
import com.contactlist.pages.AddUserPage;
import com.contactlist.pages.ContactListPage;
import com.contactlist.pages.LoginPage;
import com.contactlist.utils.ScreenshotUtils;
import com.contactlist.utils.UserBootstrapClient;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

/**
 * Step definitions covering user registration, authentication, logout, and account validation.
 */
public class AccountSteps {

    // Serializes only /users/login and /users/logout mutations for the shared configured account
    // because the Heroku server performs non-atomic read-modify-write on user.tokens in MongoDB.
    private static final Object SHARED_USER_AUTH_LOCK = new Object();

    @Given("a registered user account exists for login")
    public void aRegisteredUserAccountExistsForLogin() {
        UserBootstrapClient.ensureConfiguredUserExists();
    }

    @Given("the user is on the Contact List login page")
    public void theUserIsOnTheContactListLoginPage() {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver()).open();
        Assert.assertEquals(loginPage.getHeadingText(), "Contact List App",
                "Expected Contact List App heading on login page");
    }

    @Given("the user is logged into the Contact List application")
    public void theUserIsLoggedIntoTheContactListApplication() {
        UserBootstrapClient.ensureConfiguredUserExists();
        LoginPage loginPage = new LoginPage(DriverManager.getDriver()).open();
        ContactListPage contactListPage = new ContactListPage(DriverManager.getDriver());
        synchronized (SHARED_USER_AUTH_LOCK) {
            loginPage.login(ConfigReader.getTestUserEmail(), ConfigReader.getTestUserPassword());
            contactListPage.waitUntilLoaded();
        }
    }

    @Given("the user is logged into an isolated Contact List session")
    public void theUserIsLoggedIntoAnIsolatedContactListSession() {
        String isolatedEmail = "logout_" + TestContext.get().getUniqueSuffix()
                + "_" + Thread.currentThread().getId() + "@example.com";
        String password = ConfigReader.getTestUserPassword();
        UserBootstrapClient.registerIsolatedUser(isolatedEmail, password);
        TestContext.get().setGeneratedEmail(isolatedEmail);

        LoginPage loginPage = new LoginPage(DriverManager.getDriver()).open();
        loginPage.login(isolatedEmail, password);
        ContactListPage contactListPage = new ContactListPage(DriverManager.getDriver());
        contactListPage.waitUntilLoaded();
    }

    @When("the user navigates to the Sign Up page")
    public void theUserNavigatesToTheSignUpPage() {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        AddUserPage addUserPage = loginPage.clickSignUp();
        Assert.assertEquals(addUserPage.getHeadingText(), "Add User",
                "Expected Add User heading on registration page");
    }

    @And("the user submits valid registration details for a new unique account")
    public void theUserSubmitsValidRegistrationDetailsForANewUniqueAccount() {
        String uniqueEmail = "user_" + TestContext.get().getUniqueSuffix()
                + "_" + Thread.currentThread().getId() + "@example.com";
        TestContext.get().setGeneratedEmail(uniqueEmail);

        AddUserPage addUserPage = new AddUserPage(DriverManager.getDriver());
        addUserPage.registerUser(
                ConfigReader.getTestUserFirstName(),
                ConfigReader.getTestUserLastName(),
                uniqueEmail,
                ConfigReader.getTestUserPassword()
        );
    }

    @When("the user logs in with valid configured credentials")
    public void theUserLogsInWithValidConfiguredCredentials() {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        ContactListPage contactListPage = new ContactListPage(DriverManager.getDriver());
        synchronized (SHARED_USER_AUTH_LOCK) {
            loginPage.login(ConfigReader.getTestUserEmail(), ConfigReader.getTestUserPassword());
            contactListPage.waitUntilLoaded();
        }
    }

    @When("the user clicks the Logout button")
    public void theUserClicksTheLogoutButton() {
        ContactListPage contactListPage = new ContactListPage(DriverManager.getDriver());
        contactListPage.clickLogout();
    }

    @When("the user attempts to log in with a valid email and invalid password")
    public void theUserAttemptsToLogInWithAValidEmailAndInvalidPassword() {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        loginPage.login(ConfigReader.getTestUserEmail(), "InvalidPass@999");
    }

    @And("the user submits registration details using an already registered email")
    public void theUserSubmitsRegistrationDetailsUsingAnAlreadyRegisteredEmail() {
        AddUserPage addUserPage = new AddUserPage(DriverManager.getDriver());
        addUserPage.registerUser(
                ConfigReader.getTestUserFirstName(),
                ConfigReader.getTestUserLastName(),
                ConfigReader.getTestUserEmail(),
                ConfigReader.getTestUserPassword()
        );
    }

    @Then("the user should be redirected to the Contact List page")
    public void theUserShouldBeRedirectedToTheContactListPage() {
        ContactListPage contactListPage = new ContactListPage(DriverManager.getDriver());
        contactListPage.waitUntilLoaded();
        Assert.assertTrue(contactListPage.getCurrentUrl().contains("/contactList"),
                "Expected URL to contain /contactList but was " + contactListPage.getCurrentUrl());
        Assert.assertEquals(contactListPage.getHeadingText(), "Contact List",
                "Expected Contact List heading after authentication");
        ScreenshotUtils.capture("contact_list_authenticated");
    }

    @Then("the user should be returned to the Contact List login page")
    public void theUserShouldBeReturnedToTheContactListLoginPage() {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        loginPage.waitUntilLoaded();
        Assert.assertEquals(loginPage.getHeadingText(), "Contact List App",
                "Expected login page heading after logout");
        String url = loginPage.getCurrentUrl();
        Assert.assertTrue(url.endsWith("/") || url.endsWith("/login"),
                "Expected login URL after logout but was " + url);
        ScreenshotUtils.capture("logout_returned_to_login");
    }

    @Then("the login error message should display {string}")
    public void theLoginErrorMessageShouldDisplay(String expectedError) {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        String actualError = loginPage.getErrorMessage();
        Assert.assertEquals(actualError, expectedError, "Unexpected login error banner text");
        ScreenshotUtils.capture("login_error_banner");
    }

    @Then("the sign up error message should contain {string}")
    public void theSignUpErrorMessageShouldContain(String expectedFragment) {
        AddUserPage addUserPage = new AddUserPage(DriverManager.getDriver());
        String actualError = addUserPage.getErrorMessage();
        Assert.assertTrue(actualError.contains(expectedFragment),
                "Expected signup error '" + actualError + "' to contain '" + expectedFragment + "'");
        ScreenshotUtils.capture("signup_duplicate_error");
    }
}
```

#### `automation-project/src/test/java/com/contactlist/steps/ContactSteps.java`

```java
package com.contactlist.steps;

import com.contactlist.context.TestContext;
import com.contactlist.driver.DriverManager;
import com.contactlist.models.ContactData;
import com.contactlist.pages.AddContactPage;
import com.contactlist.pages.ContactDetailsPage;
import com.contactlist.pages.ContactListPage;
import com.contactlist.pages.EditContactPage;
import com.contactlist.utils.ScreenshotUtils;
import com.contactlist.utils.TestDataReader;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

/**
 * Step definitions covering parameterized Contact List CRUD operations and form validations.
 */
public class ContactSteps {

    @Given("the user has created a contact using dataset {int}")
    @When("the user creates a contact using dataset {int}")
    public void theUserCreatesAContactUsingDataset(int datasetIndex) {
        ContactData contact = TestDataReader.getContactDataset(datasetIndex)
                .withUniqueSuffix(TestContext.get().getUniqueSuffix());
        TestContext.get().setActiveContact(contact);

        ContactListPage listPage = new ContactListPage(DriverManager.getDriver());
        AddContactPage addContactPage = listPage.clickAddContact();
        addContactPage.fillAndSubmit(contact);
        listPage.waitUntilLoaded();
    }

    @Then("the created contact should appear in the contact list")
    public void theCreatedContactShouldAppearInTheContactList() {
        ContactData contact = TestContext.get().getActiveContact();
        ContactListPage listPage = new ContactListPage(DriverManager.getDriver());
        Assert.assertTrue(listPage.isContactPresent(contact.getFullName(), contact.getEmail()),
                "Created contact '" + contact.getFullName() + "' was not found in contact table");
        ScreenshotUtils.capture("contact_created_" + contact.getDatasetKey());
    }

    @When("the user opens the created contact from the contact list")
    public void theUserOpensTheCreatedContactFromTheContactList() {
        ContactData contact = TestContext.get().getActiveContact();
        ContactListPage listPage = new ContactListPage(DriverManager.getDriver());
        listPage.openContactDetails(contact.getFullName(), contact.getEmail());
    }

    @Then("the contact details page should display the created contact information")
    @Then("the contact details page should still display the created contact information")
    public void theContactDetailsPageShouldDisplayTheCreatedContactInformation() {
        ContactData contact = TestContext.get().getActiveContact();
        ContactDetailsPage detailsPage = new ContactDetailsPage(DriverManager.getDriver());
        detailsPage.waitUntilLoaded();

        Assert.assertEquals(detailsPage.getHeadingText(), "Contact Details", "Unexpected heading on Contact Details");
        Assert.assertEquals(detailsPage.getFirstName(), contact.getFirstName(), "First name mismatch");
        Assert.assertEquals(detailsPage.getLastName(), contact.getLastName(), "Last name mismatch");
        Assert.assertEquals(detailsPage.getBirthdate(), contact.getBirthdate(), "Birthdate mismatch");
        Assert.assertEquals(detailsPage.getEmail(), contact.getEmail().toLowerCase(), "Email mismatch");
        Assert.assertEquals(detailsPage.getPhone(), contact.getPhone(), "Phone mismatch");
        Assert.assertEquals(detailsPage.getStreet1(), contact.getStreet1(), "Street1 mismatch");
        Assert.assertEquals(detailsPage.getStreet2(), contact.getStreet2(), "Street2 mismatch");
        Assert.assertEquals(detailsPage.getCity(), contact.getCity(), "City mismatch");
        Assert.assertEquals(detailsPage.getStateProvince(), contact.getStateProvince(), "State/Province mismatch");
        Assert.assertEquals(detailsPage.getPostalCode(), contact.getPostalCode(), "Postal code mismatch");
        Assert.assertEquals(detailsPage.getCountry(), contact.getCountry(), "Country mismatch");
        ScreenshotUtils.capture("contact_details_verified");
    }

    @When("the user edits the contact using updated fields from dataset {int}")
    public void theUserEditsTheContactUsingUpdatedFieldsFromDataset(int datasetIndex) {
        ContactData active = TestContext.get().getActiveContact();
        if (active == null) {
            active = TestDataReader.getContactDataset(datasetIndex)
                    .withUniqueSuffix(TestContext.get().getUniqueSuffix());
            TestContext.get().setActiveContact(active);
        }
        ContactDetailsPage detailsPage = new ContactDetailsPage(DriverManager.getDriver());
        EditContactPage editPage = detailsPage.clickEditContact();
        Assert.assertEquals(editPage.getHeadingText(), "Edit Contact", "Unexpected heading on Edit Contact");
        editPage.updateAndSubmit(active);
    }

    @Then("the contact details page should display the updated contact information")
    public void theContactDetailsPageShouldDisplayTheUpdatedContactInformation() {
        ContactData contact = TestContext.get().getActiveContact();
        ContactDetailsPage detailsPage = new ContactDetailsPage(DriverManager.getDriver());
        detailsPage.waitUntilLoaded();

        Assert.assertEquals(detailsPage.getHeadingText(), "Contact Details", "Unexpected heading after update");
        Assert.assertEquals(detailsPage.getFirstName(), contact.getUpdFirstName(), "Updated first name mismatch");
        Assert.assertEquals(detailsPage.getLastName(), contact.getUpdLastName(), "Updated last name mismatch");
        Assert.assertEquals(detailsPage.getBirthdate(), contact.getUpdBirthdate(), "Updated birthdate mismatch");
        Assert.assertEquals(detailsPage.getEmail(), contact.getUpdEmail().toLowerCase(), "Updated email mismatch");
        Assert.assertEquals(detailsPage.getPhone(), contact.getUpdPhone(), "Updated phone mismatch");
        Assert.assertEquals(detailsPage.getStreet1(), contact.getUpdStreet1(), "Updated street1 mismatch");
        Assert.assertEquals(detailsPage.getStreet2(), contact.getUpdStreet2(), "Updated street2 mismatch");
        Assert.assertEquals(detailsPage.getCity(), contact.getUpdCity(), "Updated city mismatch");
        Assert.assertEquals(detailsPage.getStateProvince(), contact.getUpdStateProvince(), "Updated state mismatch");
        Assert.assertEquals(detailsPage.getPostalCode(), contact.getUpdPostalCode(), "Updated postal code mismatch");
        Assert.assertEquals(detailsPage.getCountry(), contact.getUpdCountry(), "Updated country mismatch");
        ScreenshotUtils.capture("contact_updated_verified");
    }

    @When("the user deletes the contact and confirms the alert")
    public void theUserDeletesTheContactAndConfirmsTheAlert() {
        ContactDetailsPage detailsPage = new ContactDetailsPage(DriverManager.getDriver());
        detailsPage.deleteAndConfirm();
    }

    @Then("the deleted contact should no longer appear in the contact list")
    public void theDeletedContactShouldNoLongerAppearInTheContactList() {
        ContactData contact = TestContext.get().getActiveContact();
        ContactListPage listPage = new ContactListPage(DriverManager.getDriver());
        Assert.assertFalse(listPage.isContactPresent(contact.getFullName(), contact.getEmail()),
                "Deleted contact '" + contact.getFullName() + "' still appeared in contact list");
        ScreenshotUtils.capture("contact_deleted_verified");
    }

    @When("the user attempts to create a contact from dataset {int} without a last name")
    public void theUserAttemptsToCreateAContactFromDatasetWithoutALastName(int datasetIndex) {
        ContactData contact = TestDataReader.getContactDataset(datasetIndex)
                .withUniqueSuffix(TestContext.get().getUniqueSuffix());
        contact.setLastName("");

        ContactListPage listPage = new ContactListPage(DriverManager.getDriver());
        AddContactPage addContactPage = listPage.clickAddContact();
        addContactPage.fillAndSubmit(contact);
    }

    @When("the user attempts to create a contact from dataset {int} with invalid email {string}")
    public void theUserAttemptsToCreateAContactFromDatasetWithInvalidEmail(int datasetIndex, String invalidEmail) {
        ContactData contact = TestDataReader.getContactDataset(datasetIndex)
                .withUniqueSuffix(TestContext.get().getUniqueSuffix());
        contact.setEmail(invalidEmail);

        ContactListPage listPage = new ContactListPage(DriverManager.getDriver());
        AddContactPage addContactPage = listPage.clickAddContact();
        addContactPage.fillAndSubmit(contact);
    }

    @Then("the contact form error message should contain {string}")
    public void theContactFormErrorMessageShouldContain(String expectedFragment) {
        AddContactPage addContactPage = new AddContactPage(DriverManager.getDriver());
        String actualError = addContactPage.getErrorMessage();
        Assert.assertTrue(actualError.contains(expectedFragment),
                "Expected error '" + actualError + "' to contain '" + expectedFragment + "'");
        ScreenshotUtils.capture("contact_validation_error");
    }

    @When("the user starts editing the contact, modifies the first name, and cancels")
    public void theUserStartsEditingTheContactModifiesTheFirstNameAndCancels() {
        ContactDetailsPage detailsPage = new ContactDetailsPage(DriverManager.getDriver());
        EditContactPage editPage = detailsPage.clickEditContact();
        editPage.editFirstNameOnly("UnsavedEdit");
        editPage.clickCancel();
    }
}
```

#### `automation-project/src/test/java/com/contactlist/runners/BaseCucumberRunner.java`

```java
package com.contactlist.runners;

import com.contactlist.config.ConfigReader;
import com.contactlist.driver.DriverManager;
import io.cucumber.testng.AbstractTestNGCucumberTests;
import org.testng.ITestContext;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;

/**
 * Shared TestNG + Cucumber base runner enabling parallel scenario execution and propagating
 * TestNG {@code browser} parameters onto each {@code @DataProvider(parallel = true)} worker thread.
 */
public abstract class BaseCucumberRunner extends AbstractTestNGCucumberTests {

    @BeforeMethod(alwaysRun = true)
    public void bindBrowserForWorkerThread(ITestContext context) {
        String xmlBrowser = context.getCurrentXmlTest() != null
                ? context.getCurrentXmlTest().getParameter("browser")
                : null;
        String sysBrowser = System.getProperty("browser");
        String resolvedBrowser = (xmlBrowser != null && !xmlBrowser.isBlank())
                ? xmlBrowser
                : ((sysBrowser != null && !sysBrowser.isBlank()) ? sysBrowser : ConfigReader.getBrowser());
        DriverManager.setBrowser(resolvedBrowser);
    }

    @AfterMethod(alwaysRun = true)
    public void cleanupWorkerThread() {
        DriverManager.quitDriver();
        DriverManager.clearBrowser();
    }

    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
```

#### `automation-project/src/test/java/com/contactlist/runners/SmokeRunner.java`

```java
package com.contactlist.runners;

import io.cucumber.testng.CucumberOptions;

/**
 * TestNG runner executing all {@code @Smoke} scenarios with dedicated Chrome Smoke reports.
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.contactlist.steps", "com.contactlist.hooks"},
        tags = "@Smoke",
        plugin = {
                "pretty",
                "html:../reports/smoke-chrome/cucumber-report.html",
                "json:../reports/smoke-chrome/cucumber.json",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
        },
        monochrome = true
)
public class SmokeRunner extends BaseCucumberRunner {
}
```

#### `automation-project/src/test/java/com/contactlist/runners/RegressionRunner.java`

```java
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
```

#### `automation-project/src/test/java/com/contactlist/runners/GroupRunner.java`

```java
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
```

### 3.9 Module Documentation (`XX_Module_1/README.md`)

````markdown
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
````

---

## 4. Execution Commands and Verified Run Evidence

### 4.1 PowerShell Commands Executed Against the Live Application

Set `JAVA_HOME` to JDK 17 and execute all five verification runs from `State_Competition_XX_Deliverables\XX_Module_1\automation-project\`:

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot"
$mvn = "C:\Users\HP\.m2\wrapper\dists\apache-maven-3.8.5-bin\5i5jha092a3i37g0paqnfr15e0\apache-maven-3.8.5\bin\mvn.cmd"
cd "c:\Program Files (x86)\sahilaw\STLC\State_Competition_XX_Deliverables\XX_Module_1\automation-project"

# 1. Chrome Smoke Suite (JSON parameterization)
& $mvn clean test -DsuiteXmlFile=testng-smoke-chrome.xml -Dheadless=true "-Dextent.reporter.spark.out=../reports/smoke-chrome/extent-smoke-report.html"

# 2. Chrome Regression Suite
& $mvn test -DsuiteXmlFile=testng-regression-chrome.xml -Dheadless=true "-Dextent.reporter.spark.out=../reports/regression-chrome/extent-regression-report.html"

# 3. Group Trigger (@Smoke and @AccountSetup)
& $mvn test -DsuiteXmlFile=testng-group-trigger.xml "-Dcucumber.filter.tags=@Smoke and @AccountSetup" -Dheadless=true "-Dextent.reporter.spark.out=../reports/group-trigger/extent-group-report.html"

# 4. Multi-Browser Parallel Suite (Chrome + Edge + Firefox)
& $mvn test -DsuiteXmlFile=testng-parallel-multibrowser.xml "-Dcucumber.filter.tags=@Smoke and @AccountSetup" -Dheadless=true "-Dextent.reporter.spark.out=../reports/multibrowser-parallel/extent-multibrowser-report.html"

# 5. Chrome Smoke Suite (Excel parameterization override)
& $mvn test -DsuiteXmlFile=testng-smoke-chrome.xml -Dtest.data.format=excel -Dheadless=true "-Dextent.reporter.spark.out=../reports/smoke-chrome/extent-smoke-report.html"
```

### 4.2 Verified Execution Counts

All five Maven runs exited with `BUILD SUCCESS` and zero failures, errors, or skipped scenarios:

| Suite Run | Suite XML / Flags | Passed / Total | Failures / Errors / Skipped | Surefire Elapsed | Maven Total Time | Log File |
|---|---|---|---|---|---|---|
| Smoke Chrome (JSON) | `testng-smoke-chrome.xml` (`@Smoke`) | 8 / 8 | 0 / 0 / 0 | 47.12 s | 53.628 s | `logs\smoke-chrome-run.log` (55,156 bytes) |
| Smoke Chrome (Excel) | `testng-smoke-chrome.xml -Dtest.data.format=excel` | 8 / 8 | 0 / 0 / 0 | 48.72 s | 52.238 s | `logs\smoke-chrome-excel-run.log` (53,444 bytes) |
| Regression Chrome | `testng-regression-chrome.xml` (`@Regression`) | 5 / 5 | 0 / 0 / 0 | 36.03 s | 39.320 s | `logs\regression-chrome-run.log` (38,108 bytes) |
| Group Trigger | `testng-group-trigger.xml` (`@Smoke and @AccountSetup`) | 3 / 3 | 0 / 0 / 0 | 16.86 s | 20.277 s | `logs\group-trigger-run.log` (25,644 bytes) |
| Multi-Browser Parallel | `testng-parallel-multibrowser.xml` (Chrome, Edge, Firefox) | 9 / 9 | 0 / 0 / 0 | 53.23 s | 56.748 s | `logs\multibrowser-parallel-run.log` (56,488 bytes) |

### 4.3 Verified Report, Log, and Screenshot Artifacts

Every run generated real HTML, JSON, log, and PNG evidence under `XX_Module_1\`:

| Artifact Path | Size / Count | Verification Notes |
|---|---|---|
| `reports\smoke-chrome\cucumber-report.html` | 2,720,685 bytes | Cucumber HTML report with embedded PNG screenshots for all 8 Smoke scenarios |
| `reports\smoke-chrome\cucumber.json` | 1,716,525 bytes | Structured Cucumber JSON execution output |
| `reports\smoke-chrome\extent-smoke-report.html` | 37,685 bytes | Extent Spark dashboard for Smoke Chrome |
| `reports\regression-chrome\cucumber-report.html` | 1,545,244 bytes | Cucumber HTML report with embedded PNG screenshots for all 5 Regression scenarios |
| `reports\regression-chrome\cucumber.json` | 569,243 bytes | Structured Cucumber JSON execution output |
| `reports\regression-chrome\extent-regression-report.html` | 30,820 bytes | Extent Spark dashboard for Regression Chrome |
| `reports\group-trigger\extent-group-report.html` | 19,207 bytes | Extent Spark dashboard for `@Smoke and @AccountSetup` |
| `reports\multibrowser-parallel\extent-multibrowser-report.html` | 39,571 bytes | Extent Spark dashboard covering Chrome, Edge, and Firefox |
| `logs\automation.log` | 100,462 bytes | Combined Log4j2 file appender output across test runs |
| `screenshots\` | 172 PNG files | 154 timestamped browser checkpoint and hook PNGs (124 `chrome`, 18 `firefox`, 12 `edge`) plus 18 `embedded*.png` files written by the Extent adapter |

---

## 5. Competition Adaptation Playbook

### 5.1 Pre-Submission Checklist (15 PDF Page 5 Scripting Rules)

Verify every item below against your codebase before zipping your deliverables:

1. Documentation and in-line comments: Confirm `README.md`, class/method Javadocs, and targeted inline comments exist on non-obvious synchronization or thread-local behavior.
2. Code placement: Keep strict package separation across `config`, `driver`, `models`, `context`, `utils`, `pages`, `hooks`, `steps`, and `runners`.
3. Common libraries: Route all waits, clicks, typing, alerts, screenshots, and data parsing through `WaitUtils`, `ElementUtils`, `ScreenshotUtils`, `TestDataReader`, and `UserBootstrapClient`.
4. Framework utility: Confirm Cucumber `Hooks`, `Scenario Outline`, tags, `WebDriverWait`, `ExpectedConditions`, and TestNG `@DataProvider(parallel = true)` are active.
5. Test run proof: Confirm non-empty HTML reports in `reports\smoke-chrome\` and `reports\regression-chrome\`, run logs in `logs\`, and PNG files in `screenshots\`.
6. Coding standards: Verify PascalCase classes, camelCase methods/fields, and `private static final` constants for locators and config keys.
7. Splitting: Keep page actions and assertions split cleanly into small methods across `AccountSteps`, `ContactSteps`, and individual page classes.
8. Test stability: Confirm zero occurrences of `Thread.sleep` anywhere in `src\test\java\`; rely only on `WebDriverWait`.
9. Assertions: Verify TestNG `Assert` checks `<h1>` headings, URL paths, contact table presence/absence, every detail span, and exact `#error` text.
10. Configuration: Ensure URL, browser, headless flag, waits, data format, and baseline credentials come from `config.properties` with `-D` and TestNG XML overrides.
11. UI element identifiers: Prefer stable `By.id(...)` locators on inputs, buttons, error banners, and spans.
12. Exception handling: Wrap utility and driver failures in `FrameworkException` with locator/context details and keep `DriverManager.quitDriver()` and `TestContext.clear()` inside `finally`.
13. Lightweight constructors: Verify `BasePage` and all seven page subclasses perform no navigation, network I/O, or waits inside constructors.
14. Initialization: Confirm `ThreadLocal` containers, `Properties`, `ObjectMapper`, and `HttpClient` initialize explicitly without lazy null races.
15. Dynamic data handling: Verify `TestDataReader` switches between JSON and Excel dynamically, `ContactListPage` loops through table rows dynamically, and `TestContext` applies runtime suffixes to isolate parallel threads.

### 5.2 Architecture Layer Mapping

| Layer | Classes / Files | Responsibility | Depends On |
|---|---|---|---|
| Configuration | `config.properties`, `ConfigReader.java` | Reads defaults and resolves `-D` overrides | `FrameworkException` |
| Driver | `DriverManager.java`, `BaseCucumberRunner.java` | Binds browser per worker thread and manages `ThreadLocal<WebDriver>` | `ConfigReader` |
| Utilities | `WaitUtils`, `ElementUtils`, `ScreenshotUtils`, `TestDataReader`, `UserBootstrapClient` | Explicit waits, UI interactions, PNG evidence, JSON/Excel I/O, user seeding | `ConfigReader`, `DriverManager`, `ContactData` |
| Pages | `BasePage`, `LoginPage`, `AddUserPage`, `ContactListPage`, `AddContactPage`, `ContactDetailsPage`, `EditContactPage` | Encapsulates page locators, load waits, and actions | `WaitUtils`, `ElementUtils`, `ContactData` |
| Context | `TestContext.java` | Stores thread-scoped `Scenario`, `uniqueSuffix`, `activeContact`, and `generatedEmail` | `ContactData`, Cucumber `Scenario` |
| Steps & Hooks | `Hooks.java`, `AccountSteps.java`, `ContactSteps.java` | Initializes/cleans thread state and maps Gherkin steps to pages and assertions | `DriverManager`, `TestContext`, `Pages`, `Utils` |
| Runners & Suites | `SmokeRunner`, `RegressionRunner`, `GroupRunner`, `testng-*.xml` | Filters Cucumber tags and schedules TestNG parallel threads/browsers | `BaseCucumberRunner`, `.feature` files |

### 5.3 Adaptation Pattern 1: Swapping Target URL, Credentials, and User Bootstrap Endpoint

When the competition assigns a different application URL or user credentials, update `config.properties` first or pass `-D` overrides at runtime:

```properties
base.url=https://new-target-app.example.com
test.user.firstName=Eval
test.user.lastName=Tester
test.user.email=eval_user_01@example.com
test.user.password=EvalPass@2025
```

If the new target application uses a different registration/login API path or does not expose a REST user-creation endpoint, modify `UserBootstrapClient.java`. Replace `/users/login` and `/users` with the target API routes, or remove the API call in `ensureConfiguredUserExists()` and register the user once through `AddUserPage` inside a `@BeforeAll` setup method if registration is UI-only.

### 5.4 Adaptation Pattern 2: Switching Between BDD Cucumber and Pure TestNG POM (`reference_repos.md`)

The reference repository list in `reference_repos.md` covers two distinct project layouts:

1. BDD Cucumber style (`SeleniumCucumberBDD`, `SeleniumCucumber`, `Java-Selenium-Automation`): Keep `.feature` files, `Hooks`, `AccountSteps`, `ContactSteps`, and `BaseCucumberRunner` extending `AbstractTestNGCucumberTests`.
2. Pure TestNG Page Object Model style (`SeleniumAutomationFramework2025`): If a competition prompt asks for pure TestNG without Cucumber, keep `ConfigReader`, `DriverManager`, `WaitUtils`, `ElementUtils`, `ScreenshotUtils`, `TestDataReader`, and all `pages/` classes unchanged. Replace `Hooks`, `steps/`, and `runners/` with TestNG test classes (`AccountTests.java`, `ContactCrudTests.java`) extending a `BaseTest.java` class that runs `DriverManager.setBrowser(...)` and `DriverManager.initDriver()` in `@BeforeMethod` and calls `ScreenshotUtils` plus `DriverManager.quitDriver()` in `@AfterMethod`. Feed `TestDataReader.loadContactDatasets()` directly from a TestNG `@DataProvider(name = "contacts", parallel = true)` method returning `Object[][]`.

### 5.5 Adaptation Pattern 3: Adding New Page Objects, Features, Steps, and Tags

Follow this fixed sequence whenever a new workflow is added during a competition:

1. Add a new class under `com.contactlist.pages` extending `BasePage`. Define `private static final By` locators, keep the constructor lightweight (`super(driver);`), and implement `waitUntilLoaded()` plus focused action/getter methods.
2. Add a matching scenario in an existing `.feature` file or create a new `.feature` file under `src/test/resources/features/` using the existing tag taxonomy (`@Smoke`, `@Regression`, `@Validation`, plus a feature tag such as `@Search`).
3. Implement step methods in a dedicated step class under `com.contactlist.steps`, sharing state across steps only through `TestContext`.
4. Add new TestNG XML or tag filters only if the prompt requires an isolated runner; otherwise `SmokeRunner`, `RegressionRunner`, and `GroupRunner` pick up new `.feature` files automatically.

### 5.6 Adaptation Pattern 4: Changing Test Data Format (`json` vs `excel`) and Extending `ContactData`

Switch formats without editing Java code by updating `test.data.format` in `config.properties` or passing `-Dtest.data.format=excel` or `-Dtest.data.format=json` on the Maven command line.

If the competition adds new fields (such as `company` or `notes`):

1. Add the field plus getter/setter to `ContactData.java`, and copy it inside `withUniqueSuffix(String)`.
2. Add the JSON key to `contacts.json` and the matching column header to `contacts.xlsx`.
3. Map the new column in `TestDataReader.readFromExcel(...)` (`Jackson` maps JSON properties automatically once getter/setter pairs exist).
4. Add the `By.id(...)` locator and `elementUtils.type(...)` / getter calls in `AddContactPage`, `EditContactPage`, and `ContactDetailsPage`.

### 5.7 Adaptation Pattern 5: Handling Dynamic Tables, JS Alerts, Async Fetch DOMs, and Empty Page Titles

Target web apps with client-side `fetch()` rendering introduce four common failure modes already solved in this framework:

1. Dynamic HTML tables: Never locate rows with brittle indexes like `tbody/tr[2]/td[2]`. Iterate `driver.findElements(By.cssSelector("tr.contactTableBodyRow"))` and match cell values against the runtime-suffixed record held in `TestContext` (see `ContactListPage.isContactPresent` and `openContactDetails`).
2. JavaScript `confirm` or `alert` dialogs: Always wait with `ExpectedConditions.alertIsPresent()` before calling `alert.accept()`, then wait for the post-alert redirect (`ContactListPage.waitUntilLoaded()`) before reading the updated table.
3. Async `fetch()` pre-population races: On edit forms (`/editContact`) or detail views (`/contactDetails`), the DOM shell renders before the `fetch()` response arrives. Wait for non-empty `value` attributes via `WaitUtils.waitForNonEmptyValue(...)` before typing edits, and wait for non-empty text via `WaitUtils.waitForNonEmptyText(...)` before reading `#error` banners or `#firstName` spans.
4. Pages with empty `<title>` tags: Because `/contactDetails` and `/editContact` render an empty `<title>` string, never assert `driver.getTitle()` on them. Assert `BasePage.getHeadingText()` (`<h1>`) and `BasePage.getCurrentUrl()` instead.
