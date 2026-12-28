ALTER TABLE fairscale_billing_records
    ADD COLUMN billing_mode VARCHAR(30) NOT NULL DEFAULT 'SUBSCRIPTION',
    ADD COLUMN line_items JSONB NOT NULL DEFAULT '[]'::jsonb;

CREATE INDEX idx_fairscale_billing_records_mode
    ON fairscale_billing_records(organization_id, billing_mode, created_at DESC);
