ALTER TABLE events ADD COLUMN time_zone VARCHAR(80) NOT NULL DEFAULT 'UTC';
ALTER TABLE events ADD COLUMN event_type VARCHAR(40) NOT NULL DEFAULT 'OTHER';

CREATE TABLE commerce_catalog (
    version INTEGER NOT NULL,
    sku VARCHAR(40) NOT NULL,
    country CHAR(2) NOT NULL,
    currency CHAR(3) NOT NULL,
    unit_minor BIGINT NOT NULL CHECK (unit_minor > 0),
    min_qty INTEGER NOT NULL CHECK (min_qty > 0),
    max_qty INTEGER NOT NULL CHECK (max_qty >= min_qty),
    discount_bps INTEGER NOT NULL DEFAULT 0 CHECK (discount_bps BETWEEN 0 AND 10000),
    tax_bps INTEGER NOT NULL DEFAULT 0 CHECK (tax_bps BETWEEN 0 AND 10000),
    published BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (version, sku, country, currency)
);
CREATE TABLE commerce_quotes (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    catalog_version INTEGER NOT NULL,
    sku VARCHAR(40) NOT NULL,
    country CHAR(2) NOT NULL,
    currency CHAR(3) NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_minor BIGINT NOT NULL CHECK (unit_minor > 0),
    discount_minor BIGINT NOT NULL CHECK (discount_minor >= 0),
    tax_minor BIGINT NOT NULL CHECK (tax_minor >= 0),
    total_minor BIGINT NOT NULL CHECK (total_minor > 0),
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (catalog_version, sku, country, currency) REFERENCES commerce_catalog(version, sku, country, currency)
);
CREATE TABLE commerce_orders (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    quote_id UUID NOT NULL UNIQUE REFERENCES commerce_quotes(id),
    request_key VARCHAR(120) NOT NULL,
    status VARCHAR(24) NOT NULL CHECK (status IN ('PENDING','PAID','REFUNDED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (organization_id, request_key)
);
CREATE TABLE payment_attempts (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL UNIQUE REFERENCES commerce_orders(id),
    provider VARCHAR(40) NOT NULL,
    provider_reference VARCHAR(120) NOT NULL UNIQUE,
    status VARCHAR(24) NOT NULL CHECK (status IN ('PENDING','CAPTURED','REFUNDED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE payment_events (
    provider VARCHAR(40) NOT NULL,
    external_id VARCHAR(120) NOT NULL,
    attempt_id UUID NOT NULL REFERENCES payment_attempts(id),
    kind VARCHAR(24) NOT NULL,
    received_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (provider, external_id)
);
CREATE TABLE commercial_entitlements (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    order_id UUID NOT NULL UNIQUE REFERENCES commerce_orders(id),
    sku VARCHAR(40) NOT NULL,
    granted INTEGER NOT NULL CHECK (granted > 0),
    consumed INTEGER NOT NULL DEFAULT 0 CHECK (consumed >= 0 AND consumed <= granted),
    revoked BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE TABLE entitlement_ledger (
    id UUID PRIMARY KEY,
    entitlement_id UUID NOT NULL REFERENCES commercial_entitlements(id),
    operation_key VARCHAR(120) NOT NULL,
    delta INTEGER NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (entitlement_id, operation_key)
);
CREATE TABLE commerce_flags (
    organization_id UUID PRIMARY KEY REFERENCES organizations(id),
    checkout_enabled BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE commerce_funnel (
    organization_id UUID NOT NULL REFERENCES organizations(id),
    stage VARCHAR(40) NOT NULL CHECK (stage IN ('ORGANIZATION_CREATED','EVENT_CREATED','QUOTE_CREATED','ORDER_CREATED','PAYMENT_CONFIRMED')),
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
