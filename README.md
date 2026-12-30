# Sycamore-Assessment: QA Engineer Take-Home

The combined write-up, including Section 5, is in [Sycamore QA Assessment.pdf](Sycamore%20QA%20Assessment.pdf).

## Status

| Section | File / Folder | Status |
|---|---|---|
| 1. Business Logic & Edge Cases | [01-business-logic-and-edge-cases.md](01-business-logic-and-edge-cases.md) | Complete (26 grouped scenarios, top 3 risks, 8 PO questions) |
| 2. API Testing (Postman) | [02-postman/](02-postman/) | Completed (collection, environment and Runner screenshots; 48 tests, 43 passed, 5 failed) |
| 3. Mobile Automation (Appium) | [03-appium/](03-appium/) | Code written; 3 of 3 tests failed in the last run |
| 4. Web Automation (Playwright) | [04-playwright/](04-playwright/) | 4 tests: 3 passed, 1 failed (BUG-001) |
| 5. Security & Failure Scenarios | In the PDF | Not run as a separate exercise; partly covered by Section 2 |
| 6. Bug Reports | [06-bug-reports.xlsx](06-bug-reports.xlsx) | Complete (2 reports) |
| 7. Test Cases | [07-test-cases.xlsx](07-test-cases.xlsx) | Complete (8 test cases) |
| 8. Database Validation | [08-database/](08-database/) | Complete (6 queries, results and findings) |
| 9. Performance Testing (k6) | [09-k6/](09-k6/) | Complete against a replacement target (p95 298.73 ms, 0.00% errors, 10.55 req/s) |

## Time Spent

Total tracked in Clockify on 30 December 2026: **3:01:34** (1 minute 34 seconds over the 3-hour limit). Time was not tracked separately for each section. The screenshot is in the PDF.

## How to Run

Sections 1, 6 and 7 are documents and need no setup.

### Section 2: Postman

1. Import the collection and environment JSON files from `02-postman/`.
2. Select the `ParaBank - Sycamore` environment.
3. In the Collection Runner, order the requests as login, customer accounts, account by ID, transactions, transfer, then the negative tests, and run.

### Section 3: Appium

Needs Java 17+, Maven, `ANDROID_HOME`, Appium 2 with the `uiautomator2` driver, and a running Android emulator. See [03-appium/README.md](03-appium/README.md).

```bash
appium            # in one terminal
cd 03-appium
mvn test          # in another terminal
```

**Current result:** all 3 tests fail. The valid credentials did not log the user in, which blocks the steps that depend on a logged-in user. Why the login did not succeed has not been determined. The wrong-password test received empty error text, which is also still under investigation.

### Section 4: Playwright

```bash
cd 04-playwright
npm install
npx playwright install chromium
npx playwright test
npx playwright show-report
```

The wrong-password test fails because ParaBank logged the invalid attempt in to another customer's account (`BUG-001`).

### Section 8: Database (SQLite)

```bash
cd 08-database
sqlite3 wallet.db < schema_and_seed.sql
sqlite3 -header -column wallet.db < validation_queries.sql
```

### Section 9: k6

```bash
k6 run 09-k6/load-test.js --summary-export=09-k6/summary.json
```

## Assumptions

- `https://test-api.k6.io` is deprecated (GET redirects to QuickPizza, POST returns 403), so the k6 script targets `https://quickpizza.grafana.com` with the same stages and thresholds.
- Newly registered QuickPizza users could not log in (401), so the script registers a unique user and then authenticates with the documented demo account.
- SQLite was used for Section 8.
- The demo sites are public and shared, so results can change when their data resets.

## What I Would Do Next

- **Appium:** find out why the valid login fails, then rerun all 3 tests.
- **Security:** test cross-user access and transfers, duplicate requests, special characters and long input, error message leakage, going offline during a transfer, and double-clicking submit.
- **Bug reports:** add one for the negative transfer (`-100` returned success and moved money in reverse).

## Evidence

- [Playwright HTML report](evidence/playwright-html-report.png)
- [BUG-001 and BUG-002: John Smith session and negative balances](evidence/bug-001-wrong-password-logs-in-as-john-smith.png)
- [BUG-001 retry: Testy Sample session](evidence/bug-001-retry-logs-in-as-testy-sample.png)
