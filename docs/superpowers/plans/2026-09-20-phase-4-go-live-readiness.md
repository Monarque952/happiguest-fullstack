# HappiGuest Phase 4 Go-Live Readiness Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Qualify the existing HappiGuest release for event operations without adding business features, while closing infrastructure, database, release, backup, and operational gaps.

**Architecture:** Keep `main` untouched during implementation and use `chore/phase-4-go-live-readiness`. Separate Flyway migration credentials from the restricted runtime PostgreSQL role, preserve the existing preproduction database, and document every externally blocked gate rather than inventing evidence.

**Tech Stack:** Kotlin/Ktor, PostgreSQL 16, Flyway, Docker Compose, Android/Kotlin/Gradle, Bash, GitHub Actions.

**Spec:** User-provided Phase 4 Go-Live Readiness requirements in the current task.

## Global Constraints

- No new business functionality, QR generation, invented guest data, secrets in Git, destructive migration, or unrelated VPS downtime.
- Do not declare `PRODUCTION_READY` without fresh proof for every critical gate.
- Preserve `preprod-v1.0-rc1` as the last candidate until all critical gates are closed.
- Treat missing real dataset, operator identities, remote backup destination, secondary network, or second physical device as explicit blockers or limitations.

## Review Focus

- Runtime PostgreSQL credentials must be unable to create or drop schema objects.
- Backup scripts must not expose database passwords in host process arguments.
- Release APK must contain only the public HTTPS endpoint and no signing material.
- Operational documents must distinguish validated evidence from unavailable physical or external evidence.
- Existing VPS services and persistent volumes must remain healthy after cleanup and configuration changes.

### Execution Tasks

- [ ] Establish Git, VPS, disk, Docker, TLS, and service baseline.
- [ ] Implement and test migration/runtime database separation.
- [ ] Rotate preproduction secrets and validate old-session invalidation.
- [ ] Harden backup/restore and create an encrypted local offsite copy when no remote destination is available.
- [ ] Validate Android signing, exact device metadata, release tests, and logcat.
- [ ] Run API, role, concurrency, outage/recovery, and controlled-load checks using synthetic fixtures only.
- [ ] Create `DAY_OF_EVENT.md`, `PHASE_4_REPORT.md`, and update operational documentation.
- [ ] Re-run CI and decide whether a production tag is justified; otherwise retain `preprod-v1.0-rc1`.
