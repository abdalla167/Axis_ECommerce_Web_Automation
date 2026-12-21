# Tealium Ecommerce Automation

Selenium and TestNG automation suite for the [Tealium Ecommerce Demo](https://ecommerce.tealiumdemo.com/) store.

The suite covers 15 test cases, 5 for each feature:

- User registration: valid registration, missing fields, invalid email, password mismatch, and an email that is already registered
- User login: valid login, invalid password, empty fields, invalid email, and an unregistered email
- Shopping cart: the Accessories flow that adds Dorian shoes, missing color and size, selected options in the cart, quantity after a second add, and removing the product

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

- **Test Cases**: 15 cases, 5 for registration, 5 for login, and 5 for the cart, with description, pre-conditions, steps, test data, and expected results
- **Register**: registration values the automated tests read at runtime
- **Login**: login values the automated tests read at runtime
- **Cart**: product, color, size, and cart values the automated tests read at runtime

A value of `UNIQUE` in the email column means the test creates a new email for that run.

## Requirements

- Java 21 or newer
- Maven 3.8 or newer
- Google Chrome

Selenium Manager downloads the matching ChromeDriver automatically.

## Run the tests

```bash
mvn test
```

`mvn test` runs the tests only. To run the tests and build the Allure report:

```bash
mvn verify
```

The browser is visible by default. To run without opening a Chrome window:

```bash
mvn test -Dheadless=true
```

## Allure report

`mvn test` writes the raw Allure results. It does not build the HTML report.

To run the tests and build the report:

```bash
mvn verify
```

The HTML report is written to `reports/allure-report/index.html`.

To open that report in the browser:

```bash
mvn io.qameta.allure:allure-maven:serve
```

If the Allure command line tool is installed, you can also run:

```bash
allure serve target/allure-results
```

Each test attaches a screenshot.
