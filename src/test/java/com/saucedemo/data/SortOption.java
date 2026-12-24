package com.saucedemo.data;

/**
 * Options of the sort dropdown on the product list, exactly as on the site.
 */
public enum SortOption {

    NAME_A_TO_Z("az", "Name (A to Z)"),
    NAME_Z_TO_A("za", "Name (Z to A)"),
    PRICE_LOW_TO_HIGH("lohi", "Price (low to high)"),
    PRICE_HIGH_TO_LOW("hilo", "Price (high to low)");

    private final String value; // "value" attribute of the option, used to select it
    private final String label; // text the user sees

    SortOption(String value, String label) {
        this.value = value;
        this.label = label;
    }

    public String getValue() {
        return value;
    }

    public String getLabel() {
        return label;
    }
}
