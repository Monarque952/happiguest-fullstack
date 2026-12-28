CREATE TABLE fairscale_billing_records (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE RESTRICT,
    external_ref VARCHAR(255) NOT NULL UNIQUE,
    fairscale_quote_id VARCHAR(100),
    fairscale_subscription_id VARCHAR(100),
    fairscale_invoice_id VARCHAR(100),
    fairscale_payment_intent_id VARCHAR(100),
    plan_code VARCHAR(120) NOT NULL,
    billing_period VARCHAR(30) NOT NULL,
    amount_minor BIGINT NOT NULL CHECK (amount_minor >= 0),
    currency CHAR(3) NOT NULL,
    status VARCHAR(40) NOT NULL,
    last_event_id VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (fairscale_payment_intent_id),
    UNIQUE (fairscale_invoice_id)
);

CREATE INDEX idx_fairscale_billing_records_organization
    ON fairscale_billing_records(organization_id, created_at DESC);

CREATE INDEX idx_fairscale_billing_records_subscription
    ON fairscale_billing_records(fairscale_subscription_id);

CREATE TABLE fairscale_webhook_events (
    event_id VARCHAR(100) PRIMARY KEY,
    event_type VARCHAR(120) NOT NULL,
    received_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
