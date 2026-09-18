CREATE UNIQUE INDEX uq_access_refusals_agent_request
    ON access_refusals(agent_user_id, client_request_id)
    WHERE client_request_id IS NOT NULL;

CREATE INDEX idx_idempotency_expires
    ON idempotency_keys(expires_at);
