CREATE TABLE transactions
(
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    transaction_id   VARCHAR(255) NOT NULL UNIQUE,
    amount           NUMERIC(19, 4)   NOT NULL,
    currency         VARCHAR(3)       NOT NULL,
    description      VARCHAR(255)     NOT NULL,
    transaction_date TIMESTAMP        NOT NULL,
    status           VARCHAR(20)      NOT NULL DEFAULT 'PENDING',
    created_at       TIMESTAMP        NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP        NOT NULL DEFAULT NOW(),
    deleted_at       TIMESTAMP
);

CREATE INDEX idx_transactions_status ON transactions (status);
CREATE INDEX idx_transactions_currency ON transactions (currency);
CREATE INDEX idx_transactions_deleted_at ON transactions (deleted_at);

-- Sample data
INSERT INTO transactions (transaction_id, amount, currency, description, transaction_date, status)
VALUES ('TXN-001', 150.00, 'USD', 'Office supplies purchase', NOW(), 'COMPLETED'),
       ('TXN-002', 2500.00, 'EUR', 'Consulting fee payment', NOW(), 'PENDING'),
       ('TXN-003', 89.99, 'GBP', 'Software subscription', NOW(), 'COMPLETED'),
       ('TXN-004', 500.00, 'USD', 'Travel reimbursement', NOW(), 'FAILED');
