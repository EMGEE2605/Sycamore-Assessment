# Section 8 — Database Validation Findings

Every issue found across the 6 SQL checks, with one sentence describing **what is wrong** and **what to do next**:

1. **Balance Mismatch — Account `1002` (`0123456702`, difference `₦2,025.00`):** The stored balance (`₦52,900.00`) is `₦2,025.00` higher than the balance calculated from `SUCCESS` transactions (`₦50,875.00`) because `TRF-0004` was debited twice in the ledger; I would reverse the duplicate debit (`txn_id = 10`) and re-reconcile the account balance against the source of truth.
2. **Balance Mismatch — Account `1003` (`0123456703`, difference `₦1,000.00`):** The stored balance (`₦101,950.00`) is `₦1,000.00` higher than the calculated balance (`₦100,950.00`) due to the unlinked `₦1,000.00` debit (`txn_id = 15`, `TRF-0099`); I would investigate whether `TRF-0099` is a stray/erroneous entry or missing its parent transfer record, then either reverse it or backfill the transfer and recalculate the balance.
3. **Missing Credit Entry — `TRF-0003` (`1003 → 1001`, `₦15,000.00`):** This `SUCCESS` transfer has a `DEBIT` on sender account `1003` (`₦15,050.00`) but no corresponding `CREDIT` on receiver account `1001`; I would confirm settlement with the receiving side and insert the missing `₦15,000.00` credit transaction (updating `1001`'s balance atomically) while auditing why the transfer service committed only half of the double-entry pair.
4. **Duplicate Debit — `TRF-0004` (Account `1002`, 2 debits totaling `₦4,050.00`):** Reference `TRF-0004` generated two identical `₦2,025.00` `SUCCESS` debit rows one second apart (`txn_id = 9` at `14:00:00` and `txn_id = 10` at `14:00:01`); I would mark the duplicate transaction as reversed/refunded, enforce a unique constraint on `(reference, account_id, txn_type)`, and add idempotency handling on the transfer endpoint.
5. **Orphan Transaction — `TRF-0099` (`txn_id = 15`, Account `1003`, `₦1,000.00` DEBIT):** A `SUCCESS` non-funding debit references `TRF-0099`, which does not exist in the `transfers` table; I would trace the upstream payment/batch job that created `txn_id = 15` and add a foreign-key/referential-integrity check (or separate non-transfer ledger flow) so debits cannot be written without a parent transfer.
6. **Debited Failed Transfer — `TRF-0005` (Account `1001`, `₦8,050.00`):** Transfer `TRF-0005` is marked `FAILED`, yet sender account `1001` still has a `SUCCESS` debit (`txn_id = 12`) for `₦8,050.00` (amount + fee) with no reversal; I would immediately refund `₦8,050.00` to account `1001` (reconciling the ledger) and wrap transfer status updates and ledger entries in a single database transaction with automatic rollback on failure.
7. **KYC Daily Limit Breach — Customer `102` (`Tunde Bello`, Tier 1, `2026-10-07`):** A Tier 1 customer whose daily limit is `₦50,000.00` sent `₦60,000.00` in a single successful transfer (`TRF-0006`, exceeding the limit by `₦10,000.00`); I would escalate this to compliance/risk operations, confirm the customer's KYC status, and enforce server-side cumulative daily-limit validation before debiting any account.

## Run Command

```bash
cd 08-database
sqlite3 wallet.db < schema_and_seed.sql
sqlite3 -header -column wallet.db < validation_queries.sql
```

Verified output is saved in [query_results.txt](file:///Users/mosesgeorge/Desktop/Sycamore-Assessment/08-database/query_results.txt).
