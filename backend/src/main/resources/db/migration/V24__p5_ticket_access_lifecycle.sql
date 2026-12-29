-- P5-02/P5-03: ticket credentials and controlled transfer. No server-side artifact is generated.
ALTER TABLE ticket_categories
    ADD COLUMN transfer_policy VARCHAR(24) NOT NULL DEFAULT 'NON_TRANSFERABLE'
        CHECK (transfer_policy IN ('NON_TRANSFERABLE', 'ALLOWED'));

ALTER TABLE event_tickets
    ADD COLUMN holder_name VARCHAR(160),
    ADD COLUMN holder_email VARCHAR(320),
    ADD COLUMN transfer_count INTEGER NOT NULL DEFAULT 0 CHECK (transfer_count >= 0);

CREATE TABLE ticket_access_tokens (
    id UUID PRIMARY KEY,
    ticket_id UUID NOT NULL UNIQUE REFERENCES event_tickets(id) ON DELETE CASCADE,
    token_hash CHAR(64) NOT NULL UNIQUE,
    token_kind VARCHAR(20) NOT NULL DEFAULT 'UQR' CHECK (token_kind = 'UQR'),
    issued_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    revoked_at TIMESTAMPTZ
);

CREATE TABLE ticket_check_ins (
    id UUID PRIMARY KEY,
    ticket_id UUID NOT NULL REFERENCES event_tickets(id) ON DELETE RESTRICT,
    event_id UUID NOT NULL REFERENCES events(id) ON DELETE RESTRICT,
    agent_user_id UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    session_id UUID REFERENCES event_sessions(id) ON DELETE RESTRICT,
    gate_id UUID REFERENCES access_gates(id) ON DELETE RESTRICT,
    device_id VARCHAR(160),
    client_request_id VARCHAR(160),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reversed_at TIMESTAMPTZ,
    reverse_reason VARCHAR(500),
    UNIQUE (agent_user_id, client_request_id)
);
CREATE INDEX idx_ticket_check_ins_event_created ON ticket_check_ins(event_id, created_at DESC, id);
