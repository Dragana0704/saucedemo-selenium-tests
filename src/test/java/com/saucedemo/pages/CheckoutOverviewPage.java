package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for the order overview (checkout-step-two.html).
 */
public class CheckoutOverviewPage extends BasePage {

    // Locators
    private final By itemPrice      = By.cssSelector("[data-test='inventory-item-price']");
    private final By itemTotalLabel = By.cssSelector("[data-test='subtotal-label']");
    private final By taxLabel       = By.cssSelector("[data-test='tax-label']");
    private final By totalLabel     = By.cssSelector("[data-test='total-label']");
    private final By finishButton   = By.id("finish");
    private final By cancelButton   = By.id("cancel");

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
    }

    /** Names of all products on the overview, in the order shown. */
    public List<String> getItemNames() {
        return getTexts(ITEM_NAME);
    }

    /** Prices of all products as shown, e.g. "$29.99", in the same order as the names. */
    public List<String> getItemPrices() {
        return getTexts(itemPrice);
    }

    /** Amount from the "Item total: $55.97" line. */
    public BigDecimal getItemTotal() {
        return readAmount(itemTotalLabel);
    }

    /** The whole item total line exactly as shown, e.g. "Item total: $55.97". */
    public String getItemTotalText() {
        return getText(itemTotalLabel);
    }

    /** Amount from the "Tax: $4.48" line. */
    public BigDecimal getTax() {
        return readAmount(taxLabel);
    }

    /** Amount from the "Total: $60.45" line. */
    public BigDecimal getTotal() {
        return readAmount(totalLabel);
    }

    public void clickFinish() {
        click(finishButton);
    }

    public void clickCancel() {
        click(cancelButton);
    }

    /**
     * Waits for the item total first: the cart page uses the same item markup,
     * but only the overview has an item total.
     */
    private List<String> getTexts(By locator) {
        waitForVisible(itemTotalLabel);
        List<String> texts = new ArrayList<>();
        for (WebElement element : driver.findElements(locator)) {
            texts.add(element.getText());
        }
        return texts;
    }

    /** Takes the number after the $ sign. BigDecimal keeps cents exact, double does not. */
    private BigDecimal readAmount(By locator) {
        String text = getText(locator);
        return new BigDecimal(text.substring(text.indexOf('$') + 1));
    }
}
