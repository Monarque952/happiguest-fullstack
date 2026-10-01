# Ecosystem Sync Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Harmoniser Android, le Web opérateur et le Web Organizer autour du même contexte événementiel et d'une synchronisation visible en moins de 15 secondes.

**Architecture:** Le backend reste inchangé comme autorité ; Android adopte `/api/v1/me/events` et transmet `X-Event-ID`, tandis que les deux Web utilisent un polling visible et annulable autour de leurs mécanismes de cache/état existants. Les changements seront séparés par client et vérifiés par tests ciblés puis par les suites complètes.

**Tech Stack:** Kotlin, Jetpack Compose, Kotlin Coroutines/Flow, Ktor Client, AndroidX Lifecycle, Next.js 16, React 19, TanStack Query, TypeScript, Vitest, Gradle.

**Spec:** `docs/superpowers/specs/2026-10-01-ecosystem-sync-design.md`

## Global Constraints

- PostgreSQL et le backend restent la source de vérité.
- Une donnée événementielle est toujours associée à un `eventId` explicite.
- Le rafraîchissement est actif uniquement lorsque l'interface est visible/active.
- Une erreur d'un endpoint ne doit pas empêcher les autres domaines de se rafraîchir.
- Aucun secret, token ou compte réel n'est ajouté au dépôt.
- Aucun WebSocket, SSE, broker ou push n'est ajouté dans cette itération.
- Aucun branchement nommé `codex`; utiliser uniquement le préfixe `monarque/`.

## Review Focus

- Événement mémorisé devenu révoqué/expiré : Android doit sélectionner un événement actif ou afficher un état bloqué, jamais réutiliser silencieusement l'ancien.
- Changement d'événement pendant un rafraîchissement : aucune donnée du précédent événement ne doit rester visible.
- Application/site en arrière-plan : aucun polling ne doit continuer inutilement.
- Réponse `401`, `403` ou `EVENT_CONTEXT_REQUIRED` pendant un cycle : la session et le contexte doivent évoluer sans boucle de retry infinie.
- Erreur réseau d'un domaine : les autres read models doivent continuer à être rafraîchis.

### Task 1: Android event context model and selection policy

**Files:**
- Create: `app/src/main/java/com/happiguest/domain/model/EventMembership.kt`
- Create: `app/src/main/java/com/happiguest/domain/repository/EventContextRepository.kt`
- Create: `app/src/main/java/com/happiguest/data/remote/RemoteEventContextRepository.kt`
- Modify: `app/src/main/java/com/happiguest/domain/repository/SettingsRepository.kt`
- Modify: `app/src/main/java/com/happiguest/data/local/LocalSettingsRepository.kt`
- Test: `app/src/test/java/com/happiguest/data/remote/RemoteEventContextRepositoryTest.kt`

**Interfaces:**
- `EventContextRepository.observeMemberships(): Flow<List<EventMembership>>`
- `EventContextRepository.observeSelectedEventId(): Flow<String?>`
- `EventContextRepository.refresh(): Result<List<EventMembership>>`
- `EventContextRepository.selectEvent(eventId: String): Result<Unit>`
- `EventMembership` contains `eventId`, `eventName`, `organizationId`, `role`, `status`, and nullable `expiresAt`.

- [ ] **Step 1: Write failing tests** for mapping `/me/events`, selecting the stored active event, rejecting expired/revoked memberships, and rejecting an unknown event ID.
- [ ] **Step 2: Run the focused tests** with `./gradlew test --tests '*RemoteEventContextRepositoryTest'` and confirm they fail for the missing repository/policy.
- [ ] **Step 3: Implement the model, repository, and local selected-event persistence** using the existing `SettingsRepository` abstraction; do not persist access or refresh tokens in this new state.
- [ ] **Step 4: Run the focused tests** and confirm all context policy tests pass.
- [ ] **Step 5: Commit** with `feat(android): add event context selection`.

### Task 2: Android request scoping and lifecycle integration

**Files:**
- Modify: `app/src/main/java/com/happiguest/data/remote/RemoteHttpClient.kt`
- Modify: `app/src/main/java/com/happiguest/data/remote/RemoteAuthRepository.kt`
- Modify: `app/src/main/java/com/happiguest/core/di/AppContainer.kt`
- Modify: `app/src/main/java/com/happiguest/MainActivity.kt`
- Modify: `app/src/main/java/com/happiguest/navigation/AppNavHost.kt`
- Create: `app/src/main/java/com/happiguest/feature/events/EventSelectionScreen.kt`
- Create: `app/src/main/java/com/happiguest/feature/events/EventSelectionViewModel.kt`
- Test: `app/src/test/java/com/happiguest/data/remote/RemoteHttpClientEventContextTest.kt`
- Test: `app/src/test/java/com/happiguest/feature/events/EventSelectionViewModelTest.kt`

**Interfaces:**
- `RemoteHttpClient.setEventContext(eventId: String?)` and `currentEventId: StateFlow<String?>`.
- `RemoteHttpClient` adds `X-Event-ID` to authenticated business requests when an event is selected, but not to auth or `/me/events` calls.
- `EventSelectionViewModel` exposes memberships, selected ID, loading/error state, and `select(eventId)`.

