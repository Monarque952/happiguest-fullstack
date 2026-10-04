# Centralized Authorization Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make backend authorization decisions consistent and explicit across the operational Web portals and Android client, while preventing archived events from appearing as operationally selectable.

**Architecture:** Keep the existing global roles and event memberships, but route event-scoped authorization through one backend policy service. Enrich the event-membership contract with event lifecycle state and stable denial codes, then update clients to select only usable events and render precise errors.

**Tech Stack:** Kotlin 2.2/Ktor/PostgreSQL/Flyway, JUnit 5/Testcontainers, Next.js/TypeScript/Vitest, Android Kotlin/Jetpack Compose tests.

**Spec:** `docs/superpowers/specs/2026-10-04-centralized-authorization-design.md`

## Global Constraints

- The public marketing site is out of scope and no file under `clients/web-marketing` may change.
- Existing role names and permissions remain backward-compatible.
- The backend remains the authority; clients must not grant access locally.
- Archived, revoked, or expired event contexts must never be usable for operational actions.
- No production data mutation is allowed for testing.
- Every production-code change must have a test that failed before the implementation.

## Review Focus

- An `ADMIN` selecting an archived event must receive `EVENT_NOT_OPERATIONAL`, not generic `FORBIDDEN`; owned by backend authorization tests.
- An active membership attached to an archived event must not appear in an operational selector; owned by event-contract and Web/Android selection tests.
- A revoked or expired membership must remain denied even when its historical role is `PLATFORM_ADMIN`; owned by membership authorization tests.
- A non-admin role with the wrong event permission must receive `EVENT_PERMISSION_DENIED`; owned by permission matrix tests.
- Existing clients must continue to parse legacy successful responses and unrelated error codes; owned by contract/client compatibility tests.

---

### Task 1: Characterize the current authorization contract

**Files:**
- Modify: `backend/src/main/kotlin/com/happiguest/backend/common/Errors.kt`
- Test: `backend/src/test/kotlin/com/happiguest/backend/platform/AuthorizationPolicyPostgresTest.kt`
- Test: `backend/src/test/kotlin/com/happiguest/backend/ApplicationHttpTest.kt`

**Interfaces:**
- Consumes: existing `ApiException`, `ErrorCode`, `CurrentUser`, event/membership fixtures.
- Produces: failing tests that pin the desired denial codes and current route behavior before implementation.

- [ ] **Step 1: Write failing policy tests** for active event access, archived event access, revoked membership, expired membership, wrong permission, and insufficient global role. Assert exact `ErrorCode` and HTTP status.
- [ ] **Step 2: Run the focused tests** with `backend/gradlew.bat test --tests '*AuthorizationPolicyPostgresTest'` and record the expected failures caused by missing codes/policy behavior.
- [ ] **Step 3: Add only the new enum values** required by the specification in `Errors.kt`; do not change route behavior yet.
- [ ] **Step 4: Re-run the focused tests** and confirm failures now identify missing policy routing rather than missing symbols.
- [ ] **Step 5: Commit** `test: characterize event authorization decisions`.

### Task 2: Implement the central backend authorization policy

**Files:**
- Create: `backend/src/main/kotlin/com/happiguest/backend/common/AuthorizationService.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/common/Authorization.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/common/EventContext.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/memberships/JdbcMembershipService.kt`
- Test: `backend/src/test/kotlin/com/happiguest/backend/platform/AuthorizationPolicyPostgresTest.kt`

**Interfaces:**
- Consumes: `DatabaseFactory`, `CurrentUser`, `Role`, `EventPermission`, `EventMembership`.
- Produces: `AuthorizationService.requireGlobalRole(...)`, `AuthorizationService.requireEventPermission(...)`, and a typed event context that distinguishes event lifecycle from membership lifecycle.

- [ ] **Step 1: Extend the failing tests** to assert the exact public methods and denial causes produced by the central service.
- [ ] **Step 2: Run the focused tests** and verify they fail because the service does not exist.
- [ ] **Step 3: Implement the minimal policy service**: validate active user/password state, global role, event existence/status, membership active/expiry, and event permission in that order; map each failure to its specified `ErrorCode`.
- [ ] **Step 4: Refactor `requireEventContext` and `resolveOperationalEventId`** to delegate event resolution to the central service while preserving the `X-Event-ID` contract and legacy fallback behavior.
- [ ] **Step 5: Consolidate role-to-permission sets** so routes no longer need independent role lists; preserve the existing role semantics.
- [ ] **Step 6: Run the focused policy tests** and confirm all policy cases pass.
- [ ] **Step 7: Commit** `feat: centralize event authorization policy`.

### Task 3: Migrate event-scoped backend routes

**Files:**
- Modify: `backend/src/main/kotlin/com/happiguest/backend/statistics/StatisticsRoutes.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/invitations/InvitationRoutes.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/tables/TableRoutes.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/checkins/CheckInRoutes.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/audit/AuditRoutes.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/memberships/MembershipRoutes.kt`
- Modify: relevant backend route tests under `backend/src/test/kotlin/com/happiguest/backend/`

**Interfaces:**
- Consumes: `AuthorizationService` from Task 2.
- Produces: route-level behavior with one authorization path and precise error codes.

