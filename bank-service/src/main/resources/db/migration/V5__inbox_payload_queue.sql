ALTER TABLE bank.inbox
    ADD COLUMN payload TEXT,
    ADD COLUMN created_at TIMESTAMPTZ NOT NULL DEFAULT NOW();

ALTER TABLE bank.inbox
    ALTER COLUMN processed_at DROP NOT NULL,
    ALTER COLUMN processed_at DROP DEFAULT;

CREATE INDEX idx_inbox_unprocessed ON bank.inbox (created_at) WHERE processed_at IS NULL;
