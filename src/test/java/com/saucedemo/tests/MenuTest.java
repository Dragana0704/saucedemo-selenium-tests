package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.data.ButtonTexts;
import com.saucedemo.data.ErrorMessages;
import com.saucedemo.data.MenuData;
import com.saucedemo.data.TestData;
import com.saucedemo.pages.CartPage;
import com.saucedemo.pages.HeaderComponent;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.pages.ProductDetailsPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Side menu tests. Every test starts with a fresh browser, logged in, with an empty cart.
 *
 * Tests in the "known-bugs" group fail because of bugs in the application (see docs/bugs).
 * They are excluded from testng.xml. Run them with: mvn test -DsuiteXmlFile=testng-known-bugs.xml
 */
public class MenuTest extends BaseTest {

    private LoginPage loginPage;
    private InventoryPage inventoryPage;
    private ProductDetailsPage productDetailsPage;
    private CartPage cartPage;
    private HeaderComponent header;

    // Runs after BaseTest.setUp(), so the browser is already open
    @BeforeMethod
    public void loginAsStandardUser() {
        loginPage = new LoginPage(driver);
        inventoryPage = new InventoryPage(driver);
        productDetailsPage = new ProductDetailsPage(driver);
        cartPage = new CartPage(driver);
        header = new HeaderComponent(driver);

        loginPage.open()
                 .enterUsername(TestData.STANDARD_USER)
                 .enterPassword(TestData.PASSWORD)
                 .clickLogin();
        inventoryPage.isOnInventoryPage();
    }

    // ---------- Logout ----------

    @Test(description = "1: Logout returns the user to the login page")
    public void logoutReturnsUserToLoginPage() {
        header.clickMenuButton();
        header.clickLogoutLink();

        Assert.assertTrue(loginPage.isOnLoginPage(),
                "Logout should open the login page");
    }

    @Test(description = "2: After logout, the product list cannot be opened without logging in")
    public void openingInventoryAfterLogoutShowsErrorMessage() {
        header.clickMenuButton();
        header.clickLogoutLink();
        loginPage.isOnLoginPage(); // wait until the logout is finished

        loginPage.openPageWithoutLogin("inventory.html");

        Assert.assertTrue(loginPage.isOnLoginPage(),
                "User should be sent back to the login page");
        Assert.assertEquals(loginPage.getErrorMessage(), ErrorMessages.INVENTORY_REQUIRES_LOGIN,
                "Error message for opening the product list after logout is incorrect");
    }

    // ---------- Reset App State ----------

    @Test(description = "3: Reset App State empties the cart")
    public void resetAppStateEmptiesCart() {
        inventoryPage.clickAddToCart(TestData.BACKPACK)
                     .clickAddToCart(TestData.BIKE_LIGHT);

        header.clickMenuButton();
        header.clickResetAppStateLink();

        Assert.assertTrue(header.isCartBadgeHidden(),
                "Cart badge should disappear after Reset App State");

        header.clickCloseMenuButton();
        header.clickCartIcon();

        Assert.assertTrue(cartPage.getItemNames().isEmpty(),
                "Cart should be empty after Reset App State");
    }

    // Known bug: docs/bugs/BUG-005-remove-button-after-reset-app-state.md
    @Test(groups = "known-bugs",
          description = "4: After Reset App State the buttons show Add to cart again, without a page refresh")
    public void resetAppStateChangesButtonsBackToAddToCart() {
        inventoryPage.clickAddToCart(TestData.BACKPACK)
                     .clickAddToCart(TestData.BIKE_LIGHT);

        header.clickMenuButton();
        header.clickResetAppStateLink();

        Assert.assertTrue(header.isCartBadgeHidden(),
                "Cart badge should disappear after Reset App State");
        Assert.assertEquals(inventoryPage.getButtonText(TestData.BACKPACK), ButtonTexts.ADD_TO_CART,
                "Backpack button should change back to Add to cart after Reset App State");
        Assert.assertEquals(inventoryPage.getButtonText(TestData.BIKE_LIGHT), ButtonTexts.ADD_TO_CART,
                "Bike Light button should change back to Add to cart after Reset App State");
    }