- [ ] **Step 1: Write failing tests** asserting header presence for invitations/statistics/check-ins, header absence for login/refresh/me-events, and rejection of a stale selection.
- [ ] **Step 2: Run the focused tests** and confirm failure before implementation.
- [ ] **Step 3: Implement request scoping and event selection UI**; on selection change clear event-scoped repository state before loading the new context, and stop refresh while no event is selected.
- [ ] **Step 4: Integrate authentication restore/login with event-context refresh** and ensure logout clears the selected event.
- [ ] **Step 5: Run Android unit, lint, debug build, and connected tests**; confirm existing authentication and operational flows remain green.
- [ ] **Step 6: Commit** with `feat(android): scope operations to selected event`.

### Task 3: Shared visible polling primitive for Web Organizer

**Files:**
- Create: `clients/web-organizer/src/lib/use-visible-refresh.ts`
- Create: `clients/web-organizer/src/lib/use-visible-refresh.test.ts`
- Modify: `clients/web-organizer/src/app/events/page.tsx`
- Modify: `clients/web-organizer/src/app/events/[eventId]/page.tsx`
- Modify: `clients/web-organizer/src/app/events/[eventId]/invitations/page.tsx`
- Modify: `clients/web-organizer/src/app/events/[eventId]/tables/page.tsx`
- Modify: `clients/web-organizer/src/app/events/[eventId]/team/page.tsx`
- Modify: `clients/web-organizer/src/app/events/[eventId]/settings/page.tsx`

**Interfaces:**
- `useVisibleRefresh(refresh: () => Promise<void>, options?: { enabled?: boolean; intervalMs?: number }): void`.
- Default interval is exactly `15_000` ms.
- The hook runs immediately on mount when enabled, on `visibilitychange` to visible, and on `focus`; it cancels timers and does nothing while hidden/unmounted.

- [ ] **Step 1: Write failing Vitest tests** with fake timers for immediate refresh, periodic visible refresh, focus/visibility refresh, disabled state, and cleanup.
- [ ] **Step 2: Run `npm test -- --run src/lib/use-visible-refresh.test.ts`** in `clients/web-organizer` and confirm failure.
- [ ] **Step 3: Implement the hook** without introducing a new dependency; guard browser globals for Next.js test/build environments.
- [ ] **Step 4: Wire the hook into each page** using the existing `load` function and event ID, preserving manual refresh and mutation reloads.
- [ ] **Step 5: Run Organizer tests, typecheck, lint, and build**.
- [ ] **Step 6: Commit** with `feat(web-organizer): refresh visible event data`.

### Task 4: Visible polling and focus behavior for Web operator

**Files:**
- Modify: `clients/web/components/layout/query-provider.tsx`
- Modify: `clients/web/context/auth-context.tsx`
- Modify: `clients/web/context/event-context.tsx`
- Modify: `clients/web/tests/ui-state.test.ts` or a new focused test file under `clients/web/tests`

**Interfaces:**
- Query defaults use a 15-second `refetchInterval` only while the document is visible.
- Queries refetch on window focus and reconnect, but not in a hidden background tab.
- Event-scoped query keys retain the selected `eventId`.

- [ ] **Step 1: Add failing tests** for query default policy and event-key isolation.
- [ ] **Step 2: Run the focused Web tests** and confirm failure.
- [ ] **Step 3: Update the QueryClient defaults** and ensure auth/event context refreshes do not create cross-event cache reuse.
- [ ] **Step 4: Run the full Web test, typecheck, lint, and production build suite**.
- [ ] **Step 5: Commit** with `feat(web): refresh visible operational data`.

### Task 5: Cross-client verification, documentation, and release qualification

**Files:**
- Modify: `ANDROID_BACKEND_INTEGRATION.md`
- Modify: `clients/web/README.md`
- Modify: `clients/web-organizer/README.md`
- Modify: `PROJECT_STATUS.md`
- Create: `docs/superpowers/plans/2026-10-01-ecosystem-sync-verification.md`

- [ ] **Step 1: Run the complete repository validation matrix** for backend, Android, Web operator, Web Organizer, TypeScript SDK, and Kotlin SDK.
- [ ] **Step 2: Run live public health/readiness/OpenAPI checks** against both API aliases and both Web surfaces.
- [ ] **Step 3: Run an authenticated API scenario** that records a mutation, then reads the same event-scoped state through the public paths; do not save credentials or business data.
- [ ] **Step 4: Build the signed Android release through the existing GitHub Actions workflow** and install it on the Pixel after verifying its signature.
- [ ] **Step 5: Update the operational status document** with exact evidence, remaining limitations, and the fact that synchronization is near-real-time polling rather than push real time.
- [ ] **Step 6: Commit** with `docs: document cross-client sync qualification`.
- [ ] **Step 7: Request independent code review**, fix all critical/important findings, rerun the full verification matrix, push `monarque/ecosystem-sync`, and create a PR against `main`.

## Execution order

Tasks 1 and 2 are sequential because Android context must exist before the HTTP header and lifecycle integration. Tasks 3 and 4 are independent after the design commit and can be implemented in either order. Task 5 runs only after all client changes are green.
