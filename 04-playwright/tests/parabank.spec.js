const { test, expect } = require('../fixtures/testFixtures');
const { createUniqueUser, parseCurrency } = require('../utils/testData');

test.describe('ParaBank core banking flows', () => {
  test('1. Register a new user with a unique username and confirm account creation', async ({
    registerPage,
  }) => {
    const user = createUniqueUser('reg');

    await registerPage.goto();
    await registerPage.registerUser(user);

    await expect(
      registerPage.welcomeHeading,
      `Expected welcome heading for newly registered user "${user.username}"`
    ).toContainText(`Welcome ${user.username}`);
    await expect(
      registerPage.successMessage,
      'Expected account creation confirmation message'
    ).toBeVisible();
  });

  test('2. Login with a wrong password displays an error message', async ({
    registeredUser,
    homePage,
  }) => {
    await homePage.logOutLink.click();
    await homePage.goto();
    await homePage.login(registeredUser.username, 'WrongPassword999!');

    await expect(
      homePage.errorHeading,
      'Expected error heading on invalid login attempt'
    ).toBeVisible();
    await expect(
      homePage.errorMessage,
      'Expected invalid credentials message on wrong password'
    ).toContainText(/could not be verified|internal error/i);
  });

  test('3. Open a new Savings account and confirm it appears in Accounts Overview', async ({
    registeredUser,
    accountsPage,
  }) => {
    expect(registeredUser.username).toBeTruthy();

    const newSavingsId = await accountsPage.openNewSavingsAccount();
    expect(
      newSavingsId,
      'Expected a numeric account ID for the newly opened Savings account'
    ).toMatch(/^\d+$/);

    await accountsPage.gotoOverview();
    await expect(
      accountsPage.page.getByRole('link', { name: newSavingsId }),
      `Expected new Savings account ${newSavingsId} to appear in Accounts Overview`
    ).toBeVisible();
  });

  test('4. Transfer funds between two accounts and verify success message and updated balances', async ({
    registeredUser,
    accountsPage,
    transferPage,
  }) => {
    expect(registeredUser.username).toBeTruthy();

    const toAccountId = await accountsPage.openNewSavingsAccount();
    await accountsPage.gotoOverview();

    const beforeBalances = await accountsPage.getAccountBalances();
    const accountIds = Array.from(beforeBalances.keys());
    const fromAccountId = accountIds.find((id) => id !== toAccountId);

    expect(
      fromAccountId,
      'Expected a second account to transfer funds from'
    ).toBeTruthy();

    const transferAmount = 100;
    const fromBefore = parseCurrency(beforeBalances.get(fromAccountId));
    const toBefore = parseCurrency(beforeBalances.get(toAccountId));

    await transferPage.goto();
    await transferPage.transfer({
      amount: transferAmount,
      fromAccountId,
      toAccountId,
    });

    await expect(
      transferPage.transferCompleteHeading,
      'Expected "Transfer Complete!" heading after submitting transfer'
    ).toBeVisible();
    await expect(
      transferPage.transferredAmountText,
      `Expected transferred amount display to show $${transferAmount.toFixed(2)}`
    ).toContainText(`$${transferAmount.toFixed(2)}`);
    await expect(transferPage.fromAccountResultText).toHaveText(fromAccountId);
    await expect(transferPage.toAccountResultText).toHaveText(toAccountId);

    await accountsPage.gotoOverview();
    const afterBalances = await accountsPage.getAccountBalances();
    const fromAfter = parseCurrency(afterBalances.get(fromAccountId));
    const toAfter = parseCurrency(afterBalances.get(toAccountId));

    expect(
      fromAfter,
      `Expected source account ${fromAccountId} balance to decrease by $${transferAmount}`
    ).toBeCloseTo(fromBefore - transferAmount, 2);
    expect(
      toAfter,
      `Expected destination account ${toAccountId} balance to increase by $${transferAmount}`
    ).toBeCloseTo(toBefore + transferAmount, 2);
  });
});
