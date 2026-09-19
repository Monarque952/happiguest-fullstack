# HappiGuest Phase 3 Preproduction Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Transform the `fullstack-v1.2-final` baseline into a reproducible, isolated preproduction deployment on the existing VPS, with HTTPS, persistent PostgreSQL, tested backups, a signed Android release, and evidence-backed Pixel 6 validation.

**Architecture:** Keep the existing VPS reverse proxy and services intact. Run HappiGuest in `/srv/happiguest` with a private Docker network, PostgreSQL and RustFS-backed application storage, backend/admin endpoints bound to loopback, and the existing proxy forwarding only the chosen HTTPS hostname. Android release builds receive the production HTTPS URL through `HAPPIGUEST_API_BASE_URL`; debug keeps its local cleartext configuration.

**Tech Stack:** Kotlin 2.2 / Ktor 3.3 / Flyway / PostgreSQL 16 / Docker Compose / existing Nginx or Caddy / Android Compose / Gradle / Pixel 6 ADB.

**Spec:** `C:\Users\Ameno MonarQue\.codex\attachments\0468c54c-554c-4691-bacf-462e859fbd84\pasted-text.txt`

## Global Constraints

- Deploy from tag `fullstack-v1.2-final` at commit `767bd4ee202e425cf459f22819738add36eba5c4`.
- Work only on branch `chore/phase-3-preproduction`; never commit directly to `main`.
- Preserve all existing VPS containers, volumes, ports, DNS records, certificates, and services unless an audited conflict requires a reversible change.
- Do not run `docker system prune`, `docker volume prune`, `rm -rf`, `ufw reset`, `iptables -F`, a blind firewall policy, or an unreviewed equivalent.
- Keep PostgreSQL and the Ktor backend off public interfaces; preserve other applications' public ports.
- Keep production secrets outside Git, reports, logs, command arguments, and documentation.
- Do not import real guest data or use demo credentials as production credentials.
- Do not call Phase 3 production-ready; it is an infrastructure-ready release candidate before Phase 4.

## Review Focus

- A 100% root filesystem can make deployment and backups fail; every cleanup target must be classified before removal and post-cleanup disk headroom must be measured.
- Existing services already occupy ports and Docker networks; HappiGuest must not collide with or silently replace them.
- Release Android must reject empty, HTTP, localhost, and cleartext production endpoints; the signed artifact must be verified independently.
- A check-in/refusal retry must preserve the same idempotency key across process recreation only when the user intent is unchanged.
- A backup is not accepted until a real restore into an isolated temporary database proves schema, tables, and migrations without modifying the primary database.

### Task 1: Establish source, workspace, and VPS baseline

**Files:**
- Create: `docs/superpowers/plans/2026-09-19-phase-3-preproduction.md`
- Read: `backend/docker-compose.yml`, `backend/Dockerfile`, `backend/.env.example`, `app/build.gradle.kts`, `.github/workflows/android-ci.yml`, `.github/workflows/backend-ci.yml`
- Remote read: `/etc/nginx`, `/etc/caddy`, `/etc/traefik`, `/opt/happiguest`, `/srv`, `/var/lib/docker`, firewall and systemd state

**Interfaces:**
- Consumes: GitHub repository `https://github.com/jupi-z/happiguest-fullstack.git` and tag `fullstack-v1.2-final`.
- Produces: verified branch, baseline commit record, inventory of existing services, ports, containers, volumes, proxy, firewall, certificates, disk and backup destinations.

- [ ] Confirm `git status --short`, remote, fetched refs, `main`, the baseline tag and its commit.
- [ ] Preserve the unrelated dirty checkout at `Documents/ChatGPT/HappiGuest`; use the clean `HappiGuest-Phase3` clone.
- [ ] Run non-destructive VPS inventory with `ssh monarque-vps`; use `ssh monarque-vps-root` only for Docker/system inspection.
- [ ] Record active services and port ownership before selecting HappiGuest host ports.
- [ ] Resolve the root filesystem saturation by classifying only unused build artifacts or exported archives; do not delete active volumes or containers.
- [ ] Re-run `df -h`, `docker system df`, and the port inventory after any approved cleanup.

