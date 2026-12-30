# Instructions

- Following Playwright test failed.
- Explain why, be concise, respect Playwright best practices.
- Provide a snippet of code with the fix, if possible.

# Test info

- Name: parabank.spec.js >> ParaBank core banking flows >> 2. Login with a wrong password displays an error message
- Location: tests/parabank.spec.js:23:3

# Error details

```
Error: Expected error heading on invalid login attempt

expect(locator).toBeVisible() failed

Locator: getByRole('heading', { name: 'Error!' })
Expected: visible
Timeout: 15000ms
Error: element(s) not found

Call log:
  - Expected error heading on invalid login attempt getByRole('heading', { name: 'Error!' }) with timeout 15000ms
  - waiting for getByRole('heading', { name: 'Error!' })

```

```yaml
- link:
  - /url: admin.htm
  - img
- link "ParaBank":
  - /url: index.htm
  - img "ParaBank"
- paragraph: Experience the difference
- list:
  - listitem: Solutions
  - listitem:
    - link "About Us":
      - /url: about.htm
  - listitem:
    - link "Services":
      - /url: services.htm
  - listitem:
    - link "Products":
      - /url: http://www.parasoft.com/jsp/products.jsp
  - listitem:
    - link "Locations":
      - /url: http://www.parasoft.com/jsp/pr/contacts.jsp
  - listitem:
    - link "Admin Page":
      - /url: admin.htm
- list:
  - listitem:
    - link "home":
      - /url: index.htm
  - listitem:
    - link "about":
      - /url: about.htm
  - listitem:
    - link "contact":
      - /url: contact.htm
- paragraph: Welcome John Smith
- heading "Account Services" [level=2]
- list:
  - listitem:
    - link "Open New Account":
      - /url: openaccount.htm
  - listitem:
    - link "Accounts Overview":
      - /url: overview.htm
  - listitem:
    - link "Transfer Funds":
      - /url: transfer.htm
  - listitem:
    - link "Bill Pay":
      - /url: billpay.htm
  - listitem:
    - link "Find Transactions":
      - /url: findtrans.htm
  - listitem:
    - link "Update Contact Info":
      - /url: updateprofile.htm
  - listitem:
    - link "Request Loan":
      - /url: requestloan.htm
  - listitem:
    - link "Log Out":
      - /url: logout.htm
- heading "Accounts Overview" [level=1]
- table:
  - rowgroup:
    - row "Account Balance* Available Amount":
      - columnheader "Account"
      - columnheader "Balance*"
      - columnheader "Available Amount"
  - rowgroup:
    - row "12345 -$2300.00 $0.00":
      - cell "12345":
        - link "12345":
          - /url: activity.htm?id=12345
      - cell "-$2300.00"
      - cell "$0.00"
    - row "12456 $10.45 $10.45":
      - cell "12456":
        - link "12456":
          - /url: activity.htm?id=12456
      - cell "$10.45"
      - cell "$10.45"
    - row "12567 $100.00 $100.00":
      - cell "12567":
        - link "12567":
          - /url: activity.htm?id=12567
      - cell "$100.00"
      - cell "$100.00"
    - row "12678 -$100.00 $0.00":
      - cell "12678":
        - link "12678":
          - /url: activity.htm?id=12678
      - cell "-$100.00"
      - cell "$0.00"
    - row "12789 $100.00 $100.00":
      - cell "12789":
        - link "12789":
          - /url: activity.htm?id=12789
      - cell "$100.00"
      - cell "$100.00"
    - row "12900 $0.00 $0.00":
      - cell "12900":
        - link "12900":
          - /url: activity.htm?id=12900
      - cell "$0.00"
      - cell "$0.00"
    - row "13011 $100.00 $100.00":
      - cell "13011":
        - link "13011":
          - /url: activity.htm?id=13011
      - cell "$100.00"
      - cell "$100.00"
    - row "13122 $1100.00 $1100.00":
      - cell "13122":
        - link "13122":
          - /url: activity.htm?id=13122
      - cell "$1100.00"
      - cell "$1100.00"
    - row "13233 $100.00 $100.00":
      - cell "13233":
        - link "13233":
          - /url: activity.htm?id=13233
      - cell "$100.00"
      - cell "$100.00"
    - row "13344 $1231.10 $1231.10":
      - cell "13344":
        - link "13344":
          - /url: activity.htm?id=13344
      - cell "$1231.10"
      - cell "$1231.10"
    - row "54321 $1351.12 $1351.12":
      - cell "54321":
        - link "54321":
          - /url: activity.htm?id=54321
      - cell "$1351.12"
      - cell "$1351.12"
    - row "Total $1692.67":
      - cell "Total"
      - cell "$1692.67"
      - cell
  - rowgroup:
    - row "*Balance includes deposits that may be subject to holds":
      - cell "*Balance includes deposits that may be subject to holds"
- list:
  - listitem:
    - link "Home":
      - /url: index.htm
    - text: "|"
  - listitem:
    - link "About Us":
      - /url: about.htm
    - text: "|"
  - listitem:
    - link "Services":
      - /url: services.htm
    - text: "|"
  - listitem:
    - link "Products":
      - /url: http://www.parasoft.com/jsp/products.jsp
    - text: "|"
  - listitem:
    - link "Locations":
      - /url: http://www.parasoft.com/jsp/pr/contacts.jsp
    - text: "|"
  - listitem:
    - link "Site Map":
      - /url: sitemap.htm
    - text: "|"
  - listitem:
    - link "Contact Us":
      - /url: contact.htm
- paragraph: © Parasoft. All rights reserved.
- list:
  - listitem: "Visit us at:"
  - listitem:
    - link "www.parasoft.com":
      - /url: http://www.parasoft.com/
```

