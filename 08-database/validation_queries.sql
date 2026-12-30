-- Section 8: Wallet Ledger Validation Queries (SQLite)
-- Run after loading schema_and_seed.sql:
--   sqlite3 -header -column wallet.db < validation_queries.sql

.print '=== Check 1: Accounts where stored balance != calculated balance from SUCCESS transactions ==='
SELECT
    a.account_id,
    a.account_number,
    ROUND(a.balance, 2) AS stored_balance,
    ROUND(COALESCE(SUM(
        CASE
            WHEN t.status = 'SUCCESS' AND t.txn_type = 'CREDIT' THEN t.amount
            WHEN t.status = 'SUCCESS' AND t.txn_type = 'DEBIT'  THEN -t.amount
            ELSE 0
        END
    ), 0), 2) AS calculated_balance,
    ROUND(a.balance - COALESCE(SUM(
        CASE
            WHEN t.status = 'SUCCESS' AND t.txn_type = 'CREDIT' THEN t.amount
            WHEN t.status = 'SUCCESS' AND t.txn_type = 'DEBIT'  THEN -t.amount
            ELSE 0
        END
    ), 0), 2) AS difference
FROM accounts a
LEFT JOIN transactions t
    ON t.account_id = a.account_id
GROUP BY a.account_id, a.account_number, a.balance
HAVING ABS(a.balance - COALESCE(SUM(
    CASE
        WHEN t.status = 'SUCCESS' AND t.txn_type = 'CREDIT' THEN t.amount
        WHEN t.status = 'SUCCESS' AND t.txn_type = 'DEBIT'  THEN -t.amount
        ELSE 0
    END
), 0)) > 0.001;

.print ''
.print '=== Check 2: SUCCESS transfers without exactly 1 DEBIT and 1 CREDIT in transactions ==='
SELECT
    tr.transfer_id,
    tr.reference,
    tr.from_account_id,
    tr.to_account_id,
    tr.amount,
    SUM(CASE WHEN tx.txn_type = 'DEBIT'  THEN 1 ELSE 0 END) AS debit_count,
    SUM(CASE WHEN tx.txn_type = 'CREDIT' THEN 1 ELSE 0 END) AS credit_count
FROM transfers tr
LEFT JOIN transactions tx
    ON tx.reference = tr.reference
WHERE tr.status = 'SUCCESS'
GROUP BY tr.transfer_id, tr.reference, tr.from_account_id, tr.to_account_id, tr.amount
HAVING SUM(CASE WHEN tx.txn_type = 'DEBIT'  THEN 1 ELSE 0 END) != 1
    OR SUM(CASE WHEN tx.txn_type = 'CREDIT' THEN 1 ELSE 0 END) != 1;

.print ''
.print '=== Check 3: References debited more than once on the same account ==='
SELECT
    reference,
    account_id,
    COUNT(*) AS debit_count,
    ROUND(SUM(amount), 2) AS total_debited
FROM transactions
WHERE txn_type = 'DEBIT'
GROUP BY reference, account_id
HAVING COUNT(*) > 1;

.print ''
.print '=== Check 4: Transactions whose reference does not exist in transfers (excluding FND-) ==='
SELECT
    tx.txn_id,
    tx.reference,
    tx.account_id,
    tx.txn_type,
    tx.amount,
    tx.status,
    tx.created_at
FROM transactions tx
LEFT JOIN transfers tr
    ON tr.reference = tx.reference
WHERE tr.reference IS NULL
  AND tx.reference NOT LIKE 'FND-%';

.print ''
.print '=== Check 5: FAILED transfers that still have a SUCCESS debit ==='
SELECT
    tr.transfer_id,
    tr.reference,
    tr.from_account_id,
    tr.amount AS transfer_amount,
    tr.fee AS transfer_fee,
    tx.txn_id,
    tx.amount AS debited_amount,
    tx.status AS txn_status
FROM transfers tr
INNER JOIN transactions tx
    ON tx.reference = tr.reference
   AND tx.txn_type = 'DEBIT'
   AND tx.status = 'SUCCESS'
WHERE tr.status = 'FAILED';

.print ''
.print '=== Check 6: Customers who sent more than their KYC daily limit (amount only, excluding fee) ==='
SELECT
    c.customer_id,
    c.full_name,
    c.kyc_tier,
    DATE(tr.created_at) AS transfer_date,
    ROUND(SUM(tr.amount), 2) AS total_sent,
    CASE c.kyc_tier
        WHEN 1 THEN 50000.00
        WHEN 2 THEN 200000.00
        WHEN 3 THEN 5000000.00
    END AS daily_limit,
    ROUND(SUM(tr.amount) - CASE c.kyc_tier
        WHEN 1 THEN 50000.00
        WHEN 2 THEN 200000.00
        WHEN 3 THEN 5000000.00
    END, 2) AS excess_amount
FROM transfers tr
INNER JOIN accounts a
    ON a.account_id = tr.from_account_id
INNER JOIN customers c
    ON c.customer_id = a.customer_id
WHERE tr.status = 'SUCCESS'
GROUP BY c.customer_id, c.full_name, c.kyc_tier, DATE(tr.created_at)
HAVING SUM(tr.amount) > CASE c.kyc_tier
    WHEN 1 THEN 50000.00
    WHEN 2 THEN 200000.00
    WHEN 3 THEN 5000000.00
END;
