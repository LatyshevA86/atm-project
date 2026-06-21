CREATE SCHEMA IF NOT EXISTS atm;

CREATE TABLE atm.cash_cells (
    denomination INT PRIMARY KEY,
    count INT NOT NULL DEFAULT 0
);

CREATE TABLE atm.operations (
    id BIGSERIAL PRIMARY KEY,
    account_id BIGINT NOT NULL,
    type VARCHAR(20) NOT NULL,
    amount BIGINT NOT NULL,
    banknotes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
