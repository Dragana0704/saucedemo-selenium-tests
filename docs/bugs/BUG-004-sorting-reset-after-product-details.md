# BUG-004: Sorting is reset after opening a product and going back

| | |
|---|---|
| **Type** | Bug |
| **Severity** | Low |
| **Priority** | Low (suggested) |
| **Reproducibility** | Always (3/3 for Price (high to low)) |
| **Status** | Open |
| **Found on** | 2026-12-24 |
| **Page** | https://www.saucedemo.com/inventory.html |

## Description

When the user sorts the products, opens a product and goes back, the selected sorting is lost. The list is sorted by the default **Name (A to Z)** again.

**Name (Z to A)**, **Price (low to high)** and **Price (high to low)** are all reset, with **Back to products** and with the browser Back button.

The site has no written requirement for this case. We treat it as a bug because users expect the list to stay as they left it.

## Environment

- **Browser:** Google Chrome 159.0.8154.59
- **OS:** Windows 11 Pro
- **User:** `standard_user`

## Steps to reproduce

1. Open https://www.saucedemo.com and log in as `standard_user`.
2. In the sort dropdown, select **Price (high to low)**.
3. Click the product name "Sauce Labs Backpack".
4. Click **Back to products**.
5. Check the sort dropdown and the order of the products.

## Expected result

The dropdown still shows **Price (high to low)** and the products are in the same order as in step 2.

> **Note:** Expected behavior needs confirmation from the Product Owner.

## Actual result

The dropdown shows **Name (A to Z)** and the products are sorted by name.

## Attachments

1. Before opening the product, sorted by Price (high to low):

   ![Products sorted by price from high to low](BUG-004-1-sorted-before-opening-product.png)

2. After clicking Back to products:

   ![Products sorted by name again](BUG-004-2-sorting-reset-after-going-back.png)

## Severity reason

No data is lost, and the user can select the sorting again.

## Priority reason

It is inconvenient to sort again after each product, but it takes only one step and does not block shopping or ordering.

## Automated test

`SortingTest.sortingIsKeptAfterReturningFromProductDetails` (group `known-bugs`)

The test covers Price (high to low) with the **Back to products** button.

```bash
mvn test -DsuiteXmlFile=testng-known-bugs.xml
```
