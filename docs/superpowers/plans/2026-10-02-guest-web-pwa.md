# Guest Web / PWA RSVP Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Deliver a production-ready, French-first Guest Web/PWA at `invite.happinesskolwezi.com` for secure invitation-scoped RSVP, while preserving the existing Android, operator Web, Organizer Web and backend behavior.

**Architecture:** Extend the existing Ktor/PostgreSQL API with an append-only public RSVP domain behind a separate `/api/v1/public` namespace. Use opaque, hash-only invitation access tokens, bearer proof on every public read/write after resolution, atomic RSVP persistence and explicit idempotency. Add a standalone Next.js client in `clients/web-guest`, with an in-memory token session and a mobile-first installable PWA. Keep Organizer authenticated and event-scoped for public settings, link lifecycle and RSVP summaries. Add deployment configuration for a separate invite host without sharing Organizer cookies, caches or routes.

**Tech Stack:** Kotlin 2.2 / Ktor 3.3 / PostgreSQL / Flyway / JUnit + Testcontainers; Next.js 16 / React 19 / TypeScript / Vitest / Testing Library; Docker Compose / Nginx / HTTPS smoke checks.

**Spec:** `docs/superpowers/specs/2026-10-02-guest-web-pwa-design.md`

## Global Constraints

- Work only on branch `monarque/guest-web-foundation`; never create or push a `codex` branch.
- Start from `origin/main` and preserve the user’s unrelated local changes in the main checkout.
- Do not alter the existing QR value, invitation operational workflow, JWT contract, Android APIs, Organizer authentication, operator routes or database migrations before V7.
- Guest authorization must never be inferred from an invitation UUID, event UUID, browser cookie or client-side state.
- Raw guest access tokens are memory-only in the browser and are never persisted, logged, sent to analytics, or included in API URLs.
- Public responses must exclude operational QR values, phone numbers, internal notes, audit metadata and unrelated invitations.
- Every mutation needs backend validation, an explicit `Idempotency-Key`, transaction safety and tests for replay/concurrency behavior.
- No RSVP write is advertised or accepted as offline-capable.
- The marketing site on `happinesskolwezi.com` is a separate follow-up and is not mixed into this implementation.

## Review Focus

- Confirm token hashing, lookup, revocation, rotation, rate limiting and accessId/token binding before UI work is considered safe.
- Confirm RSVP state transitions, selected guest IDs, capacity and deadline rules are enforced transactionally in PostgreSQL.
- Confirm Organizer can configure only events it can manage and can never read raw guest tokens.
- Confirm `invite.happinesskolwezi.com` is isolated from `guest.happinesskolwezi.com/organizer` at host, cookie, cache and service-worker level.
- Confirm existing backend, Organizer Web and Android test suites stay green after each contract change.
- Validate responsive and accessible UX at narrow mobile, tablet and desktop sizes, including all loading, invalid, revoked, expired, network and conflict states.

---

## Task 1: Establish a failing contract test for the public RSVP boundary

**Files:**
- Create `backend/src/test/kotlin/com/happiguest/backend/publicrsvp/PublicRsvpContractTest.kt`
- Update `backend/src/test/kotlin/com/happiguest/backend/platform/ApiContractSnapshotTest.kt` only if the existing snapshot mechanism requires the new public routes

- [ ] Inspect existing Ktor HTTP test fixtures and test database setup; reuse their authentication and migration helpers.
- [ ] Write tests first for resolve success, invalid token indistinguishable failure, accessId/token mismatch, missing bearer proof and missing `Idempotency-Key`.
- [ ] Write tests first for RSVP accept/decline, assigned-guest-only validation, deadline rejection, cancelled/blocked invitation rejection and idempotent replay.
- [ ] Run the focused test and confirm it fails for missing routes/contract before implementation.

**Verification:** `./gradlew :backend:test --tests '*PublicRsvpContractTest'`

**Commit:** `test: define public RSVP contract failures`

## Task 2: Add append-only persistence and token primitives

**Files:**
- Create `backend/src/main/resources/db/migration/V8__guest_rsvp_foundation.sql`
- Create `backend/src/main/kotlin/com/happiguest/backend/publicrsvp/PublicRsvpModels.kt`
- Create `backend/src/main/kotlin/com/happiguest/backend/publicrsvp/PublicRsvpRepository.kt`
- Create `backend/src/main/kotlin/com/happiguest/backend/publicrsvp/InvitationAccessToken.kt`
- Add focused tests under `backend/src/test/kotlin/com/happiguest/backend/publicrsvp/`

