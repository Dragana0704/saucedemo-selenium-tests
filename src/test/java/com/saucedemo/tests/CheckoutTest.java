package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.data.ErrorMessages;
import com.saucedemo.data.Messages;
import com.saucedemo.data.TestData;
import com.saucedemo.pages.CartPage;
import com.saucedemo.pages.CheckoutCompletePage;
import com.saucedemo.pages.CheckoutInformationPage;
import com.saucedemo.pages.CheckoutOverviewPage;
import com.saucedemo.pages.HeaderComponent;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Checkout tests. Every test starts with a fresh browser, logged in, with an empty cart.
 *
 * Tests in the "known-bugs" group fail because of bugs in the application (see docs/bugs).
 * They are excluded from testng.xml. Run them with: mvn test -DsuiteXmlFile=testng-known-bugs.xml
 */
public class CheckoutTest extends BaseTest {

    private static final List<String> ONE_PRODUCT = List.of(TestData.BACKPACK);
    private static final List<String> THREE_PRODUCTS =
            List.of(TestData.BACKPACK, TestData.BIKE_LIGHT, TestData.BOLT_TSHIRT);

    private InventoryPage inventoryPage;
    private CartPage cartPage;
    private CheckoutInformationPage informationPage;
    private CheckoutOverviewPage overviewPage;
    private CheckoutCompletePage completePage;
    private HeaderComponent header;

    // Runs after BaseTest.setUp(), so the browser is already open
    @BeforeMethod
    public void loginAsStandardUser() {
        inventoryPage = new InventoryPage(driver);
        cartPage = new CartPage(driver);
        informationPage = new CheckoutInformationPage(driver);
        overviewPage = new CheckoutOverviewPage(driver);
        completePage = new CheckoutCompletePage(driver);
        header = new HeaderComponent(driver);

        new LoginPage(driver).open()
                             .enterUsername(TestData.STANDARD_USER)
                             .enterPassword(TestData.PASSWORD)
                             .clickLogin();
        inventoryPage.isOnInventoryPage();
    }

    // ---------- Shared steps ----------

    private void addProductsAndOpenCart(List<String> products) {
        for (String product : products) {
            inventoryPage.clickAddToCart(product);
        }
        header.clickCartIcon();
    }

    private void submitInformation(String firstName, String lastName, String postalCode) {
        informationPage.enterFirstName(firstName)
                       .enterLastName(lastName)
                       .enterPostalCode(postalCode)
                       .clickContinue();
    }

    private void goToOverview(List<String> products) {
        addProductsAndOpenCart(products);
        cartPage.clickCheckout();
        submitInformation(TestData.FIRST_NAME, TestData.LAST_NAME, TestData.POSTAL_CODE);
    }

    // ---------- Complete order ----------

    @DataProvider(name = "orders")
    public Object[][] orders() {
        return new Object[][] {
                { ONE_PRODUCT },    // 1
                { THREE_PRODUCTS }, // 2
        };
    }

    @Test(dataProvider = "orders",
          description = "1 / 2: A finished order shows the success message and Back Home opens the product list")
    public void completingOrderShowsSuccessMessageAndReturnsHome(List<String> products) {
        goToOverview(products);
        overviewPage.clickFinish();

        Assert.assertEquals(completePage.getSuccessMessage(), Messages.ORDER_COMPLETE,
                "Success message after finishing the order is not correct");

        completePage.clickBackHome();

        Assert.assertTrue(inventoryPage.isOnInventoryPage(),
                "Back Home should open the product list");
    }

    @Test(description = "3: A finished order hides the badge and empties the cart")
    public void completingOrderEmptiesCart() {
        goToOverview(THREE_PRODUCTS);
        overviewPage.clickFinish();

        Assert.assertTrue(header.isCartBadgeHidden(),
                "Cart badge should disappear after finishing the order");

        completePage.clickBackHome();
        header.clickCartIcon();

        Assert.assertTrue(cartPage.getItemNames().isEmpty(),
                "Cart should be empty after finishing the order");
    }

    // ---------- Form validation ----------

