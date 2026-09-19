# HappiGuest Final Surgical Pass Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Close the specified Android/backend integration defects without a functional redesign.

**Architecture:** Keep repository interfaces and Compose screens intact. Correct state ownership at the ViewModel and HTTP-client boundaries, then make existing UI state visible through narrowly scoped error panels and retries.

**Tech Stack:** Kotlin, Jetpack Compose, Ktor client, Kotlin coroutines/StateFlow, JUnit, MockEngine, Android instrumentation.

**Spec:** User request of 2026-09-19, final surgical pass.

## Global Constraints

- Work only from a dedicated `fix/final-surgical-pass` branch.
- No new product feature, no backend redesign, and no broad refactor.
- Preserve exact QR semantics and server-authoritative operations.
- Use test-first changes and retain current data when a refresh fails.
- Merge only after local Android/backend validation, Pixel evidence, and both CI workflows pass.

## Review Focus

- An ambiguous check-in retry must reuse its key only when QR, persons, and invitation intent are unchanged.
- A refusal retry must reuse its key only when its reason and target are unchanged.
- A successful ordinary API GET/POST must mark the client connected without requiring refresh.
- Existing list/dashboard data must remain rendered alongside a retryable error.
- COUPLE must allow capacities other than two while SINGLE remains exactly one.

---

### Task 1: Establish branch and reproduce state defects

**Files:**
- Test: `app/src/test/java/com/happiguest/feature/scanner/ScannerViewModelTest.kt`
- Test: `app/src/test/java/com/happiguest/data/remote/RemoteHttpClientTest.kt`

- [ ] Add assertions that changing persons or refusal reason produces a different key, while unchanged retry preserves it.
- [ ] Add assertions for normal successful requests and transport failures changing `ConnectionState`.
- [ ] Run focused tests and confirm the new expectations fail before production edits.

### Task 2: Correct intent identity and HTTP connection state

**Files:**
- Modify: `app/src/main/java/com/happiguest/feature/scanner/ScannerViewModel.kt`
- Modify: `app/src/main/java/com/happiguest/data/remote/RemoteHttpClient.kt`

- [ ] Persist a compact pending-intent fingerprint with each pending key and replace the key when the fingerprint changes.
- [ ] Mark all successful normal responses as `CONNECTED` and all transport failures as `SERVER_UNAVAILABLE`.
- [ ] Run focused tests and commit the isolated fix.

### Task 3: Correct invitation form and table loading

**Files:**
- Modify: `app/src/main/java/com/happiguest/feature/invitations/InvitationViewModel.kt`
- Modify: `app/src/main/java/com/happiguest/feature/invitations/InvitationFormScreen.kt`
- Test: `app/src/test/java/com/happiguest/feature/invitations/InvitationViewModelTest.kt`

- [ ] Fetch tables once before observing their flow and expose loading failures.
- [ ] Restrict only SINGLE to capacity one; leave COUPLE/GROUP capacities configurable.
- [ ] Add focused tests, run them red then green, and commit.

### Task 4: Render retryable errors and add remote repository coverage

**Files:**
- Modify: existing dashboard, invitation, table, history, and audit Compose screens.
- Test: repository tests beneath `app/src/test/java/com/happiguest/data/remote/`.

- [ ] Render existing `errorMessage` values without replacing retained data, with retry actions that call the existing ViewModel loaders.
- [ ] Add MockEngine coverage for auth, invitations (including page 2), tables, audit, and statistics.
- [ ] Run Android unit tests and commit.

### Task 5: Documentation and physical verification

**Files:**
- Modify: `README.md`
- Modify: `BACKEND_INTEGRATION.md`
- Modify: `PHASE_2_PIXEL6_VALIDATION.md`

- [ ] Update integration language to state that Android now uses remote repositories and Phase 2 is complete.
- [ ] Record only tests actually replayed on the Pixel and label unexecuted scenarios accordingly.
- [ ] Run Android/backend validation, device test, CI, merge, and tag only after evidence is green.
