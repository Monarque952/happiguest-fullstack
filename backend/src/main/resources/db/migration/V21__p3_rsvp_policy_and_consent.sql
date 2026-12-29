ALTER TABLE event_public_settings
    ADD COLUMN rsvp_policy VARCHAR(20) NOT NULL DEFAULT 'OPTIONAL'
        CHECK (rsvp_policy IN ('NOT_REQUIRED', 'OPTIONAL', 'REQUIRED')),
    ADD COLUMN consent_required BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN consent_version VARCHAR(40);

ALTER TABLE invitation_rsvp
    ADD COLUMN consent_given BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN consent_version VARCHAR(40),
    ADD COLUMN consent_given_at TIMESTAMPTZ;
