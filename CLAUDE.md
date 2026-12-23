# CLAUDE.md — saucedemo-tests

UI test automation for https://www.saucedemo.com using Java 17, Maven, Selenium 4 and TestNG, with the Page Object Model.

## Running the tests

- Regular tests: `mvn test`
- Headless: `mvn test -Dheadless=true`
- Known bugs: `mvn test -DsuiteXmlFile=testng-known-bugs.xml`

## Project structure (Page Object Model)

- Page classes are in `src/test/java/com/saucedemo/pages`, tests are in `src/test/java/com/saucedemo/tests`
- Shared logic (opening and closing the browser) is in `BaseTest` (`src/test/java/com/saucedemo/base`)
- Locators are `private` fields in the page class, never in the tests
- Each page method performs one action, for example `enterUsername()`, `clickLogin()`
- Page methods do not assert, they only perform actions and read data

## Locators

- Priority: `id` → `data-test` → `name` → CSS. Use XPath only if there is no other option
- Never use an absolute XPath (`/html/body/div[2]/...`)
- Do not locate elements by text that can change (for example, translated button labels)

## Waits

- Never use `Thread.sleep`
- Use `WebDriverWait` with `ExpectedConditions` before interacting with an element, with a maximum of 10 seconds
- Do not use implicit waits

## Tests

- Names describe behavior: `loginWithLockedUserShowsErrorMessage`
- One test checks one behavior
- Tests are independent: they do not depend on execution order or on data from another test
- Every assert has a message: `assertEquals(actual, expected, "Error message is incorrect")`
- Negative scenarios always check the error message, not only that the action failed
- Use `@DataProvider` for multiple cases of the same type

## Test data

- Users and passwords are kept in one file: `TestData.java`

## Workflow

- Show a plan before big changes
- After writing a test, run it with `mvn test` and show the results
- If a test fails, first explain whether the problem is in the test or in the application, and only then fix it
- If a test fails because of a bug in the application, do NOT change the test to make it pass. Move it to the `known-bugs` group and write a bug report in `docs/bugs/`
- Do not delete or change existing tests without asking
- Update `README.md` when the test list or run instructions change
- Explain changes in simple terms, I am learning automation

## Git

- Work directly on `main`, without pull requests. Run `git pull` before starting
- Before committing, show the changed files and test results, and wait for my approval
- Commit messages are in English, for example: "Add negative login tests"
- Do not push if any test outside the `known-bugs` group fails
