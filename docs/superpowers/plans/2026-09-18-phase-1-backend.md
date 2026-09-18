# HappiGuest Phase 1 Backend Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a standalone Kotlin/Ktor/PostgreSQL backend under `backend/` without connecting or modifying Android RemoteRepositories.

**Architecture:** Ktor routes remain thin and call feature services. Services execute repository/database operations inside explicit PostgreSQL transactions; Flyway owns schema creation. Authentication derives identity and role only from verified JWT access tokens, while refresh sessions and idempotency records are persisted as hashes/JSON responses.

**Tech Stack:** Kotlin, JDK 21, Ktor, kotlinx.serialization, PostgreSQL, HikariCP, Exposed JDBC, Flyway, Argon2id, JWT, JUnit 5, Testcontainers PostgreSQL, Docker, OpenAPI, Logback, ktlint.

**Spec:** User-provided Phase 1 backend requirements in the current task.

## Global Constraints

- Keep `app/` compiling unchanged and do not create Android RemoteRepository, Retrofit, Ktor Client, or base URL code.
- Work only on `feat/phase-1-backend`; never force-push and never modify the old `origin` remote.
- `qrValue` is opaque, unique, immutable, exact and case-sensitive; never log or place the full value in URLs.
- PostgreSQL/Flyway are authoritative; no H2 or in-memory production substitute.
- Sensitive authorization is enforced server-side from the authenticated principal.
- Critical check-in mutations use one PostgreSQL transaction with row locking and persisted idempotency.
- Every completion claim requires fresh command output and exit-code evidence.

### Task 1: Backend Gradle/Ktor scaffold

**Files:**
- Create: `backend/settings.gradle.kts`, `backend/build.gradle.kts`, `backend/gradle.properties`
- Create: `backend/src/main/kotlin/com/happiguest/backend/Application.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/config/AppConfig.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/common/RequestContext.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/common/Errors.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/common/Json.kt`
- Create: `backend/src/main/resources/logback.xml`
- Create: `backend/.env.example`, `backend/README.md`

**Interfaces:** `Application.module()` installs JSON, status pages, request IDs, logging, authentication, health routes, and feature routes. `AppConfig` reads only environment variables and rejects weak production JWT configuration.

- [ ] Write a smoke test for `/health`, `/ready` dependency failure mapping, JSON error envelope and generated/request-supplied `X-Request-ID`.
- [ ] Run the smoke test and confirm it fails because the backend module does not exist.
- [ ] Add the Gradle project and minimal Ktor module with `/health` and `/ready`.
- [ ] Run `backend/gradlew test` and confirm the smoke test passes.
- [ ] Commit `chore(backend): scaffold Ktor service`.

### Task 2: Database access and Flyway schema

**Files:**
- Create: `backend/src/main/kotlin/com/happiguest/backend/database/DatabaseFactory.kt`
- Create: `backend/src/main/resources/db/migration/V1__initial_schema.sql`
- Create: `backend/src/main/resources/db/migration/V2__indexes_and_constraints.sql`
- Create: `backend/src/main/kotlin/com/happiguest/backend/database/TransactionRunner.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/Application.kt`

**Interfaces:** `DatabaseFactory.connect(config)`, `migrate()`, `healthCheck()`, and `TransactionRunner.read/write {}` provide all feature services with pooled, Flyway-migrated transactions.

- [ ] Write Testcontainers tests proving migration creates users, refresh tokens, tables, invitations, guests, check-ins, refusals, idempotency keys and audit logs.
- [ ] Run them and observe the expected missing-schema failure.
- [ ] Add UUID keys, enum-compatible varchar checks, foreign keys, capacity/admission/person constraints, append-only audit structure and case-sensitive `qr_value` uniqueness.
- [ ] Run migration integration tests and verify all constraints on real PostgreSQL.
- [ ] Commit `feat(database): add PostgreSQL schema and Flyway migrations`.

### Task 3: Passwords, JWT sessions and auth routes

**Files:**
- Create: `backend/src/main/kotlin/com/happiguest/backend/auth/PasswordHasher.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/auth/JwtService.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/auth/AuthService.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/auth/AuthRoutes.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/auth/AuthModels.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/auth/RateLimiter.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/users/UserService.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/users/UserRoutes.kt`

**Interfaces:** `POST /api/v1/auth/login`, `/refresh`, `/logout`, `/me`; admin user CRUD/enable/disable/reset-password. Access tokens last 15 minutes by default; refresh tokens are random, hashed, rotated and revoked by session.

- [ ] Write failing unit/API tests for Argon2id verification, invalid/disabled credentials, refresh rotation, logout revocation, expired access tokens, rate limiting and admin-only user routes.
- [ ] Run tests and confirm the expected failures.
- [ ] Implement Argon2id, JWT principal installation, hashed refresh persistence, bootstrap admin only on an empty users table, and server-side role checks.
- [ ] Run auth tests against PostgreSQL and confirm all cases pass without logging secrets.
- [ ] Commit `feat(auth): implement secure authentication and session rotation`.

### Task 4: Tables, invitations, guests and permissions

**Files:**
- Create: `backend/src/main/kotlin/com/happiguest/backend/common/Authorization.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/tables/TableService.kt`, `TableRoutes.kt`, `TableModels.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/invitations/InvitationService.kt`, `InvitationRoutes.kt`, `InvitationModels.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/invitations/GuestIdentityService.kt`

