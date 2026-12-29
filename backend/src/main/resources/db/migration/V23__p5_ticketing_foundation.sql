-- EventOS V2 P5-01: ticket categories and server-owned order state.
-- This domain is intentionally separate from invitation commerce and V1 check-ins.
CREATE TABLE ticket_categories (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL,
    organization_id UUID NOT NULL,
    code VARCHAR(60) NOT NULL,
    name VARCHAR(160) NOT NULL,
    kind VARCHAR(20) NOT NULL CHECK (kind IN ('FREE', 'PAID', 'VIP', 'EARLY_BIRD')),
    currency CHAR(3) NOT NULL,
    price_minor BIGINT NOT NULL CHECK (price_minor >= 0),
    capacity INTEGER CHECK (capacity IS NULL OR capacity > 0),
    reserved_count INTEGER NOT NULL DEFAULT 0 CHECK (reserved_count >= 0),
    issued_count INTEGER NOT NULL DEFAULT 0 CHECK (issued_count >= 0),
    sale_starts_at TIMESTAMPTZ,
    sale_ends_at TIMESTAMPTZ,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PUBLISHED', 'PAUSED', 'CLOSED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (event_id, code),
    FOREIGN KEY (event_id, organization_id) REFERENCES events(id, organization_id) ON DELETE CASCADE,
    CHECK (length(trim(code)) > 0),
    CHECK (length(trim(name)) > 0),
    CHECK (currency ~ '^[A-Z]{3}$'),
    CHECK (sale_ends_at IS NULL OR sale_starts_at IS NULL OR sale_ends_at > sale_starts_at)
);
CREATE INDEX idx_ticket_categories_event_status ON ticket_categories(event_id, status, created_at);

CREATE TABLE ticket_orders (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL,
    organization_id UUID NOT NULL,
    request_key VARCHAR(120) NOT NULL,
    status VARCHAR(24) NOT NULL CHECK (status IN ('PENDING', 'COMPLIMENTARY', 'PAID', 'CANCELLED', 'EXPIRED', 'REFUNDED', 'CHARGEBACK')),
    currency CHAR(3) NOT NULL,
    total_minor BIGINT NOT NULL CHECK (total_minor >= 0),
    payment_provider VARCHAR(40),
    payment_reference VARCHAR(120),
    expires_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (event_id, request_key),
    UNIQUE (id, event_id),
    FOREIGN KEY (event_id, organization_id) REFERENCES events(id, organization_id) ON DELETE CASCADE,
    CHECK (currency ~ '^[A-Z]{3}$'),
    CHECK (status NOT IN ('PAID', 'REFUNDED', 'CHARGEBACK') OR payment_reference IS NOT NULL)
);
CREATE INDEX idx_ticket_orders_event_created ON ticket_orders(event_id, created_at DESC, id);

CREATE TABLE ticket_order_lines (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL,
    event_id UUID NOT NULL,
    category_id UUID NOT NULL REFERENCES ticket_categories(id) ON DELETE RESTRICT,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_minor BIGINT NOT NULL CHECK (unit_minor >= 0),
    total_minor BIGINT NOT NULL CHECK (total_minor >= 0),
    FOREIGN KEY (order_id, event_id) REFERENCES ticket_orders(id, event_id) ON DELETE CASCADE
);
CREATE INDEX idx_ticket_order_lines_order ON ticket_order_lines(order_id, id);

CREATE TABLE event_tickets (
    id UUID PRIMARY KEY,
    order_line_id UUID NOT NULL REFERENCES ticket_order_lines(id) ON DELETE RESTRICT,
    event_id UUID NOT NULL,
    category_id UUID NOT NULL REFERENCES ticket_categories(id) ON DELETE RESTRICT,
    public_reference VARCHAR(40) NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL CHECK (status IN ('ISSUED', 'CANCELLED', 'REFUNDED', 'REVOKED', 'USED')),
    issued_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    used_at TIMESTAMPTZ,
    FOREIGN KEY (category_id) REFERENCES ticket_categories(id) ON DELETE RESTRICT
);
CREATE INDEX idx_event_tickets_event_status ON event_tickets(event_id, status, issued_at);
