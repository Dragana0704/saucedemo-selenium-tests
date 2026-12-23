# BUG-003: Item total on the overview is not formatted to two decimals

| | |
|---|---|
| **Type** | Bug |
| **Severity** | Low |
| **Priority** | Medium (suggested) |
| **Reproducibility** | Always (3/3 for each case) |
| **Status** | Open |
| **Found on** | 2026-12-23 |
| **Page** | https://www.saucedemo.com/checkout-step-two.html |

## Description

**Item total** on the overview page is not always shown with two decimals:

- With an empty cart it shows `$0` instead of `$0.00`.
- With some product combinations it shows extra decimals, for example `$59.980000000000004` instead of `$59.98`.

**Tax** and **Total** on the same page are formatted correctly.

All 63 possible combinations of the 6 products were checked: 10 show extra decimals, the other 53 are correct.

## Environment

- **Browser:** Google Chrome 159.0.8154.59
- **OS:** Windows 11 Pro
- **User:** `standard_user`

## Steps to reproduce

**Case 1: empty cart**

1. Open https://www.saucedemo.com and log in as `standard_user`.
2. Without adding products, click the cart icon.
3. Click **Checkout**.
4. Fill in the form:
   - First Name: `"Test"`
   - Last Name: `"User"`
   - Zip/Postal Code: `"1000"`
5. Click **Continue**.
6. Check **Item total**.

**Case 2: cart with products**

1. Open https://www.saucedemo.com and log in as `standard_user`.
2. Add these products to the cart:
   - Sauce Labs Bike Light ($9.99)
   - Sauce Labs Fleece Jacket ($49.99)
3. Click the cart icon, then follow steps 3 to 6 from case 1.

## Expected result

Item total always has two decimals, like Tax and Total:

- Case 1: `Item total: $0.00`
- Case 2: `Item total: $59.98`

## Actual result

| Case | Item total | Tax | Total |
|---|---|---|---|
| 1: empty cart | `$0` | `$0.00` | `$0.00` |
| 2: Bike Light + Fleece Jacket | `$59.980000000000004` | `$4.80` | `$64.78` |

## Attachments

1. Case 1, empty cart:

   ![Item total shown as $0](BUG-002-2-overview-without-products.png)

2. Case 2, two products:

   ![Item total shown with extra decimals](BUG-003-item-total-extra-decimals.png)

## Severity reason

Only the display is wrong. The amount the customer pays (**Total**) is correct.

## Priority reason

Case 2 is visible to customers in normal orders and makes the price look unreliable.

## Possible cause

The site probably shows the raw sum of the prices without rounding it. This is a guess from the values shown, not checked in the code.

## Related

- [BUG-002](BUG-002-checkout-enabled-with-empty-cart.md): case 1 is only possible because an empty cart can be checked out

## Automated test

`CheckoutTest.itemTotalIsShownWithTwoDecimals` (group `known-bugs`)

The test covers case 2. Case 1 is not automated, because it will not be reachable after [BUG-002](BUG-002-checkout-enabled-with-empty-cart.md) is fixed.

```bash
mvn test -DsuiteXmlFile=testng-known-bugs.xml
```
