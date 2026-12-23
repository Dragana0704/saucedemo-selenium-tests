package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object for the checkout form (checkout-step-one.html).
 */
public class CheckoutInformationPage extends BasePage {

    // Locators
    private final By firstNameInput   = By.id("first-name");
    private final By lastNameInput    = By.id("last-name");
    private final By postalCodeInput  = By.id("postal-code");
    private final By continueButton   = By.id("continue");
    private final By cancelButton     = By.id("cancel");
    private final By errorMessage     = By.cssSelector("[data-test='error']");
    private final By closeErrorButton = By.cssSelector("[data-test='error-button']");

    public CheckoutInformationPage(WebDriver driver) {
        super(driver);
    }

    /** True when the browser is on the checkout form. */
    public boolean isOnInformationPage() {
        return wait.until(ExpectedConditions.urlContains("checkout-step-one.html"));
    }

    public CheckoutInformationPage enterFirstName(String firstName) {
        type(firstNameInput, firstName);
        return this;
    }

    public CheckoutInformationPage enterLastName(String lastName) {
        type(lastNameInput, lastName);
        return this;
    }

    public CheckoutInformationPage enterPostalCode(String postalCode) {
        type(postalCodeInput, postalCode);
        return this;
    }

    public void clickContinue() {
        click(continueButton);
    }

    public void clickCancel() {
        click(cancelButton);
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }

    /** True if an error message appears within the wait timeout. */
    public boolean isErrorMessageDisplayed() {
        try {
            return waitForVisible(errorMessage).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Clicks the X button on the error message. */
    public void clickCloseError() {
        click(closeErrorButton);
    }

    /** True if the error message disappears within the wait timeout. */
    public boolean isErrorMessageHidden() {
        try {
            return wait.until(ExpectedConditions.invisibilityOfElementLocated(errorMessage));
        } catch (TimeoutException e) {
            return false;
        }
    }
}
