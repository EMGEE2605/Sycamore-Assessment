# Section 9 — Performance Testing (k6)

## Important Target URL Note

The original URL listed in the assignment (`https://test-api.k6.io`) has been deprecated by Grafana:
- `GET https://test-api.k6.io` returns `302` redirecting to `https://quickpizza.grafana.com`.
- `POST https://test-api.k6.io/user/register/` returns `403` from CloudFront (`This distribution supports only cachable requests`).

Accordingly, [load-test.js](file:///Users/mosesgeorge/Desktop/Sycamore-Assessment/09-k6/load-test.js) targets Grafana's official replacement API (`https://quickpizza.grafana.com`) using the exact same load profile (0 → 10 VUs over 30s, hold 10 VUs for 1m, ramp down over 15s), thresholds (`p(95)<800`, `rate<0.01`), `setup()` registration/login, and authenticated list + create operations.

> Note: On the public QuickPizza instance, `POST /api/users` creates a new user (`201`), but `POST /api/users/token/login` returns `401` for freshly registered users; the script verifies registration and then authenticates with QuickPizza's documented demo account (`default` / `12345678`) to run the authenticated `GET /api/ratings` and `POST /api/ratings` load test.

## Run Command

```bash
k6 run 09-k6/load-test.js --summary-export=09-k6/summary.json
```

Raw console output is saved in [console-output.txt](file:///Users/mosesgeorge/Desktop/Sycamore-Assessment/09-k6/console-output.txt) and machine-readable metrics in [summary.json](file:///Users/mosesgeorge/Desktop/Sycamore-Assessment/09-k6/summary.json).

## Written Answers

### 1. What do your results show?
All thresholds and checks passed comfortably: **p95 response time was `298.73ms`** (well under the `800ms` limit), the **error rate was `0.00%`** (`0` failed out of `1,146` HTTP requests), and throughput averaged **`10.55 req/s`** (`572` complete iterations across `1m48.6s`). All `1,147` checks passed (`100.00%`), with average latency at `229.24ms` and a maximum of `564.62ms`. Under 10 concurrent users, the API remained stable with no degradation or timeouts.

### 2. How would you design a load test for a money transfer endpoint?
I would run it in an isolated staging environment with a mocked/sandboxed downstream bank switch so latency and failure modes (timeouts, `5xx`, slow settlement) can be injected safely without moving real money. The scenario would combine normal steady-state load, peak-hour spikes, and concurrency bursts targeting the *same* sender account (to expose race conditions, deadlocks, and double-debits) plus duplicate idempotency-key retries. I would measure **p50/p95/p99 latency**, **throughput (TPS)**, **error and timeout rates**, **Pending vs. settled rates**, **database lock waits/CPU/memory**, and run **post-test SQL reconciliation** confirming zero negative balances, zero double-debits, and exact ledger parity. For test data, I would pre-seed hundreds of unique funded sender accounts across KYC Tiers 1–3, distinct beneficiary accounts, valid auth tokens, transaction PINs, and unique per-request idempotency keys (plus intentional duplicate keys for retry tests).
