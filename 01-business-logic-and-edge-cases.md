# Section 1 — Business Logic and Edge Cases (Mobile Wallet Transfer)

## 1. Edge Cases & Test Scenarios (Grouped)

### A. Transfer Amounts & Boundaries
1. **Below minimum transfer (`₦99.99` / `₦99`)**: Verify the transfer is rejected with a clear validation message stating the minimum transfer is `₦100`.
2. **Exact minimum transfer (`₦100.00`)**: Verify the transfer succeeds with a `₦25` fee (total debit `₦125.00`).
3. **Exact maximum per transfer (`₦1,000,000.00`)**: Verify a Tier 3 user with sufficient balance can send exactly `₦1,000,000` with a `₦50` fee (total debit `₦1,000,050.00`).
4. **Above maximum per transfer (`₦1,000,000.01` / `₦1,000,001`)**: Verify rejection even if the user is Tier 3 (daily limit `₦5,000,000`) and has sufficient balance.
5. **Zero, negative, and non-numeric amounts (`0`, `-500`, `"abc"`, `""`)**: Verify rejection on both client and server with no balance change.
6. **Sub-kobo / excess decimal places (`₦500.123`)**: Verify rounding or rejection behavior so ledger balances never drift by fractional kobo.

### B. Fee Calculation & Balance Checks
7. **Fee threshold boundary — exact `₦5,000.00`**: Verify the fee is **`₦25`** (rule: *"up to ₦5,000"*), so total debit is `₦5,025.00`.
8. **Fee threshold boundary — `₦5,000.01` and `₦5,001.00`**: Verify the fee is **`₦50`** (rule: *"above ₦5,000"*), so total debit is `₦5,050.01` / `₦5,051.00`.
9. **Balance covers amount, but NOT amount + fee**: E.g., balance is `₦5,000.00`, transfer is `₦5,000.00` (needs `₦5,025.00`). Verify the transfer is blocked and balance remains `₦5,000.00`.
10. **Exact zero remaining balance**: Balance is `₦5,025.00`, transfer is `₦5,000.00` (+ `₦25` fee). Verify the transfer succeeds and balance becomes `₦0.00` (not rejected by a strict `>` check).
11. **Fee excluded vs. included in daily limit**: Verify whether a Tier 1 user who already sent `₦49,950` in transfer amounts today can still send `₦50` (Wait: below minimum `₦100`) — better example: a Tier 1 user who sent `₦49,000` can still send `₦1,000` (amount total `₦50,000`, fees paid separately).

### C. KYC Daily Limits
12. **Tier 1 cumulative daily limit boundary (`₦50,000`)**: Multiple smaller transfers totaling `₦50,000` succeed; a subsequent `₦100` transfer on the same day is blocked.
13. **Tier 2 daily limit (`₦200,000`) & Tier 3 (`₦5,000,000`)**: Verify users cannot exceed their tier's cumulative limit across multiple transfers in a single day, and verify a Tier 3 user still cannot exceed `₦1,000,000` in a single transfer.
14. **Daily limit reset at midnight / timezone boundary**: Verify a user who hit their daily limit at `23:59` can transfer again after the daily reset (`00:00`), without double-counting yesterday's transfers.
15. **Failed and Pending transfers against daily limit**: Verify whether failed transfers release the daily limit immediately and how Pending transfers reserve limit capacity until resolved.

### D. Self-Transfer & Beneficiary Confirmation
16. **Self-transfer blocked**: User enters their own bank/wallet account number and attempts to transfer. Verify rejection before debit.
17. **Beneficiary name confirmation required**: Verify the transfer cannot be submitted unless the user explicitly confirms the fetched beneficiary account name (including when the name lookup fails or times out).

### E. Transaction PIN & Lockout
18. **3 consecutive wrong PIN attempts lock transfers for 24 hours**: Attempts 1 and 2 show remaining attempts/error; attempt 3 locks transfers immediately. A 4th attempt with the *correct* PIN during the 24-hour window must still be blocked.
19. **Successful PIN resets failed-attempt counter**: Two wrong attempts followed by one correct attempt resets the counter so the user does not lock out on their next single typo.
20. **Non-numeric / short / long PIN formats**: Verify `"123"`, `"12345"`, `"abcd"`, or blank PINs are rejected without counting unfairly or bypassing validation.
21. **Lockout expiration after 24 hours**: Verify transfers are automatically re-enabled after 24 hours.