    @DataProvider(name = "emptyFields")
    public Object[][] emptyFields() {
        return new Object[][] {
                // first name,          last name,          postal code,          expected error
                { TestData.EMPTY,      TestData.LAST_NAME, TestData.POSTAL_CODE, ErrorMessages.FIRST_NAME_REQUIRED },  // 4
                { TestData.FIRST_NAME, TestData.EMPTY,     TestData.POSTAL_CODE, ErrorMessages.LAST_NAME_REQUIRED },   // 5
                { TestData.FIRST_NAME, TestData.LAST_NAME, TestData.EMPTY,       ErrorMessages.POSTAL_CODE_REQUIRED }, // 6
                { TestData.EMPTY,      TestData.EMPTY,     TestData.EMPTY,       ErrorMessages.FIRST_NAME_REQUIRED },  // 7: first name checked first
        };
    }

    @Test(dataProvider = "emptyFields",
          description = "4-7: An empty required field shows which field is required")
    public void checkoutWithEmptyFieldShowsRequiredFieldError(String firstName, String lastName,
                                                              String postalCode, String expectedError) {
        addProductsAndOpenCart(ONE_PRODUCT);
        cartPage.clickCheckout();

        submitInformation(firstName, lastName, postalCode);

        Assert.assertEquals(informationPage.getErrorMessage(), expectedError,
                "Error message for an empty field is not correct");
        Assert.assertTrue(informationPage.isOnInformationPage(),
                "User should stay on the checkout form");
    }

    @DataProvider(name = "blankFields")
    public Object[][] blankFields() {
        return new Object[][] {
                // first name,          last name,          postal code,          expected error
                { TestData.BLANK,      TestData.LAST_NAME, TestData.POSTAL_CODE, ErrorMessages.FIRST_NAME_REQUIRED },
                { TestData.FIRST_NAME, TestData.BLANK,     TestData.POSTAL_CODE, ErrorMessages.LAST_NAME_REQUIRED },
                { TestData.FIRST_NAME, TestData.LAST_NAME, TestData.BLANK,       ErrorMessages.POSTAL_CODE_REQUIRED },
        };
    }

    // Known bug: docs/bugs/BUG-001-checkout-accepts-blank-fields.md
    @Test(dataProvider = "blankFields", groups = "known-bugs",
          description = "8: A required field with only spaces shows which field is required")
    public void checkoutWithBlankFieldShowsRequiredFieldError(String firstName, String lastName,
                                                              String postalCode, String expectedError) {
        addProductsAndOpenCart(ONE_PRODUCT);
        cartPage.clickCheckout();

        submitInformation(firstName, lastName, postalCode);

        Assert.assertTrue(informationPage.isErrorMessageDisplayed(),
                "A field with only spaces should be rejected with: " + expectedError);
        Assert.assertEquals(informationPage.getErrorMessage(), expectedError,
                "Error message for a field with only spaces is not correct");
    }

    @Test(description = "A: Clicking X on the form error message hides it")
    public void closingFormErrorMessageHidesIt() {
        addProductsAndOpenCart(ONE_PRODUCT);
        cartPage.clickCheckout();
        submitInformation(TestData.EMPTY, TestData.EMPTY, TestData.EMPTY);

        Assert.assertEquals(informationPage.getErrorMessage(), ErrorMessages.FIRST_NAME_REQUIRED,
                "Error message should be shown before closing it");

        informationPage.clickCloseError();

        Assert.assertTrue(informationPage.isErrorMessageHidden(),
                "Error message should disappear after clicking X");
    }

    // ---------- Overview ----------

    @Test(description = "9: Overview shows the same products and prices as the cart")
    public void overviewShowsSameProductsAndPricesAsCart() {
        addProductsAndOpenCart(THREE_PRODUCTS);
        List<String> cartNames = cartPage.getItemNames();
        List<String> cartPrices = new ArrayList<>();
        for (String name : cartNames) {
            cartPrices.add(cartPage.getItemPrice(name));
        }
        Assert.assertEquals(cartNames, THREE_PRODUCTS,
                "Cart should contain the added products before checkout");

        cartPage.clickCheckout();
        submitInformation(TestData.FIRST_NAME, TestData.LAST_NAME, TestData.POSTAL_CODE);

        Assert.assertEquals(overviewPage.getItemNames(), cartNames,
                "Products on the overview are different from the cart");
        Assert.assertEquals(overviewPage.getItemPrices(), cartPrices,
                "Prices on the overview are different from the cart");
    }

