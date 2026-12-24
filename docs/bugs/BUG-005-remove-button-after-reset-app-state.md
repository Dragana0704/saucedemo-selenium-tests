# BUG-005: Product buttons still show "Remove" after Reset App State

| | |
|---|---|
| **Type** | Bug |
| **Severity** | Low |
| **Priority** | Low (suggested) |
| **Reproducibility** | Always (3/3) |
| **Status** | Open |
| **Found on** | 2026-12-24 |
| **Page** | https://www.saucedemo.com/inventory.html |

## Description

**Reset App State** in the side menu empties the cart, but the buttons of the products that were in the cart still show **Remove** instead of **Add to cart**. The page shows products as added while the cart is empty.

The buttons are correct again after a page refresh, or after opening another page and going back.

## Environment

- **Browser:** Google Chrome 159.0.8154.59
- **OS:** Windows 11 Pro
- **User:** `standard_user`

## Steps to reproduce

1. Open https://www.saucedemo.com and log in as `standard_user`.
2. Add "Sauce Labs Backpack" and "Sauce Labs Bike Light" to the cart.
3. Open the side menu and click **Reset App State**.
4. Close the menu. Do not refresh the page.
5. Check the cart badge and the buttons of the two products.

## Expected result

The cart badge disappears and both buttons show **Add to cart**.

> **Note:** Expected behavior needs confirmation from the Product Owner.

## Actual result

The cart badge disappears, but both buttons still show **Remove**.

## Attachments

1. Before the reset, two products in the cart:

   ![Two products in the cart](BUG-005-1-products-added-before-reset.png)

2. After the reset, the badge is gone but the buttons show Remove:

   ![Remove buttons with an empty cart](BUG-005-2-remove-buttons-after-reset.png)

## Severity reason

Only the button text is wrong, the cart is really empty. The user can click **Remove** once to get **Add to cart** back, and then add the product normally.

## Priority reason

It happens only after Reset App State, which is not part of normal shopping, and there is an easy way around it.

## Automated test

`MenuTest.resetAppStateChangesButtonsBackToAddToCart` (group `known-bugs`)

```bash
mvn test -DsuiteXmlFile=testng-known-bugs.xml
```
