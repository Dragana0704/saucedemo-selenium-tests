package com.saucedemo.pages;

import com.saucedemo.data.SortOption;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for the product list (inventory.html).
 */
public class InventoryPage extends BasePage {

    private final By inventoryList   = By.cssSelector("[data-test='inventory-list']");
    private final By sortDropdown    = By.cssSelector("[data-test='product-sort-container']");
    private final By activeSort      = By.cssSelector("[data-test='active-option']");
    // Locators inside one product card
    private final By addToCartButton = By.cssSelector("button[data-test^='add-to-cart']");
    private final By removeButton    = By.cssSelector("button[data-test^='remove']");
    private final By anyButton       = By.cssSelector("button");
    private final By itemPrice       = By.cssSelector("[data-test='inventory-item-price']");

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    /** True when the browser is on the inventory page. */
    public boolean isOnInventoryPage() {
        return wait.until(ExpectedConditions.urlContains("inventory.html"));
    }

    public InventoryPage clickAddToCart(String productName) {
        findInventoryItem(productName).findElement(addToCartButton).click();
        return this;
    }

    public InventoryPage clickRemove(String productName) {
        findInventoryItem(productName).findElement(removeButton).click();
        return this;
    }

    /** Text of the product's button: "Add to cart" or "Remove". */
    public String getButtonText(String productName) {
        return findInventoryItem(productName).findElement(anyButton).getText();
    }

    /** Price as shown on the page, e.g. "$29.99". */
    public String getProductPrice(String productName) {
        return findInventoryItem(productName).findElement(itemPrice).getText();
    }

    /** Opens the product details page by clicking the product name. */
    public void clickProductName(String productName) {
        findInventoryItem(productName).findElement(ITEM_NAME).click();
    }

    /** Selects a sort option and waits until the site shows it as the active one. */
    public InventoryPage selectSortOption(SortOption option) {
        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(sortDropdown));
        new Select(dropdown).selectByValue(option.getValue());
        wait.until(ExpectedConditions.textToBe(activeSort, option.getLabel()));
        return this;
    }

    /** Text of the active sort option, e.g. "Name (A to Z)". */
    public String getActiveSortOption() {
        return getText(activeSort);
    }

    /** Names of all products, in the order shown. */
    public List<String> getProductNames() {
        waitForVisible(inventoryList);
        List<String> names = new ArrayList<>();
        for (WebElement name : driver.findElements(ITEM_NAME)) {
            names.add(name.getText());
        }
        return names;
    }

    /** Prices of all products as numbers (without "$"), in the order shown. */
    public List<BigDecimal> getProductPrices() {
        waitForVisible(inventoryList);
        List<BigDecimal> prices = new ArrayList<>();
        for (WebElement price : driver.findElements(itemPrice)) {
            prices.add(new BigDecimal(price.getText().replace("$", "")));
        }
        return prices;
    }

    /**
     * Waits for the product list first: the cart page uses the same item markup,
     * so without this wait we could find a product on the previous page.
     */
    private WebElement findInventoryItem(String productName) {
        waitForVisible(inventoryList);
        return findItemByName(productName);
    }
}
