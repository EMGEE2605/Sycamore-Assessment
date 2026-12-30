# Section 4 — Web Automation (Playwright with JavaScript)

Automated UI tests targeting the ParaBank demo bank (`https://parabank.parasoft.com/parabank/`).

## Structure

- `playwright.config.js` — Sets `baseURL`, Chromium project, and HTML report output (`playwright-report/`).
- `pages/` — Page Object classes (`HomePage`, `RegisterPage`, `AccountsPage`, `TransferPage`).
- `fixtures/testFixtures.js` — Custom Playwright fixtures providing page objects and an isolated `registeredUser` per test so tests never depend on each other or execution order.
- `utils/testData.js` — Dynamic unique user generator and currency parsing helper.
- `tests/parabank.spec.js` — 4 independent end-to-end tests:
  1. Register a new user with a unique username and confirm creation.
  2. Login with a wrong password shows an error message.
  3. Open a new Savings account and confirm it appears in Accounts Overview.
  4. Transfer funds between two accounts and verify the success message and updated balances.

## Setup & Run Commands

```bash
cd 04-playwright
npm install
npx playwright install chromium
npx playwright test
```

Open the generated HTML report:

```bash
npx playwright show-report
```
