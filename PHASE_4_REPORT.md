# HappiGuest Phase 4 Report

Date: 2026-09-20  
Status: **NOT_PRODUCTION_READY**

The current Organizer-specific promotion evidence is maintained in `docs/superpowers/reports/2026-09-30-organizer-production-promotion.md`. The decision remains unchanged: the repository now has promotion, backup, monitoring and rollback controls, but no production Go is claimed until the dedicated production target, independent off-site destination and secondary network are verified.

## Git

- Baseline verified: `preprod-v1.0-rc1` -> `14dafe662cec48283907d393544e916680489ba1`.
- Phase branch: `chore/phase-4-go-live-readiness`.
- Candidate commit: `c809337`; merged main HEAD: `5370a9e`.
- PR #14: merged into `main` as `5370a9e6386beed477f77b1cdaf025722e1b1375` ([PR #14](https://github.com/jupi-z/happiguest-fullstack/pull/14)).
- Production tag: `production-v1.0.0` intentionally not created.
- Main branch protection remains unavailable on the current GitHub plan (API returned HTTP 403).
- Main CI after merge: Backend run `35503988722` PASS; Android run `35503988703` PASS.
- Admin user-management PR #16 merged into `main` at `0c817e5172e6225635772b5d43a0a1ca9a85fdcb` ([PR #16](https://github.com/jupi-z/happiguest-fullstack/pull/16)); Android CI run `35513876648` PASS.

## VPS and network

- Root disk: 95% / 5.6 GB free before cleanup; 65-66% / approximately 34 GB free after cleanup.
- Cleanup was limited to unused HappiGuest image tags and Docker build cache. Persistent volumes and other project containers were preserved.
- HappiGuest API and PostgreSQL are healthy; API is bound to `127.0.0.1:3501`, PostgreSQL has no public Docker port.
- DNS resolves `happiguest.happinesskolwezi.com` to `89.116.38.87`.
- HTTP redirects to HTTPS; HTTPS `/health` and `/ready` return 200.
- Nginx syntax passes. NTP is active and synchronized in UTC.
- Certbot dry-run was started but not independently closed in this run because the renewal process was still running and the server contains unrelated renewal failures. Certificate endpoint health remains valid; renewal gate requires a clean follow-up run.

## Database

- Migration role: `happiguest_migration`, non-superuser, non-createdb, non-createrole; owns schema objects.
- Runtime role: `happiguest_runtime`, non-superuser, non-createdb, non-createrole; has CRUD/sequence privileges only.
- A real runtime `DROP TABLE public.invitations` attempt was rejected with `must be owner of table invitations`.
- Fresh backup after rotation passed SHA-256 verification and restored into a temporary database; validation returned 3 users.
- Aggregates after controlled restart: 3 users, 4 invitations, 6 guests, 3 check-ins, 1 refusal. These are preproduction fixtures, not event data.
- Old `.env` was retained root-only on the VPS for rollback; new JWT, admin, migration, and runtime secrets were generated with CSPRNG and are not in Git or this report.

## Offsite backup

- Automated remote/offsite destination: **NOT CONFIGURED**. Hostinger backup inspection could not be completed through the connected UI in this run, so no Hostinger backup is claimed.
- Minimum fallback completed: a fresh dump was copied to the local workstation, encrypted with AES-256 under a DPAPI-protected key, SHA-256 verified, decrypted, copied temporarily to the VPS, and restored successfully to a temporary database. The encrypted copy is outside the repository.
- This local encrypted copy is not equivalent to a continuously automated remote backup and remains an operational gate.

## Android release

- `versionName`: `1.0.0`.
- `versionCode`: `1`.
- APK: release build, HTTPS endpoint only, signature v2 valid, RSA 2048.
- APK SHA-256: `516D37BC96A6C63251083740DFAD2DEC10581D345731EB0CE4AFB314AA407A1C`.
- Keystore is outside Git and an independent local copy exists outside the repository.
- `./gradlew clean test lintRelease assembleRelease`: PASS with explicit Android SDK environment.
- Device command: `adb devices -l` reports a connected `Pixel 6` (`oriole`), Android `17`.
- The CI debug APK for the final main HEAD was installed after removing only the conflicting prior app signature; package version `1.0.0`, versionCode `1`.
- The app launches on the Pixel 6 and shows the login screen. Physical camera/check-in validation still requires definitive operator credentials and real invitation data.
- The release APK SHA-256 above remains the previously validated signed release; the newly installed CI artifact was a debug APK used only for UI/device validation.

## Admin user management

- The Android profile now exposes an ADMIN-only `Utilisateurs` screen.
- It calls the existing `/api/v1/users` API and supports creation with username, display name, role, and initial password, plus listing, enable/disable, and password reset.
- Route access tests enforce ADMIN-only navigation; Android CI run `35513370830` passed on the feature branch and `35513876648` passed on merged `main`.
- Live unauthenticated access to `/api/v1/users` returns HTTP 401. No temporary or invented operator account was created.

## Validation matrix

| Gate | Status | Evidence or blocker |
|---|---|---|
| Login with definitive operator account | NOT RUN | Real operator identities/credentials were not supplied; no credentials were invented. |
| Physical scanner/camera | NOT RUN | Pixel 6 is connected and the final-main debug APK launches, but no definitive operator credentials or real invitation dataset is available for the authenticated scan flow. |
| 1/2, 2/2, AlreadyUsed | NOT RUN | Requires a fresh authenticated fixture replay after secret rotation. |
| Block/unblock/cancel/reverse/refusal | NOT RUN | Requires definitive operator accounts and fresh authenticated replay. |
| Concurrent admission | PASS (backend baseline) | Existing backend concurrency tests pass; fresh live two-client event test remains open. |
| Process recreation/idempotence | PASS (automated baseline) | Deterministic Android tests and prior API replay evidence; physical ambiguous-response kill was not reproduced here. |
| API outage/recovery | NOT RUN | Requires fresh authenticated client replay after current rotation. |
| Controlled readiness load | PASS | 261 requests, 0 errors, p50 861.9 ms, p95 2090.47 ms, max 3221.93 ms over about 33 seconds with 10 workers. |
| Logcat secret scan | PASS (launch smoke) | Pixel 6 launch logcat contained 0 matches for Authorization, Bearer, JWT, accessToken, refreshToken, password, or qrValue. Full authenticated flow remains open. |
| Final backup restore | PASS | Fresh local dump and decrypted local offsite copy both restored successfully to temporary databases. |
| Real invitation dataset | BLOCKER_EXTERNAL_DATASET | No real guest/invitation source was available; no QR or guest data was invented. |
| Definitive operator accounts | BLOCKER_EXTERNAL_IDENTITIES | Names and identities were not supplied; demo accounts are not acceptable. |
| Primary network | NOT RUN | Venue network was not available for validation. |
| Secondary network | BLOCKER_EXTERNAL_NETWORK | Independent Wi-Fi/hotspot was not validated. |
| Automated remote offsite | BLOCKER_EXTERNAL_BACKUP | No existing remote destination was confirmed. |

## Decision

The technical preproduction baseline is materially safer: disk is below 80%, least privilege is live, secrets were rotated, local and encrypted-copy restore tests passed, HTTPS is healthy, the ADMIN user-management flow is merged and CI-validated, the Pixel 6 is detected, and a bounded readiness load produced no errors. HappiGuest must remain **NOT_PRODUCTION_READY** until the external data, definitive operators, authenticated physical release-device/camera test, event networks, clean TLS-renewal proof, and approved remote offsite strategy are closed.

