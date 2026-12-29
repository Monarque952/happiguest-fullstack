-- EventOS V2 P4: access control entities. Existing V1 check-ins remain compatible.
CREATE TABLE access_zones (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    name VARCHAR(160) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (event_id, id),
    UNIQUE (event_id, name)
);
CREATE UNIQUE INDEX uq_access_zone_name ON access_zones(event_id, lower(name));

CREATE TABLE access_gates (
    id UUID PRIMARY KEY,
    zone_id UUID NOT NULL REFERENCES access_zones(id) ON DELETE CASCADE,
    name VARCHAR(160) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (zone_id, id),
    UNIQUE (zone_id, name)
);
CREATE UNIQUE INDEX uq_access_gate_name ON access_gates(zone_id, lower(name));

CREATE TABLE access_entitlements (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    invitation_id UUID NOT NULL UNIQUE REFERENCES invitations(id) ON DELETE CASCADE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'REVOKED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    revoked_at TIMESTAMPTZ
);
CREATE INDEX idx_access_entitlements_event ON access_entitlements(event_id, status);

CREATE TABLE access_entitlement_sessions (
    entitlement_id UUID NOT NULL REFERENCES access_entitlements(id) ON DELETE CASCADE,
    session_id UUID NOT NULL REFERENCES event_sessions(id) ON DELETE CASCADE,
    PRIMARY KEY (entitlement_id, session_id)
);

ALTER TABLE check_ins
    ADD COLUMN session_id UUID REFERENCES event_sessions(id) ON DELETE RESTRICT,
    ADD COLUMN gate_id UUID REFERENCES access_gates(id) ON DELETE RESTRICT;

ALTER TABLE access_refusals
    ADD COLUMN session_id UUID REFERENCES event_sessions(id) ON DELETE RESTRICT,
    ADD COLUMN gate_id UUID REFERENCES access_gates(id) ON DELETE RESTRICT;

INSERT INTO access_entitlements(id, event_id, invitation_id)
SELECT gen_random_uuid(), i.event_id, i.id
FROM invitations i
WHERE i.event_id IS NOT NULL
ON CONFLICT (invitation_id) DO NOTHING;

CREATE INDEX idx_check_ins_access_context ON check_ins(event_id, session_id, gate_id, created_at);