### Task 2: Persist Android ambiguous mutation intents

**Files:**
- Modify: `app/src/main/java/com/happiguest/feature/scanner/ScannerViewModel.kt`
- Modify: `app/src/main/java/com/happiguest/core/di/AppViewModelFactory.kt`
- Modify: `gradle/libs.versions.toml`
- Modify: `app/build.gradle.kts`
- Test: `app/src/test/java/com/happiguest/feature/scanner/ScannerViewModelTest.kt`

**Interfaces:**
- Consumes: existing `PendingIntent(subject, value, key)` behavior and `CheckInRepository` idempotency parameters.
- Produces: a `ScannerViewModel` backed by `SavedStateHandle` for the pending check-in/refusal intent, with immediate deletion after a definitive result or explicit reset.

- [ ] Add the lifecycle saved-state dependency using the existing lifecycle version family.
- [ ] Extend the factory's `CreationExtras` path with `createSavedStateHandle(extras)` while preserving the existing test factory path.
- [ ] Store only non-sensitive intent data: operation kind, subject, value, and generated idempotency key; never store QR payloads or tokens beyond the existing intent requirement.
- [ ] Restore pending intents when a new `ScannerViewModel` is created after process recreation and reuse their key only for the same subject/value.
- [ ] Clear the corresponding saved state after successful admission/refusal, changed intent, session change, or `resetForNextScan`.
- [ ] Add deterministic tests for restore/reuse, changed count, changed refusal reason, success cleanup, and reset cleanup.
- [ ] Run the focused scanner tests before broader Android validation.

### Task 3: Add production Docker and operations artifacts

**Files:**
- Create: `backend/docker-compose.prod.yml`
- Create: `backend/.env.production.example`
- Create: `ops/nginx/happiguest.conf.example`
- Create: `scripts/deploy.sh`
- Create: `scripts/backup-postgres.sh`
- Create: `scripts/restore-postgres.sh`
- Modify: `.gitignore`

**Interfaces:**
- Consumes: existing backend Dockerfile, health/readiness endpoints, Flyway migrations, and existing VPS proxy.
- Produces: an idempotent production stack with private networking, persistent PostgreSQL/RustFS volumes, bounded Docker logs, healthchecks, `unless-stopped` policies, loopback-only host bindings, and no hardcoded secrets.

- [ ] Make the production Compose file read `/srv/happiguest/config/.env.production` and fail when required secrets are absent.
- [ ] Use a dedicated database user/database, UTC settings, a private `happiguest` network, and no public PostgreSQL binding.
- [ ] Bind only loopback host ports for backend/admin/storage endpoints selected after the VPS audit.
- [ ] Set Docker JSON logging limits (`max-size: 10m`, `max-file: 5`) for application services.
- [ ] Define healthchecks for PostgreSQL, backend `/ready`, and admin where supported; keep migration/storage init one-shot services separate from long-running services.
- [ ] Make backup use `PGPASSWORD` from a protected environment file or Docker secret mechanism rather than a process argument.
- [ ] Make restore require an explicit temporary database name and refuse the primary database name.
- [ ] Add ignore rules for production env files, keystores, APKs, and generated backups.

### Task 4: Configure DNS, reverse proxy, TLS, and security boundaries

**Files:**
- Modify: `ops/nginx/happiguest.conf.example` or the existing proxy configuration only after inspection
- Remote: `/etc/nginx`, `/etc/caddy`, `/etc/letsencrypt`, `/etc/ssh`, firewall/fail2ban configuration

**Interfaces:**
- Consumes: the audited proxy, the VPS public IPv4, and the selected free Hostinger DNS name.
- Produces: one non-conflicting hostname, HTTP-to-HTTPS redirect, valid certificate chain, modern TLS, bounded proxy timeouts/body size, and no public database/backend port.

