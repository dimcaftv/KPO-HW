CREATE TABLE orders
(
    id          TEXT PRIMARY KEY,
    user_id     TEXT           NOT NULL,
    amount      NUMERIC(19, 2) NOT NULL CHECK (amount > 0),
    description TEXT,
    status      TEXT           NOT NULL CHECK (status IN ('NEW', 'FINISHED', 'CANCELLED')),
    created_at  TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE INDEX orders_user_idx ON orders (user_id);

CREATE TABLE outbox
(
    id          BIGSERIAL PRIMARY KEY,
    topic       TEXT        NOT NULL,
    message_key TEXT        NOT NULL,
    payload     TEXT        NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    sent_at     TIMESTAMPTZ
);

CREATE INDEX outbox_unsent_idx ON outbox (id) WHERE sent_at IS NULL;
