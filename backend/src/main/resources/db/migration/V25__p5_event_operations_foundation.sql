-- P5-04/P5-05/P5-06: event operations, resources and server-side reporting.
CREATE TABLE event_tasks (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL,
    organization_id UUID NOT NULL,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(2000),
    status VARCHAR(20) NOT NULL DEFAULT 'TODO' CHECK (status IN ('TODO', 'IN_PROGRESS', 'DONE', 'BLOCKED')),
    priority VARCHAR(12) NOT NULL DEFAULT 'NORMAL' CHECK (priority IN ('LOW', 'NORMAL', 'HIGH', 'URGENT')),
    due_at TIMESTAMPTZ,
    assignee_user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    created_by UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (event_id, organization_id) REFERENCES events(id, organization_id) ON DELETE CASCADE,
    CHECK (length(trim(title)) > 0)
);
CREATE INDEX idx_event_tasks_event_status ON event_tasks(event_id, status, due_at, id);

CREATE TABLE event_providers (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL,
    organization_id UUID NOT NULL,
    name VARCHAR(200) NOT NULL,
    category VARCHAR(80) NOT NULL,
    contact_name VARCHAR(160),
    contact_phone VARCHAR(40),
    contact_email VARCHAR(320),
    status VARCHAR(20) NOT NULL DEFAULT 'PLANNED' CHECK (status IN ('PLANNED', 'CONFIRMED', 'CANCELLED')),
    notes VARCHAR(2000),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (event_id, organization_id) REFERENCES events(id, organization_id) ON DELETE CASCADE,
    CHECK (length(trim(name)) > 0),
    CHECK (length(trim(category)) > 0)
);
CREATE INDEX idx_event_providers_event_status ON event_providers(event_id, status, name);

CREATE TABLE event_resources (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL,
    organization_id UUID NOT NULL,
    name VARCHAR(200) NOT NULL,
    kind VARCHAR(80) NOT NULL,
    capacity INTEGER NOT NULL CHECK (capacity > 0),
    currency CHAR(3) NOT NULL,
    unit_cost_minor BIGINT NOT NULL DEFAULT 0 CHECK (unit_cost_minor >= 0),
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' CHECK (status IN ('AVAILABLE', 'PAUSED', 'RETIRED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (event_id, organization_id) REFERENCES events(id, organization_id) ON DELETE CASCADE,
    CHECK (length(trim(name)) > 0),
    CHECK (length(trim(kind)) > 0),
    CHECK (currency ~ '^[A-Z]{3}$')
);
CREATE INDEX idx_event_resources_event_status ON event_resources(event_id, status, kind, id);

CREATE TABLE event_resource_reservations (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL,
    resource_id UUID NOT NULL REFERENCES event_resources(id) ON DELETE RESTRICT,
    provider_id UUID REFERENCES event_providers(id) ON DELETE SET NULL,
    request_key VARCHAR(120) NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    starts_at TIMESTAMPTZ NOT NULL,
    ends_at TIMESTAMPTZ NOT NULL,
    currency CHAR(3) NOT NULL,
    quoted_total_minor BIGINT NOT NULL CHECK (quoted_total_minor >= 0),
    status VARCHAR(20) NOT NULL DEFAULT 'REQUESTED' CHECK (status IN ('REQUESTED', 'CONFIRMED', 'CANCELLED')),
    created_by UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (event_id, request_key),
    FOREIGN KEY (resource_id) REFERENCES event_resources(id) ON DELETE RESTRICT,
    CHECK (ends_at > starts_at),
    CHECK (currency ~ '^[A-Z]{3}$')
);
CREATE INDEX idx_resource_reservations_resource_time ON event_resource_reservations(resource_id, starts_at, ends_at, status);
