CREATE TABLE event_public_settings (
    event_id UUID PRIMARY KEY REFERENCES events(id) ON DELETE CASCADE,
    public_title VARCHAR(200),
    public_description TEXT,
    venue VARCHAR(240),
    practical_information TEXT,
    rsvp_deadline TIMESTAMPTZ,
    dietary_preferences_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    accessibility_preferences_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE invitation_access_tokens (
    access_id UUID PRIMARY KEY,
    invitation_id UUID NOT NULL REFERENCES invitations(id) ON DELETE CASCADE,
    token_hash CHAR(64) NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    revoked_at TIMESTAMPTZ,
    last_used_at TIMESTAMPTZ
);

CREATE UNIQUE INDEX idx_invitation_access_active
    ON invitation_access_tokens(invitation_id)
    WHERE revoked_at IS NULL;

CREATE INDEX idx_invitation_access_hash ON invitation_access_tokens(token_hash);

CREATE TABLE invitation_rsvp (
    invitation_id UUID PRIMARY KEY REFERENCES invitations(id) ON DELETE CASCADE,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'ACCEPTED', 'DECLINED')),
    confirmed_guest_ids JSONB NOT NULL DEFAULT '[]'::jsonb,
    preferences JSONB NOT NULL DEFAULT '{}'::jsonb,
    version INTEGER NOT NULL DEFAULT 0 CHECK (version >= 0),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE public_rsvp_idempotency_keys (
    access_id UUID NOT NULL REFERENCES invitation_access_tokens(access_id) ON DELETE CASCADE,
    idempotency_key VARCHAR(200) NOT NULL,
    request_hash CHAR(64) NOT NULL,
    response_status INTEGER NOT NULL,
    response_body JSONB NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (access_id, idempotency_key)
);
