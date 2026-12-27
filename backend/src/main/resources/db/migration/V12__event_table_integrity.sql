-- Stop on ambiguous historical data. Operators must resolve it before retrying.
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM event_tables WHERE event_id IS NOT NULL GROUP BY event_id, lower(btrim(name)) HAVING count(*) > 1) THEN
        RAISE EXCEPTION 'Duplicate normalized table names within an event';
    END IF;
    IF EXISTS (SELECT 1 FROM invitations i JOIN event_tables t ON t.id = i.table_id WHERE i.event_id IS DISTINCT FROM t.event_id) THEN
        RAISE EXCEPTION 'Invitation and table event mismatch';
    END IF;
END $$;

CREATE UNIQUE INDEX uq_event_tables_event_normalized_name ON event_tables(event_id, lower(btrim(name))) WHERE event_id IS NOT NULL;
CREATE UNIQUE INDEX uq_event_tables_legacy_normalized_name ON event_tables(lower(btrim(name))) WHERE event_id IS NULL;
ALTER TABLE event_tables DROP CONSTRAINT event_tables_name_key;
CREATE UNIQUE INDEX uq_event_tables_id_event ON event_tables(id, event_id);
ALTER TABLE invitations ADD CONSTRAINT fk_invitation_table_event FOREIGN KEY (table_id, event_id) REFERENCES event_tables(id, event_id) ON DELETE RESTRICT;

-- Composite foreign keys do not check rows containing NULL. Guard legacy links too.
CREATE FUNCTION check_invitation_table_event() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE table_event UUID;
BEGIN
    IF NEW.table_id IS NULL THEN RETURN NEW; END IF;
    SELECT event_id INTO table_event FROM event_tables WHERE id = NEW.table_id FOR SHARE;
    IF FOUND AND NEW.event_id IS DISTINCT FROM table_event THEN
        RAISE EXCEPTION 'Invitation and table event mismatch' USING ERRCODE = '23514';
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER invitation_table_event_guard BEFORE INSERT OR UPDATE OF table_id, event_id ON invitations
FOR EACH ROW EXECUTE FUNCTION check_invitation_table_event();

CREATE FUNCTION check_table_event_change() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF NEW.event_id IS DISTINCT FROM OLD.event_id AND EXISTS (
        SELECT 1 FROM invitations WHERE table_id = OLD.id AND event_id IS DISTINCT FROM NEW.event_id
    ) THEN
        RAISE EXCEPTION 'Table has invitations in another event' USING ERRCODE = '23514';
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER table_event_guard BEFORE UPDATE OF event_id ON event_tables
FOR EACH ROW EXECUTE FUNCTION check_table_event_change();
