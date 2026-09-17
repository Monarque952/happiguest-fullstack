# HappiGuest Phase 0 — Frontend Stabilization Design

## Objective

Stabilize the existing native Android frontend before any backend work. The final app keeps the current Compose screens and workflows, uses only `com.happiguest`, injects repository interfaces from `AppContainer`, and remains entirely fake/local-data based.

## Non-goals

- No REST server, PostgreSQL, Docker backend, JWT server, endpoint, or networking client.
- No `RemoteRepository` implementation.
- No QR generation. A QR is an existing opaque credential associated with an invitation.
- No visual redesign or replacement of existing screens.

## Architecture

`MainActivity` obtains the application-owned `AppContainer` through `HappiGuestApplication`. `AppViewModelFactory` is the only factory for feature ViewModels and receives repository interfaces only. Fakes are concrete implementations supplied by the container; singleton accessors and feature-level default repositories are removed.

The navigation graph owns one authenticated session state. Login starts the graph at Dashboard only after a valid username/password pair. Logout clears authentication and the complete navigation stack, so back cannot reopen an authenticated destination. Every protected destination checks the same role permission source before rendering and navigation callbacks also reject unauthorized access.

## QR contract

`qrValue` is required, opaque, unique, immutable after invitation creation, case-sensitive, and stored exactly as received. Validation may reject blank input, but it must not trim, upper-case, lower-case, decode, or otherwise transform a non-blank QR value. Search is case-insensitive only for human-readable fields; QR comparison is exact equality.

The QR is never placed in a Navigation Compose URI. Scanner state carries the exact value to the decision/form flow through the shared `ScannerViewModel` (and a saved state fallback where a destination process boundary requires it). Agent-facing UI shows only `Invitation.truncatedQr`; full QR display/copy is admin-only.

## Domain behavior

Capacity is authoritative: `remainingCount = max(0, capacity - admittedCount)`. Status precedence is `BLOCKED`, `CANCELLED`, `USED`, `PARTIALLY_USED`, then `ACTIVE`. Scan only resolves an invitation; confirmation is the only operation that attempts admission. Admission is serialized atomically in the fake repository so two concurrent requests cannot produce a count above capacity.

Invitation update preserves the stored QR and existing Guest IDs by matching existing guests to their stable IDs, creating IDs only for new guests, and assigning every guest the invitation ID. Duplicate QR creation is rejected by exact equality. Cancel is a permission-checked, confirmed status transition with a required audit event; cancelled invitations cannot check in. Reverse check-in is a permission-checked, reason-required status transition that decrements admission, preserves the original history row as `REVERSED`, and records `CHECKIN_REVERSED`.

## Permissions

The `UserRole` model is the single source of truth. AGENT can scan/search/control, view required invitation information, profile, and user settings. SUPERVISOR additionally accesses history, audit, incidents, blocking/unblocking, corrections, and reverse check-in. ADMIN additionally accesses preparation, invitation/table administration, cancellation, and sensitive operations. Permission checks apply to bottom navigation, callbacks, and route content—not only button visibility.

## Scanner and camera permission behavior

CameraX uses ML Kit with `Barcode.FORMAT_QR_CODE`, `KEEP_ONLY_LATEST`, one atomic scan lock per active session, and exact `Barcode.rawValue`. Every `ImageProxy` closes on all analyzer paths; the barcode scanner, executor, and camera lifecycle are released on disposal. Success feedback is tied to actual check-in result, while unknown/used/blocked/cancelled outcomes are errors and partial admission is informational.

Camera permission distinguishes first request, denial with rationale, and permanent denial. Permanent denial explains the condition and opens the HappiGuest application settings.

## Tests and documentation

Replace template tests with domain and ViewModel/repository tests covering exact QR behavior, duplicate/unknown values, capacities, remaining count, all check-in result types, concurrent admission, auth, logout, permissions/routes, cancellation, reverse, and Guest ID preservation. README and `BACKEND_INTEGRATION.md` are rewritten to document only the current fake frontend and the future repository contract, using the supplied QR example without exposing it in agent-facing UI.

## Verification gates

The phase is not complete until both commands are freshly executed and exit zero:

```text
./gradlew clean test
./gradlew assembleDebug
```

If Gradle remains blocked by the environment, the exact command, full error, external dependency, and independently verified checks are recorded in the final report; no build success is claimed.
