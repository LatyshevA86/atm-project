CREATE TABLE bank.idempotent_operations (
    idempotency_key   VARCHAR(64) PRIMARY KEY,
    account_id        BIGINT NOT NULL,
    operation_type    VARCHAR(20) NOT NULL,
    amount            BIGINT NOT NULL,
    response_success  BOOLEAN NOT NULL,
    response_balance  BIGINT NOT NULL,
    response_message  TEXT,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
