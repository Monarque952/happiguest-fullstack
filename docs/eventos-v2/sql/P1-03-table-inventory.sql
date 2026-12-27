-- Read-only aggregate inventory. Run on a test clone before a migration.
SELECT count(*) AS tables_total, count(*) FILTER (WHERE event_id IS NULL) AS legacy_tables FROM event_tables;
SELECT count(*) AS invitations_total, count(*) FILTER (WHERE event_id IS NULL) AS legacy_invitations FROM invitations;
SELECT count(*) AS duplicate_event_name_groups FROM (
    SELECT event_id, lower(btrim(name)) FROM event_tables WHERE event_id IS NOT NULL
    GROUP BY event_id, lower(btrim(name)) HAVING count(*) > 1
) duplicates;
SELECT count(*) AS duplicate_legacy_name_groups FROM (
    SELECT lower(btrim(name)) FROM event_tables WHERE event_id IS NULL
    GROUP BY lower(btrim(name)) HAVING count(*) > 1
) duplicates;
SELECT count(*) AS cross_event_assignments FROM invitations i JOIN event_tables t ON t.id = i.table_id
WHERE i.event_id IS DISTINCT FROM t.event_id;
