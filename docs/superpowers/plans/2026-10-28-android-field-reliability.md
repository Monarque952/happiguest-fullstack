# Android Reliability and Field UX Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [x]`) syntax for tracking.

**Goal:** Close the Android client gaps found in the UX/API audit while preserving the backend contract and all real operations.

**Architecture:** Keep the existing Kotlin/Compose and repository boundaries. Merge the paginated access-refusal endpoint into the check-in read model, add a bounded candidate-search contract for manual admission, preserve coroutine cancellation across network/repository layers, and make refresh/loading/connection states truthful and race-safe.

**Tech Stack:** Kotlin, Jetpack Compose, Coroutines/Flow, Ktor, Kotlin Serialization, JUnit, Gradle.

**Spec:** The user’s Android modernization and field-readiness request in this conversation; backend API contract `backend/src/main/resources/openapi/happiguest.yaml`.

## Global Constraints

- Do not modify backend code, web clients, or production data/configuration.
- Preserve current API routes, event scoping, role checks, idempotency behavior, and genuine server-backed admission/refusal semantics.
- Do not return or expose raw QR values in refusal history.
- Keep the work on `monarque/android-modern-v2`; preserve unrelated web working-tree changes.
- Do not push or deploy from this task.

## Review Focus

- Refusal history remains event-scoped and sorted with admissions, with no raw QR data.
- Rapid input changes cannot cause stale/manual-search results to overwrite the latest query; initial suggestions remain bounded.
- Cancellation is propagated and never reported as API unavailability.
- Concurrent dashboard fetches retain a loading indication until both complete.
- Refresh polling does not repeatedly download large audit and operational lists at the dashboard cadence.

### Task 1: Refusal history integration

**Files:** `app/src/main/java/com/happiguest/data/remote/ApiModels.kt`, `RemoteCheckInRepository.kt`; `app/src/test/java/com/happiguest/data/remote/RemoteCheckInRepositoryTest.kt`.

- [x] Test refusal DTO mapping and merged chronological history, including safe fields only.
- [x] Test paginated refusal retrieval and event-scoped request context.
- [x] Add DTO mapping and fetch/merge refusals with check-ins in the repository cache.
- [x] Run the targeted repository tests.

### Task 2: Bounded manual invitation lookup

**Files:** `app/src/main/java/com/happiguest/domain/repository/InvitationRepository.kt`, `data/remote/RemoteInvitationRepository.kt`, `feature/scanner/ManualSearchViewModel.kt`; related tests.

- [x] Test the bounded-search contract and 300 ms debounce/latest-query behavior.
- [x] Test cancellation of a prior query and bounded initial suggestions.
- [x] Add the dedicated bounded query operation and replace the immediate full-list request.
- [x] Run targeted repository and ViewModel tests.

### Task 3: Cancellation propagation

**Files:** `app/src/main/java/com/happiguest/data/remote/RemoteHttpClient.kt`, remote repository wrappers and tests.

- [x] Add regression tests for request and refresh cancellation, verifying cancellation escapes and connection state is not marked unavailable.
- [x] Rethrow `CancellationException` before transport wrapping and propagate it through suspend repository results.
- [x] Run targeted HTTP/repository tests.

### Task 4: Honest, race-safe state and efficient refresh

**Files:** `core/sync/DataRefreshCoordinator.kt`, `core/di/AppContainer.kt`, `MainActivity.kt`, `feature/dashboard/DashboardViewModel.kt`, `feature/settings/SettingsScreen.kt`; related tests.

- [x] Test dashboard's combined loading state under staggered requests.
- [x] Test fast and background refresh cadences while preserving immediate foreground refresh.
- [x] Make loading aggregate independently and separate expensive, low-frequency polling from live dashboard data.
- [x] Bind the settings backend label to the real connection state/remove the false fixed connected claim.
- [x] Run targeted sync/dashboard tests.

### Task 5: Whole Android validation and closeout

- [x] Run Android unit tests, lint, and debug assembly.
- [x] Review the final Android-only diff and verify unrelated web files remain untouched/unstaged.
- [x] Commit the Android changes locally; do not push or deploy.
