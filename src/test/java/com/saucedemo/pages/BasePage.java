package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Common helpers shared by all Page Objects (explicit waits instead of Thread.sleep).
 */
public abstract class BasePage {

    protected static final String BASE_URL = "https://www.saucedemo.com/";

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected void type(By locator, String text) {
        WebElement element = waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected String getText(By locator) {
        return waitForVisible(locator).getText();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /** Reloads the current page (like pressing F5). */
    public void refreshPage() {
        driver.navigate().refresh();
    }

    // Product cards on the inventory page and rows in the cart share the same markup
    protected static final By ITEM      = By.cssSelector("[data-test='inventory-item']");
    protected static final By ITEM_NAME = By.cssSelector("[data-test='inventory-item-name']");

    /**
     * Finds a product card/row by its exact name. Gets all items by data-test
     * and compares the name in Java, so no XPath or text locators are needed.
     */
    protected WebElement findItemByName(String productName) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(ITEM));
        List<WebElement> items = driver.findElements(ITEM);
        for (WebElement item : items) {
            if (item.findElement(ITEM_NAME).getText().equals(productName)) {
                return item;
            }
        }
        throw new NoSuchElementException("No product with name: " + productName);
    }
}
