ALTER TABLE events ADD CONSTRAINT uq_events_id_organization UNIQUE (id, organization_id);

CREATE TABLE organization_delegations (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    delegate_user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    granted_by UUID NOT NULL REFERENCES users(id),
    role VARCHAR(30) NOT NULL CHECK (role IN ('EVENT_MANAGER')),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'ACTIVE', 'REVOKED')),
    expires_at TIMESTAMPTZ NOT NULL,
    accepted_at TIMESTAMPTZ,
    revoked_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK ((status = 'ACTIVE' AND accepted_at IS NOT NULL) OR status <> 'ACTIVE'),
    CHECK ((status = 'REVOKED' AND revoked_at IS NOT NULL) OR status <> 'REVOKED')
);
CREATE UNIQUE INDEX uq_pending_active_delegation ON organization_delegations(organization_id, delegate_user_id)
    WHERE status IN ('PENDING', 'ACTIVE');
CREATE INDEX idx_delegations_delegate_status ON organization_delegations(delegate_user_id, status, expires_at);

CREATE TABLE event_venues (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    name VARCHAR(200) NOT NULL,
    address_line VARCHAR(300),
    city VARCHAR(120),
    country CHAR(2) NOT NULL DEFAULT 'CD',
    notes VARCHAR(1000),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (id, organization_id),
    CHECK (length(trim(name)) > 0),
    CHECK (country ~ '^[A-Z]{2}$')
);
CREATE UNIQUE INDEX uq_event_venue_name ON event_venues(organization_id, lower(name));

CREATE TABLE event_sessions (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    event_id UUID NOT NULL,
    venue_id UUID,
    name VARCHAR(200) NOT NULL,
    starts_at TIMESTAMPTZ NOT NULL,
    ends_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED' CHECK (status IN ('SCHEDULED', 'CANCELLED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (id, event_id, organization_id),
    UNIQUE (event_id, name),
    FOREIGN KEY (event_id, organization_id) REFERENCES events(id, organization_id) ON DELETE CASCADE,
    FOREIGN KEY (venue_id, organization_id) REFERENCES event_venues(id, organization_id) ON DELETE RESTRICT,
    CHECK (ends_at > starts_at),
    CHECK (length(trim(name)) > 0)
);
CREATE INDEX idx_event_sessions_event_time ON event_sessions(event_id, starts_at, id);
