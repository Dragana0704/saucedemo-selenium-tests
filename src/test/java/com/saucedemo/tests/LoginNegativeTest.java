package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.data.ErrorMessages;
import com.saucedemo.data.TestData;
import com.saucedemo.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Negative login scenarios: every test checks the exact error message.
 */
public class LoginNegativeTest extends BaseTest {

    // ---------- Required fields (cases 1, 2, 3) ----------

    @DataProvider(name = "emptyFields")
    public Object[][] emptyFields() {
        return new Object[][] {
                // username,              password,          expected error
                { TestData.EMPTY,         TestData.PASSWORD, ErrorMessages.USERNAME_REQUIRED }, // 1: empty username
                { TestData.STANDARD_USER, TestData.EMPTY,    ErrorMessages.PASSWORD_REQUIRED }, // 2: empty password
                { TestData.EMPTY,         TestData.EMPTY,    ErrorMessages.USERNAME_REQUIRED }, // 3: both empty, username checked first
        };
    }

    @Test(dataProvider = "emptyFields",
          description = "Login with an empty required field shows which field is required")
    public void loginWithEmptyFieldsShowsRequiredFieldError(String username, String password, String expectedError) {
        LoginPage loginPage = new LoginPage(driver);

        loginPage.open()
                 .enterUsername(username)
                 .enterPassword(password)
                 .clickLogin();

        Assert.assertEquals(loginPage.getErrorMessage(), expectedError,
                "Error message for an empty field is not correct");
        Assert.assertTrue(loginPage.isOnLoginPage(),
                "User should stay on the login page");
    }

    // ---------- Wrong credentials (cases 5, 6, 9) ----------

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        return new Object[][] {
                // username,                         password
                { TestData.STANDARD_USER,            TestData.WRONG_PASSWORD }, // 5: valid user, wrong password
                { TestData.NON_EXISTENT_USER,        TestData.PASSWORD },       // 6: unknown user, correct password
                { TestData.STANDARD_USER_UPPERCASE,  TestData.PASSWORD },       // 9: username is case-sensitive
        };
    }

    @Test(dataProvider = "invalidCredentials",
          description = "Login with wrong username or password shows the mismatch error")
    public void loginWithInvalidCredentialsShowsMismatchError(String username, String password) {
        LoginPage loginPage = new LoginPage(driver);

        loginPage.open()
                 .enterUsername(username)
                 .enterPassword(password)
                 .clickLogin();

        Assert.assertEquals(loginPage.getErrorMessage(), ErrorMessages.CREDENTIALS_DO_NOT_MATCH,
                "Error message for wrong credentials is not correct");
        Assert.assertTrue(loginPage.isOnLoginPage(),
                "User should stay on the login page");
    }

    // ---------- Locked user (case 15) ----------

    @Test(description = "A locked out user cannot log in and sees the locked out message")
    public void loginWithLockedUserShowsErrorMessage() {
        LoginPage loginPage = new LoginPage(driver);

        loginPage.open()
                 .enterUsername(TestData.LOCKED_OUT_USER)
                 .enterPassword(TestData.PASSWORD)
                 .clickLogin();

        Assert.assertEquals(loginPage.getErrorMessage(), ErrorMessages.USER_LOCKED_OUT,
                "Error message for a locked out user is not correct");
        Assert.assertTrue(loginPage.isOnLoginPage(),
                "Locked out user should stay on the login page");
    }

    // ---------- Direct access without login (case 17) ----------

    @Test(description = "Opening the inventory page without login returns to login with an error")
    public void openingInventoryWithoutLoginShowsErrorMessage() {
        LoginPage loginPage = new LoginPage(driver);

        loginPage.openPageWithoutLogin("inventory.html");

        Assert.assertTrue(loginPage.isOnLoginPage(),
                "User should be sent back to the login page");
        Assert.assertEquals(loginPage.getErrorMessage(), ErrorMessages.INVENTORY_REQUIRES_LOGIN,
                "Error message for opening the inventory without login is not correct");
    }

    // ---------- Closing the error (case 22) ----------

    @Test(description = "Clicking X on the error message hides it")
    public void closingErrorMessageHidesIt() {
        LoginPage loginPage = new LoginPage(driver);

        loginPage.open()
                 .enterUsername(TestData.EMPTY)
                 .enterPassword(TestData.EMPTY)
                 .clickLogin();

        Assert.assertEquals(loginPage.getErrorMessage(), ErrorMessages.USERNAME_REQUIRED,
                "Error message should be shown before closing it");

        loginPage.clickCloseError();

        Assert.assertTrue(loginPage.isErrorMessageHidden(),
                "Error message should disappear after clicking X");
    }
}
