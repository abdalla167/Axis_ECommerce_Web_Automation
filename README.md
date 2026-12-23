# Tealium Ecommerce Automation

Selenium and TestNG automation suite for the [Tealium Ecommerce Demo](https://ecommerce.tealiumdemo.com/) store.

The suite covers registration, login, and the shopping cart. Registration and login have 5 test cases each. The cart has 8 test cases.

- User registration: valid registration, missing fields, invalid email, password mismatch, and an email that is already registered
- User login: valid login, invalid password, empty fields, invalid email, and an unregistered email
- Shopping cart: open Shoes from Accessories, sort by price, select color and size, add Dorian shoes, remove the product, missing options, the selected options in the cart, and quantity after a second add

## Why this stack

Selenium drives the browser the same way a shopper uses the store: forms, hover menus, sorting, and product options.

TestNG runs the tests, groups them by feature, and reports pass or fail. It also works cleanly with Allure.

Supporting tools:

- **Maven** downloads libraries and runs the suite with one command.
- **Page Object Model** keeps each page's locators and actions in one class, so a page change is fixed in one place.
- **Apache POI** reads test data from Excel, so emails, passwords, and product options are not hard-coded in the tests.
- **Allure** produces a readable report with steps, results, and screenshots.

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
  testdata/test-cases.xlsx
screenshots/
reports/
pom.xml
```

`test-cases.xlsx` has four sheets:

- **Test Cases**: 18 cases, 5 for registration, 5 for login, and 8 for the cart, with priority, description, pre-conditions, steps, test data, and expected results
- **Register**: registration values the automated tests read at runtime
- **Login**: login values the automated tests read at runtime, including the registered account used by the valid-login and invalid-password cases
- **Cart**: product, color, size, and cart values the automated tests read at runtime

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
