package com.saucedemo.data;

/**
 * Expected error messages shown on the SauceDemo login page and checkout form.
 */
public final class ErrorMessages {

    private ErrorMessages() {
        // constants only, no instances
    }

    public static final String USERNAME_REQUIRED =
            "Epic sadface: Username is required";

    public static final String PASSWORD_REQUIRED =
            "Epic sadface: Password is required";

    public static final String CREDENTIALS_DO_NOT_MATCH =
            "Epic sadface: Username and password do not match any user in this service";

    public static final String USER_LOCKED_OUT =
            "Epic sadface: Sorry, this user has been locked out.";

    public static final String INVENTORY_REQUIRES_LOGIN =
            "Epic sadface: You can only access '/inventory.html' when you are logged in.";

    public static final String CHECKOUT_INFORMATION_REQUIRES_LOGIN =
            "Epic sadface: You can only access '/checkout-step-one.html' when you are logged in.";

    public static final String CHECKOUT_OVERVIEW_REQUIRES_LOGIN =
            "Epic sadface: You can only access '/checkout-step-two.html' when you are logged in.";

    public static final String CHECKOUT_COMPLETE_REQUIRES_LOGIN =
            "Epic sadface: You can only access '/checkout-complete.html' when you are logged in.";

    // Checkout form
    public static final String FIRST_NAME_REQUIRED =
            "Error: First Name is required";

    public static final String LAST_NAME_REQUIRED =
            "Error: Last Name is required";

    public static final String POSTAL_CODE_REQUIRED =
            "Error: Postal Code is required";
}
