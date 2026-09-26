ALTER TABLE event_tables ADD COLUMN event_id UUID REFERENCES events(id) ON DELETE RESTRICT;
ALTER TABLE invitations ADD COLUMN event_id UUID REFERENCES events(id) ON DELETE RESTRICT;
ALTER TABLE check_ins ADD COLUMN event_id UUID REFERENCES events(id) ON DELETE RESTRICT;
ALTER TABLE access_refusals ADD COLUMN event_id UUID REFERENCES events(id) ON DELETE RESTRICT;
ALTER TABLE audit_logs ADD COLUMN event_id UUID REFERENCES events(id) ON DELETE RESTRICT;

CREATE INDEX idx_event_tables_event ON event_tables(event_id);
CREATE INDEX idx_invitations_event ON invitations(event_id);
CREATE INDEX idx_check_ins_event ON check_ins(event_id);
CREATE INDEX idx_access_refusals_event ON access_refusals(event_id);
CREATE INDEX idx_audit_logs_event ON audit_logs(event_id);
