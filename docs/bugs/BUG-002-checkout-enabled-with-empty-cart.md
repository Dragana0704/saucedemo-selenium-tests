# BUG-002: An order can be completed with an empty cart

| | |
|---|---|
| **Type** | Bug |
| **Severity** | High |
| **Priority** | Medium (suggested) |
| **Reproducibility** | Always (3/3) |
| **Status** | Open |
| **Found on** | 2026-12-23 |
| **Page** | https://www.saucedemo.com/cart.html |

## Description

The **Checkout** button is enabled when the cart is empty. The user can go through the whole checkout and finish an order with no products and a total of $0.00.

## Environment

- **Browser:** Google Chrome 159.0.8154.59
- **OS:** Windows 11 Pro
- **User:** `standard_user`

## Steps to reproduce

1. Open https://www.saucedemo.com and log in as `standard_user`.
2. Without adding products, click the cart icon.
3. Click **Checkout**.
4. Fill in the form:
   - First Name: `"Test"`
   - Last Name: `"User"`
   - Zip/Postal Code: `"1000"`
5. Click **Continue**.
6. Click **Finish**.

## Expected result

The user cannot start or complete an order with an empty cart. Possible solutions:

- the **Checkout** button is disabled or hidden, or
- clicking **Checkout** shows a message that the cart is empty.

> **Note:** Expected behavior needs confirmation from the Product Owner.

## Actual result

- The **Checkout** button is enabled and opens the checkout form.
- The overview shows no products and `Total: $0.00`.
- After **Finish** the site shows `Thank you for your order!`.

## Attachments

1. Empty cart with the **Checkout** button enabled:

   ![Empty cart with an enabled Checkout button](BUG-002-1-checkout-enabled-empty-cart.png)

2. Overview without products:

   ![Overview page without products](BUG-002-2-overview-without-products.png)

3. Completed order:

   ![Success message for an order without products](BUG-002-3-order-completed.png)

## Severity reason

The shop accepts orders with no products, which breaks a basic rule of the main purchase flow.

## Related

- [BUG-003](BUG-003-item-total-not-formatted.md): `Item total: $0` on the same overview page

## Automated test

`CheckoutTest.checkoutButtonIsDisabledWhenCartIsEmpty` (group `known-bugs`)

The test checks only the "button is disabled" solution. If the Product Owner chooses another one, the test must be updated.

```bash
mvn test -DsuiteXmlFile=testng-known-bugs.xml
```
