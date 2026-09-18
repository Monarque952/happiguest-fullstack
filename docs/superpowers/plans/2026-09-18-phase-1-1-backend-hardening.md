# HappiGuest Phase 1.1 Backend Hardening Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Durcir le backend Ktor/PostgreSQL existant avant l’intégration Android, en rendant l’autorisation, les transitions d’invitation, l’idempotence, l’ownership des invités et le contrat HTTP sûrs sous concurrence et données malicieuses.

**Architecture:** Les routes Ktor valident les paramètres et récupèrent un contexte utilisateur revalidé en base. Les services exécutent les mutations dans une transaction PostgreSQL et utilisent les contraintes/locks comme autorité finale. Les DTO publics sont mappés selon le rôle courant afin de ne jamais exposer le credential QR à un AGENT.

**Tech Stack:** Kotlin 2.2.10, Ktor 3.3.1, PostgreSQL 16, JDBC/HikariCP, Flyway, kotlinx.serialization, JWT, Argon2id, Testcontainers PostgreSQL, JUnit 5, ktlint.

**Spec:** User-provided Phase 1.1 backend hardening requirements in the current task.

## Global Constraints

- Ne créer aucun RemoteRepository, client réseau Android, base URL Android ou stockage de token Android.
- Ne pas modifier le design, le scanner ou les workflows Android existants.
- Synchroniser uniquement avec `fullstack-origin/main`; le remote `origin` pointe vers l’ancien repository et reste intouché.
- Conserver `frontend-v1-baseline` et `backend-v1-api-baseline` immuables.
- Toute modification DB doit être une nouvelle migration Flyway.
- Les QR restent opaques, exacts, uniques, immuables et sensibles à la casse.
- Les tests critiques utilisent PostgreSQL réel via Testcontainers.

---

### Task 1: Revalidation serveur de la session et Request ID

**Files:**
- Create: `backend/src/main/kotlin/com/happiguest/backend/common/RequestValidation.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/common/Authorization.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/common/RequestContext.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/Application.kt`
- Modify: all route files using `requireRole`
- Test: new PostgreSQL/service and Ktor HTTP authorization tests

**Interfaces:**
- `CurrentUser(id: UUID, username: String, role: Role, active: Boolean)` is loaded from PostgreSQL for every authenticated sensitive request.
- `ApplicationCall.requireRole(database, allowedRoles)` rejects missing/deleted/disabled users and authorizes only the role currently stored in `users`.
- `parseUuidOrThrow(value, field)` returns UUID or throws `VALIDATION_ERROR` 400.
- One request ID is accepted only from a validated `X-Request-ID`, otherwise generated once by CallId and copied to the response/error/audit context.

- [ ] Write failing tests for disabled token, downgraded supervisor token, deleted token user, invalid UUID, and request ID response/header consistency.
- [ ] Run the focused tests and verify the failures demonstrate stale JWT authorization or 500 UUID handling.
- [ ] Implement the database-backed current-user provider and centralized UUID parser.
- [ ] Configure CallId to accept/generate one ID and attach it to response/error handling without calling a second random generator.
- [ ] Update every authenticated route to use the current-user context.
- [ ] Run focused tests and ktlint.
- [ ] Commit `fix(auth): enforce current server-side user state`.

### Task 2: Invitation state machine and stable status calculation

**Files:**
- Create: `backend/src/main/kotlin/com/happiguest/backend/invitations/InvitationState.kt`
- Modify: `InvitationService.kt`
- Modify: `CheckInService.kt`
- Modify: invitation DTO/route mapping as needed
- Test: state transition tests and PostgreSQL integration tests

**Interfaces:**
- `operationalStatus(admittedCount: Int, capacity: Int): String` returns `ACTIVE`, `PARTIALLY_USED`, or `USED`.
- `BLOCKED` is an override; `CANCELLED` is terminal.
- `unblock` derives the operational status from the current admitted count.

- [ ] Add failing tests for terminal cancellation, unblock derivation, capacity update recalculation, reverse from each override, and check-in status matrix.
- [ ] Run them to confirm current behavior fails.
- [ ] Implement one shared status calculator and guarded transitions under row lock.
- [ ] Recalculate status after update capacity, check-in, reverse, and unblock while preserving BLOCKED/CANCELLED rules.
- [ ] Run focused integration tests and commit `fix(invitations): enforce terminal and derived status transitions`.

### Task 3: PostgreSQL-safe idempotency for check-ins and refusals

