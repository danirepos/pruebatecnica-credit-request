CREATE TABLE customers (
    id            UUID         PRIMARY KEY,
    rfc           VARCHAR(13)  UNIQUE,
    full_name     VARCHAR(120) NOT NULL,
    email         VARCHAR(160) NOT NULL,
    phone         VARCHAR(20),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

ALTER TABLE credit_requests
    ADD COLUMN customer_id UUID REFERENCES customers(id);

CREATE INDEX idx_credit_requests_customer ON credit_requests(customer_id);

CREATE TABLE credit_request_events (
    id              BIGSERIAL       PRIMARY KEY,
    request_id  UUID            NOT NULL REFERENCES credit_requests(id),
    event_type      VARCHAR(40)     NOT NULL,
    old_status      VARCHAR(20),
    new_status      VARCHAR(20),
    payload         JSONB,
    occurred_at     TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    actor           VARCHAR(120)
);

CREATE INDEX idx_events_request ON credit_request_events(request_id);
CREATE INDEX idx_events_occurred_at ON credit_request_events(occurred_at DESC);

CREATE TABLE installments (
    id              BIGSERIAL       PRIMARY KEY,
    request_id  UUID            NOT NULL REFERENCES credit_requests(id),
    installment_no  INTEGER         NOT NULL,
    due_date        DATE            NOT NULL,
    principal       NUMERIC(15, 2)  NOT NULL,
    interest        NUMERIC(15, 2)  NOT NULL,
    amount_total    NUMERIC(15, 2)  NOT NULL,
    paid            BOOLEAN         NOT NULL DEFAULT FALSE,
    paid_at         TIMESTAMPTZ,
    UNIQUE (request_id, installment_no)
);

CREATE INDEX idx_installments_request ON installments(request_id);

CREATE TABLE idempotency_records (
    idempotency_key VARCHAR(120) PRIMARY KEY,
    request_hash    VARCHAR(64)  NOT NULL,
    request_id  UUID         NOT NULL REFERENCES credit_requests(id),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);
