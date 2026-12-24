# SauceDemo UI Test Automation

Automated UI tests for [saucedemo.com](https://www.saucedemo.com), a public demo web shop. This is a personal practice project, built with the help of Claude Code.

## Tech stack

- Java 17
- Selenium WebDriver 4
- TestNG
- Maven
- Google Chrome

## What is tested

**Login**
- Successful login with valid credentials
- Empty username and/or password
- Wrong password, unknown user, case-sensitive username
- Locked out user
- Opening the inventory page without logging in
- Closing the error message

**Product sorting**
- Default sorting when the page opens
- Sorting by name (A to Z, Z to A) and by price (low to high, high to low)
- Cart contents and Remove buttons after sorting
- Sorting after opening a product and going back (known bug)

**Shopping cart**
- Adding products from the product list and the product details page
- Removing products from the cart, the product list and the details page
- Cart badge count, product names, prices and quantities
- Continue Shopping and Back to products navigation
- Cart contents after page refresh, and after logout and login

**Side menu**
- Logout, and opening the inventory page after logout
- Reset App State (known bug: product buttons are not reset)
- All Items from the cart and from the product details page
- About link address
- Dynamic Catalog links: Spinner, Slider and Lazy Load page titles
- Closing the menu

**Checkout**
- Complete order with one and with several products
- Required fields on the checkout form
- Products, prices, item total, tax and total on the overview
- Cancel on the form and on the overview
- Opening checkout pages without logging in

## Design

- **Page Object Model:** locators and actions live in page classes, assertions live in tests.
- **Explicit waits:** `WebDriverWait` is used instead of `Thread.sleep`.
- **Data-driven tests:** TestNG `@DataProvider` covers similar cases with one test method.
- **Independent tests:** each test starts with a new browser.

## Project structure

```
src/test/java/com/saucedemo/
├── base/    # browser setup and teardown
├── data/    # test users, product names, sort options, menu data, expected texts
├── pages/   # page objects
└── tests/   # test classes
docs/bugs/              # bug reports
testng.xml              # main test suite
testng-known-bugs.xml   # tests that fail because of known application bugs
```

## How to run

Requirements: JDK 17 or newer, Maven and Google Chrome. Selenium Manager downloads the browser driver automatically.

```bash
git clone https://github.com/Dragana0704/saucedemo-selenium-tests.git
cd saucedemo-selenium-tests
mvn test
```

Run without a browser window:

```bash
mvn test -Dheadless=true
```

Run only the tests for known application bugs (they are expected to fail until the bugs are fixed, see [`docs/bugs`](docs/bugs)):

```bash
mvn test -DsuiteXmlFile=testng-known-bugs.xml
```

## Working with Claude Code

- [`CLAUDE.md`](CLAUDE.md) holds the project rules for locators, waits, test design and Git.
- [`.claude/skills/write-tests`](.claude/skills/write-tests/SKILL.md) is a reusable skill for writing new tests: scenarios, plan, code, test run, review and commit.

The users and password in `TestData.java` are the public demo accounts listed on the SauceDemo login page.