**Files:**
- Create: `backend/src/main/resources/db/migration/V3__phase_1_1_idempotency_constraints.sql`
- Modify: `CheckInService.kt`
- Modify: `CheckInRoutes.kt`
- Modify: check-in models and documentation
- Test: concurrent PostgreSQL tests for same key and payload conflicts

**Interfaces:**
- `Idempotency-Key` is canonical; a differing body `clientRequestId` is `VALIDATION_ERROR`.
- Same `(key,user,operation,payload)` concurrently returns the same stored response.
- Same key with a different payload returns `IDEMPOTENCY_CONFLICT`.
- Refusal idempotence is protected by a partial unique index on `(agent_user_id, client_request_id)`.

- [ ] Add failing two-thread tests for same-key check-in, different-payload same-key, and same-key refusal.
- [ ] Run them and capture the duplicate/unique violation behavior.
- [ ] Add the migration and implement atomic reservation/row locking so waiters read the committed response.
- [ ] Make the header/body key rule explicit in routes and OpenAPI.
- [ ] Run the full backend tests and commit `fix(idempotency): serialize concurrent request replays`.

### Task 4: Guest ownership and table capacity semantics

**Files:**
- Modify: `InvitationService.kt`
- Modify: `TableService.kt`
- Modify: `TableModels.kt`
- Test: PostgreSQL ownership and assigned capacity tests

- [ ] Add failing test sending invitation B’s Guest ID in invitation A’s PATCH.
- [ ] Add failing test asserting table `assignedGuestsCount = SUM(invitations.capacity)`.
- [ ] Replace global guest upsert with ownership-bounded update/insert/delete logic.
- [ ] Compute assigned guest capacity from invitation capacities and retain any admitted KPI under a separate name if exposed.
- [ ] Run focused tests and commit `fix(data): enforce guest ownership and table capacity semantics`.

### Task 5: QR least privilege, Agent dashboard, and own history

**Files:**
- Modify: `InvitationModels.kt`, `InvitationService.kt`, `InvitationRoutes.kt`
- Modify: `CheckInService.kt`, `CheckInRoutes.kt`
- Modify: `StatisticsRoutes.kt`, `StatisticsService.kt`
- Test: Ktor HTTP RBAC tests with PostgreSQL

- [ ] Add failing HTTP tests for AGENT resolve without `qrValue`, ADMIN privileged resolve, AGENT dashboard access, own-only history, and supervisor global history.
- [ ] Implement role-aware invitation DTO mapping; AGENT never receives full QR.
- [ ] Permit operational dashboard access to authenticated roles without exposing audit data.
- [ ] Force AGENT history filtering to the authenticated user, ignoring another `agentId` query parameter.
- [ ] Run focused HTTP tests and commit `fix(api): enforce QR least privilege and Agent dashboard contract`.

### Task 6: Complete API contract and hardening tests

**Files:**
- Modify: `backend/src/main/resources/openapi/happiguest.yaml`
- Modify: `BACKEND_INTEGRATION.md`
- Create/Modify: HTTP auth/RBAC, UUID, request ID and state-machine tests

- [ ] Inventory every registered route and every emitted `ErrorCode`.
- [ ] Expand OpenAPI schemas, permissions, headers, pagination, QR visibility, idempotency and error responses to match code.
- [ ] Document server-authoritative role/active checks, state transitions, retries and refusal behavior.
- [ ] Add route-level tests for AGENT/SUPERVISOR/ADMIN, auth lifecycle, invalid UUIDs and security redaction boundaries.
- [ ] Run all backend tests and commit `docs(api): complete Phase 1.1 contract and coverage`.

### Task 7: Full validation, Docker smoke, CI and delivery

**Files:**
- Modify only if validation exposes a real issue.

- [ ] Run `backend/gradlew clean test`, `ktlintCheck`, `detekt` if configured, and `build`.
- [ ] Run root Android validation `gradlew clean test lintDebug assembleDebug` when the SDK is available.
- [ ] Run Docker Compose health and representative auth/table/invitation/resolve/check-in/retry/reverse smoke tests, then stop the stack.
- [ ] Run `git diff --check` and secret/artifact scans.
- [ ] Push `fix/phase-1-1-backend-hardening` and create the PR.
- [ ] Wait for Backend CI and Android CI on the PR; fix failures rather than bypassing checks.
- [ ] Merge only after both checks pass, verify both checks on final `main`, create and push `backend-v1.1-hardened`, then delete the merged branch.
