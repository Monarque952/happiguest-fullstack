# Organizer production promotion design

Date: 2026-09-30

## Objective

Provide a reproducible, reversible promotion path for the HappiGuest Organizer web client and backend. The path must make production configuration, image parity, secrets, backups, monitoring, cutover and rollback explicit, and must refuse to claim production readiness when an external operational dependency is missing.

## Scope and constraints

- The existing qualified preproduction stack remains untouched during preparation.
- No destructive database reset, destructive migration or invented event data.
- Secrets remain outside Git and are read from a root-owned `0600` environment file.
- Production images are immutable references (tag plus digest); a mutable `latest` tag is not accepted.
- PostgreSQL is never published on a public interface.
- Promotion is side-by-side first, then a short, reversible Nginx upstream cutover.
- A production-ready decision requires current evidence for every critical gate, including an independently reachable off-site backup and an independent secondary Internet uplink.

## Proposed architecture

### Release bundle

`deploy/compose.production.yml` defines the production API, Organizer frontend and PostgreSQL services. It consumes `PRODUCTION_API_IMAGE` and `PRODUCTION_ORGANIZER_IMAGE`, each required to be an immutable image reference, and exposes only loopback ports for the reverse proxy. The production database uses a distinct named volume and is never shared with preproduction.

`deploy/production.env.example` documents required variable names without values. The actual environment lives on the VPS outside the repository.

### Preflight and secrets

`deploy/scripts/production-preflight.sh` validates the environment file path, ownership, mode, required variables, minimum secret lengths, absence of known placeholder values, image references, free disk space and the existence of a recent checksum-verified backup. It never prints secret values.

### Promotion and rollback

`deploy/scripts/promote-production.sh` accepts a release bundle and explicit previous bundle, runs preflight, starts the candidate on isolated loopback ports, waits for API readiness and frontend HTTP success, runs the Organizer smoke as a mandatory gate, and only then applies the Nginx candidate configuration. It records the source commit, image digests and timestamps in a redacted evidence file.

`deploy/scripts/rollback-production.sh` restores the previous Nginx configuration and Compose bundle, then verifies `/health`, `/ready`, the public Organizer route and the mandatory Organizer smoke. Database rollback is not attempted automatically; schema changes must be backward-compatible or have a separately reviewed recovery plan.

### Backup and monitoring

Production backup and monitor systemd units reference the real production bundle and scripts, never a deleted historical path. The backup script creates a mode-`0600` PostgreSQL custom-format dump and checksum, then invokes a configured encrypted off-site copy command. The monitor checks the production API, frontend, database health and backup freshness, and exits non-zero on failure so systemd and the alerting path can observe it.

### External gates

The release cannot be marked production-ready until:

1. `OFFSITE_BACKUP_COMMAND` is configured to copy encrypted artifacts to an independently reachable location and a restore from that copy succeeds.
2. A second physical or provider-independent Internet uplink is present and tested during the operator drill.
3. Named production operators and final credentials are supplied and verified.

The preflight reports these as explicit failures instead of silently downgrading them to local-only or tunnel-based controls.

## Verification strategy

- Compose syntax and required-variable validation on every candidate bundle.
- Shell syntax checks for every deployment script.
- Disposable fixture tests for placeholder secrets, wrong permissions, mutable image tags and stale backups.
- Candidate deployment health/readiness and public smoke test.
- Fresh backup checksum plus isolated restore test.
- Rollback drill to the previous image/bundle.
- Evidence report containing exact commit, image digests, backup checksum, TLS expiry, health responses, rollback result and unresolved external gates.

## Non-go conditions

The system must remain `NO-GO production` if the production target is absent, a secret check fails, images are mutable or mismatched, monitoring is pointed at a historical path, the latest backup cannot be restored, the off-site copy is unavailable, or the secondary network has not been physically tested.
