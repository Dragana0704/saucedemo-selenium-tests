package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.data.ButtonTexts;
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

import java.util.List;

/**
 * Shopping cart tests. Every test starts with a fresh browser, logged in, with an empty cart.
 */
public class CartTest extends BaseTest {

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

        logIn();
    }

    private void logIn() {
        loginPage.open()
                 .enterUsername(TestData.STANDARD_USER)
                 .enterPassword(TestData.PASSWORD)
                 .clickLogin();
        inventoryPage.isOnInventoryPage();
    }

    // ---------- Adding ----------

    @Test(description = "1: Adding one product shows badge 1 and changes the button to Remove")
    public void addingOneProductShowsBadgeAndRemoveButton() {
        inventoryPage.clickAddToCart(TestData.BACKPACK);

        Assert.assertEquals(header.getCartBadgeCount(), 1,
                "Cart badge should show 1 after adding one product");
        Assert.assertEquals(inventoryPage.getButtonText(TestData.BACKPACK), ButtonTexts.REMOVE,
                "Button should change to Remove after adding the product");
    }

    @DataProvider(name = "productLists")
    public Object[][] productLists() {
        return new Object[][] {
                // products to add,                                                     expected badge
                { new String[] { TestData.BACKPACK, TestData.BIKE_LIGHT, TestData.BOLT_TSHIRT }, 3 }, // 2
                { new String[] { TestData.BACKPACK, TestData.BIKE_LIGHT, TestData.BOLT_TSHIRT,
                                 TestData.FLEECE_JACKET, TestData.ONESIE, TestData.RED_TSHIRT }, 6 }, // A: all products
        };
    }

    @Test(dataProvider = "productLists",
          description = "2 / A: Adding several products shows the correct badge count")
    public void addingSeveralProductsShowsCorrectBadgeCount(String[] products, int expectedCount) {
        for (String product : products) {
            inventoryPage.clickAddToCart(product);
        }

        Assert.assertEquals(header.getCartBadgeCount(), expectedCount,
                "Cart badge does not show the number of added products");
    }

    @Test(description = "3: Adding a product from its details page shows badge 1 and Remove button")
    public void addingProductFromDetailsPageUpdatesBadge() {
        inventoryPage.clickProductName(TestData.BACKPACK);
        productDetailsPage.clickAddToCart();

        Assert.assertEquals(header.getCartBadgeCount(), 1,
                "Cart badge should show 1 after adding from the details page");
        Assert.assertEquals(productDetailsPage.getButtonText(), ButtonTexts.REMOVE,
                "Button on the details page should change to Remove");
    }

    // ---------- Cart content ----------

    @Test(description = "4: Cart shows the same product names and prices as the product list")
    public void cartShowsSameNamesAndPricesAsInventory() {
        String backpackPrice = inventoryPage.getProductPrice(TestData.BACKPACK);
        String bikeLightPrice = inventoryPage.getProductPrice(TestData.BIKE_LIGHT);
        inventoryPage.clickAddToCart(TestData.BACKPACK)
                     .clickAddToCart(TestData.BIKE_LIGHT);

        header.clickCartIcon();

        Assert.assertEquals(cartPage.getItemNames(), List.of(TestData.BACKPACK, TestData.BIKE_LIGHT),
                "Cart does not contain the added products");
        Assert.assertEquals(cartPage.getItemPrice(TestData.BACKPACK), backpackPrice,
                "Backpack price in the cart is different from the product list");
        Assert.assertEquals(cartPage.getItemPrice(TestData.BIKE_LIGHT), bikeLightPrice,
                "Bike Light price in the cart is different from the product list");
    }

    @Test(description = "5: With an empty cart the badge is not shown and the cart has no products")
    public void emptyCartHasNoBadge() {
        Assert.assertFalse(header.isCartBadgeDisplayed(),
                "Cart badge should not be shown when the cart is empty");

        header.clickCartIcon();

        Assert.assertTrue(cartPage.getItemNames().isEmpty(),
                "Cart should have no products");
    }

    @Test(description = "C: Each product in the cart has quantity 1")
    public void cartShowsQuantityOneForEachProduct() {
        inventoryPage.clickAddToCart(TestData.BACKPACK)
                     .clickAddToCart(TestData.BIKE_LIGHT);

        header.clickCartIcon();

        Assert.assertEquals(cartPage.getItemQuantity(TestData.BACKPACK), "1",
                "Backpack quantity in the cart should be 1");
        Assert.assertEquals(cartPage.getItemQuantity(TestData.BIKE_LIGHT), "1",
                "Bike Light quantity in the cart should be 1");
    }

    // ---------- Removing ----------

    @Test(description = "6: Removing a product in the cart removes it and decreases the badge")
    public void removingProductFromCartDecreasesBadge() {
        inventoryPage.clickAddToCart(TestData.BACKPACK)
                     .clickAddToCart(TestData.BIKE_LIGHT);
        header.clickCartIcon();

        cartPage.clickRemove(TestData.BACKPACK);

        Assert.assertEquals(cartPage.getItemNames(), List.of(TestData.BIKE_LIGHT),
                "Removed product should disappear from the cart");
        Assert.assertEquals(header.getCartBadgeCount(), 1,
                "Cart badge should decrease to 1");
    }

    @Test(description = "7: Removing the last product hides the badge")
    public void removingLastProductHidesBadge() {
        inventoryPage.clickAddToCart(TestData.BACKPACK);
        header.clickCartIcon();

        cartPage.clickRemove(TestData.BACKPACK);

        Assert.assertTrue(header.isCartBadgeHidden(),
                "Cart badge should disappear when the cart is empty");
    }

    @Test(description = "8: Removing a product from the product list decreases the badge")
    public void removingProductFromInventoryDecreasesBadge() {
        inventoryPage.clickAddToCart(TestData.BACKPACK)
                     .clickAddToCart(TestData.BIKE_LIGHT);

        inventoryPage.clickRemove(TestData.BACKPACK);

        Assert.assertEquals(header.getCartBadgeCount(), 1,
                "Cart badge should decrease to 1");
        Assert.assertEquals(inventoryPage.getButtonText(TestData.BACKPACK), ButtonTexts.ADD_TO_CART,
                "Button should change back to Add to cart");
    }

    @Test(description = "B: Removing a product on its details page hides the badge")
    public void removingProductFromDetailsPageHidesBadge() {
        inventoryPage.clickProductName(TestData.BACKPACK);
        productDetailsPage.clickAddToCart();

        productDetailsPage.clickRemove();

        Assert.assertTrue(header.isCartBadgeHidden(),
                "Cart badge should disappear after removing the only product");
        Assert.assertEquals(productDetailsPage.getButtonText(), ButtonTexts.ADD_TO_CART,
                "Button on the details page should change back to Add to cart");
    }

    @Test(description = "E: Reset App State empties the cart")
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

    // ---------- Navigation ----------

    @Test(description = "9: Continue Shopping goes back to the product list and keeps the badge")
    public void continueShoppingKeepsBadgeCount() {
        inventoryPage.clickAddToCart(TestData.BACKPACK)
                     .clickAddToCart(TestData.BIKE_LIGHT);
        header.clickCartIcon();

        cartPage.clickContinueShopping();

        Assert.assertTrue(inventoryPage.isOnInventoryPage(),
                "Continue Shopping should open the product list");
        Assert.assertEquals(header.getCartBadgeCount(), 2,
                "Cart badge should stay 2");
    }

    @Test(description = "D: Back to products from the details page keeps the badge")
    public void backToProductsKeepsBadgeCount() {
        inventoryPage.clickAddToCart(TestData.BACKPACK)
                     .clickAddToCart(TestData.BIKE_LIGHT);
        inventoryPage.clickProductName(TestData.ONESIE);

        productDetailsPage.clickBackToProducts();

        Assert.assertTrue(inventoryPage.isOnInventoryPage(),
                "Back to products should open the product list");
        Assert.assertEquals(header.getCartBadgeCount(), 2,
                "Cart badge should stay 2");
    }

    // ---------- Persistence ----------

    @Test(description = "10: The cart keeps its products after a page refresh")
    public void cartKeepsProductsAfterRefresh() {
        inventoryPage.clickAddToCart(TestData.BACKPACK)
                     .clickAddToCart(TestData.BIKE_LIGHT);
        header.clickCartIcon();

        cartPage.refreshPage();

        Assert.assertEquals(cartPage.getItemNames(), List.of(TestData.BACKPACK, TestData.BIKE_LIGHT),
                "Cart should keep the same products after refresh");
    }

    @Test(description = "11: The cart keeps the product after logout and login again")
    public void cartKeepsProductAfterLogoutAndLogin() {
        inventoryPage.clickAddToCart(TestData.BACKPACK);

        header.clickMenuButton();
        header.clickLogoutLink();
        logIn();
        header.clickCartIcon();

        Assert.assertEquals(cartPage.getItemNames(), List.of(TestData.BACKPACK),
                "Cart should still contain the product added before logout");
    }
}