- [ ] Define normalized tables for `event_public_settings`, `invitation_access_tokens`, `invitation_rsvp` and required constraints/indexes, using UUIDs and UTC timestamps consistent with the current schema.
- [ ] Add event/invitation foreign keys and uniqueness constraints so one active access link and one current RSVP exist per invitation without mutating existing tables unnecessarily.
- [ ] Implement cryptographically random raw token generation and constant-time hash comparison/lookup; persist only a SHA-256 hash plus lifecycle metadata.
- [ ] Implement link create/rotate/revoke and safe guest projection queries that never select sensitive operational fields.
- [ ] Add migration, repository and token tests, including rotation invalidating the old token and cancellation/status filtering.
- [ ] Run Flyway and focused PostgreSQL tests.

**Verification:** `./gradlew :backend:test --tests '*FlywayPostgresTest' --tests '*PublicRsvp*'`

**Commit:** `feat: add guest RSVP persistence foundation`

## Task 3: Implement public API, RSVP transaction rules and idempotency

**Files:**
- Create `backend/src/main/kotlin/com/happiguest/backend/publicrsvp/PublicRsvpService.kt`
- Create `backend/src/main/kotlin/com/happiguest/backend/publicrsvp/PublicRsvpRoutes.kt`
- Create/update `backend/src/main/kotlin/com/happiguest/backend/common/Errors.kt` only for reusable, non-sensitive error codes
- Update `backend/src/main/kotlin/com/happiguest/backend/Application.kt`
- Update `backend/src/main/resources/openapi/happiguest.yaml`
- Extend `backend/src/test/kotlin/com/happiguest/backend/publicrsvp/PublicRsvpContractTest.kt`

- [ ] Implement `POST /api/v1/public/invitation-links/resolve` with rate limiting, safe projection and uniform invalid/revoked/cancelled/expired response behavior.
- [ ] Implement bearer-token verification bound to `accessId` for `GET /api/v1/public/invitations/{accessId}/rsvp` and `PUT /api/v1/public/invitations/{accessId}/rsvp`.
- [ ] Implement RSVP replacement in one database transaction with row locking, event status/deadline checks, assigned guest ID validation, capacity consistency and optimistic version handling.
- [ ] Implement explicit idempotency storage/replay keyed by token scope and request key; reject same key with a different payload.
- [ ] Write audit events without raw tokens or unnecessary preference values; make public errors French-safe and non-enumerating.
- [ ] Add CORS support only for the configured invite origin and required headers; keep existing allowed origins intact.
- [ ] Update OpenAPI with request/response schemas and security notes; do not expose raw token fields in authenticated invitation DTOs.
- [ ] Run focused public tests and the complete backend suite.

**Verification:** `./gradlew :backend:test` and `./gradlew :backend:ktlintCheck`

**Commit:** `feat: expose secure public RSVP API`

## Task 4: Add authenticated Organizer configuration, link lifecycle and RSVP summaries

**Files:**
- Create `backend/src/main/kotlin/com/happiguest/backend/publicrsvp/OrganizerPublicRsvpRoutes.kt`
- Extend `backend/src/main/kotlin/com/happiguest/backend/publicrsvp/PublicRsvpService.kt`
- Update `backend/src/main/kotlin/com/happiguest/backend/Application.kt`
- Update `clients/web-organizer/src/lib/api.ts`
- Update `clients/web-organizer/src/app/events/[eventId]/settings/page.tsx`
- Update `clients/web-organizer/src/app/events/[eventId]/invitations/page.tsx`
- Add matching Organizer component tests

- [ ] Add authenticated event-scoped routes for public settings read/update, link create/rotate/revoke, and RSVP summary.
- [ ] Reuse existing membership/permission checks and event context conventions; verify cross-event access is rejected.
- [ ] Return a raw guest URL only from the explicit create/rotate response; never include the raw token in lists, logs or later GETs.
- [ ] Add settings fields with conservative defaults: public title/details, venue, practical information, deadline and enabled preferences.
- [ ] Add clear Organizer UI for link lifecycle, deadline and RSVP totals; make copy-to-clipboard and link rotation explicit and confirmable.
- [ ] Add tests for permission denial, cross-event isolation, no-token-listing and RSVP summary updates.

**Verification:** `npm test --prefix clients/web-organizer`; `npm run typecheck --prefix clients/web-organizer`; `./gradlew :backend:test`

**Commit:** `feat: integrate guest RSVP controls in organizer`

## Task 5: Build the standalone Guest Web / PWA

