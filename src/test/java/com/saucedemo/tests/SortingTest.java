package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.data.ButtonTexts;
import com.saucedemo.data.SortOption;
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

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Product sorting tests. Every test starts with a fresh browser, logged in, on the product list.
 * The expected order is the list read before sorting, sorted in Java. This way the tests
 * also notice missing or duplicated products.
 *
 * Tests in the "known-bugs" group fail because of bugs in the application (see docs/bugs).
 * They are excluded from testng.xml. Run them with: mvn test -DsuiteXmlFile=testng-known-bugs.xml
 */
public class SortingTest extends BaseTest {

    private InventoryPage inventoryPage;
    private ProductDetailsPage productDetailsPage;
    private CartPage cartPage;
    private HeaderComponent header;

    // Runs after BaseTest.setUp(), so the browser is already open
    @BeforeMethod
    public void loginAsStandardUser() {
        inventoryPage = new InventoryPage(driver);
        productDetailsPage = new ProductDetailsPage(driver);
        cartPage = new CartPage(driver);
        header = new HeaderComponent(driver);

        new LoginPage(driver).open()
                .enterUsername(TestData.STANDARD_USER)
                .enterPassword(TestData.PASSWORD)
                .clickLogin();
        inventoryPage.isOnInventoryPage();
    }

    // ---------- Sorting by name ----------

    @Test(description = "A: Products are sorted by Name (A to Z) when the page opens")
    public void defaultSortingIsNameFromAToZ() {
        List<String> names = inventoryPage.getProductNames();

        Assert.assertEquals(inventoryPage.getActiveSortOption(), SortOption.NAME_A_TO_Z.getLabel(),
                "Default sort option is incorrect");
        Assert.assertFalse(names.isEmpty(), "Product list should not be empty");
        Assert.assertEquals(names, sorted(names, Comparator.naturalOrder()),
                "Products are not in A to Z order when the page opens");
    }

    @Test(description = "1: Sort by Name (A to Z)")
    public void sortByNameAscendingShowsProductsFromAToZ() {
        // A to Z is the default, so change the order first. Otherwise this test could not fail.
        inventoryPage.selectSortOption(SortOption.NAME_Z_TO_A);
        List<String> namesBefore = inventoryPage.getProductNames();
        List<String> expectedNames = sorted(namesBefore, Comparator.naturalOrder());
        Assert.assertNotEquals(namesBefore, expectedNames,
                "Products should not be in A to Z order before the test sorts them");

        inventoryPage.selectSortOption(SortOption.NAME_A_TO_Z);

        Assert.assertEquals(inventoryPage.getProductNames(), expectedNames,
                "Products are not sorted by name from A to Z");
    }

    @Test(description = "2: Sort by Name (Z to A)")
    public void sortByNameDescendingShowsProductsFromZToA() {
        List<String> namesBefore = inventoryPage.getProductNames();
        List<String> expectedNames = sorted(namesBefore, Comparator.reverseOrder());
        Assert.assertNotEquals(namesBefore, expectedNames,
                "Products should not be in Z to A order before the test sorts them");

        inventoryPage.selectSortOption(SortOption.NAME_Z_TO_A);

        Assert.assertEquals(inventoryPage.getProductNames(), expectedNames,
                "Products are not sorted by name from Z to A");
    }

    // ---------- Sorting by price ----------

    @DataProvider(name = "priceSortOptions")
    public Object[][] priceSortOptions() {
        return new Object[][] {
                // sort option,                  expected order of prices
                { SortOption.PRICE_LOW_TO_HIGH, Comparator.<BigDecimal>naturalOrder() }, // 3
                { SortOption.PRICE_HIGH_TO_LOW, Comparator.<BigDecimal>reverseOrder() }, // 4
        };
    }

    // Two products have the same price, so only the prices are compared, not the names
    @Test(dataProvider = "priceSortOptions",
          description = "3 / 4: Sort by Price (low to high) and (high to low)")
    public void sortByPriceShowsProductsInCorrectOrder(SortOption option, Comparator<BigDecimal> order) {
        List<BigDecimal> pricesBefore = inventoryPage.getProductPrices();
        List<BigDecimal> expectedPrices = sorted(pricesBefore, order);
        Assert.assertNotEquals(pricesBefore, expectedPrices,
                "Prices should not be in the expected order before the test sorts them");

        inventoryPage.selectSortOption(option);

        Assert.assertEquals(inventoryPage.getProductPrices(), expectedPrices,
                "Products are not sorted by " + option.getLabel());
    }

    // ---------- Sorting and the cart ----------

    @Test(description = "5: Products added to the cart stay in the cart after sorting")
    public void cartKeepsProductsAfterSorting() {
        inventoryPage.clickAddToCart(TestData.BACKPACK)
                     .clickAddToCart(TestData.BIKE_LIGHT);

        inventoryPage.selectSortOption(SortOption.PRICE_HIGH_TO_LOW);

        Assert.assertEquals(header.getCartBadgeCount(), 2,
                "Cart badge should stay 2 after sorting");

        header.clickCartIcon();

        Assert.assertEquals(cartPage.getItemNames(), List.of(TestData.BACKPACK, TestData.BIKE_LIGHT),
                "Cart should contain the same products after sorting");
    }

    @Test(description = "B: Products in the cart still show the Remove button after sorting")
    public void productsInCartKeepRemoveButtonAfterSorting() {
        inventoryPage.clickAddToCart(TestData.BACKPACK)
                     .clickAddToCart(TestData.BIKE_LIGHT);

        inventoryPage.selectSortOption(SortOption.PRICE_HIGH_TO_LOW);

        Assert.assertEquals(inventoryPage.getButtonText(TestData.BACKPACK), ButtonTexts.REMOVE,
                "Backpack is in the cart, so its button should stay Remove");
        Assert.assertEquals(inventoryPage.getButtonText(TestData.BIKE_LIGHT), ButtonTexts.REMOVE,
                "Bike Light is in the cart, so its button should stay Remove");
        Assert.assertEquals(inventoryPage.getButtonText(TestData.ONESIE), ButtonTexts.ADD_TO_CART,
                "Onesie is not in the cart, so its button should stay Add to cart");
    }

    // ---------- Sorting and navigation ----------

    // Known bug: docs/bugs/BUG-004-sorting-reset-after-product-details.md
    @Test(groups = "known-bugs",
          description = "6: Sorting stays the same after opening a product and going back")
    public void sortingIsKeptAfterReturningFromProductDetails() {
        inventoryPage.selectSortOption(SortOption.PRICE_HIGH_TO_LOW);
        List<String> namesBefore = inventoryPage.getProductNames();

        inventoryPage.clickProductName(TestData.BACKPACK);
        productDetailsPage.clickBackToProducts();

        Assert.assertTrue(inventoryPage.isOnInventoryPage(),
                "Back to products should open the product list");
        Assert.assertEquals(inventoryPage.getActiveSortOption(), SortOption.PRICE_HIGH_TO_LOW.getLabel(),
                "Selected sort option should stay the same after going back to the product list");
        Assert.assertEquals(inventoryPage.getProductNames(), namesBefore,
                "Product order should stay the same after going back to the product list");
    }

    /** Returns a sorted copy, the original list is not changed. */
    private <T> List<T> sorted(List<T> values, Comparator<? super T> order) {
        List<T> copy = new ArrayList<>(values);
        copy.sort(order);
        return copy;
    }
}
