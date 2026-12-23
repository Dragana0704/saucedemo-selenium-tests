package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.data.ErrorMessages;
import com.saucedemo.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Opening checkout pages without logging in. Separate from CheckoutTest,
 * because CheckoutTest logs in before every test.
 */
public class CheckoutAccessTest extends BaseTest {

    @DataProvider(name = "checkoutPages")
    public Object[][] checkoutPages() {
        return new Object[][] {
                // page,                    expected error
                { "checkout-step-one.html", ErrorMessages.CHECKOUT_INFORMATION_REQUIRES_LOGIN },
                { "checkout-step-two.html", ErrorMessages.CHECKOUT_OVERVIEW_REQUIRES_LOGIN },
                { "checkout-complete.html", ErrorMessages.CHECKOUT_COMPLETE_REQUIRES_LOGIN },
        };
    }

    @Test(dataProvider = "checkoutPages",
          description = "B: Opening a checkout page without login returns to login with an error")
    public void openingCheckoutPageWithoutLoginShowsErrorMessage(String page, String expectedError) {
        LoginPage loginPage = new LoginPage(driver);

        loginPage.openPageWithoutLogin(page);

        Assert.assertTrue(loginPage.isOnLoginPage(),
                "User should be sent back to the login page");
        Assert.assertEquals(loginPage.getErrorMessage(), expectedError,
                "Error message for opening a checkout page without login is not correct");
    }
}
