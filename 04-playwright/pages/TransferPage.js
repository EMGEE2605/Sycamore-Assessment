class TransferPage {
  /** @param {import('@playwright/test').Page} page */
  constructor(page) {
    this.page = page;
    this.transferFundsLink = page.getByRole('link', { name: 'Transfer Funds' });
    this.amountInput = page.locator('#amount');
    this.fromAccountSelect = page.locator('#fromAccountId');
    this.toAccountSelect = page.locator('#toAccountId');
    this.transferButton = page.getByRole('button', { name: 'Transfer' });
    this.transferCompleteHeading = page.getByRole('heading', { name: 'Transfer Complete!' });
    this.transferredAmountText = page.locator('#amountResult');
    this.fromAccountResultText = page.locator('#fromAccountIdResult');
    this.toAccountResultText = page.locator('#toAccountIdResult');
  }

  async goto() {
    await this.transferFundsLink.click();
    await this.page.getByRole('heading', { name: 'Transfer Funds' }).waitFor();
    await this.fromAccountSelect.locator('option').first().waitFor({ state: 'attached' });
    await this.toAccountSelect.locator('option').first().waitFor({ state: 'attached' });
  }

  async transfer({ amount, fromAccountId, toAccountId }) {
    await this.amountInput.fill(String(amount));
    await this.fromAccountSelect.selectOption(fromAccountId);
    await this.toAccountSelect.selectOption(toAccountId);
    await this.transferButton.click();
  }
}

module.exports = { TransferPage };
