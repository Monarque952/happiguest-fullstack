# HappiGuest network resilience and clean event database

## Scope

- Keep the production-ready Android/backend architecture unchanged.
- Prepare the Android-facing PostgreSQL database for a fresh event setup, retaining only the designated administrator.
- Make API connection-state transitions deterministic for success, transport failures, server failures, and definitive authentication failures.
- Preserve already loaded dashboard/list data when a refresh fails and surface a retryable error instead of an empty-state interpretation.
- Add focused regression tests; do not introduce backend features or Android API integration changes.

## Implementation sequence

1. Verify the current Git baseline and create an isolated branch.
2. Add failing tests for refresh-response failures and dashboard concurrent-load error preservation.
3. Implement the smallest client/ViewModel changes needed to satisfy those tests.
4. Re-check invitation table-loading error propagation and the existing invitation capacity rules.
5. Run targeted tests, then the Android validation task available in the environment.
6. Build/install the validated APK on the connected Pixel and exercise login, empty event state, and network-loss/retry behavior.
7. Re-check the Android-facing database invariants and report any validation limitation explicitly.

## Safety boundaries

- The separate production web database is out of scope and must not be modified.
- No Android RemoteRepository, backend endpoint, schema, or authentication contract is added in this pass.
- The database reset is destructive but authorized; take and verify a backup before truncation.