**Files:**
- Create `clients/web-guest/package.json`, `package-lock.json`, `next.config.ts`, `tsconfig.json`, `eslint.config.mjs`, `postcss.config.mjs`, `Dockerfile`
- Create `clients/web-guest/src/app/layout.tsx`, `src/app/globals.css`, `src/app/i/[token]/page.tsx`
- Create `clients/web-guest/src/components/guest-rsvp-flow.tsx`
- Create `clients/web-guest/src/lib/api.ts`, `src/lib/session.ts`, `src/lib/validation.ts`
- Create `clients/web-guest/public/manifest.webmanifest`, `public/sw.js`, icons and install metadata
- Add Vitest/Testing Library tests under `clients/web-guest/src/**/*.test.ts(x)`

- [ ] Scaffold using the same supported Next.js/React/TypeScript conventions as `clients/web-organizer`, without sharing its auth/session code or cookies.
- [ ] Implement token extraction, immediate memory-only session, resolve loading, invalid/revoked/cancelled/expired states and network retry.
- [ ] Implement the French-first flow: event summary, attendance choice, assigned guest selection, preferences, review, confirmation and editable success state.
- [ ] Generate a fresh UUID request key per logical submit and preserve it across safe network retries; surface idempotent success without duplicate UI effects.
- [ ] Keep all writes online-only; service worker caches only static shell assets and never API responses or private data.
- [ ] Use semantic forms, visible focus, keyboard operation, labels, error summaries and responsive layout from 320px through desktop widths.
- [ ] Add tests for valid load, invalid token, submit success, retry, deadline/capacity conflict, accessibility-critical controls and no token persistence.

**Verification:** `npm test --prefix clients/web-guest`; `npm run typecheck --prefix clients/web-guest`; `npm run lint --prefix clients/web-guest`; `npm run build --prefix clients/web-guest`

**Commit:** `feat: add guest RSVP web PWA`

## Task 6: Integrate deployment without changing existing hosts

**Files:**
- Update `deploy/compose.production.yml`
- Update `deploy/compose.preprod.yml` if preproduction mirrors production services
- Create/update `deploy/nginx/happiguest-invite.https.conf`
- Update `deploy/production.env.example` and any documented preproduction environment sample
- Update `DEPLOYMENT.md` and add `clients/web-guest/README.md`
- Add shell smoke coverage under `deploy/scripts/` where existing conventions support it

- [ ] Add a separately named Guest Web service/container with a distinct public hostname and no Organizer cookie domain sharing.
- [ ] Add Nginx routing for `invite.happinesskolwezi.com`, including HTTPS, health checks, compression and safe cache headers for the PWA shell.
- [ ] Keep `guest.happinesskolwezi.com/organizer` and `guest-api.happinesskolwezi.com` routes unchanged; verify no broad host/path rewrite captures them.
- [ ] Document required DNS/TLS provisioning and environment values without putting credentials in the repository.
- [ ] Add preflight/smoke checks for invite HTTPS, guest shell, API health, manifest, service-worker scope and Organizer regression URLs.
- [ ] Run compose config validation and static deployment tests locally; do not execute production rollout without verified server configuration and smoke evidence.

**Verification:** `docker compose -f deploy/compose.production.yml config`; existing deployment test scripts; Guest Web production smoke script.

**Commit:** `chore: prepare guest web production deployment`

## Task 7: Full regression, review and integration readiness

**Files:**
- Update `CHANGELOG.md`
- Update `README.md` or product documentation with the new public surface
- Add or update a release checklist under `docs/superpowers/plans/` only if verification requires it

- [ ] Run backend migration, unit, HTTP, PostgreSQL and ktlint checks.
- [ ] Run Organizer Web tests, typecheck, lint and build.
- [ ] Run Guest Web tests, typecheck, lint and build.
- [ ] Run Android compile/tests or the repository’s documented mobile regression checks without changing Android code.
- [ ] Execute local end-to-end smoke: create/rotate link, resolve, RSVP, read/update RSVP, verify Organizer summary, revoke link and verify denial.
- [ ] Review `git diff --check`, secrets, host boundaries, service-worker scope and generated artifacts.
- [ ] Commit documentation/release notes separately from code if needed.
- [ ] Request code review before integration; do not claim production readiness until all verification output is recorded.

**Verification:** all commands above plus a clean branch status and reproducible build artifacts.

**Commit:** `docs: document guest RSVP release readiness`

## Definition of Done

- The public RSVP flow works on the configured invite host with no authenticated account.
- Only the intended invitation can be viewed or mutated from a valid link.
- Replay, concurrency, deadline, cancellation, revocation and cross-event cases are covered by automated tests.
- Organizer can configure public event details, generate/rotate/revoke links and see RSVP totals.
- The PWA is responsive and accessible, but never claims offline mutation support.
- Existing Android, operator Web, Organizer Web and API contracts remain green.
- Deployment configuration is isolated and documented; production is not declared ready solely because local builds pass.
