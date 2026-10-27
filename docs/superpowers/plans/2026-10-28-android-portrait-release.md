# HappiGuest Android 1.1.3 — portrait lock and Pixel update

## Goal

Lock the Android app to portrait, increment the app release metadata, publish a
signed prerelease with the existing GitHub signing workflow, and update the
installed Pixel 6 Pro app in place without clearing its data.

## Scope and constraints

- Android client only; do not change backend or web clients.
- Keep the existing `com.happiguest.app` package and signing identity.
- Release version: `1.1.3`, `versionCode 5` (current installed version is
  `1.1.2`, code `4`).
- Preserve app data during installation; abort if artifact signature or package
  identity does not match the installed app.
- Do not expose signing secrets or put them in the repository.

## Tasks

1. Add failing unit/instrumentation assertions for release version and portrait
   orientation; confirm RED on the old app source.
2. Set the main activity orientation to portrait, apply Android 16's documented
   activity opt-out for restricted resizability so the portrait request is
   honored on currently supported large screens, and increment Gradle metadata.
3. Add an Android 1.1.3 changelog entry. Run Android unit tests, lint, debug and
   release builds, plus Pixel instrumentation and orientation smoke checks.
4. Commit only Android/release-note files on the existing `monarque/` branch;
   push that branch and dispatch the signed Android release workflow.
5. Verify the published APK's package, version, signature, and SHA-256 against
   the installed app; install with `adb install -r`, launch it, and verify the
   installed version and retained app data/session.

## Review focus

- The preview/debug manifest must inherit the portrait declaration.
- `versionCode` must increase monotonically, while `versionName` and changelog
  agree.
- The remote release must be signed by the same key as the installed app.
- Never uninstall/clear data to work around a signing mismatch.
- Android 17 and later may remove the large-screen orientation opt-out; document
  this platform limit instead of claiming a permanent OS-level guarantee.
