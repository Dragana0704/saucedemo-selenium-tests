package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object for the SauceDemo login page (https://www.saucedemo.com/).
 */
public class LoginPage extends BasePage {

    // Locators
    private final By usernameInput = By.id("user-name");
    private final By passwordInput = By.id("password");
    private final By loginButton   = By.id("login-button");
    private final By errorMessage  = By.cssSelector("[data-test='error']");
    private final By closeErrorButton = By.cssSelector("[data-test='error-button']");
    private final By pageTitle     = By.cssSelector("[data-test='title']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(BASE_URL);
        waitForVisible(usernameInput);
        return this;
    }

    public LoginPage enterUsername(String username) {
        type(usernameInput, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(passwordInput, password);
        return this;
    }

    public void clickLogin() {
        click(loginButton);
    }

    /** Waits for the inventory page after a successful login. */
    public boolean isLoggedIn() {
        return wait.until(ExpectedConditions.urlContains("inventory.html"));
    }

    /** Title shown on the page after login (e.g. "Products"). */
    public String getPageTitle() {
        return getText(pageTitle);
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }

    /** Opens a page of the site directly, e.g. "inventory.html", without logging in. */
    public LoginPage openPageWithoutLogin(String path) {
        driver.get(BASE_URL + path);
        return this;
    }

    /** Clicks the X button on the error message. */
    public LoginPage clickCloseError() {
        click(closeErrorButton);
        return this;
    }

    /** True if the error message disappears within the wait timeout. */
    public boolean isErrorMessageHidden() {
        try {
            return wait.until(ExpectedConditions.invisibilityOfElementLocated(errorMessage));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** True if the browser is on the login page (start URL with a visible login button). */
    public boolean isOnLoginPage() {
        waitForVisible(loginButton);
        return driver.getCurrentUrl().equals(BASE_URL);
    }
}
