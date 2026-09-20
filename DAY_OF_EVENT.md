# HappiGuest Day-of-Event Runbook

This runbook is for event operations. It contains no invitation data or credentials.

## T-24h

- Confirm the primary venue internet connection and validate a separate 4G/5G hotspot or other independent secondary connection.
- Confirm final operator accounts have been issued securely; never use demo passwords.
- On the VPS, run `df -h /`, `docker compose --env-file /srv/happiguest/.env -f /srv/happiguest/compose.preprod.yml ps`, and the public `/health` and `/ready` checks.
- Create and verify a backup: `BASE_DIR=/srv/happiguest /srv/happiguest/source/deploy/scripts/backup-postgres.sh`.
- Record the resulting dump checksum outside the VPS. Do not copy `.env`.
- Charge every phone, install the exact signed release APK, and test login with each known operator.

## T-2h

- Verify the primary connection and the independent backup connection separately.
- Verify API health, database readiness, disk below 80%, and the latest backup checksum.
- Confirm phone batteries, camera permission, screen brightness, and clock.
- Log in each operator and perform one controlled check against a pre-approved test fixture. Do not scan a real invitation during rehearsal.

## During the event

- Check `/ready` at the start of each operating hour and after any network change.
- Run the backup command once per hour. Keep only the short event retention set and verify each checksum.
- If a QR cannot be resolved, do not alter or regenerate it. Check exact case-sensitive value, network, and API readiness; escalate with the invitation owner.
- If the primary network fails, move to the independent hotspot. Do not promise offline admission or record admissions locally for later replay.
- If an admission result is ambiguous, keep the pending operation and retry with the same client intent; do not create a new QR or manually duplicate a check-in.

## After closing

- Stop admissions, run a final backup, verify its checksum, and copy the encrypted backup to the approved external destination.
- Record the final backup filename and checksum without including personal guest data.
- Do not edit invitations, users, or check-ins after the freeze without an audited change request.

## Emergency commands

```bash
cd /srv/happiguest
docker compose --env-file .env -f compose.preprod.yml ps
docker compose --env-file .env -f compose.preprod.yml logs --tail=200 api postgres
curl --fail --silent --show-error https://happiguest.happinesskolwezi.com/health
curl --fail --silent --show-error https://happiguest.happinesskolwezi.com/ready
df -h /
```
