# API-first Multi-tenant Foundation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add the first production-safe multi-organization, multi-event foundation to the existing HappiGuest API without changing the stable Android production client.

**Architecture:** Extend the existing Ktor backend as a modular monolith. Add organizations, events and event memberships as additive PostgreSQL modules, then make the authenticated event context available to authorization and existing invitation/check-in routes. Keep the current API contract compatible while introducing explicit event-scoped endpoints and migration guards.

**Tech Stack:** Kotlin 2.2.10, Ktor 3.3.1, PostgreSQL, Flyway, Exposed/JDBC, kotlinx.serialization, JUnit 5, Ktor `testApplication`, Testcontainers PostgreSQL, OpenAPI 3.0.3.

**Spec:** `docs/superpowers/specs/2026-09-26-happiguest-api-first-modular-platform-design.md`

## Global Constraints

- API-first: every new capability starts with a versioned, tested OpenAPI contract.
- Monolithe modulaire: one deployable backend initially, with strict domain boundaries.
- Multi-tenant: data belonging to one organization must never be readable or writable by another.
- Multi-events: multiple events may run simultaneously in the same organization.
- Event access: operational roles are carried by an active event membership.
- The API must run without any connected client.
- Existing Android production behavior must remain compatible until an explicit client migration.
- Migrations are append-only; never rewrite V1-V4.
- No microservices, new mobile client, or product domain beyond the foundation in this plan.

## Review Focus

- A valid user token without an active membership must receive `FORBIDDEN`, never fall back to global legacy access; test in `MembershipAuthorizationHttpTest`.
- A user belonging to Event A must not read or mutate Event B by changing a path or query UUID; test with two events and two memberships.
- An archived event must keep audit data but reject new operational commands; test archive and command rejection.
- Existing V1-V4 data must survive the additive migration and remain readable through the compatibility context; test Flyway upgrade from the current schema.
- A request with no selected event must fail with a stable validation/authorization error rather than silently choosing an arbitrary event; test all event-scoped commands.

---

### Task 1: Lock the API and module boundaries

**Files:**
- Create: `backend/src/main/kotlin/com/happiguest/backend/organizations/OrganizationModels.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/organizations/OrganizationService.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/events/EventModels.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/events/EventService.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/memberships/MembershipModels.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/memberships/MembershipService.kt`
- Modify: `backend/src/main/resources/openapi/happiguest.yaml`
- Test: `backend/src/test/kotlin/com/happiguest/backend/platform/PlatformContractTest.kt`

**Interfaces:**
- `OrganizationService.create(name: String, slug: String, actor: CurrentUser): Organization`
- `EventService.create(organizationId: UUID, input: CreateEventInput, actor: CurrentUser): Event`
- `MembershipService.requireActive(userId: UUID, eventId: UUID): EventMembership`
- `MembershipService.listForUser(userId: UUID): List<EventMembershipSummary>`

- [ ] **Step 1: Write contract tests** for organization/event/membership DTO serialization, event statuses (`DRAFT`, `ACTIVE`, `ARCHIVED`), membership statuses (`ACTIVE`, `EXPIRED`, `REVOKED`) and the no-event error envelope.
- [ ] **Step 2: Run the focused tests** with `cd backend; ./gradlew test --tests '*PlatformContractTest'`; expect failures because the contracts do not exist.
- [ ] **Step 3: Add the serializable models and service interfaces** in the specified packages; do not connect them to routes yet.
- [ ] **Step 4: Add the OpenAPI schemas and endpoint placeholders** for organization context, event list/create/archive, and current-user memberships. Document event scope and error codes.
- [ ] **Step 5: Run the focused tests** and verify all contract assertions pass.
- [ ] **Step 6: Commit** with `git commit -m "feat(api): define organization event and membership contracts"`.

### Task 2: Add the additive PostgreSQL foundation

**Files:**
- Create: `backend/src/main/resources/db/migration/V5__multi_tenant_foundation.sql`
- Create: `backend/src/test/kotlin/com/happiguest/backend/database/MultiTenantMigrationPostgresTest.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/database/DatabaseFactory.kt` only if repository table mappings require it.

**Interfaces:**
- Tables: `organizations`, `events`, `event_memberships`.
- `organizations.slug` is unique.
- `events.organization_id` is a foreign key and `(organization_id, name)` is unique.
- `event_memberships` has unique `(event_id, user_id)` and indexed `(user_id, status)`.
- No legacy column is removed in this task.

