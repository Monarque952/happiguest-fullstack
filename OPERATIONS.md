# HappiGuest preproduction operations

## Daily checks

```bash
cd /srv/happiguest
./source/deploy/scripts/healthcheck.sh
docker compose --env-file .env -f compose.preprod.yml ps
```

The expected API state is `healthy`, `/health` returns HTTP 200, and `/ready` returns HTTP 200 only when PostgreSQL is reachable. PostgreSQL must not appear with a published host port.

## Backups and restore verification

The backup script writes custom-format PostgreSQL dumps and SHA-256 sidecars to `/srv/happiguest/backups`, retaining 14 days. Run it daily from a root-owned systemd timer or an equivalent controlled scheduler. At least one recent dump must be tested with `restore-test.sh`; a checksum alone is not a restore proof.

If no offsite destination is configured, document the backup as local-only and treat offsite retention as a Phase 4 gate. Do not copy `.env` or raw database credentials into the offsite location.

## Controlled restart and rollback

Use `restart-test.sh` for a bounded API restart and confirm `/ready` before continuing. For an image rollback, pin the previous image tag/digest in the Compose file, run `docker compose up -d api`, then verify both health endpoints and the Android login flow.

Never stop or recreate the existing `/opt/happiguest/staging` or `/opt/happiguest/production` services as part of this runbook. Do not use `docker system prune`, `docker volume prune`, `rm -rf`, `ufw reset`, or `iptables -F`.

## Incident evidence

Capture `docker compose ps`, bounded `docker compose logs --tail=200 api postgres`, `df -h`, the public URL status, and the exact source/image version. Redact tokens, passwords, QR payloads, and database connection strings before sharing logs.
