package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for the cart page (cart.html).
 */
public class CartPage extends BasePage {

    // Locators
    private final By cartList         = By.cssSelector("[data-test='cart-list']");
    private final By continueShopping = By.cssSelector("[data-test='continue-shopping']");
    private final By checkoutButton   = By.id("checkout");
    // Locators inside one cart row
    private final By itemPrice        = By.cssSelector("[data-test='inventory-item-price']");
    private final By itemQuantity     = By.cssSelector("[data-test='item-quantity']");
    private final By removeButton     = By.cssSelector("button[data-test^='remove']");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    /** True when the browser is on the cart page. */
    public boolean isOnCartPage() {
        return wait.until(ExpectedConditions.urlContains("cart.html"));
    }

    /** Waits until the cart is really shown. The URL changes a moment earlier than the page. */
    public void waitUntilShown() {
        waitForVisible(cartList);
    }

    /** Names of all products in the cart, in the order shown. Empty list if the cart is empty. */
    public List<String> getItemNames() {
        waitForVisible(cartList);
        List<String> names = new ArrayList<>();
        for (WebElement name : driver.findElements(ITEM_NAME)) {
            names.add(name.getText());
        }
        return names;
    }

    /** Price of a product in the cart, e.g. "$29.99". */
    public String getItemPrice(String productName) {
        return findCartItem(productName).findElement(itemPrice).getText();
    }

    /** Quantity (QTY) of a product in the cart. */
    public String getItemQuantity(String productName) {
        return findCartItem(productName).findElement(itemQuantity).getText();
    }

    public CartPage clickRemove(String productName) {
        findCartItem(productName).findElement(removeButton).click();
        return this;
    }

    /**
     * Waits for the cart list first: the product list page uses the same item markup,
     * so without this wait we could find a product on the previous page.
     */
    private WebElement findCartItem(String productName) {
        waitForVisible(cartList);
        return findItemByName(productName);
    }

    public void clickContinueShopping() {
        click(continueShopping);
    }

    public void clickCheckout() {
        click(checkoutButton);
    }

    /** True if the Checkout button can be used (it has no "disabled" attribute). */
    public boolean isCheckoutButtonEnabled() {
        return waitForVisible(checkoutButton).isEnabled();
    }
}