- [ ] Inspect Hostinger DNS in the already-authenticated Chrome session and inventory existing subdomains before changing anything.
- [ ] Use `happiguest.happinesskolwezi.com` only if free or already assigned to HappiGuest; otherwise select a documented free coherent subdomain.
- [ ] Create only the required A record to the audited VPS IPv4; do not create an AAAA record unless IPv6 is verified end to end.
- [ ] Reuse the existing reverse proxy and certificate mechanism; do not install a second proxy.
- [ ] Validate proxy configuration before reload, preserve SSH access, preserve unrelated ports, and verify firewall state before/after.
- [ ] Obtain/validate TLS, then verify HTTP redirect, certificate chain, hostname, `/health`, and `/ready` externally.

### Task 5: Deploy isolated preproduction data and secrets

**Files:**
- Remote create: `/srv/happiguest/app`, `/srv/happiguest/config`, `/srv/happiguest/backups`, `/srv/happiguest/scripts`
- Remote create: `/srv/happiguest/config/.env.production`
- Remote create: private admin credential file with mode `600`

**Interfaces:**
- Consumes: production Compose artifacts and selected HTTPS hostname.
- Produces: running backend/PostgreSQL/RustFS/admin stack with generated CSPRNG secrets, a real initial ADMIN credential stored outside Git, and synthetic PREPROD records only.

- [ ] Generate database, JWT, QR, session, and storage secrets with `openssl rand` on the VPS without printing values.
- [ ] Set ownership/modes so only the deployment owner/root can read production configuration.
- [ ] Start migrations on a fresh dedicated database and prove Flyway completes.
- [ ] Use a non-demo ADMIN username and a strong temporary password saved only to the protected credential file.
- [ ] Disable bootstrap variables after initial account creation when the backend/database state allows it.
- [ ] Create only synthetic records named `PREPROD - ...`; never import WL26 or real guest data.
- [ ] Verify containers, networks, volumes, restart policies, healthchecks, and direct port exposure.

### Task 6: Configure, sign, and build the Android release

**Files:**
- Modify: `app/build.gradle.kts`
- Modify: `gradle/libs.versions.toml` if saved-state dependency is needed here
- Modify: `.github/workflows/android-ci.yml` only for safe validation coverage
- Create outside Git: private release keystore and local signing configuration

**Interfaces:**
- Consumes: the final HTTPS hostname and the Android BuildConfig property already present.
- Produces: a versioned, signed release APK with production HTTPS base URL, no localhost, and no cleartext production configuration.

- [ ] Inspect local signing locations before generating anything; reuse an existing real HappiGuest release key if present.
- [ ] If absent, generate one outside the repository with `keytool`, restrictive permissions, and a documented secure backup location.
- [ ] Make release configuration require an HTTPS non-localhost `HAPPIGUEST_API_BASE_URL` and keep debug localhost behavior unchanged.
- [ ] Choose a release candidate version based on the existing policy, incrementing `versionCode` only once and documenting the exact pair.
- [ ] Run `./gradlew clean test`, `./gradlew lintRelease`, and `./gradlew assembleRelease` with signing values supplied by environment/local secrets.
- [ ] Verify the APK with `apksigner verify --verbose`, inspect package/version/signature, and confirm no secret or keystore enters Git.

### Task 7: Validate backend, database, backup, restore, and controlled restarts

**Files:**
- Modify: `DEPLOYMENT.md`
- Modify: `OPERATIONS.md`
- Test: backend unit/integration suites and remote smoke scripts

**Interfaces:**
- Consumes: deployed stack and backup/restore scripts.
- Produces: evidence for health/readiness, migration success, persistence, backup schedule, isolated restore, log bounds, and recovery after backend/PostgreSQL restarts.

