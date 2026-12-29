-- EventOS V2 P3: durable, idempotent invitation imports. No QR artifact is stored.
CREATE TABLE invitation_import_batches (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    actor_user_id UUID NOT NULL REFERENCES users(id),
    idempotency_key VARCHAR(200) NOT NULL,
    request_hash CHAR(64) NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('COMPLETED')),
    imported_count INTEGER NOT NULL DEFAULT 0 CHECK (imported_count >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (event_id, idempotency_key)
);

CREATE TABLE invitation_import_rows (
    batch_id UUID NOT NULL REFERENCES invitation_import_batches(id) ON DELETE CASCADE,
    row_number INTEGER NOT NULL CHECK (row_number >= 2),
    row_hash CHAR(64) NOT NULL,
    invitation_id UUID NOT NULL REFERENCES invitations(id) ON DELETE RESTRICT,
    PRIMARY KEY (batch_id, row_number),
    UNIQUE (batch_id, row_hash)
);

-- Dedupe keys are deliberately scoped to an event. They contain no raw QR/token.
CREATE TABLE invitation_dedupe_keys (
    event_id UUID NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    dedupe_key VARCHAR(700) NOT NULL,
    invitation_id UUID NOT NULL UNIQUE REFERENCES invitations(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (event_id, dedupe_key)
);

CREATE INDEX idx_invitation_import_batches_event ON invitation_import_batches(event_id, created_at DESC);