- [ ] **Step 1: Write PostgreSQL migration tests** for a clean database, current V4 upgrade, foreign keys, unique membership, valid status checks and event archive timestamps.
- [ ] **Step 2: Run `cd backend; ./gradlew test --tests '*MultiTenantMigrationPostgresTest'`** and verify the new assertions fail before the migration exists.
- [ ] **Step 3: Create V5 append-only** with UUID primary keys, UTC timestamps, tenant/event foreign keys, status checks and indexes. Preserve all existing V1-V4 tables and rows.
- [ ] **Step 4: Implement the migration test fixtures** so a V4 schema upgrades without data loss and a second Flyway run is a no-op.
- [ ] **Step 5: Run the focused PostgreSQL tests** and verify clean install and V4 upgrade both pass.
- [ ] **Step 6: Commit** with `git commit -m "feat(database): add organizations events and memberships"`.

### Task 3: Implement event context and server-side authorization

**Files:**
- Create: `backend/src/main/kotlin/com/happiguest/backend/common/EventContext.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/common/Authorization.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/common/CurrentUserService.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/memberships/MembershipRoutes.kt`
- Create: `backend/src/test/kotlin/com/happiguest/backend/platform/MembershipAuthorizationHttpTest.kt`

**Interfaces:**
- `data class EventContext(val eventId: UUID, val organizationId: UUID, val membership: EventMembership)`
- `suspend fun ApplicationCall.requireEventContext(eventId: UUID? = null): EventContext`
- `MembershipService.requirePermission(context: EventContext, permission: Permission)`
- Existing `CurrentUserService` remains the authority for active user and current database role; JWT role claims are metadata only.

- [ ] **Step 1: Write HTTP tests** for active membership, expired membership, revoked membership, wrong-organization event, missing event context, and role permission denial.
- [ ] **Step 2: Run the focused HTTP tests** and verify they fail with missing event context behavior.
- [ ] **Step 3: Implement `EventContext` resolution** from a validated path/query/header event UUID, then load the membership from PostgreSQL and reject missing/expired/revoked memberships.
- [ ] **Step 4: Refactor authorization calls** so event-scoped routes receive `EventContext` before invoking a domain service. Do not duplicate membership checks in individual route handlers.
- [ ] **Step 5: Add membership routes**: `GET /api/v1/me/events`, `GET /api/v1/events/{eventId}`, and ADMIN/OWNER-protected membership management endpoints as defined in OpenAPI.
- [ ] **Step 6: Run the HTTP tests** and verify status codes, tenant isolation and current-role behavior.
- [ ] **Step 7: Commit** with `git commit -m "feat(auth): enforce event-scoped memberships"`.

### Task 4: Add organization and event lifecycle services

**Files:**
- Create: `backend/src/main/kotlin/com/happiguest/backend/organizations/OrganizationRoutes.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/events/EventRoutes.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/Application.kt`
- Create: `backend/src/test/kotlin/com/happiguest/backend/platform/EventLifecycleHttpTest.kt`

**Interfaces:**
- `POST /api/v1/organizations` — platform admin only.
- `GET /api/v1/organizations/{organizationId}` — organization member or platform admin.
- `POST /api/v1/organizations/{organizationId}/events` — organization admin/owner.
- `GET /api/v1/organizations/{organizationId}/events` — scoped member.
- `POST /api/v1/events/{eventId}/archive` — event owner/organization admin.
- `POST /api/v1/events/{eventId}/restore` — organization admin, only while policy allows.

- [ ] **Step 1: Write HTTP tests** for creation, duplicate slug/name conflicts, cross-organization access, archive authorization, archive idempotence and archived-event command rejection.
- [ ] **Step 2: Run the focused tests** and verify failure before routes/services are wired.
- [ ] **Step 3: Implement transactional services** that create audit entries and enforce organization ownership through repositories, not client-provided role fields.
- [ ] **Step 4: Register routes** in `Application.kt` under `/api/v1` and keep error mapping in the existing StatusPages path.
- [ ] **Step 5: Extend OpenAPI** with request/response schemas, permissions, pagination and errors.
- [ ] **Step 6: Run `cd backend; ./gradlew test --tests '*EventLifecycleHttpTest'`** and verify pass.
- [ ] **Step 7: Commit** with `git commit -m "feat(events): add multi-event lifecycle"`.

### Task 5: Introduce compatibility context for existing operational data