- [ ] Run backend tests, ktlint, build, Docker build and Compose healthchecks.
- [ ] Create the first compressed PostgreSQL backup with a checksum and verify it is under the retention policy.
- [ ] Restore into a temporary isolated database, check schema/tables/Flyway history, then remove only the temporary database.
- [ ] Install a daily backup timer/cron with retention of at least 7 days, bounded logging, and disk-space guardrails.
- [ ] Check for existing offsite storage; if none exists, document local backup only as a Phase 4 gate.
- [ ] Restart only the HappiGuest backend container and verify data/session/API behavior.
- [ ] Restart only the HappiGuest PostgreSQL container, observe temporary readiness failure, and verify recovery without data loss.
- [ ] Verify existing services remain healthy and no unrelated container restarts occurred.

### Task 8: Validate Android release on the Pixel 6 over real Internet

**Files:**
- Modify: `PHASE_3_PIXEL6_VALIDATION.md`
- Create: `docs/phase-3-evidence.md`

**Interfaces:**
- Consumes: signed APK, real HTTPS endpoint, synthetic preproduction accounts/data, and connected Pixel 6.
- Produces: explicit PASS/FAIL/BLOCKED evidence for installation, network, session, scanner, business transitions, outage recovery, process recreation, and logout.

- [ ] Run `adb devices -l` and select only the Pixel 6; do not use `adb reverse`.
- [ ] Install the release APK and verify package/version/signature on device.
- [ ] Execute login/session restore, dashboard, table, SINGLE, COUPLE capacity 3, GROUP, QR resolve, camera scan, partial, USED, AlreadyUsed, block/unblock, cancel, reverse, unknown QR, refusal, audit/history/statistics, and logout scenarios.
- [ ] Stop the backend briefly, verify the app reports server unavailable, restart it, and verify recovery.
- [ ] Recreate/kill the relevant process during an ambiguous mutation and verify the same idempotency key yields at most one backend mutation.
- [ ] Capture only non-sensitive evidence; redact tokens, passwords, QR payloads and authorization headers.

### Task 9: CI, GitHub protection, review, merge, and release tag

**Files:**
- Modify: `.github/workflows/android-ci.yml` and `.github/workflows/backend-ci.yml` only if required for Phase 3 validation
- Create: pull request `chore/phase-3-preproduction` -> `main`

**Interfaces:**
- Consumes: committed Phase 3 artifacts and validation evidence.
- Produces: green CI, verified branch protection status, merged main SHA, and tag `preprod-v1.0-rc1` only after all achievable checks pass.

- [ ] Run local secret scans over the diff and repository patterns without printing secret values.
- [ ] Push the branch and create the requested PR with the exact Phase 3 scope.
- [ ] Attempt main protection through GitHub and record the actual API/UI result; never claim protection from intent alone.
- [ ] Wait for Android and backend CI, record run IDs/URLs, and fix failures before merge.
- [ ] Merge only when automated and feasible manual gates are green; record merge SHA.
- [ ] Create the single annotated tag `preprod-v1.0-rc1` on the validated `main` HEAD with message `HappiGuest production infrastructure release candidate validated on VPS and Pixel 6`.

### Task 10: Final verification and report

**Files:**
- Create/update: `DEPLOYMENT.md`
- Create/update: `OPERATIONS.md`
- Create/update: `docs/phase-3-evidence.md`

**Interfaces:**
- Consumes: all Git, VPS, DNS, TLS, Docker, PostgreSQL, Android, Pixel, CI, backup, and restore evidence.
- Produces: a report that separates PASS, FAIL, BLOCKED, and NOT_APPLICABLE, lists only real remaining Phase 4 limitations, and does not expose secrets.

- [ ] Re-run final branch/tag/status checks and record initial/final HEADs, commits, PR, merge SHA and tag.
- [ ] Re-run external DNS/TLS/health/readiness checks and confirm direct DB/backend ports are not public.
- [ ] Confirm secrets scan, key/keystore locations, backup schedule, restore command, restart/log commands and rollback procedure.
- [ ] Mark Pixel and connected Android tests with evidence-backed statuses; do not infer physical or network behavior from compilation alone.
- [ ] Report Phase 3 as a release candidate only; keep the Phase 4/Jour J boundary explicit.

