# HappiGuest Phase 0 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Stabilize the existing HappiGuest Android frontend and prove it with business tests and debug compilation without implementing a backend.

**Architecture:** Keep Compose/MVVM and the existing screens. Use `AppContainer` as the sole composition root, repository interfaces between ViewModels and fake implementations, shared scanner state instead of QR URI arguments, and one role permission policy for UI and routes.

**Tech Stack:** Kotlin, Android Gradle Plugin, Jetpack Compose Material 3, Navigation Compose, CameraX, ML Kit QR scanning, Kotlin coroutines/StateFlow, JUnit/Robolectric.

**Spec:** `docs/superpowers/specs/2026-09-18-happiguest-phase-0-design.md`

## Global Constraints

- Product name is exactly `HappiGuest`.
- Namespace/applicationId remain under `com.happiguest...`.
- QR values are opaque, exact, case-sensitive, unique, immutable, and never generated or normalized.
- No backend, API, PostgreSQL, Docker backend, networking client, or RemoteRepository.
- Preserve existing screens, design language, and workflows.
- CameraX and ML Kit QR scanning remain.
- Fakes are supplied only by `AppContainer`; features depend on repository interfaces.
- Completion requires fresh `./gradlew clean test` and `./gradlew assembleDebug` evidence.

### Task 1: Baseline and structural cleanup

**Files:**
- Delete: `app/src/main/java/com/example/**`
- Delete: `app/src/test/java/com/example/**`
- Delete: `app/src/androidTest/java/com/example/**`
- Modify: `metadata.json`, `gradle/libs.versions.toml`, `app/build.gradle.kts`, `gradle.properties`, `app/src/main/res/values/themes.xml`

- [ ] Record current source and configuration inventory, current test/build errors, and all references to obsolete packages/branding/dependencies.
- [ ] Confirm every remaining production import is `com.happiguest` before deleting duplicate trees.
- [ ] Remove only unused Firebase, Google Services, secrets, Retrofit, OkHttp, Moshi, Room, location, credentials, and related catalog/plugin entries after `rg` usage checks; retain CameraX, ML Kit, Compose, lifecycle, navigation, coroutines, and test libraries that are actually used.
- [ ] Replace stale metadata and Android theme identifiers with HappiGuest names.
- [ ] Run package/reference searches and compile-oriented tests to expose remaining stale imports.

### Task 2: Repository construction and authentication

**Files:**
- Modify: `app/src/main/java/com/happiguest/core/di/AppContainer.kt`
- Modify: `app/src/main/java/com/happiguest/core/di/AppViewModelFactory.kt`
- Modify: `app/src/main/java/com/happiguest/data/fake/FakeAuthRepository.kt`
- Modify: affected ViewModels with fake defaults
- Test: `app/src/test/java/com/happiguest/data/fake/FakeAuthRepositoryTest.kt`

- [ ] Add failing tests for exact demo username/password validation, invalid password rejection, successful login, logout clearing session, and one audit event per auth operation.
- [ ] Run the focused test and verify it fails for the current fuzzy username/password behavior or missing test fixture.
- [ ] Remove all fake singleton accessors/default concrete dependencies from feature/ViewModel constructors and make the container construct one dependency graph using interfaces.
- [ ] Make fake auth match configured demo credentials exactly (username policy explicitly defined, password not silently altered), and keep audit emission in one layer.
- [ ] Run focused auth and factory tests, then the full unit test task.

### Task 3: Domain invariants and fake invitation/check-in repositories

**Files:**
- Modify: `domain/model/Invitation.kt`, `InvitationStatus.kt`, `CheckInResult.kt`
- Modify: `domain/repository/InvitationRepository.kt`, `CheckInRepository.kt`
- Modify: `data/fake/FakeInvitationRepository.kt`, `FakeCheckInRepository.kt`, `FakeStatisticsRepository.kt`
- Test: `app/src/test/java/com/happiguest/data/fake/FakeInvitationRepositoryTest.kt`
- Create: focused domain/repository tests under `app/src/test/java/com/happiguest/domain/**`

- [ ] Add failing tests for exact supplied QR, case-sensitive lookup, duplicate exact QR, unknown QR, QR immutability, SINGLE/COUPLE/GROUP capacity transitions, remaining count, blocked/cancelled rejection, and two concurrent `0/1` admissions.
- [ ] Run them and capture the expected failures caused by `trim()`/mutable QR/guest recreation/non-atomic update behavior.
- [ ] Implement exact QR storage/comparison, immutable update semantics, stable Guest IDs and invitation references, status transitions, and serialized capacity checks with the existing repository interfaces.
- [ ] Add/verify cancellation and reverse operations return domain results and preserve audit/history semantics.
- [ ] Run focused tests until green, then the complete unit suite.

