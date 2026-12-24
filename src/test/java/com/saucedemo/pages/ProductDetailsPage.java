package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for a single product page (inventory-item.html?id=...).
 */
public class ProductDetailsPage extends BasePage {

    // Locators
    private final By addToCartButton   = By.cssSelector("[data-test='add-to-cart']");
    private final By removeButton      = By.cssSelector("[data-test='remove']");
    private final By cartButton        = By.cssSelector("[data-test='add-to-cart'], [data-test='remove']");
    private final By backToProducts    = By.cssSelector("[data-test='back-to-products']");

    public ProductDetailsPage(WebDriver driver) {
        super(driver);
    }

    /** Waits until the product details are really shown. The URL changes a moment earlier than the page. */
    public void waitUntilShown() {
        waitForVisible(backToProducts);
    }

    public ProductDetailsPage clickAddToCart() {
        click(addToCartButton);
        return this;
    }

    public ProductDetailsPage clickRemove() {
        click(removeButton);
        return this;
    }

    /** Text of the cart button: "Add to cart" or "Remove". */
    public String getButtonText() {
        return getText(cartButton);
    }

    public void clickBackToProducts() {
        click(backToProducts);
    }
}
