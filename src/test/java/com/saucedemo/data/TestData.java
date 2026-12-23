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
}
