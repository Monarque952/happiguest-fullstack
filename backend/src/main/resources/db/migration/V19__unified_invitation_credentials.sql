-- EventOS V2 P3-01: one canonical credential for RSVP and future admission.
-- Existing V1 QR values and guest links remain untouched.
ALTER TABLE invitation_access_tokens
    ADD COLUMN token_kind VARCHAR(20) NOT NULL DEFAULT 'LEGACY'
        CHECK (token_kind IN ('LEGACY', 'UQR'));

DROP INDEX idx_invitation_access_active;
CREATE UNIQUE INDEX idx_invitation_access_active_kind
    ON invitation_access_tokens(invitation_id, token_kind)
    WHERE revoked_at IS NULL;

CREATE TABLE unified_invitation_credentials (
    credential_id UUID PRIMARY KEY,
    invitation_id UUID NOT NULL REFERENCES invitations(id) ON DELETE CASCADE,
    access_id UUID NOT NULL UNIQUE REFERENCES invitation_access_tokens(access_id) ON DELETE CASCADE,
    token_hash CHAR(64) NOT NULL UNIQUE,
    token_ciphertext TEXT NOT NULL,
    credential_version INTEGER NOT NULL DEFAULT 1 CHECK (credential_version >= 1),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    rotated_at TIMESTAMPTZ,
    revoked_at TIMESTAMPTZ,
    CONSTRAINT unified_credential_access_kind CHECK (token_hash <> ''),
    CONSTRAINT unified_credential_one_active_per_invitation UNIQUE (invitation_id, credential_version)
);

CREATE UNIQUE INDEX idx_unified_credential_active
    ON unified_invitation_credentials(invitation_id)
    WHERE revoked_at IS NULL;

CREATE INDEX idx_unified_credential_token_hash
    ON unified_invitation_credentials(token_hash);
