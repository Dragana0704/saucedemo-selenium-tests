# BUG-001: Checkout form accepts required fields that contain only spaces

| | |
|---|---|
| **Type** | Bug |
| **Severity** | Medium |
| **Priority** | Low (suggested) |
| **Reproducibility** | Always (3/3 for each field) |
| **Status** | Open |
| **Found on** | 2026-12-23 |
| **Page** | https://www.saucedemo.com/checkout-step-one.html |

## Description

First Name, Last Name and Postal Code are required: an empty field shows an error. A field with only spaces is accepted as valid, so an order can continue without real customer data.

The site has no written requirement for this case. We treat it as a bug because a value with only spaces is effectively empty.

## Environment

- **Browser:** Google Chrome 159.0.8154.59
- **OS:** Windows 11 Pro
- **User:** `standard_user`

## Steps to reproduce

1. Open https://www.saucedemo.com and log in as `standard_user`.
2. Add "Sauce Labs Backpack" to the cart.
3. Open the cart and click **Checkout**.
4. Fill in the form:
   - First Name: `"   "` (three spaces)
   - Last Name: `"User"`
   - Zip/Postal Code: `"1000"`
5. Click **Continue**.
6. Repeat with the three spaces in **Last Name** (First Name: `"Test"`), then in **Zip/Postal Code**.

## Expected result

The user stays on the form and sees the same error as for an empty field:

- First Name: `Error: First Name is required`
- Last Name: `Error: Last Name is required`
- Postal Code: `Error: Postal Code is required`

> **Note:** Expected behavior needs confirmation from the Product Owner.

## Actual result

No error is shown for any of the three fields. The form is accepted and the overview page (`checkout-step-two.html`) opens.

## Attachments

Overview page opened after submitting the form with three spaces in First Name:

![Overview page after submitting a blank First Name](BUG-001-overview-after-blank-first-name.png)

## Severity reason

Orders can get invalid customer data, but normal orders still work.

## Automated test

`CheckoutTest.checkoutWithBlankFieldShowsRequiredFieldError` (group `known-bugs`, 3 cases)

```bash
mvn test -DsuiteXmlFile=testng-known-bugs.xml
```
