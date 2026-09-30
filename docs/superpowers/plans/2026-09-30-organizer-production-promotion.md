# Organizer production promotion Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build and qualify a reproducible, side-by-side and reversible production promotion path for Organizer and its backend.

**Architecture:** Add a production-specific Compose bundle, a secret/image/backup preflight, controlled promotion and rollback scripts, and systemd units that reference the real bundle. Preserve the qualified preproduction stack and refuse a production-ready decision while off-site backup, secondary network, operator identity or another critical gate lacks current evidence.

**Tech Stack:** Docker Compose, PostgreSQL custom-format backups, Bash, systemd, Nginx, Node.js Organizer smoke, Ktor backend.

**Spec:** `docs/superpowers/specs/2026-09-30-organizer-production-promotion-design.md`

## Global Constraints

- Never expose PostgreSQL publicly.
- Never store production secrets or backup contents in Git.
- Never use mutable `latest` image references.
- Never reset production data or perform an unreviewed destructive migration.
- Preserve the existing preproduction stack and its persistent volume.
- Never declare production-ready without current evidence for every critical gate.

## Review Focus

- A missing or mode-insecure env file must fail before Compose starts; test in Task 2.
- A mutable tag or missing digest must fail image validation; test in Task 2.
- A stale or checksum-invalid backup must block promotion; test in Task 2.
- A candidate health failure must leave the current Nginx route untouched; test in Task 3.
- A rollback must restore the previous bundle without attempting a database downgrade; test in Task 3.

### Task 1: Production release bundle

**Files:**
- Create: `deploy/compose.production.yml`
- Create: `deploy/production.env.example`
- Modify: `DEPLOYMENT.md`
- Test: Compose config validation command and a disposable env fixture

**Interfaces:**
- Consumes: `PRODUCTION_API_IMAGE`, `PRODUCTION_ORGANIZER_IMAGE`, PostgreSQL/runtime/migration variables.
- Produces: a Compose bundle with loopback-only candidate ports, private PostgreSQL and healthchecks.

- [ ] Write the production Compose config and env contract with required values and no defaults for secrets.
- [ ] Validate the bundle using `docker compose --env-file <fixture> -f deploy/compose.production.yml config`.
- [ ] Verify the rendered config has no public database port and no mutable image reference.
- [ ] Document the separation from preproduction and the candidate port/cutover contract.
- [ ] Commit the release-bundle artifact.

### Task 2: Production preflight and backup contract

**Files:**
- Create: `deploy/scripts/production-preflight.sh`
- Create: `deploy/scripts/backup-production.sh`
- Create: `deploy/systemd/happiguest-production-backup.service`
- Create: `deploy/systemd/happiguest-production-backup.timer`
- Modify: `deploy/scripts/backup-postgres.sh`
- Test: shell syntax, fixture preflight failures, checksum and restore commands

**Interfaces:**
- Consumes: a production env file, Compose bundle, image references and `OFFSITE_BACKUP_COMMAND`.
- Produces: exit status `0` only when secrets, images, disk and backup freshness pass; a checksum-verified local dump and an independently copied encrypted artifact.

- [ ] Add tests/fixtures for missing variables, insecure mode, placeholders, mutable tags, stale backup and absent off-site destination.
- [ ] Implement the preflight without printing secret values.
- [ ] Implement production backup with strict shell options, `0600` artifacts, retention and explicit off-site command failure propagation.
- [ ] Validate systemd units point to the production bundle and existing scripts, not historical paths.
- [ ] Run a disposable restore from the generated dump and verify schema/data without touching the primary database.
- [ ] Commit the backup/preflight artifact.

### Task 3: Controlled promotion and rollback

**Files:**
- Create: `deploy/scripts/promote-production.sh`
- Create: `deploy/scripts/rollback-production.sh`
- Create: `deploy/systemd/happiguest-production-monitor.service`
- Create: `deploy/systemd/happiguest-production-monitor.timer`
- Modify: `clients/web-organizer/scripts/production-smoke.mjs`
- Test: candidate health failure, successful candidate smoke, rollback drill

**Interfaces:**
- Consumes: a release bundle, previous bundle, Nginx candidate/current configs and the Organizer smoke command.
- Produces: an evidence record and an atomic route switch only after candidate verification; rollback returns the previous route and image set.

- [ ] Write a failing fixture test proving a candidate failure does not alter the current upstream.
- [ ] Implement candidate startup and bounded health/readiness polling.
- [ ] Run the mandatory anonymous Organizer smoke and, when supplied, the authenticated extension without logging credentials or QR values.
- [ ] Implement atomic Nginx validation/reload and record old/new image digests.
- [ ] Implement rollback with no automatic database downgrade.
- [ ] Execute a controlled drill in an isolated VPS namespace or staging target, then record evidence.
- [ ] Commit promotion and rollback artifacts.

### Task 4: Secrets, monitoring and operator evidence

**Files:**
- Create: `docs/superpowers/reports/YYYY-MM-DD-organizer-production-promotion.md`
- Modify: `OPERATIONS.md`, `PHASE_4_REPORT.md`
- Test: secret scan, systemd unit validation, monitor success/failure exit paths

**Interfaces:**
- Consumes: outputs from Tasks 1–3 and external operator/network/backup evidence.
- Produces: a redacted, current Go/No-Go report with every gate classified as PASS, OPEN or BLOCKED_EXTERNAL.

- [ ] Add the final secret rotation/session invalidation evidence without recording secret values.
- [ ] Point monitoring at the actual production bundle and verify both healthy and failed checks.
- [ ] Record image parity, backup checksum/restore, TLS, disk, public smoke and rollback evidence.
- [ ] Record off-site restore and independent network drill evidence when available; otherwise keep explicit blockers.
- [ ] Declare `GO` only after every critical gate is PASS; otherwise retain `NO-GO production`.
- [ ] Commit the evidence report and run the complete verification suite.

## Execution order

Tasks 1–2 establish a safe release and backup contract. Task 3 depends on them and adds the reversible cutover. Task 4 is the final evidence and decision gate. External backup and secondary-network resources must be supplied before the final Task 4 decision can become production Go.