    @Test(description = "10: Item total is the sum of the product prices")
    public void itemTotalEqualsSumOfProductPrices() {
        goToOverview(THREE_PRODUCTS);

        List<String> prices = overviewPage.getItemPrices();
        BigDecimal expectedItemTotal = BigDecimal.ZERO;
        for (String price : prices) {
            expectedItemTotal = expectedItemTotal.add(new BigDecimal(price.replace("$", "")));
        }

        Assert.assertEquals(prices.size(), THREE_PRODUCTS.size(),
                "Overview should show a price for each product");
        Assert.assertEquals(overviewPage.getItemTotal(), expectedItemTotal,
                "Item total is not the sum of the product prices");
    }

    // Known bug: docs/bugs/BUG-003-item-total-not-formatted.md
    // Only some product combinations show the bug, Bike Light + Fleece Jacket is one of them
    @Test(groups = "known-bugs",
          description = "BUG-003: Item total is shown with exactly two decimals")
    public void itemTotalIsShownWithTwoDecimals() {
        goToOverview(List.of(TestData.BIKE_LIGHT, TestData.FLEECE_JACKET));

        BigDecimal expectedItemTotal = BigDecimal.ZERO;
        for (String price : overviewPage.getItemPrices()) {
            expectedItemTotal = expectedItemTotal.add(new BigDecimal(price.replace("$", "")));
        }

        Assert.assertEquals(overviewPage.getItemTotalText(), "Item total: $" + expectedItemTotal,
                "Item total should be shown with exactly two decimals");
    }

    @Test(description = "11: Total is item total plus the tax shown on the page")
    public void totalEqualsItemTotalPlusTax() {
        goToOverview(THREE_PRODUCTS);

        BigDecimal expectedTotal = overviewPage.getItemTotal().add(overviewPage.getTax());

        Assert.assertEquals(overviewPage.getTotal(), expectedTotal,
                "Total is not item total plus tax");
    }

    // ---------- Cancel ----------

    @Test(description = "12: Cancel on the form goes back to the cart and keeps the products")
    public void cancelOnInformationPageReturnsToCartWithProducts() {
        addProductsAndOpenCart(THREE_PRODUCTS);
        cartPage.clickCheckout();

        informationPage.clickCancel();

        Assert.assertTrue(cartPage.isOnCartPage(),
                "Cancel on the form should open the cart");
        Assert.assertEquals(cartPage.getItemNames(), THREE_PRODUCTS,
                "Cart should keep its products after Cancel on the form");
    }

    @Test(description = "13: Cancel on the overview opens the product list and keeps the cart")
    public void cancelOnOverviewReturnsToInventoryAndKeepsCart() {
        goToOverview(THREE_PRODUCTS);

        overviewPage.clickCancel();

        Assert.assertTrue(inventoryPage.isOnInventoryPage(),
                "Cancel on the overview should open the product list");

        header.clickCartIcon();

        Assert.assertTrue(cartPage.isOnCartPage(),
                "Cart icon should open the cart");
        Assert.assertEquals(cartPage.getItemNames(), THREE_PRODUCTS,
                "Cart should keep its products after Cancel on the overview");
    }

    // ---------- Empty cart ----------

    // Known bug: docs/bugs/BUG-002-checkout-enabled-with-empty-cart.md
    // A disabled button cannot be clicked, so this check covers both parts of scenario 14
    @Test(groups = "known-bugs",
          description = "14: Checkout button is disabled when the cart is empty")
    public void checkoutButtonIsDisabledWhenCartIsEmpty() {
        header.clickCartIcon();

        Assert.assertFalse(cartPage.isCheckoutButtonEnabled(),
                "Checkout button should be disabled when the cart is empty");
    }
}
