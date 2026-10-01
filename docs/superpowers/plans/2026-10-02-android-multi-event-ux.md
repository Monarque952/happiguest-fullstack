# HappiGuest Android Multi-Event UX Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Deliver a clear, beginner-friendly Android experience for multi-event operations, with event selection in Settings, visible context, dynamic dashboard data, safe context switching, and a traceable Android 1.1.0 release.

**Architecture:** Keep `EventContextRepository` and `X-Event-ID` as the single event-scope authority. Add a shared Compose context/banner layer and make operational ViewModels observe the selected event so their state is cleared and reloaded on changes. Keep the backend contract and foreground refresh cadence unchanged.

**Tech Stack:** Kotlin, Jetpack Compose, Material 3, StateFlow, coroutines, JUnit, Gradle Android plugin.

**Spec:** `docs/superpowers/specs/2026-10-02-android-multi-event-ux-design.md`

## Global Constraints

- Selection stays in Settings; no event selector is added to the header.
- No backup, infrastructure, WebSocket, or backend-contract changes.
- Branch is `monarque/android-multi-event-ux`; no `codex` branch and no destructive history rewrite.
- Target Android version is `1.1.0` / `versionCode 2`.
- Every task ends with its focused tests and an atomic commit.

## Review Focus

- A user with zero active memberships must never see stale operational data or be able to write without guidance; cover the empty-context state.
- A stored event that is revoked or expired must be discarded and replaced only by an active membership; cover restart/refresh behavior.
- Switching events while repository flows contain old rows must clear old rows before new rows appear; cover an observable-state transition.
- Long event names and small screens must remain readable without clipping; cover the shared banner with constrained width.
- Network failure during membership refresh must preserve a safe, explicit state and a retry action; cover refresh failure.

### Task 1: Make event context a UI-ready shared state

**Files:**
- Modify: `app/src/main/java/com/happiguest/domain/repository/EventContextRepository.kt`
- Modify: `app/src/main/java/com/happiguest/data/remote/RemoteEventContextRepository.kt`
- Modify: `app/src/main/java/com/happiguest/data/remote/Remote*Repository.kt` implementations that expose cached operational flows
- Create/modify: `app/src/main/java/com/happiguest/core/sync/DataRefreshCoordinator.kt`
- Test: `app/src/test/java/com/happiguest/data/remote/RemoteEventContextRepositoryTest.kt`

**Interfaces:**
- Consumes: existing memberships and `SettingsRepository` selected-event persistence.
- Produces: a context transition contract that clears operational repository state, selects only active memberships, and triggers one immediate refresh before the periodic loop.

- [ ] Write failing tests for revoked stored selection, refresh failure, and clear-before-reload ordering.
- [ ] Run the focused repository/sync tests and confirm they fail for the missing transition behavior.
- [ ] Implement the minimal event-context transition and repository cache invalidation interfaces, preserving existing API headers.
- [ ] Run focused tests and the existing remote repository tests; confirm all pass.
- [ ] Commit: `feat(android): make event context transitions explicit`.

### Task 2: Build the shared context and empty-state UI primitives

**Files:**
- Create: `app/src/main/java/com/happiguest/core/designsystem/component/ActiveEventBanner.kt`
- Create: `app/src/main/java/com/happiguest/core/designsystem/component/NoActiveEventState.kt`
- Modify: `app/src/main/java/com/happiguest/core/designsystem/component/AppTopBar.kt` only if needed for consistent layout/insets
- Test: Compose/UI tests in the existing Android test structure, plus pure formatting tests where practical

**Interfaces:**
- Consumes: active event name/status and navigation callback to Settings.
- Produces: reusable non-interactive `ActiveEventBanner` and guided `NoActiveEventState` with accessible content descriptions and constrained-width behavior.

- [ ] Write failing tests for active label rendering, long-name wrapping, and empty-state action semantics.
- [ ] Run the focused tests and confirm the new components are absent/failing.
- [ ] Implement the components using existing colors, spacing, typography, and button primitives.
- [ ] Run focused tests and lint for the component package.
- [ ] Commit: `feat(android): add event context UI primitives`.

### Task 3: Move event selection into Settings and remove duplication from Profile