**Files:**
- Create: `backend/src/main/kotlin/com/happiguest/backend/platform/LegacyEventBootstrap.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/config/AppConfig.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/Application.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/invitations/InvitationRoutes.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/tables/TableRoutes.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/checkins/CheckInRoutes.kt`
- Create: `backend/src/test/kotlin/com/happiguest/backend/platform/LegacyCompatibilityPostgresTest.kt`

**Interfaces:**
- Configuration: `LEGACY_EVENT_ID` is optional and only used during the controlled migration window.
- Existing client routes remain available but require a resolved event context after the compatibility event is established.
- No production rows are silently reassigned; an explicit migration command or verified bootstrap is required.

- [ ] **Step 1: Write tests** for an existing V4 dataset, an explicitly configured compatibility event, missing compatibility configuration, and cross-event invitation/check-in denial.
- [ ] **Step 2: Run focused tests** and verify the missing-context behavior is exposed before compatibility code is added.
- [ ] **Step 3: Implement a one-time, idempotent compatibility bootstrap** that creates or verifies the event and membership mapping without changing invitation QR values, guest IDs, check-in history or audit actors.
- [ ] **Step 4: Require context in existing operational routes** and return a documented migration error when no event can be resolved.
- [ ] **Step 5: Run PostgreSQL compatibility tests** from both clean and V4-upgrade fixtures.
- [ ] **Step 6: Commit** with `git commit -m "feat(compatibility): scope existing operations to an event"`.

### Task 6: Add API contract and isolation regression coverage

**Files:**
- Modify: `backend/src/main/resources/openapi/happiguest.yaml`
- Create: `backend/src/test/kotlin/com/happiguest/backend/platform/TenantIsolationHttpTest.kt`
- Create: `backend/src/test/kotlin/com/happiguest/backend/platform/ApiContractSnapshotTest.kt`
- Modify: `BACKEND_INTEGRATION.md`
- Modify: `backend/README.md`

- [ ] **Step 1: Add HTTP tests** proving Event A data cannot be read or modified through Event B identifiers, query parameters, or body fields.
- [ ] **Step 2: Add contract checks** for status codes, error envelopes, pagination and required `X-Request-ID` behavior.
- [ ] **Step 3: Update OpenAPI and integration documentation** so every new route declares authentication, event scope, permissions, idempotency and archived-event behavior.
- [ ] **Step 4: Run `cd backend; ./gradlew test`** and verify the full backend suite passes.
- [ ] **Step 5: Commit** with `git commit -m "test(api): prove tenant isolation and event contracts"`.

### Task 7: CI, review and safe delivery

**Files:**
- Modify: `.github/workflows/backend-ci.yml` only if the new tests need explicit PostgreSQL service configuration.
- Modify: `README.md` only if the public architecture summary needs the new foundation status.

- [ ] **Step 1: Run local backend validation**: `cd backend; ./gradlew clean test; ./gradlew ktlintCheck; ./gradlew build`.
- [ ] **Step 2: Run Android validation**: `./gradlew clean test lintDebug assembleDebug` from the repository root, when the local SDK/Gradle environment permits it.
- [ ] **Step 3: Run `git diff --check` and scan for secrets, destructive migrations and direct cross-module table access.
- [ ] **Step 4: Push the feature branch and open a PR to `main`; do not commit directly to `main`.
- [ ] **Step 5: Require Android CI and Backend CI to pass before merge. If branch protection is unavailable on the GitHub plan, document the manual gate and do not bypass failed checks.
- [ ] **Step 6: After merge, verify CI on the new `main` SHA and preserve the previous production tag unchanged.
- [ ] **Step 7: Commit any documentation-only follow-up separately with `docs(platform): document multi-tenant foundation`.

## Plan self-review

- Spec coverage: organization, event, membership, tenant isolation, event expiry/archive, API-first contracts, backend autonomy, modular boundaries, compatibility and scalability are covered by Tasks 1-7. Later domains such as vendors, RSVP, tasks, schedule and notifications deliberately remain later plans.
- Type consistency: `EventContext`, `OrganizationService`, `EventService` and `MembershipService` signatures are introduced in Task 1 and consumed in Tasks 3-5.
- Migration safety: no existing migration is edited; V5 is additive and tested from clean and V4 states.
- Review focus: all five high-risk inputs have named tests in Tasks 2-6.
- Scope: this plan delivers only the multi-tenant foundation and does not silently start the full wedding-planning product.

