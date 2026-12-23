package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for the page shown after a finished order (checkout-complete.html).
 */
public class CheckoutCompletePage extends BasePage {

    // Locators
    private final By completeHeader = By.cssSelector("[data-test='complete-header']");
    private final By backHomeButton = By.id("back-to-products");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
    }

    /** Success message, e.g. "Thank you for your order!". */
    public String getSuccessMessage() {
        return getText(completeHeader);
    }

    public void clickBackHome() {
        click(backHomeButton);
    }
}
