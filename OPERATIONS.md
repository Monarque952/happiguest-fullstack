# HappiGuest preproduction operations

## Daily checks

```bash
cd /srv/happiguest
./source/deploy/scripts/healthcheck.sh
docker compose --env-file .env -f compose.preprod.yml ps
```

The expected API state is `healthy`, `/health` returns HTTP 200, and `/ready` returns HTTP 200 only when PostgreSQL is reachable. PostgreSQL must not appear with a published host port.

## Phase 4 checks

```bash
df -h /
docker compose --env-file .env -f compose.preprod.yml ps
docker exec happiguest-postgres-1 psql -X -U "$POSTGRES_USER" -d "$POSTGRES_DB" -c "select rolname, rolsuper, rolcreatedb, rolcreaterole from pg_roles where rolname like 'happiguest%';"
```

The API must use `RUNTIME_DATABASE_USER`; Flyway must use `MIGRATION_DATABASE_USER`. A runtime `DROP TABLE` attempt must be rejected. PostgreSQL remains private to the Compose network and the API remains bound to `127.0.0.1:3501`.

## Backups and restore verification

The backup script writes custom-format PostgreSQL dumps and SHA-256 sidecars to `/srv/happiguest/backups`, retaining 14 days. Run it daily from a root-owned systemd timer or an equivalent controlled scheduler. At least one recent dump must be tested with `restore-test.sh`; a checksum alone is not a restore proof.

If no offsite destination is configured, document the backup as local-only and treat offsite retention as a Phase 4 gate. Do not copy `.env` or raw database credentials into the offsite location.

## Controlled restart and rollback

Use `restart-test.sh` for a bounded API restart and confirm `/ready` before continuing. For an image rollback, pin the previous image tag/digest in the Compose file, run `docker compose up -d api`, then verify both health endpoints and the Android login flow.

Never stop or recreate the existing `/opt/happiguest/staging` or `/opt/happiguest/production` services as part of this runbook. Do not use `docker system prune`, `docker volume prune`, `rm -rf`, `ufw reset`, or `iptables -F`.

## Organizer production promotion controls

The production promotion artifacts are under `deploy/` and are separate from the preproduction stack. Install them only on an approved production target after the external gates in `docs/superpowers/reports/2026-09-30-organizer-production-promotion.md` are closed.

The required sequence is:

1. Place the final env file at `/opt/happiguest/production/.env` with root ownership and mode `0600`; never copy it into Git.
2. Run `deploy/scripts/production-preflight.sh` and require a fresh checksum-verified backup plus a configured off-site copy command.
3. Run `deploy/scripts/promote-production.sh` with the candidate Compose and Nginx files. It must pass API readiness, Organizer routing and the optional authenticated smoke before changing the route.
4. Install and enable the production backup and monitor timers, then capture their successful service output.
5. Keep the previous Compose/Nginx bundle until the public rollback drill passes. Rollback never downgrades PostgreSQL automatically.

## Incident runbook

API down:

```bash
cd /srv/happiguest
docker compose --env-file .env -f compose.preprod.yml ps api postgres
docker compose --env-file .env -f compose.preprod.yml logs --tail=200 api
docker compose --env-file .env -f compose.preprod.yml up -d api
curl --fail --silent --show-error https://happiguest.happinesskolwezi.com/health
curl --fail --silent --show-error https://happiguest.happinesskolwezi.com/ready
```

PostgreSQL down:

```bash
cd /srv/happiguest
./source/deploy/scripts/backup-postgres.sh
docker compose --env-file .env -f compose.preprod.yml logs --tail=200 postgres
docker compose --env-file .env -f compose.preprod.yml up -d postgres
```

Disk above 90%: stop new imports, record `df -h`, `docker system df`, and `journalctl --disk-usage`; remove only identified unused build cache or old images. Never remove a volume without identifying its owner and validating a backup.

Agent blocked: use a known operator account and device, re-login, and verify `/ready`; do not enable an offline mode. HappiGuest has no coherent global offline mode for multiple devices.

Phone lost: disable the corresponding user account from an ADMIN session and revoke its refresh tokens through the controlled account procedure.

## User administration

From an ADMIN session in the Android profile, open `Utilisateurs`. Create only known operators with a unique username, display name, role, and strong initial password. Issue the password out-of-band, never record it in Git or the event report, and disable the account immediately when access is no longer required. Password reset revokes the user's active refresh tokens.

Internet unavailable: move to the validated secondary connection if one exists. A local-only fallback is not supported.

## Incident evidence

Capture `docker compose ps`, bounded `docker compose logs --tail=200 api postgres`, `df -h`, the public URL status, and the exact source/image version. Redact tokens, passwords, QR payloads, and database connection strings before sharing logs.
