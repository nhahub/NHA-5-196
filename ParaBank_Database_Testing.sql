DROP TEMPORARY TABLE IF EXISTS db_test_results;

CREATE TEMPORARY TABLE db_test_results (
    test_name VARCHAR(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci,
    status VARCHAR(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci,
    details VARCHAR(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci
) ENGINE=MEMORY;

SET @test_customer_id = (SELECT COALESCE(MAX(id), 0) + 1 FROM customer);
SET @test_account_id = (SELECT COALESCE(MAX(id), 0) + 1 FROM account);
SET @test_transaction_id = (SELECT COALESCE(MAX(id), 0) + 1 FROM `transaction`);
SET @test_username = LEFT(CONCAT('dbtest', CONNECTION_ID()), 20);

INSERT INTO db_test_results
SELECT 'Database selected',
IF(DATABASE() = 'parabank', 'PASS', 'FAIL'),
CONCAT('Current database: ', COALESCE(DATABASE(), 'None'));

INSERT INTO db_test_results
SELECT 'Expected tables exist',
IF(COUNT(*) = 9, 'PASS', 'FAIL'),
CONCAT('Tables found: ', COUNT(*))
FROM information_schema.tables
WHERE table_schema = DATABASE()
AND table_name IN ('customer','account','transaction','positions','company','stock','news','parameter','sequence');

INSERT INTO db_test_results
SELECT 'Primary keys',
IF(COUNT(*) = 7, 'PASS', 'FAIL'),
CONCAT('Primary keys found: ', COUNT(*))
FROM information_schema.table_constraints
WHERE table_schema = DATABASE()
AND constraint_type = 'PRIMARY KEY';

INSERT INTO db_test_results
SELECT 'Foreign keys',
IF(COUNT(*) = 4, 'PASS', 'FAIL'),
CONCAT('Foreign keys found: ', COUNT(*))
FROM information_schema.table_constraints
WHERE table_schema = DATABASE()
AND constraint_type = 'FOREIGN KEY';

INSERT INTO db_test_results
SELECT 'Unique customer username',
IF(COUNT(*) = 1, 'PASS', 'FAIL'),
CONCAT('Unique username indexes: ', COUNT(*))
FROM information_schema.statistics
WHERE table_schema = DATABASE()
AND table_name = 'customer'
AND column_name = 'username'
AND non_unique = 0;

INSERT INTO db_test_results
SELECT 'Customer records exist',
IF(COUNT(*) > 0, 'PASS', 'FAIL'),
CONCAT('Customers: ', COUNT(*))
FROM customer;

INSERT INTO db_test_results
SELECT 'Account records exist',
IF(COUNT(*) > 0, 'PASS', 'FAIL'),
CONCAT('Accounts: ', COUNT(*))
FROM account;

INSERT INTO db_test_results
SELECT 'Transaction records exist',
IF(COUNT(*) > 0, 'PASS', 'FAIL'),
CONCAT('Transactions: ', COUNT(*))
FROM `transaction`;

INSERT INTO db_test_results
SELECT 'Company records exist',
IF(COUNT(*) > 0, 'PASS', 'FAIL'),
CONCAT('Companies: ', COUNT(*))
FROM company;

INSERT INTO db_test_results
SELECT 'Customer required fields',
IF(COUNT(*) = 0, 'PASS', 'FAIL'),
CONCAT('Customers with missing fields: ', COUNT(*))
FROM customer
WHERE first_name IS NULL OR last_name IS NULL
OR address IS NULL OR city IS NULL OR state IS NULL
OR zip_code IS NULL OR phone_number IS NULL
OR ssn IS NULL OR username IS NULL OR password IS NULL;

INSERT INTO db_test_results
SELECT 'Duplicate usernames',
IF(COUNT(*) = 0, 'PASS', 'FAIL'),
CONCAT('Duplicate username groups: ', COUNT(*))
FROM (
    SELECT username
    FROM customer
    GROUP BY username
    HAVING COUNT(*) > 1
) AS duplicates;

INSERT INTO db_test_results
SELECT 'Orphan accounts',
IF(COUNT(*) = 0, 'PASS', 'FAIL'),
CONCAT('Accounts without customers: ', COUNT(*))
FROM account a
LEFT JOIN customer c ON a.customer_id = c.id
WHERE c.id IS NULL;

INSERT INTO db_test_results
SELECT 'Orphan transactions',
IF(COUNT(*) = 0, 'PASS', 'FAIL'),
CONCAT('Transactions without accounts: ', COUNT(*))
FROM `transaction` t
LEFT JOIN account a ON t.account_id = a.id
WHERE a.id IS NULL;

INSERT INTO db_test_results
SELECT 'Orphan positions',
IF(COUNT(*) = 0, 'PASS', 'FAIL'),
CONCAT('Positions without customers: ', COUNT(*))
FROM positions p
LEFT JOIN customer c ON p.customer_id = c.id
WHERE c.id IS NULL;

INSERT INTO db_test_results
SELECT 'Stocks without companies',
IF(COUNT(*) = 0, 'PASS', 'FAIL'),
CONCAT('Stocks without matching companies: ', COUNT(*))
FROM stock s
LEFT JOIN company c ON s.symbol = c.symbol
WHERE c.symbol IS NULL;

INSERT INTO db_test_results
SELECT 'Invalid share quantities',
IF(COUNT(*) = 0, 'PASS', 'FAIL'),
CONCAT('Invalid positions: ', COUNT(*))
FROM positions
WHERE shares <= 0;

INSERT INTO db_test_results
SELECT 'Invalid purchase prices',
IF(COUNT(*) = 0, 'PASS', 'FAIL'),
CONCAT('Invalid purchase prices: ', COUNT(*))
FROM positions
WHERE purchase_price <= 0;

INSERT INTO db_test_results
SELECT 'Sequence records exist',
IF(COUNT(*) > 0, 'PASS', 'FAIL'),
CONCAT('Sequence records: ', COUNT(*))
FROM sequence;

INSERT INTO db_test_results
SELECT 'Required sequence entries',
IF(COUNT(DISTINCT name) = 5, 'PASS', 'FAIL'),
CONCAT('Required entries: ', COUNT(DISTINCT name))
FROM sequence
WHERE name IN ('Customer','Account','Transaction','Position','Stock');

INSERT INTO db_test_results
SELECT 'Duplicate parameter names',
IF(COUNT(*) = 0, 'PASS', 'FAIL'),
CONCAT('Duplicate parameter groups: ', COUNT(*))
FROM (
    SELECT name
    FROM parameter
    GROUP BY name
    HAVING COUNT(*) > 1
) AS duplicates;

INSERT INTO db_test_results
SELECT 'Negative account balances',
'REVIEW',
CONCAT('Negative balances: ', COUNT(*))
FROM account
WHERE balance < 0;

INSERT INTO db_test_results
SELECT 'Zero-value transactions',
'REVIEW',
CONCAT('Zero-value transactions: ', COUNT(*))
FROM `transaction`
WHERE amount = 0;

START TRANSACTION;

INSERT INTO customer (
    id, first_name, last_name, address, city, state,
    zip_code, phone_number, ssn, username, password
)
VALUES (
    @test_customer_id, 'Database', 'Tester', 'Test Street',
    'Test City', 'CA', '90000', '000-000-0000',
    '000-00-0000', @test_username, 'test123'
);

INSERT INTO db_test_results
SELECT 'CRUD - customer INSERT',
IF(COUNT(*) = 1, 'PASS', 'FAIL'),
CONCAT('Matching customers: ', COUNT(*))
FROM customer
WHERE id = @test_customer_id
AND username COLLATE utf8mb4_general_ci =
@test_username COLLATE utf8mb4_general_ci;

INSERT INTO account (id, customer_id, type, balance)
VALUES (@test_account_id, @test_customer_id, 0, 500.0000);

INSERT INTO db_test_results
SELECT 'CRUD - account INSERT',
IF(COUNT(*) = 1, 'PASS', 'FAIL'),
CONCAT('Matching accounts: ', COUNT(*))
FROM account
WHERE id = @test_account_id
AND customer_id = @test_customer_id;

UPDATE account
SET balance = 750.0000
WHERE id = @test_account_id;

INSERT INTO db_test_results
SELECT 'CRUD - account UPDATE',
IF(COUNT(*) = 1, 'PASS', 'FAIL'),
CONCAT('Updated balance: ', COALESCE(MAX(balance), 'Not found'))
FROM account
WHERE id = @test_account_id
AND balance = 750.0000;

INSERT INTO `transaction` (
    id, account_id, type, date, amount, description
)
VALUES (
    @test_transaction_id, @test_account_id, 0,
    CURRENT_DATE(), 250.0000, 'Database testing transaction'
);

INSERT INTO db_test_results
SELECT 'CRUD - transaction INSERT',
IF(COUNT(*) = 1, 'PASS', 'FAIL'),
CONCAT('Matching transactions: ', COUNT(*))
FROM `transaction`
WHERE id = @test_transaction_id
AND account_id = @test_account_id;

DELETE FROM `transaction`
WHERE id = @test_transaction_id;

INSERT INTO db_test_results
SELECT 'CRUD - transaction DELETE',
IF(COUNT(*) = 0, 'PASS', 'FAIL'),
CONCAT('Remaining transactions: ', COUNT(*))
FROM `transaction`
WHERE id = @test_transaction_id;

DELETE FROM account
WHERE id = @test_account_id;

INSERT INTO db_test_results
SELECT 'CRUD - account DELETE',
IF(COUNT(*) = 0, 'PASS', 'FAIL'),
CONCAT('Remaining accounts: ', COUNT(*))
FROM account
WHERE id = @test_account_id;

DELETE FROM customer
WHERE id = @test_customer_id;

INSERT INTO db_test_results
SELECT 'CRUD - customer DELETE',
IF(COUNT(*) = 0, 'PASS', 'FAIL'),
CONCAT('Remaining customers: ', COUNT(*))
FROM customer
WHERE id = @test_customer_id;

ROLLBACK;

INSERT INTO db_test_results
SELECT 'Rollback - customer restored',
IF(COUNT(*) = 0, 'PASS', 'FAIL'),
CONCAT('Remaining test customers: ', COUNT(*))
FROM customer
WHERE id = @test_customer_id;

INSERT INTO db_test_results
SELECT 'Rollback - account restored',
IF(COUNT(*) = 0, 'PASS', 'FAIL'),
CONCAT('Remaining test accounts: ', COUNT(*))
FROM account
WHERE id = @test_account_id;

INSERT INTO db_test_results
SELECT 'Rollback - transaction restored',
IF(COUNT(*) = 0, 'PASS', 'FAIL'),
CONCAT('Remaining test transactions: ', COUNT(*))
FROM `transaction`
WHERE id = @test_transaction_id;

SELECT test_name, status, details
FROM db_test_results
ORDER BY FIELD(status, 'FAIL', 'REVIEW', 'PASS'), test_name;

SELECT
    COUNT(*) AS total_tests,
    SUM(status = 'PASS') AS passed,
    SUM(status = 'FAIL') AS failed,
    SUM(status = 'REVIEW') AS needs_review
FROM db_test_results;
