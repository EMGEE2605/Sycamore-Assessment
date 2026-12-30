# Sycamore-Assessment — QA Engineer Take-Home

## Deliverables Included

| Section | File / Folder | Status |
|---|---|---|
| **1. Business Logic & Edge Cases** | [01-business-logic-and-edge-cases.md](file:///Users/mosesgeorge/Desktop/Sycamore-Assessment/01-business-logic-and-edge-cases.md) | Complete (26 grouped scenarios, top 3 risks, 8 PO questions) |
| **2. API Testing (Postman)** | *Handled separately by candidate* | Pending candidate submission |
| **3. Mobile Automation (Appium)** | [03-appium/](file:///Users/mosesgeorge/Desktop/Sycamore-Assessment/03-appium/) | Scaffolded (Maven + Java 17 + TestNG + POM; zero `Thread.sleep`/XPath; ready to run once Maven & Appium 2 are installed) |
| **4. Web Automation (Playwright)** | [04-playwright/](file:///Users/mosesgeorge/Desktop/Sycamore-Assessment/04-playwright/) | Complete (4 independent POM tests; 3 passed, 1 caught real auth bug; report screenshot in [evidence/playwright-html-report.png](file:///Users/mosesgeorge/Desktop/Sycamore-Assessment/evidence/playwright-html-report.png)) |
| **5. Security & Failure Scenarios** | *Not implemented (see Next Steps)* | Deferred |
| **6. Bug Reports** | [06-bug-reports.xlsx](file:///Users/mosesgeorge/Desktop/Sycamore-Assessment/06-bug-reports.xlsx) | Complete (2 real defects with screenshots in `evidence/`) |
| **7. Test Cases** | [07-test-cases.xlsx](file:///Users/mosesgeorge/Desktop/Sycamore-Assessment/07-test-cases.xlsx) | Complete (8 detailed test cases covering boundaries, negatives, timeout/Pending, duplicate request) |
| **8. Database Validation (SQL)** | [08-database/](file:///Users/mosesgeorge/Desktop/Sycamore-Assessment/08-database/) | Complete (SQLite schema/seed, 6 verified queries, results, and 1-sentence findings per issue) |
| **9. Performance Testing (k6)** | [09-k6/](file:///Users/mosesgeorge/Desktop/Sycamore-Assessment/09-k6/) | Complete (`p95 = 298.73ms`, `0.00%` errors, `10.55 req/s`) |

## How to Run

### Section 4 — Playwright (Chromium + HTML Report)

```bash
cd 04-playwright
npm install
npx playwright install chromium
npx playwright test
npx playwright show-report
```

> **Note:** Test #2 (`Login with a wrong password displays an error message`) intentionally **fails** against live ParaBank because ParaBank currently authenticates invalid-password attempts into unrelated existing customer accounts (`John Smith` on run 1, `Testy Sample` on retry #1). This defect is logged as `BUG-001` in [06-bug-reports.xlsx](file:///Users/mosesgeorge/Desktop/Sycamore-Assessment/06-bug-reports.xlsx) with screenshots in `evidence/`.

### Section 9 — k6 Performance Test

```bash
k6 run 09-k6/load-test.js --summary-export=09-k6/summary.json
```

> **Note:** The prompt's URL (`https://test-api.k6.io`) is deprecated (`GET` redirects `302` to `https://quickpizza.grafana.com` and `POST` returns CloudFront `403`). The script targets Grafana's official replacement, `https://quickpizza.grafana.com`, with the exact same stages (0 → 10 VUs over 30s, hold 1m, ramp down 15s) and thresholds (`p(95)<800`, `rate<0.01`).

## Evidence Screenshots

- [evidence/playwright-html-report.png](file:///Users/mosesgeorge/Desktop/Sycamore-Assessment/evidence/playwright-html-report.png) — Playwright HTML report summary (3 passed, 1 failed)
- [evidence/bug-001-wrong-password-logs-in-as-john-smith.png](file:///Users/mosesgeorge/Desktop/Sycamore-Assessment/evidence/bug-001-wrong-password-logs-in-as-john-smith.png) — `BUG-001` (wrong password logs in as John Smith) & `BUG-002` (negative balances on `12345` and `12678`)
- [evidence/bug-001-retry-logs-in-as-testy-sample.png](file:///Users/mosesgeorge/Desktop/Sycamore-Assessment/evidence/bug-001-retry-logs-in-as-testy-sample.png) — `BUG-001` retry reproduction (logs in as Testy Sample)
