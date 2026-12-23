package com.saucedemo.data;

/**
 * All test users and passwords in one place.
 * These are the public demo accounts listed on https://www.saucedemo.com.
 */
public final class TestData {

    private TestData() {
        // constants only, no instances
    }

    // Valid accounts
    public static final String STANDARD_USER   = "standard_user";
    public static final String LOCKED_OUT_USER = "locked_out_user";
    public static final String PASSWORD        = "secret_sauce";

    // Invalid values for negative tests
    public static final String STANDARD_USER_UPPERCASE = "Standard_user";
    public static final String NON_EXISTENT_USER       = "unknown_user";
    public static final String WRONG_PASSWORD          = "wrong_password";
    public static final String EMPTY                   = "";
    public static final String BLANK                   = "   ";

    // Customer data for the checkout form
    public static final String FIRST_NAME  = "Test";
    public static final String LAST_NAME   = "User";
    public static final String POSTAL_CODE = "1000";

    // Product names, exactly as shown on the site
    public static final String BACKPACK      = "Sauce Labs Backpack";
    public static final String BIKE_LIGHT    = "Sauce Labs Bike Light";
    public static final String BOLT_TSHIRT   = "Sauce Labs Bolt T-Shirt";
    public static final String FLEECE_JACKET = "Sauce Labs Fleece Jacket";
    public static final String ONESIE        = "Sauce Labs Onesie";
    public static final String RED_TSHIRT    = "Test.allTheThings() T-Shirt (Red)";
}
