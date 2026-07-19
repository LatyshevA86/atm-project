CREATE TABLE atm.outbox (
    id            BIGSERIAL PRIMARY KEY,
    event_id      VARCHAR(64) NOT NULL UNIQUE,
    topic         VARCHAR(128) NOT NULL,
    payload       TEXT NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    published_at  TIMESTAMPTZ
);

CREATE INDEX idx_outbox_unpublished ON atm.outbox (id) WHERE published_at IS NULL;