### F. Network, Timeouts, & Pending State
22. **Bank timeout marks transfer `Pending` and auto-reconciles**: Simulate delayed bank response; verify user sees `Pending` (not `Failed`), balance is reserved/held, and when reconciliation returns `Failed`, the exact `amount + fee` is refunded once.
23. **Client loses internet after tapping Submit**: Verify the app shows a clear indeterminate/check-status state instead of encouraging a blind retry that could confuse the user.

### G. Duplicates, Retries & Concurrency
24. **Duplicate request / retry (idempotency)**: Sending the exact same transfer request (same idempotency key) twice rapidly must return the same result and **debit the wallet only once**.
25. **Double-tap Submit button**: Verify the UI disables the submit button immediately and the backend rejects/deduplicates the second call.
26. **Concurrent race condition (two different transfers exceeding balance)**: User has `₦10,000` balance and fires two simultaneous `₦8,000` transfers. Verify only one succeeds and the wallet balance never drops below `₦0.00`.

---

## 2. Top 3 Riskiest Scenarios & Impact

| Rank | Scenario | Impact if It Fails (User & Business) |
|---|---|---|
| **1** | **Duplicate Request / Retry (Double Debit) & Race Conditions** | **Financial loss, reconciliation breakdown, and loss of trust.** A user gets debited twice for a single transfer (or pushes their balance below zero), leading to overdraft exposure for the business, manual reversal costs, support ticket spikes, and potential regulatory/CBN complaints. |
| **2** | **Bank Timeout / Pending State Handling (Silent Failure or Missing Refund)** | **Stuck or lost customer funds.** If a timed-out transfer is shown as `Failed` when the bank actually settled it, the user retries and pays twice. Conversely, if the transfer actually fails and the wallet is never refunded (or refunded without the fee), the user loses money and the ledger becomes permanently out of balance. |
| **3** | **PIN Lockout Bypass & Self-Transfer / Balance Integrity Violations** | **Fraud exposure and unauthorized account drain.** If the 3-attempt PIN lockout can be bypassed (e.g., via API or app restart), attackers can brute-force a 4-digit PIN (only 10,000 combinations) and drain the wallet. Similarly, failing to enforce `balance >= amount + fee` creates negative balances and direct credit loss. |

---

## 3. Questions for the Product Owner (Requirement Gaps)

1. **Daily limit reset timezone & definition:** Does the daily limit reset at `00:00 WAT (UTC+1)`, `00:00 UTC`, or on a rolling 24-hour window? And do **fees** or **Pending** transfers count toward the daily limit?
2. **Fee refund on failed / reversed transfers:** When a `Pending` transfer ultimately fails and money is returned to the wallet, is the `₦25` / `₦50` fee refunded as well, or only the transfer amount?
3. **Self-transfer scope:** Does *"their own account"* mean only the same wallet account number, or *any* bank account registered under the same customer's BVN/NIN or full name?
4. **Pending transfer SLA & polling:** How long is the bank timeout threshold before marking a transfer `Pending`, how frequently is it re-checked, and what is the maximum SLA before escalating to manual operations or auto-reversing?
5. **PIN lockout scope & reset:** Does the 24-hour lockout apply only to bank transfers, or also to airtime/bills/card payments and logins? Can the user unlock early via customer support, biometrics, or a PIN reset flow?
6. **Idempotency key lifetime & duplicate UX:** How long should the server remember a transfer request's idempotency key (e.g., 5 minutes, 24 hours)? And if a user legitimately wants to send the *same* amount to the *same* beneficiary twice within 2 minutes, how do we distinguish an intentional second transfer from an accidental retry?
7. **KYC tier upgrade mid-day:** If a user upgrades from Tier 1 (`₦50,000`) to Tier 2 (`₦200,000`) after hitting their Tier 1 limit on the same day, is the new limit available immediately (remaining `₦150,000`) or only after the next reset?
8. **Decimal / kobo handling:** Are transfers allowed with kobo (e.g., `₦100.50`), or must amounts be whole Naira only?
