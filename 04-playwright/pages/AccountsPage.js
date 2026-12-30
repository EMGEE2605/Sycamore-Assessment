class AccountsPage {
  /** @param {import('@playwright/test').Page} page */
  constructor(page) {
    this.page = page;
    this.accountsOverviewLink = page.getByRole('link', { name: 'Accounts Overview' });
    this.openNewAccountLink = page.getByRole('link', { name: 'Open New Account' });
    this.transferFundsLink = page.getByRole('link', { name: 'Transfer Funds' });
    this.accountTypeSelect = page.locator('#type');
    this.fromAccountSelect = page.locator('#fromAccountId');
    this.openNewAccountButton = page.getByRole('button', { name: 'Open New Account' });
    this.newAccountIdLink = page.locator('#newAccountId');
    this.accountOpenedHeading = page.getByRole('heading', { name: 'Account Opened!' });
    this.accountRows = page.locator('#accountTable tbody tr');
  }

  async gotoOverview() {
    await this.accountsOverviewLink.click();
    await this.page.getByRole('heading', { name: 'Accounts Overview' }).waitFor();
    await this.page.locator('#accountTable tbody tr td a').first().waitFor();
  }

  async getAccountBalances() {
    const balances = new Map();
    const rows = this.accountRows;
    const count = await rows.count();
    for (let i = 0; i < count; i += 1) {
      const cells = rows.nth(i).locator('td');
      const idText = (await cells.nth(0).innerText()).trim();
      if (!/^\d+$/.test(idText)) {
        continue;
      }
      const balanceText = (await cells.nth(1).innerText()).trim();
      balances.set(idText, balanceText);
    }
    return balances;
  }

  async openNewSavingsAccount() {
    await this.openNewAccountLink.click();
    await this.page.getByRole('heading', { name: 'Open New Account' }).waitFor();
    await this.accountTypeSelect.selectOption({ label: 'SAVINGS' });
    await this.fromAccountSelect.locator('option').first().waitFor({ state: 'attached' });
    await this.openNewAccountButton.click();
    await this.accountOpenedHeading.waitFor();
    const newAccountId = (await this.newAccountIdLink.innerText()).trim();
    return newAccountId;
  }
}

module.exports = { AccountsPage };