**Files:**
- Modify: `app/src/main/java/com/happiguest/feature/settings/SettingsViewModel.kt`
- Modify: `app/src/main/java/com/happiguest/feature/settings/SettingsScreen.kt`
- Modify: `app/src/main/java/com/happiguest/feature/profile/ProfileScreen.kt`
- Modify: `app/src/main/java/com/happiguest/navigation/AppNavHost.kt`
- Test: `app/src/test/java/com/happiguest/feature/settings/SettingsViewModelTest.kt` (create if absent)

**Interfaces:**
- Consumes: `EventContextRepository`, `SettingsRepository`, and existing settings state.
- Produces: one authoritative Settings section for active event selection, with loading/error/retry feedback and no event-selection duplication in Profile.

- [ ] Write failing ViewModel tests for membership load, active selection, selection failure, and retry.
- [ ] Run focused tests and confirm the new state/actions fail.
- [ ] Implement Settings state/actions and the Compose section; keep Profile focused on identity/security.
- [ ] Run focused tests, navigation tests, and lint.
- [ ] Commit: `feat(android): place event selection in settings`.

### Task 4: Make operational screens contextual and dynamic

**Files:**
- Modify: `app/src/main/java/com/happiguest/feature/dashboard/DashboardViewModel.kt`
- Modify: `app/src/main/java/com/happiguest/feature/dashboard/DashboardScreen.kt`
- Modify: `app/src/main/java/com/happiguest/feature/dashboard/StatisticsScreen.kt`
- Modify: `app/src/main/java/com/happiguest/feature/scanner/*.kt`
- Modify: `app/src/main/java/com/happiguest/feature/invitations/*.kt`
- Modify: `app/src/main/java/com/happiguest/feature/checkin/*.kt`
- Modify: `app/src/main/java/com/happiguest/feature/tables/*.kt`
- Modify: `app/src/main/java/com/happiguest/feature/audit/AuditLogScreen.kt`
- Modify: `app/src/main/java/com/happiguest/domain/model/EventInfo.kt` and `AppSettings.kt` to remove operational hardcoded event identity
- Test: existing feature ViewModel tests and new context-state tests

**Interfaces:**
- Consumes: shared active-event state and repository flows.
- Produces: every operational screen displays the active event context, dashboard identity is dynamic, and no-context state is safe and actionable.

- [ ] Write failing tests for dynamic dashboard event identity and no-context gating.
- [ ] Run feature tests and confirm they fail against hardcoded `EventInfo`/`AppSettings` values.
- [ ] Implement the shared banner/no-context wrapper at the navigation or screen-shell boundary, then replace static dashboard copy with selected membership data.
- [ ] Add consistent loading/empty/error/retry copy without changing business rules.
- [ ] Run all Android unit tests and lint; inspect Compose layout on the Pixel 6 Pro at the existing device size.
- [ ] Commit: `feat(android): make operational screens event-aware`.

### Task 5: Version, document, and validate the release

**Files:**
- Modify: `app/build.gradle.kts`
- Create/modify: `CHANGELOG.md` or the repository’s existing release-note location
- Modify: relevant Android release documentation only if needed
- Test: full Android test/build workflow

**Interfaces:**
- Consumes: the completed UI/context implementation.
- Produces: Android `versionName 1.1.0`, `versionCode 2`, reproducible release metadata, and verified artifacts.

- [ ] Write a version/release test or configuration assertion for `1.1.0` / `2`.
- [ ] Run it and confirm the old version is rejected.
- [ ] Update the Gradle version and release notes with user-visible changes and migration notes.
- [ ] Run `./gradlew test lint assembleDebug --no-daemon --console=plain`.
- [ ] Run the signed release workflow or, when local signing is unavailable, verify the official GitHub release workflow and install the signed artifact over the Pixel app without clearing data.
- [ ] Capture Git status, commit graph, artifact identity, and device smoke results; commit: `chore(android): release multi-event UX 1.1.0`.

### Final verification

- [ ] Run the full Android verification command again on the final branch.
- [ ] Inspect the diff against `origin/main`, confirm no backup/infrastructure files changed, and confirm no `codex` branch was created.
- [ ] Perform a fresh self-review of the branch against the spec and review-focus conditions.
- [ ] Keep the worktree and branch available for integration until the user chooses the integration path.