- [ ] **Step 1: Add route contract tests** for statistics, invitations, tables, check-in, audit, and memberships using active, archived, revoked, expired, and insufficient-permission contexts.
- [ ] **Step 2: Run the route tests** and verify the duplicated checks produce the old generic behavior or fail to compile against the intended policy expectations.
- [ ] **Step 3: Replace route-local event checks** with central policy calls, keeping service-level business validation and idempotency unchanged.
- [ ] **Step 4: Preserve platform-only routes** unless they currently make event-scoped decisions.
- [ ] **Step 5: Run all backend tests** with `backend/gradlew.bat test` and `backend/gradlew.bat ktlintCheck`.
- [ ] **Step 6: Commit** `refactor: route event access through authorization policy`.

### Task 4: Expose reliable event lifecycle context

**Files:**
- Modify: `backend/src/main/kotlin/com/happiguest/backend/memberships/MembershipService.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/memberships/JdbcMembershipService.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/memberships/MembershipRoutes.kt`
- Modify: `backend/src/main/resources/openapi/happiguest.yaml`
- Modify: corresponding shared client types in `clients/web/types`, `clients/web-organizer`, and `app/src/main`
- Test: membership contract tests and API snapshot tests

**Interfaces:**
- Consumes: existing `/api/v1/me/events` response.
- Produces: event membership summaries containing membership status, event status, and operational-selectability information without exposing sensitive data.

- [ ] **Step 1: Write failing contract tests** asserting `eventStatus` and `operational`/equivalent selection semantics for active and archived events.
- [ ] **Step 2: Run the contract tests** and confirm the fields are absent or incorrect.
- [ ] **Step 3: Implement the response projection** using the existing `events.status` and membership status, with no database migration unless the current schema proves insufficient.
- [ ] **Step 4: Update OpenAPI and shared DTOs** to document the exact field names and enum values.
- [ ] **Step 5: Run backend contract tests** and commit `feat: expose event operational state in membership context`.

### Task 5: Correct operational event selection in Web clients

**Files:**
- Modify: `clients/web/lib/event-context-state.ts`
- Modify: `clients/web/context/event-context.tsx`
- Modify: `clients/web/components/layout/app-header.tsx`
- Modify: `clients/web/lib/api/errors.ts`
- Modify: corresponding files in `clients/web-organizer`
- Test: `clients/web/tests/event-context-state.test.ts`, `clients/web/tests/error-handling.test.ts`, and organizer tests

**Interfaces:**
- Consumes: enriched `/me/events` contract from Task 4.
- Produces: selectors containing only operational events, explicit archived-event messaging, and preserved behavior for valid active events.

- [ ] **Step 1: Add failing Vitest cases** for archived-event filtering, stored archived event replacement, empty active-event state, and each new error-code message.
- [ ] **Step 2: Run focused Web tests** with `npm test -- --run tests/event-context-state.test.ts tests/error-handling.test.ts` from `clients/web` and verify the expected failures.
- [ ] **Step 3: Implement the minimal selector and error mapping changes** in the primary Web portal.
- [ ] **Step 4: Apply the same contract-driven behavior to `clients/web-organizer`** without duplicating authorization logic.
- [ ] **Step 5: Run Web and organizer typecheck, lint, and test commands.**
- [ ] **Step 6: Commit** `fix: align web event selection with operational authorization`.

### Task 6: Align Android context and error presentation

**Files:**
- Modify: Android event membership DTO/repository files under `app/src/main/java/com/happiguest/data/remote`
- Modify: Android event context state and UI files under `app/src/main/java/com/happiguest/feature` and `app/src/main/java/com/happiguest/core`
- Test: `app/src/test/java/com/happiguest/data/remote/RemoteEventContextRepositoryTest.kt`, `app/src/test/java/com/happiguest/core/sync/DataRefreshCoordinatorTest.kt`, and relevant feature tests

**Interfaces:**
- Consumes: enriched event context and stable API error codes.
- Produces: selection of only operational events and precise user-facing states for archived or unauthorized contexts.

- [ ] **Step 1: Add failing Android tests** for archived-event filtering, stored-context replacement, and precise denial-state mapping.
- [ ] **Step 2: Run the focused Gradle tests** and confirm the expected failures.
- [ ] **Step 3: Implement DTO parsing, repository mapping, and Compose state handling** without changing offline admission guarantees.
- [ ] **Step 4: Run the focused tests and then `./gradlew clean test lintDebug assembleDebug`.**
- [ ] **Step 5: Commit** `fix: align android event authorization states`.

### Task 7: Contract, end-to-end, and release verification

**Files:**
- Modify only if required: `backend/src/main/resources/openapi/happiguest.yaml`, client contract fixtures, smoke scripts
- Test: backend, Web, organizer, Android, and existing production smoke suites

**Interfaces:**
- Consumes: completed backend and client behavior from Tasks 1–6.
- Produces: evidence that all clients agree on active/archived/denied contexts and that the public marketing site remains untouched.

- [ ] **Step 1: Run the complete backend suite and lint checks.**
- [ ] **Step 2: Run Web and organizer build, lint, typecheck, and test suites.**
- [ ] **Step 3: Run Android unit tests, lint, and debug assembly.**
- [ ] **Step 4: Run API contract and production smoke checks against a disposable or read-only test context.**
- [ ] **Step 5: Compare `git diff --name-only` against the allowed scope and verify no `clients/web-marketing` file changed.
- [ ] **Step 6: Run the verification-before-completion checklist and record any environment-limited checks explicitly.
- [ ] **Step 7: Commit the final verification documentation** as `docs: record centralized authorization verification`.
