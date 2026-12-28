CREATE TABLE organization_feature_flags (
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    flag_key VARCHAR(80) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT FALSE,
    rollout_percent SMALLINT NOT NULL DEFAULT 0 CHECK (rollout_percent BETWEEN 0 AND 100),
    updated_by UUID REFERENCES users(id),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (organization_id, flag_key),
    CHECK (length(trim(flag_key)) > 0)
);

CREATE TABLE feature_flag_audit (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    flag_key VARCHAR(80) NOT NULL,
    enabled BOOLEAN NOT NULL,
    rollout_percent SMALLINT NOT NULL CHECK (rollout_percent BETWEEN 0 AND 100),
    actor_user_id UUID REFERENCES users(id),
    request_id VARCHAR(120),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_feature_flag_audit_org_created
    ON feature_flag_audit(organization_id, created_at DESC);
