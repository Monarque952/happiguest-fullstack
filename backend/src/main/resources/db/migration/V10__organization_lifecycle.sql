ALTER TABLE organizations
    ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    ADD COLUMN archived_at TIMESTAMPTZ;

ALTER TABLE organizations
    ADD CONSTRAINT organizations_status_check CHECK (status IN ('ACTIVE', 'ARCHIVED')),
    ADD CONSTRAINT organizations_archive_state_check CHECK (
        (status = 'ARCHIVED' AND archived_at IS NOT NULL)
        OR (status = 'ACTIVE' AND archived_at IS NULL)
    );

CREATE INDEX idx_organizations_status ON organizations(status);
