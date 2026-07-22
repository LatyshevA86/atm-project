ALTER TABLE bank.accounts
    ADD COLUMN held_amount BIGINT NOT NULL DEFAULT 0;

ALTER TABLE bank.transactions
    ADD COLUMN status VARCHAR(32) NOT NULL DEFAULT 'COMPLETED',
    ADD COLUMN updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW();

UPDATE bank.transactions
SET status = 'COMPLETED'
WHERE status IS NULL OR status = '';

CREATE TABLE bank.inbox (
    event_id     VARCHAR(64) PRIMARY KEY,
    topic        VARCHAR(128) NOT NULL,
    processed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

ALTER TABLE bank.idempotent_operations
    ADD COLUMN response_transaction_id BIGINT,
    ADD COLUMN response_status VARCHAR(32);
