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
    private final By allItemsLink       = By.cssSelector("[data-test='inventory-sidebar-link']");
    private final By aboutLink          = By.cssSelector("[data-test='about-sidebar-link']");
    private final By dynamicCatalogLink = By.cssSelector("[data-test='dynamic-catalog-sidebar-link']");
    private final By spinnerLink        = By.cssSelector("[data-test='dynamic-catalog-spinner-link']");
    private final By sliderLink         = By.cssSelector("[data-test='dynamic-catalog-slider-link']");
    private final By lazyLoadLink       = By.cssSelector("[data-test='dynamic-catalog-lazy-load-link']");
    private final By pageTitle          = By.cssSelector("[data-test='title']");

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

    public void clickAllItemsLink() {
        click(allItemsLink);
    }

    /** Opens the submenu with the Spinner, Slider and Lazy Load links. */
    public void clickDynamicCatalogLink() {
        click(dynamicCatalogLink);
    }

    public void clickSpinnerLink() {
        click(spinnerLink);
    }

    public void clickSliderLink() {
        click(sliderLink);
    }

    public void clickLazyLoadLink() {
        click(lazyLoadLink);
    }

    /** Address of the About link (the menu must be open). The link is not clicked. */
    public String getAboutLinkUrl() {
        return waitForVisible(aboutLink).getDomProperty("href");
    }

    /** True if the menu is open (the X button is visible). */
    public boolean isMenuOpen() {
        return waitForVisible(closeMenuButton).isDisplayed();
    }

    /** True if the menu disappears within the wait timeout. */
    public boolean isMenuHidden() {
        try {
            return wait.until(ExpectedConditions.invisibilityOfElementLocated(closeMenuButton));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Waits until the page shows the expected title, because the previous title can stay
     * for a moment after a click. Returns the title that is really shown, so the test can check it.
     */
    public String waitForPageTitle(String expectedTitle) {
        try {
            wait.until(ExpectedConditions.textToBe(pageTitle, expectedTitle));
        } catch (TimeoutException e) {
            // the test reports the difference between the expected and the shown title
        }
        return getText(pageTitle);
    }
}