**Interfaces:** `POST /invitations/resolve` accepts exact JSON `qrValue`; invitation PATCH has no QR field; table deletion is rejected when referenced; AGENT/SUPERVISOR/ADMIN rules are enforced in routes and services.

- [ ] Write failing tests for exact/case-sensitive QR, duplicate conflict, immutable QR, stable guest IDs on rename/delete/reorder/add, table referential integrity, cancellation ADMIN-only and block/unblock SUPERVISOR/ADMIN.
- [ ] Run tests and observe failures.
- [ ] Implement DTO validation, pagination, exact QR lookup via POST body, guest reconciliation by ID, invitation status constraints and audited state commands.
- [ ] Run unit and PostgreSQL integration tests.
- [ ] Commit `feat(invitations): implement invitation guest and table APIs`.

### Task 5: Transactional check-in, idempotency, refusal and reverse

**Files:**
- Create: `backend/src/main/kotlin/com/happiguest/backend/checkins/CheckInService.kt`, `CheckInRoutes.kt`, `CheckInModels.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/checkins/IdempotencyService.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/checkins/RefusalService.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/checkins/CheckInRepository.kt`

**Interfaces:** `POST /check-ins`, `GET /check-ins`, `POST /check-ins/{id}/reverse`, `POST /access-refusals`. Check-in accepts authenticated actor, invitation ID, positive persons, optional device ID and `Idempotency-Key`/client request ID.

- [ ] Write failing real-PostgreSQL tests for SINGLE/COUPLE/GROUP outcomes, blocked/cancelled/used/capacity errors, two concurrent admissions, same-key replay, same-key different payload, refusal persistence and double reverse.
- [ ] Run them and confirm failures before implementation.
- [ ] Implement a single transaction: idempotency lookup, `SELECT ... FOR UPDATE`, status/capacity validation, insert, counter/status update, audit and stored response; never store unknown QR raw values.
- [ ] Implement reverse with locked check-in/invitation, required reason, preserved original row and audit.
- [ ] Run concurrency/idempotency tests repeatedly and confirm final counts never exceed capacity.
- [ ] Commit `feat(checkins): add transactional idempotent admission workflow` and `feat(checkins): add refusals and check-in reversal`.

### Task 6: Audit, statistics and OpenAPI

**Files:**
- Create: `backend/src/main/kotlin/com/happiguest/backend/audit/AuditService.kt`, `AuditRoutes.kt`, `AuditModels.kt`
- Create: `backend/src/main/kotlin/com/happiguest/backend/statistics/StatisticsService.kt`, `StatisticsRoutes.kt`, `StatisticsModels.kt`
- Create: `backend/src/main/resources/openapi/happiguest.yaml`

**Interfaces:** `GET /api/v1/audit` for SUPERVISOR/ADMIN, `GET /api/v1/statistics/dashboard` for authorized operational roles, and documented OpenAPI schemas/security/error responses.

- [ ] Write tests for append-only audit actions, pagination/filtering, QR/token/password redaction and statistics aggregates.
- [ ] Run them red.
- [ ] Implement one responsible audit write per operation, aggregate statistics from PostgreSQL and expose configurable Swagger/OpenAPI development access.
- [ ] Run tests and validate the OpenAPI document parses.
- [ ] Commit `feat(audit): add immutable audit trail and statistics`.

### Task 7: Docker, local compose and static quality

**Files:**
- Create: `backend/Dockerfile`, `backend/docker-compose.yml`, `backend/.dockerignore`
- Create: `backend/config/detekt.yml`, `backend/.editorconfig`
- Modify: `backend/build.gradle.kts`, `.gitignore`, root `README.md`, `BACKEND_INTEGRATION.md`

- [ ] Add a multi-stage non-root JVM image, PostgreSQL healthcheck, API healthcheck, persistent database volume and local-only placeholder configuration.
- [ ] Add ktlint/detekt checks without `continue-on-error` and run them locally.
- [ ] Update root and contract documentation with exact endpoints, permissions, errors, idempotency, concurrency and Phase 2 boundary.
- [ ] Commit `docs(backend): document API and deployment`.

### Task 8: CI and complete validation

**Files:**
- Create: `.github/workflows/backend-ci.yml`

- [ ] Configure push/PR/workflow_dispatch, JDK 21, Gradle cache, executable wrapper, backend `clean test`, lint/static checks, `build` and Docker build with no secrets or ignored failures.
- [ ] Run backend clean test/build/lint and Android `clean test lintDebug assembleDebug` locally.
- [ ] Run Docker Compose smoke tests for bootstrap, login, table, invitation, exact QR resolve, check-in and statistics; always bring compose down.
- [ ] Run `git diff --check`, secret scans, inspect changed files and confirm no Android RemoteRepository/network code exists.
- [ ] Commit `ci(backend): add backend validation workflow`.
- [ ] Push branch to `fullstack-origin`, create PR, wait for Android and Backend CI success, merge only after both are green, verify main CI, create/push annotated `backend-v1-api-baseline`, then delete the merged Phase 1 branch.

## Final Review Checklist

- [ ] `main` contains backend and Android baseline remains unchanged.
- [ ] `frontend-v1-baseline` remains at `3ff1111d9448a124a85c886aa05629bf1333cefd`.
- [ ] Backend migrations, tests, build, Docker and smoke checks have fresh successful output.
- [ ] Android CI and backend CI are successful on final main.
- [ ] No secrets, QR credentials, tokens or backend Android client code are committed.
- [ ] `git status --short` is clean and the final annotated tag points to validated main.