### Task 4: ViewModel injection, auth lifecycle, and role policy

**Files:**
- Modify: all `feature/**/**ViewModel.kt` that contain fake defaults or local factories
- Modify: `domain/model/UserRole.kt`
- Modify: `navigation/AppNavHost.kt`, `navigation/BottomNavigationBar.kt`, `navigation/Screen.kt`
- Modify: `HappiGuestApplication.kt`, `MainActivity.kt` only if lifecycle ownership requires it
- Test: ViewModel/policy/navigation unit tests

- [ ] Add failing tests for all three role permission matrices, unauthorized route rejection, and logout back-stack invalidation.
- [ ] Run focused tests and verify failures before changing navigation.
- [ ] Centralize permission predicates in `UserRole`/a policy helper, pass `AppViewModelFactory` to every ViewModel, and ensure no route can render a forbidden screen by direct navigation.
- [ ] Make session start choose Login/Dashboard from the observed auth state without creating unauthenticated feature side effects, and clear the entire stack on logout.
- [ ] Run focused navigation/policy tests and full unit tests.

### Task 5: QR-safe navigation and invitation workflows

**Files:**
- Modify: `navigation/Screen.kt`, `navigation/AppNavHost.kt`
- Modify: `feature/scanner/ScannerViewModel.kt`, `ScanDecisionScreen.kt`, `ManualQrScreen.kt`
- Modify: `feature/invitations/InvitationViewModel.kt`, `InvitationFormScreen.kt`, detail/list screens
- Test: QR navigation and invitation ViewModel tests

- [ ] Add failing tests proving reserved characters and the supplied QR survive scanner-to-decision and scanner-to-preparation flows without URI encoding/decoding.
- [ ] Add failing tests for preparation known/unknown QR, non-editable prefilled QR, no automatic check-in on scan/search, and agent-safe QR rendering.
- [ ] Replace QR route parameters with shared scanner state or saved state, preserving the raw value exactly.
- [ ] Make invitation form creation require an existing scanned QR and make edit ignore any attempted QR mutation.
- [ ] Preserve existing Guest IDs by stable matching and add new IDs only for new rows.
- [ ] Run focused workflow tests and full unit tests.

### Task 6: Check-in, cancellation, reverse, and audit UI

**Files:**
- Modify: `feature/scanner/ScanDecisionScreen.kt`, `ScannerViewModel.kt`
- Modify: `feature/checkin/CheckInViewModel.kt`, list/detail screens
- Modify: invitation block/delete/detail screens and navigation routes
- Modify: `data/fake/FakeAuditRepository.kt` only if event deduplication requires it
- Test: check-in, cancellation, reverse, audit tests

- [ ] Add failing tests for result-to-feedback mapping, cancellation confirmation/reason/status/audit, reverse reason/history/audit, and permission enforcement.
- [ ] Run focused tests and verify the failures.
- [ ] Ensure scan only resolves and displays data; confirmation alone calls `performCheckIn`.
- [ ] Add functional cancellation and reverse flows using repository methods, retaining reversed history entries and updating invitation counts.
- [ ] Remove duplicate audit emission and ensure the required action set is coherent.
- [ ] Run focused tests and full unit tests.

### Task 7: Camera and permission hardening

**Files:**
- Modify: `feature/scanner/CameraPreviewView.kt`, `ScannerScreen.kt`, `ScanOverlayView.kt`
- Modify: `AndroidManifest.xml` only if required by verified behavior
- Test: pure analyzer/permission decision tests where feasible

- [ ] Add failing analyzer tests for QR-only filtering, repeated frames, null media image, and proxy closure on every path.
- [ ] Implement atomic scan lock/reset, raw `Barcode.rawValue`, lifecycle cleanup, torch state, and all permission states including settings intent.
- [ ] Run focused tests and static searches for unsupported barcode formats, unsafe QR normalization, and unclosed analyzer paths.

### Task 8: Documentation, dependency audit, and final verification

**Files:**
- Rewrite: `README.md`
- Rewrite: `BACKEND_INTEGRATION.md`
- Modify only if needed: Gradle/catalog/metadata files

- [ ] Search the complete repository for WL Access, WL-2026, Gemini, AI Studio, Firebase, and forbidden backend implementation artifacts.
- [ ] Document current architecture, AppContainer, factory, fake repositories, roles, preparation/control workflows, camera stack, tests, launch instructions, and future result contract without implementing it.
- [ ] Run `./gradlew clean test` and inspect exit code and failure count.
- [ ] If it fails, apply systematic root-cause investigation and repeat until green or document an exact external blocker.
- [ ] Run `./gradlew assembleDebug` and inspect exit code and generated APK path.
- [ ] Re-run final searches, inspect diff/file list, and produce the evidence-backed Phase 0 report.
