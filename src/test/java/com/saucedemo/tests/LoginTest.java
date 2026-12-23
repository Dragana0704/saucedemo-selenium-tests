package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.data.TestData;
import com.saucedemo.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test(description = "A standard user can log in with valid credentials")
    public void successfulLoginWithValidCredentials() {
        LoginPage loginPage = new LoginPage(driver);

        loginPage.open()
                 .enterUsername(TestData.STANDARD_USER)
                 .enterPassword(TestData.PASSWORD)
                 .clickLogin();

        Assert.assertTrue(loginPage.isLoggedIn(),
                "Expected to be redirected to the inventory page after login");
        Assert.assertTrue(loginPage.getCurrentUrl().contains("inventory.html"),
                "Unexpected URL: " + loginPage.getCurrentUrl());
        Assert.assertEquals(loginPage.getPageTitle(), "Products",
                "Page title after login is not correct");
    }
}
