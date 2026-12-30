const { test: base, expect } = require('@playwright/test');
const { HomePage } = require('../pages/HomePage');
const { RegisterPage } = require('../pages/RegisterPage');
const { AccountsPage } = require('../pages/AccountsPage');
const { TransferPage } = require('../pages/TransferPage');
const { createUniqueUser } = require('../utils/testData');

const test = base.extend({
  homePage: async ({ page }, use) => {
    await use(new HomePage(page));
  },
  registerPage: async ({ page }, use) => {
    await use(new RegisterPage(page));
  },
  accountsPage: async ({ page }, use) => {
    await use(new AccountsPage(page));
  },
  transferPage: async ({ page }, use) => {
    await use(new TransferPage(page));
  },
  registeredUser: async ({ registerPage }, use) => {
    const user = createUniqueUser('pw');
    await registerPage.goto();
    await registerPage.registerUser(user);
    await expect(registerPage.successMessage).toBeVisible();
    await use(user);
  },
});

module.exports = { test, expect };
