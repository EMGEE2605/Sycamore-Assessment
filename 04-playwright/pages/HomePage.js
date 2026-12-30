class HomePage {
  /** @param {import('@playwright/test').Page} page */
  constructor(page) {
    this.page = page;
    this.usernameInput = page.locator('input[name="username"]');
    this.passwordInput = page.locator('input[name="password"]');
    this.loginButton = page.getByRole('button', { name: 'Log In' });
    this.registerLink = page.getByRole('link', { name: 'Register' });
    this.errorHeading = page.getByRole('heading', { name: 'Error!' });
    this.errorMessage = page.locator('#rightPanel .error');
    this.logOutLink = page.getByRole('link', { name: 'Log Out' });
  }

  async goto() {
    await this.page.goto('index.htm');
  }

  async login(username, password) {
    await this.usernameInput.fill(username);
    await this.passwordInput.fill(password);
    await this.loginButton.click();
  }

  async clickRegister() {
    await this.registerLink.click();
  }
}

module.exports = { HomePage };
