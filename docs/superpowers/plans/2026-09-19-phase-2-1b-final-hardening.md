# HappiGuest Phase 2.1b Final Hardening Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make the existing Android-to-Ktor integration safe for ambiguous retries, transient refresh failures, real remote errors, human-readable read models, and the documented event workflows, then validate it locally, in CI, and on the connected Pixel 6.

**Architecture:** Keep `UI -> ViewModel -> repository interface -> remote repository -> RemoteHttpClient -> Ktor API` unchanged. Move mutation idempotency ownership to presentation/use-case intent objects, keep session and network state in shared remote infrastructure, and enrich backend DTOs without introducing a new client architecture or offline queue.

**Tech Stack:** Kotlin, Jetpack Compose, coroutines/StateFlow, Ktor client/server, PostgreSQL, Flyway, kotlinx.serialization, JUnit/Ktor testApplication/Testcontainers, GitHub Actions, adb Pixel 6 validation.

**Spec:** `C:\Users\Ameno MonarQue\.codex\attachments\60f57df6-c51e-483d-9ca8-c952bcf7a68b\pasted-text.txt`

## Global Constraints

- Work from `fullstack-origin/main` in `fix/phase-2-1b-final-hardening`; never push directly to `main` or force-push.
- Preserve the existing Android design, backend architecture, tags, and Phase 0/1 behavior.
- Do not create Phase 3, an offline queue, or a new Android networking architecture.
- Do not expose passwords, tokens, complete QR credentials, or secrets in logs, audit metadata, tests, documentation, or ZIP artifacts.
- The only new tag permitted is `fullstack-v1.1-hardened`, and only after final `main` validation.

## Review Focus

- A mutation retry after a lost response must reuse the original user-intent key and create one server mutation; cover this in repository/ViewModel tests and a Pixel/API proof.
- A 5xx/timeout refresh must retain the session, while revoked/disabled refresh must clear it everywhere; cover HTTP client, auth repository, and auth-state tests.
- A cancelled invitation must remain terminal, and status reasons must reach the backend audit unchanged; cover backend route/service tests.
- Remote failure must not become an empty successful screen or an infinite spinner; cover dashboard, audit, settings/network-state, and repository failure states.
- Human-facing history/audit data and pagination must remain correct beyond the first page; cover DTO mapping and >100-record integration tests.

### Task 1: Baseline and contract inventory

**Files:**
- Inspect: `app/src/main/java/com/happiguest/data/remote/*`, `app/src/main/java/com/happiguest/feature/*ViewModel.kt`, `app/src/main/java/com/happiguest/navigation/*`, `backend/src/main/kotlin/*`, `backend/src/test/kotlin/*`.
- Create: this plan document.

- [ ] Confirm clean branch state, active source remote, current `main` SHA, existing tags, Android/backend test tasks, and all current interfaces before code changes.
- [ ] Record exact signatures and callers for check-in/refusal mutations, refresh/session flows, invitation status actions, audit loading, list pagination, and delete navigation.
- [ ] Commit the plan only after `git diff --check` succeeds.

### Task 2: User-intent idempotency for check-ins and refusals

**Files:**
- Modify: `app/src/main/java/com/happiguest/domain/repository/CheckInRepository.kt`, `RemoteCheckInRepository.kt`, `ScannerViewModel.kt`, `CheckInViewModel.kt`, `ScanDecisionScreen.kt`, and any existing mutation state holder.
- Test: `app/src/test/java/com/happiguest/data/remote/RemoteCheckInRepositoryTest.kt`, `ScannerViewModelTest.kt`, `CheckInViewModelTest.kt`.

- [ ] Add a failing test proving `performManualCheckIn(..., idempotencyKey = K)` sends K and does not generate a new UUID.
- [ ] Add failing tests for timeout/retry, manual retry after repeated failure, new action key rotation, changed persons creating a new intent, and refusal retry reuse.
- [ ] Implement a small `PendingMutationIntent`/equivalent with explicit key, invitation, persons, and retryable state; keep it in ViewModel/use-case scope and pass the key through repository methods.
- [ ] Remove production UUID generation from `RemoteCheckInRepository`; preserve K across the automatic HTTP retry and surface an unresolved mutation as retryable, never successful.
- [ ] Run targeted Android tests, then the full Android unit suite; commit `fix(checkins): persist idempotency keys per user intent`.

### Task 3: Safe refresh and unified session/auth state

**Files:**
- Modify: `RemoteHttpClient.kt`, `RemoteAuthRepository.kt`, `SessionStore.kt`, auth state/navigation integration, `ApiError.kt`.
- Test: `RemoteHttpClientTest.kt`, `AuthViewModelTest.kt`, new/updated auth repository tests.

- [ ] Add failing tests showing refresh 503, timeout, connection failure retain encrypted tokens and produce a network error; revoked/disabled refresh clears tokens and current user.
- [ ] Preserve the existing mutex/failed-token single-flight behavior and make refresh classify only definitive auth failures as session invalidation.
- [ ] Centralize invalidation so `SessionStore`, `RemoteAuthRepository.currentUser`, `SessionState`, and protected navigation cannot diverge.
- [ ] Add the five-concurrent-401 assertion and stale-session cleanup assertions.
- [ ] Run targeted/full Android tests and commit `fix(auth): preserve sessions on transient refresh failures`.

### Task 4: Remove physical deletion and propagate exact reasons

**Files:**
- Modify: `InvitationRepository.kt`, `RemoteInvitationRepository.kt`, `InvitationViewModel.kt`, `InvitationDetailScreen.kt`, `AppNavHost.kt`, `RouteAccessPolicy.kt`, `Screen.kt`, `UserRole.kt`, settings/tests/fakes as needed.
- Delete: `InvitationDeleteScreen.kt` and production-only delete route/callback code.
- Modify backend: `InvitationModels.kt`, `InvitationRoutes.kt`, `InvitationService.kt`, OpenAPI and backend HTTP tests.