    // ---------- All Items ----------

    @DataProvider(name = "allItemsStartPages")
    public Object[][] allItemsStartPages() {
        return new Object[][] {
                { "cart" },
                { "product details" },
        };
    }

    @Test(dataProvider = "allItemsStartPages",
          description = "5: All Items opens the product list from the cart and from a product details page")
    public void allItemsOpensProductList(String startPage) {
        if (startPage.equals("cart")) {
            header.clickCartIcon();
            cartPage.waitUntilShown();
        } else {
            inventoryPage.clickProductName(TestData.BACKPACK);
            productDetailsPage.waitUntilShown();
        }

        header.clickMenuButton();
        header.clickAllItemsLink();

        Assert.assertTrue(inventoryPage.isOnInventoryPage(),
                "All Items should open the product list");
        Assert.assertEquals(header.waitForPageTitle(MenuData.PRODUCTS_TITLE), MenuData.PRODUCTS_TITLE,
                "Page title after clicking All Items is incorrect");
        Assert.assertFalse(inventoryPage.getProductNames().isEmpty(),
                "Product list should show products");
    }

    @Test(description = "B: All Items keeps the products in the cart")
    public void allItemsKeepsCartBadgeCount() {
        inventoryPage.clickAddToCart(TestData.BACKPACK)
                     .clickAddToCart(TestData.BIKE_LIGHT);
        header.clickCartIcon();
        cartPage.waitUntilShown();

        header.clickMenuButton();
        header.clickAllItemsLink();

        Assert.assertTrue(inventoryPage.isOnInventoryPage(),
                "All Items should open the product list");
        Assert.assertEquals(header.getCartBadgeCount(), 2,
                "Cart badge should stay 2 after clicking All Items");
    }

    // ---------- About ----------

    // Only the link is checked. It is not clicked, because it leads to an external site.
    @Test(description = "6: The About link points to the Sauce Labs site")
    public void aboutLinkPointsToSauceLabs() {
        header.clickMenuButton();

        Assert.assertEquals(header.getAboutLinkUrl(), MenuData.ABOUT_URL,
                "About link points to the wrong address");
    }

    // ---------- Dynamic Catalog ----------

    @DataProvider(name = "dynamicCatalogLinks")
    public Object[][] dynamicCatalogLinks() {
        return new Object[][] {
                // link in the submenu, expected title
                { "Spinner",   MenuData.SPINNER_TITLE },   // 7
                { "Slider",    MenuData.SLIDER_TITLE },    // 8
                { "Lazy Load", MenuData.LAZY_LOAD_TITLE }, // 9
        };
    }

    // Only the title is checked here, the page contents are a separate task
    @Test(dataProvider = "dynamicCatalogLinks",
          description = "7 / 8 / 9: Dynamic Catalog links open the page with the correct title")
    public void dynamicCatalogLinkOpensPageWithCorrectTitle(String link, String expectedTitle) {
        header.clickMenuButton();
        header.clickDynamicCatalogLink();

        switch (link) {
            case "Spinner"   -> header.clickSpinnerLink();
            case "Slider"    -> header.clickSliderLink();
            case "Lazy Load" -> header.clickLazyLoadLink();
            default          -> throw new IllegalArgumentException("Unknown link: " + link);
        }

        Assert.assertEquals(header.waitForPageTitle(expectedTitle), expectedTitle,
                "Title of the " + link + " page is incorrect");
    }

    // ---------- Closing the menu ----------

    @Test(description = "A: The X button closes the menu")
    public void closeButtonHidesMenu() {
        header.clickMenuButton();
        Assert.assertTrue(header.isMenuOpen(), "Menu should be open before the test closes it");

        header.clickCloseMenuButton();

        Assert.assertTrue(header.isMenuHidden(), "Menu should be hidden after clicking X");
    }
}
