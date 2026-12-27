CREATE TABLE onboarding_challenges (
    id UUID PRIMARY KEY,
    purpose VARCHAR(20) NOT NULL CHECK (purpose IN ('SIGNUP', 'RESET')),
    email VARCHAR(254) NOT NULL,
    token_hash CHAR(64) NOT NULL UNIQUE,
    payload JSONB NOT NULL DEFAULT '{}',
    expires_at TIMESTAMPTZ NOT NULL,
    consumed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_onboarding_challenges_email ON onboarding_challenges(email, purpose, created_at);

CREATE TABLE organization_owners (
    organization_id UUID NOT NULL REFERENCES organizations(id),
    user_id UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (organization_id, user_id)
);

CREATE TABLE account_contacts (
    user_id UUID PRIMARY KEY REFERENCES users(id),
    email VARCHAR(254) NOT NULL UNIQUE,
    verified_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
