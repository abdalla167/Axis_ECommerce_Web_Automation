# Tealium Ecommerce Automation

Selenium and TestNG automation suite for the [Tealium Ecommerce Demo](https://ecommerce.tealiumdemo.com/) store.

The suite covers:

- User registration, including missing fields and an invalid email
- User login, including an invalid password
- Adding Dorian shoes to the cart from Accessories, with a check after every step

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

`test-cases.xlsx` has two sheets:

- **Test Cases**: the manual cases, with description, pre-conditions, steps, test data, and expected results
- **Automation Data**: the values the automated tests read at runtime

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

To watch the browser, set `headless=false` in `src/test/resources/config.properties`, or run:

```bash
mvn test -Dheadless=false
```

## Allure report

After the tests finish:

```bash
mvn io.qameta.allure:allure-maven:report
```

The HTML report is written to `target/site/allure-maven-plugin/index.html`.

If the Allure command line tool is installed, you can also run:

```bash
allure serve target/allure-results
```

Raw results are stored in `target/allure-results`. Each test attaches a screenshot.
