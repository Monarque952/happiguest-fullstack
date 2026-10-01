# Organizer production promotion — current evidence report

Date: 2026-09-30  
Decision: **DEPLOYED WITH RISK ACCEPTED / NO-GO OPERATIONAL COMPLETION**

## Release controls now present

The repository now contains a production-specific promotion contract:

- `deploy/compose.production.yml`: separate PostgreSQL volume, digest-pinned API/Organizer/PostgreSQL images, loopback-only candidate ports and no public database port.
- `deploy/scripts/production-preflight.sh`: rejects insecure env files, missing/placeholder secrets, mutable images, stale or unverifiable backups and missing off-site command configuration without printing secret values.
- `deploy/scripts/backup-production.sh`: creates mode-`0600` custom PostgreSQL dumps, checksums them and propagates off-site copy failures.
- `deploy/scripts/promote-production.sh`: preflights, starts a candidate, checks API/Organizer health, runs the mandatory Organizer smoke and only then changes the Nginx route.
- `deploy/scripts/rollback-production.sh`: restores the previous route, reruns the Organizer smoke and never attempts a database downgrade.
- `deploy/scripts/production-monitor.sh`: checks API health/readiness, Organizer availability, running Compose services and backup checksum.
- systemd units/timers point to `/opt/happiguest/production/compose.production.yml` and the production scripts; they do not point to the deleted historical directory.

## Repository verification

- Production Compose render with a disposable env fixture: PASS.
- Invariants: all three images require `@sha256:<64 hex>`, API and Organizer bind only to loopback candidate ports, PostgreSQL has no published port: PASS.
- Preflight tests: missing env, insecure mode, mutable image, missing off-site command and valid fixture: PASS.
- Promotion tests: candidate failure preserves current route, successful promotion switches route, rollback restores previous route: PASS.
- Monitor tests: healthy and failed paths: PASS.
- Shell syntax and systemd path checks: PASS.

Relevant commits:

- `ef14388` — immutable production Compose bundle.
- `f895e81` — secret/image/backup preflight and production backup timer.
- `1d188bb` — controlled promotion, rollback and monitoring.
- `119b18b` — mandatory smoke gates and Nginx symlink-safe cutover.
- `b047248` — free-disk threshold in production preflight.

## Current VPS evidence

The live public route was rechecked during this qualification:

- `https://guest-api.happinesskolwezi.com/health`: HTTP 200, `{"status":"ok"}`.
- `https://guest-api.happinesskolwezi.com/ready`: HTTP 200, `{"status":"ready"}`.
- `https://guest.happinesskolwezi.com/organizer/login`: HTTP 200.
- HappiGuest certificate renewal dry-run for `guest.happinesskolwezi.com` and `guest-api.happinesskolwezi.com`: PASS after correcting the ACME webroot.
- Local preproduction backup service: successful dump creation and checksum verification.
- The VPS still retains the preproduction/public-qualified services, and now also runs the dedicated `/opt/happiguest/production` stack on loopback ports 3601/3602 with its own PostgreSQL volume.
- The production API, Organizer and PostgreSQL containers are healthy; the public Organizer/API routes were switched atomically only after local candidate checks and Nginx validation.
- The deployed release manifest records backend digest `sha256:5ff72814…`, Organizer digest `sha256:23b108d6…` and PostgreSQL digest `sha256:20edbde7…`, with `status=DEPLOYED_RISK_ACCEPTED`.
- Public anonymous smoke passes and endpoint health/readiness are healthy. The full production monitor is intentionally blocked because `/opt/happiguest/production/backups` is empty; production backup and monitor timers remain disabled. The deployment exception records that off-site backup and secondary network work were explicitly deferred.

## Gates that remain open

| Gate | Status | Evidence required before Go |
|---|---|---|
| Dedicated production target | DEPLOYED_RISK_ACCEPTED | Keep the stack healthy and complete the deferred backup/network gates before declaring operational Go |
| Production secrets/operators | PARTIALLY_STAGED | Secrets are generated in a root-only pending env; still require final operator inventory, access verification and session invalidation proof |
| Off-site backup | BLOCKED_EXTERNAL | Independent destination, encrypted automated copy and restore from that copy |
| Secondary network | BLOCKED_EXTERNAL | Independent physical/provider uplink and witnessed operator failover test |
| Monitoring | BLOCKED_BY_BACKUP_GATE | Endpoint health/readiness pass, but the full monitor correctly refuses to pass without a production backup checksum |
| Rollback | READY_FOR_DRILL | Previous Nginx route is preserved at `/opt/happiguest/production/evidence/pre-cutover.nginx`; execute and record a public rollback drill |
| Image parity | DEPLOYED_DIGEST_PINNED | Running containers match the recorded immutable digests; final release approval remains open |
| Certbot global timer | OPEN | HappiGuest renewal passes; unrelated expired `orient.zingatia-agence.com` still causes the global timer to report failure |

The application is publicly deployed, but the correct operational decision remains **NO-GO** until the external backup/network resources and remaining drills exist. This is a risk-accepted deployment, not a completed production-readiness sign-off.
