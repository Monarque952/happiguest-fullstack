# Organizer Contract Completion Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Close the organizer client contract gaps by enforcing event-scoped backend permissions and exposing safe team-management actions with verified HTTP tests.

**Architecture:** Keep the monolith modular. Ktor routes resolve the authenticated user and active event membership, then delegate authorization to one event-permission helper before calling existing services. The Next.js organizer client consumes the existing proxy and sends `X-Event-ID`; it never decides authorization locally.

**Tech Stack:** Kotlin/Ktor, JDBC/PostgreSQL, Flyway/Testcontainers, Next.js/TypeScript, Vitest.

**Spec:** `docs/superpowers/specs/2026-09-27-organizer-contract-completion.md`

## Global Constraints

- Do not modify `main`, Android, production data, or the existing operator client behavior.
- Do not add RemoteRepository or mobile networking work.
- Keep all event mutations scoped by `X-Event-ID` and active membership.
- Run focused tests after each task and full backend/client validation before completion.

## Review Focus

- Cross-event mutation attempt must return `403` and leave data unchanged — Task 1.
- Non-manager membership must not create, patch, or delete event resources — Task 1.
- Global ADMIN compatibility must remain green — Task 1.
- Team revoke/create must not allow self-revocation or duplicate memberships — Task 2.
- Client must preserve visible data on failed mutation and show a retryable error — Task 3.

### Task 1: Centralize event-scoped mutation authorization

**Files:**
- Create/modify: `backend/src/main/kotlin/com/happiguest/backend/common/EventAuthorization.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/invitations/InvitationRoutes.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/tables/TableRoutes.kt`
- Test: `backend/src/test/kotlin/com/happiguest/backend/platform/EventMutationAuthorizationHttpTest.kt`

**Interfaces:**
- Produce `ApplicationCall.requireEventPermission(database, permission): EventContext`.
- Allow global `ADMIN` or active event membership with `MANAGE_EVENT`.

- [ ] Write HTTP tests for owner success, non-manager `403`, cross-event `403`, and global ADMIN compatibility.
- [ ] Run focused test and verify it fails before the helper/routes change.
- [ ] Implement the helper and replace global ADMIN-only guards on event-scoped invitation/table mutations.
- [ ] Run focused tests and the backend suite.
- [ ] Commit `fix(backend): authorize organizer event mutations`.

### Task 2: Complete safe team management contract

**Files:**
- Modify: `backend/src/main/kotlin/com/happiguest/backend/memberships/MembershipModels.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/memberships/JdbcMembershipService.kt`
- Modify: `backend/src/main/resources/openapi/happiguest.yaml`
- Test: `backend/src/test/kotlin/com/happiguest/backend/platform/EventMembershipManagementHttpTest.kt`

- [ ] Write tests for owner list/create/revoke, duplicate membership conflict, self-revoke conflict, and cross-event denial.
- [ ] Run them to verify the missing contract behavior fails.
- [ ] Return minimal user identity fields needed by the client without password or sensitive data.
- [ ] Preserve existing permissions and implement only missing validation/contract details.
- [ ] Run focused tests and commit `feat(backend): expose safe event team management`.

### Task 3: Add organizer mutation UX

**Files:**
- Modify: `clients/web-organizer/src/lib/api.ts`
- Modify: `clients/web-organizer/src/app/events/[eventId]/team/page.tsx`
- Modify: `clients/web-organizer/src/app/events/[eventId]/invitations/page.tsx`
- Modify: `clients/web-organizer/src/app/events/[eventId]/tables/page.tsx`
- Test: `clients/web-organizer/src/lib/organizer-actions.test.ts`

- [ ] Write tests for membership payloads, error preservation and retryable mutation failures.
- [ ] Run them red.
- [ ] Implement typed actions with confirmation, explicit errors and no optimistic data corruption.
- [ ] Run client tests/typecheck/lint/build and commit `feat(web-organizer): enable event management actions`.

### Task 4: Contract documentation and final verification

**Files:**
- Modify: `backend/src/main/resources/openapi/happiguest.yaml`
- Modify: `BACKEND_INTEGRATION.md`
- Modify: `clients/web-organizer/README.md`

- [ ] Document event permissions, membership payloads, mutation failures and retry behavior.
- [ ] Run backend `clean test`, `ktlintCheck`, `detekt`, `build` as available.
- [ ] Run organizer and existing web client tests, typechecks, lint and builds.
- [ ] Run `git diff --check`, inspect secrets/artifacts, and confirm `main`/production were untouched.
- [ ] Commit `docs(api): document organizer event management contract`.
