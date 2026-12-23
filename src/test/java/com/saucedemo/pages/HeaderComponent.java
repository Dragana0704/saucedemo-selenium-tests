package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * The header shown on every page after login: cart icon with badge and the side menu.
 */
public class HeaderComponent extends BasePage {

    // Locators
    private final By cartBadge      = By.cssSelector("[data-test='shopping-cart-badge']");
    private final By cartLink       = By.cssSelector("[data-test='shopping-cart-link']");
    private final By menuButton     = By.id("react-burger-menu-btn");
    private final By closeMenuButton = By.id("react-burger-cross-btn");
    private final By logoutLink     = By.cssSelector("[data-test='logout-sidebar-link']");
    private final By resetAppLink   = By.cssSelector("[data-test='reset-sidebar-link']");

    public HeaderComponent(WebDriver driver) {
        super(driver);
    }

    /** Number shown on the cart badge. */
    public int getCartBadgeCount() {
        return Integer.parseInt(getText(cartBadge));
    }

    /** True if the cart badge is on the page right now (no waiting). */
    public boolean isCartBadgeDisplayed() {
        waitForVisible(cartLink); // make sure the header is loaded first
        return !driver.findElements(cartBadge).isEmpty();
    }

    /** True if the cart badge disappears within the wait timeout. */
    public boolean isCartBadgeHidden() {
        try {
            return wait.until(ExpectedConditions.invisibilityOfElementLocated(cartBadge));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void clickCartIcon() {
        click(cartLink);
    }

    public void clickMenuButton() {
        click(menuButton);
    }

    public void clickCloseMenuButton() {
        click(closeMenuButton);
    }

    public void clickLogoutLink() {
        click(logoutLink);
    }

    public void clickResetAppStateLink() {
        click(resetAppLink);
    }
}
