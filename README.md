# Tealium Ecommerce Automation

Selenium and TestNG automation suite for the [Tealium Ecommerce Demo](https://ecommerce.tealiumdemo.com/) store.

The suite covers registration, login, and the shopping cart. Registration and login have 5 test cases each. The cart has 8 test cases.

- User registration: valid registration, missing fields, invalid email, password mismatch, and an email that is already registered
- User login: valid login, invalid password, empty fields, invalid email, and an unregistered email
- Shopping cart: open Shoes from Accessories, sort by price, select color and size, add Dorian shoes, remove the product, missing options, the selected options in the cart, and quantity after a second add

## Why this stack

The assessment asks for Selenium with TestNG, and for a short justification of the tools. The choice is based on return on investment: each tool should save setup time, reduce maintenance, or make the result easier to review.

**Selenium WebDriver** controls Chrome the same way a shopper uses the store. The cart flow needs hover menus, sorting, and color and size selection, and Selenium can do all of that in a real browser. It is free, widely used, and Selenium Manager downloads the matching ChromeDriver, so the machine does not need a separate driver install.

**TestNG** runs the tests, keeps registration, login, and cart in separate classes, and reports pass or fail. Annotations such as `@BeforeClass` and `@BeforeMethod` open the browser once per class and prepare each test. TestNG also connects cleanly to Allure. The return is less setup code and a clear result for each case.

**Maven Wrapper** downloads the libraries and runs the suite with one command: `.\mvnw.cmd test` on Windows. The wrapper is inside the project, so the tests can run even when Maven is not installed on the machine.

**Page Object Model** keeps each page's locators and actions in one class. If a button or field changes, the fix is in that page class, and the tests keep calling the same steps. This costs a little more structure at the start, and saves time when the site or the tests change.

**Apache POI** reads the Excel file `test-data.xlsx`. Emails, passwords, product name, color, and size stay outside the Java code. Changing a test value does not require a code change, which is what the assessment asks for.

**Allure** writes one report file, `reports/AllureReport.html`, after the run. The report shows each test, its result, and a screenshot. A reviewer can open that file in the browser without starting a separate report server.

**Git** keeps the project history and lets the reviewer clone the same code and run it. The README explains the setup and the run command.

## Project layout

```text
src/main/java
  base/         BasePage helpers
  pages/        one class per store page
  utilities/    driver, config, and Excel readers
  listeners/    screenshots for the Allure report
src/test/java
  base/         BaseTest setup and teardown
  tests/        registration, login, and cart tests
src/test/resources
  config.properties
  testng.xml
  testdata/test-data.xlsx
screenshots/
reports/
pom.xml
```

The written test cases are in a separate Excel file, outside this project.

`test-data.xlsx` holds only the values the automated tests read at runtime:

- **Register**: registration values
- **Login**: login values, including the registered account used by the valid-login and invalid-password cases
- **Cart**: product, color, size, and cart values

A value of `UNIQUE` in the email column means the test creates a new email for that run.

## Requirements

- Java 21 or newer
- Google Chrome

Maven does not need to be installed. The project includes the Maven Wrapper.

Selenium Manager downloads the matching ChromeDriver automatically.

## Run the tests

On Windows PowerShell:

```powershell
.\mvnw.cmd test
```

On macOS or Linux:

```bash
./mvnw test
```

The browser is visible by default and opens maximized. Chrome opens once for each test class and closes after that class finishes. To run without opening a Chrome window:

```powershell
.\mvnw.cmd test -Dheadless=true
```

To run one class from IntelliJ, right-click `RegisterTests`, `LoginTests`, or `CartTests` and choose Run.

## Allure report

When the run finishes, open this file in the browser:

```text
reports/AllureReport.html
```

The file is created automatically after the tests finish, including when only one test class is run. Each test attaches a screenshot.