# Test source

```ts
  1   | const { test, expect } = require('../fixtures/testFixtures');
  2   | const { createUniqueUser, parseCurrency } = require('../utils/testData');
  3   | 
  4   | test.describe('ParaBank core banking flows', () => {
  5   |   test('1. Register a new user with a unique username and confirm account creation', async ({
  6   |     registerPage,
  7   |   }) => {
  8   |     const user = createUniqueUser('reg');
  9   | 
  10  |     await registerPage.goto();
  11  |     await registerPage.registerUser(user);
  12  | 
  13  |     await expect(
  14  |       registerPage.welcomeHeading,
  15  |       `Expected welcome heading for newly registered user "${user.username}"`
  16  |     ).toContainText(`Welcome ${user.username}`);
  17  |     await expect(
  18  |       registerPage.successMessage,
  19  |       'Expected account creation confirmation message'
  20  |     ).toBeVisible();
  21  |   });
  22  | 
  23  |   test('2. Login with a wrong password displays an error message', async ({
  24  |     registeredUser,
  25  |     homePage,
  26  |   }) => {
  27  |     await homePage.logOutLink.click();
  28  |     await homePage.goto();
  29  |     await homePage.login(registeredUser.username, 'WrongPassword999!');
  30  | 
  31  |     await expect(
  32  |       homePage.errorHeading,
  33  |       'Expected error heading on invalid login attempt'
> 34  |     ).toBeVisible();
      |       ^ Error: Expected error heading on invalid login attempt
  35  |     await expect(
  36  |       homePage.errorMessage,
  37  |       'Expected invalid credentials message on wrong password'
  38  |     ).toContainText(/could not be verified|internal error/i);
  39  |   });
  40  | 
  41  |   test('3. Open a new Savings account and confirm it appears in Accounts Overview', async ({
  42  |     registeredUser,
  43  |     accountsPage,
  44  |   }) => {
  45  |     expect(registeredUser.username).toBeTruthy();
  46  | 
  47  |     const newSavingsId = await accountsPage.openNewSavingsAccount();
  48  |     expect(
  49  |       newSavingsId,
  50  |       'Expected a numeric account ID for the newly opened Savings account'
  51  |     ).toMatch(/^\d+$/);
  52  | 
  53  |     await accountsPage.gotoOverview();
  54  |     await expect(
  55  |       accountsPage.page.getByRole('link', { name: newSavingsId }),
  56  |       `Expected new Savings account ${newSavingsId} to appear in Accounts Overview`
  57  |     ).toBeVisible();
  58  |   });
  59  | 
  60  |   test('4. Transfer funds between two accounts and verify success message and updated balances', async ({
  61  |     registeredUser,
  62  |     accountsPage,
  63  |     transferPage,
  64  |   }) => {
  65  |     expect(registeredUser.username).toBeTruthy();
  66  | 
  67  |     const toAccountId = await accountsPage.openNewSavingsAccount();
  68  |     await accountsPage.gotoOverview();
  69  | 
  70  |     const beforeBalances = await accountsPage.getAccountBalances();
  71  |     const accountIds = Array.from(beforeBalances.keys());
  72  |     const fromAccountId = accountIds.find((id) => id !== toAccountId);
  73  | 
  74  |     expect(
  75  |       fromAccountId,
  76  |       'Expected a second account to transfer funds from'
  77  |     ).toBeTruthy();
  78  | 
  79  |     const transferAmount = 100;
  80  |     const fromBefore = parseCurrency(beforeBalances.get(fromAccountId));
  81  |     const toBefore = parseCurrency(beforeBalances.get(toAccountId));
  82  | 
  83  |     await transferPage.goto();
  84  |     await transferPage.transfer({
  85  |       amount: transferAmount,
  86  |       fromAccountId,
  87  |       toAccountId,
  88  |     });
  89  | 
  90  |     await expect(
  91  |       transferPage.transferCompleteHeading,
  92  |       'Expected "Transfer Complete!" heading after submitting transfer'
  93  |     ).toBeVisible();
  94  |     await expect(
  95  |       transferPage.transferredAmountText,
  96  |       `Expected transferred amount display to show $${transferAmount.toFixed(2)}`
  97  |     ).toContainText(`$${transferAmount.toFixed(2)}`);
  98  |     await expect(transferPage.fromAccountResultText).toHaveText(fromAccountId);
  99  |     await expect(transferPage.toAccountResultText).toHaveText(toAccountId);
  100 | 
  101 |     await accountsPage.gotoOverview();
  102 |     const afterBalances = await accountsPage.getAccountBalances();
  103 |     const fromAfter = parseCurrency(afterBalances.get(fromAccountId));
  104 |     const toAfter = parseCurrency(afterBalances.get(toAccountId));
  105 | 
  106 |     expect(
  107 |       fromAfter,
  108 |       `Expected source account ${fromAccountId} balance to decrease by $${transferAmount}`
  109 |     ).toBeCloseTo(fromBefore - transferAmount, 2);
  110 |     expect(
  111 |       toAfter,
  112 |       `Expected destination account ${toAccountId} balance to increase by $${transferAmount}`
  113 |     ).toBeCloseTo(toBefore + transferAmount, 2);
  114 |   });
  115 | });
  116 | 
```