- [ ] Add failing tests proving no delete route/action exists and ADMIN cancellation only accepts the exact supplied reason.
- [ ] Change status methods to explicit reason-aware block/unblock/cancel operations; require/validate reasons according to the backend contract and write them into audit metadata.
- [ ] Remove `canDeleteInvitation`, delete repository method where production-safe, unsupported remote delete, route, screen, and navigation.
- [ ] Add backend tests for exact reason `Doublon confirmé par les mariés` through response/audit.
- [ ] Run Android/backend targeted tests and commit `refactor(invitations): remove physical deletion workflow` plus `fix(invitations): propagate action reasons end to end` as separate coherent commits.

### Task 5: Enrich read models and audit initial loading

**Files:**
- Modify backend `InvitationModels.kt`, `InvitationService.kt`, audit DTO/service/routes, check-in DTO/service as needed, OpenAPI.
- Modify Android `ApiModels.kt`, `RemoteMappers.kt`, `RemoteReadRepositories.kt`, domain `Invitation.kt`/`AuditLog.kt`, `AuditViewModel.kt`, history/audit screens.
- Test: backend HTTP/integration tests and Android repository/ViewModel tests.

- [ ] Add failing tests requiring `tableName` with invitations and human audit actor/display/description fields.
- [ ] Implement backend joins/read projections and Android mappings without UUID-as-name or raw JSON-as-description fallbacks in normal responses.
- [ ] Make `AuditViewModel` call `getAuditLogs()` once at initialization, expose Loading/Content/Empty/Error/Retry, and avoid duplicate collectors.
- [ ] Run focused tests and commit `feat(api): enrich invitation and audit read models`.

### Task 6: Real network state and error UI

**Files:**
- Modify: `ConnectionState.kt`, `RemoteHttpClient.kt`, `SettingsRepository.kt`, `LocalSettingsRepository.kt`, `SettingsViewModel.kt`, `SettingsScreen.kt`, `ConnectionIndicator.kt`, Dashboard/Invitation/Table/History/Statistics/Audit ViewModels and screens.
- Test: relevant ViewModel/repository tests.

- [ ] Add failing tests for Connected, ServerUnavailable, AuthenticationRequired and for preserving stale data while showing a degraded state.
- [ ] Publish network/runtime events from the remote client without aggressive polling; distinguish Android network availability from API reachability.
- [ ] Remove `isOnlineSimulated`, `setOfflineMode`, fake “Frontend Ready” copy, and hard-coded Pixel 8 device naming; use `Build.MODEL` or user-configured value.
- [ ] Ensure every remote load exits Loading on failure and does not convert failure into Empty.
- [ ] Run tests and commit `fix(android): expose real network and error states`.

### Task 7: Real pagination and targeted invalidation

**Files:**
- Modify repository interfaces/remote repositories, list ViewModels/screens, backend list DTO/routes/OpenAPI as needed.
- Test: Android remote repository pagination tests and backend integration fixtures containing at least 120 invitations/check-ins/audits.

- [ ] Add failing tests for page traversal and an invitation beyond page one.
- [ ] Implement a small explicit page model with `page`, `size`, `hasMore`/continuation state; retain server-side search and avoid fixed `size=100` as the only load.
- [ ] Refresh/invalidate invitation, dashboard, history, table, and audit state after successful mutations without broad request loops.
- [ ] Run pagination/invalidation tests and commit `feat(android): add server-backed pagination`.

### Task 8: Repository contract tests, backup policy, documentation

**Files:**
- Create/modify MockEngine tests for `RemoteAuthRepository`, `RemoteInvitationRepository`, `RemoteCheckInRepository`, `RemoteTableRepository`, `RemoteAuditRepository`, `RemoteStatisticsRepository`.
- Modify: `app/src/main/AndroidManifest.xml`, `backup_rules.xml`, `data_extraction_rules.xml`, `README.md`, `BACKEND_INTEGRATION.md`, `ANDROID_BACKEND_INTEGRATION.md`.

- [ ] Add failing contract tests for success, auth/API errors, network errors, idempotent retries, pagination, read-model mapping, and AppContainer remote implementations.
- [ ] Choose and apply `android:allowBackup="false"` or explicit session exclusions; add a test/static assertion for the selected policy.
- [ ] Update current integration documentation to remove future-Phase-2 claims and document intent keys, refresh policy, network states, pagination, read models, and backup policy.
- [ ] Run full Android/backend suites and commit `test(android): cover remote repositories and retry semantics`, `fix(android): exclude secure session data from backups`, and `docs: finalize fullstack integration contract`.

### Task 9: Local, CI, Pixel, merge, and final baseline

**Files:**
- Modify: validation report only after code is complete; CI files only if a real gap is found.

- [ ] Run Android `clean test`, `lintDebug`, `assembleDebug`, and `connectedDebugAndroidTest`; run backend `clean test`, `ktlintCheck`, `build`, and Docker smoke if backend changed.
- [ ] Install the final APK on the Pixel 6 and validate only the listed hardening scenarios, including a controlled ambiguous check-in response, refresh 503/revoked behavior, exact reasons, human-readable audit/history, >100 pagination, rotation, and logcat secret scan.
- [ ] Commit the final evidence, push the branch, create the PR, wait for Android/Backend CI, merge only green CI, validate final `main`, create/push only `fullstack-v1.1-hardened`, and delete the merged branch.
- [ ] Finish with `git status --short`, `git diff --check`, final SHA/tag/CI URLs, and an honest limitations list.

