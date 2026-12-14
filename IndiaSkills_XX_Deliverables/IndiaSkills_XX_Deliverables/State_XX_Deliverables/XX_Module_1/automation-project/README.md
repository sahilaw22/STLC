# State Module 1 automation starter
Java 17 + Maven + Selenium + Cucumber + TestNG. Smoke and Regression are separate runners; Smoke scenarios use TestNG parallel data provider and ThreadLocal WebDriver.

Before running: install JDK/Maven/browser; inspect live DOM and implement all TODO methods; use environment variables for credentials; verify locators and add JSON data-driven Create/Read/Update/Delete. Commands:
- `mvn -Dbrowser=chrome -Dtest=SmokeRunner test`
- `mvn -Dbrowser=chrome -Dtest=RegressionRunner test`
- `mvn -Dbrowser=firefox -Dtest=SmokeRunner test`

This is a scaffold, not a completed/passing test suite. Generate genuine Chrome Smoke and Regression HTML reports after implementation and place them in reports/.
