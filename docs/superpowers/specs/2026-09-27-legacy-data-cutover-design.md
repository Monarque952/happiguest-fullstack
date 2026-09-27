# HappiGuest Legacy Data Cutover Design

## Goal

Make the Kotlin/Ktor backend and the new Web client the production target while preserving the current Node/NestJS production data in a verified, restorable backup and importing a validated copy into the new schema for testing and eventual cutover.

## Decisions

- The new Kotlin/Ktor backend and its Web client are the canonical target.
- The current Node/NestJS production stack remains untouched until a migration rehearsal and all acceptance gates pass.
- The old production database is exported before any replacement. The export is stored outside the repository, encrypted at rest where possible, checksum-verified, and never committed.
- The migration is additive and replayable into an empty target database. It does not use the old database as a runtime dependency.
- The first import target is a disposable local or isolated database used for tests. Production cutover is a separate, explicitly verified execution of the same importer.
- No Android client changes are part of this work.

## Source and target

### Source: current production Node/NestJS schema

The source contains `User`, `AuthSession`, `Event`, `EventMembership`, `EventTable`, `Invitation`, `Guest`, `QrCredential`, `AdmissionEvent`, `ScanEvent`, `AuditLog`, and related document/import/device entities.

The source user model is email-based. It has no username column. Source QR credentials are encrypted and must be decoded only by the migration process using the existing server-side key material; raw QR values must never appear in logs, reports, command output, or the repository.

### Target: Kotlin/Ktor schema

The target contains `users`, `organizations`, `events`, `event_memberships`, `event_tables`, `invitations`, `guests`, `check_ins`, `access_refusals`, `idempotency_keys`, and `audit_logs`, with Flyway migrations through `V7__distributed_login_rate_limit.sql`.

The target uses `username` as its login identifier. For migrated source users, the source email is imported as the target username unless a collision report requires an explicit mapping. This preserves the existing login identity without inventing a separate human name.

## Mapping rules

- Source user UUIDs remain unchanged when valid UUIDs are present.
- `SUPER_ADMIN` maps to target `ADMIN`.
- `EVENT_ADMIN` maps to target `ADMIN` membership authority.
- `SUPERVISOR` maps to target `SUPERVISOR`.
- `SCANNER` maps to target `AGENT`.
- Source event UUIDs, invitation UUIDs, guest UUIDs, and table UUIDs are preserved where target constraints permit it.
- Source event and membership data creates the target organization/event/membership context required by the multi-tenant schema.
- Source invitation public identity, type, capacity, phone, notes, table relation, status, and admitted count map to the target invitation fields.
- Source `QrCredential` is decrypted in-process and written exactly once to target `qr_value`; the migration fails closed when the credential cannot be recovered or is not unique.
- Source guests keep their UUID and invitation ownership. A guest that cannot be associated with exactly one source invitation is rejected and reported.
- Source admission events become target check-ins, preserving original IDs and timestamps where the target model permits it. Reversed events remain historical records and are not silently deleted.
- Source scan/refusal/audit events map to target access refusals and append-only audit records where the target action has an unambiguous equivalent. Unsupported source-only fields are retained in a non-sensitive migration report, not discarded silently.
- Existing password hashes are imported only if their Argon2 parameters are compatible with the target verifier. Otherwise the user is imported with a forced password reset; plaintext passwords are never created or stored.

## Importer contract

The importer must:

1. require an explicit source export and target database URL;
2. run only against a target database selected by the operator;
3. validate source and target versions before writing;
4. support `--dry-run` with no target writes;
5. be idempotent by stable source UUID and a migration batch identifier;
6. fail closed on QR collisions, guest ownership violations, impossible capacities, invalid UUIDs, and ambiguous user mappings;
7. emit only counts, IDs safe for operators, fingerprints, and structured error codes;
8. write a migration report containing source counts, imported counts, skipped counts, rejected counts, and invariant results;
9. never update or delete the source database.

## Backup contract

Before any production replacement:

- create a PostgreSQL custom-format dump of the current production database;
- create a SHA-256 checksum and verify it immediately;
- create a separate archive of required non-database assets if the new system needs them;
- record the source image versions and migration state;
- copy the verified artifacts to a local operator-controlled backup directory outside Git;
- prove that the dump can be listed and restored into a disposable PostgreSQL instance.

The old production containers are not stopped until these checks pass.

## Cutover contract

Production replacement is allowed only after:

- backup checksum and restore rehearsal pass;
- dry-run and real import into a disposable target pass;
- migrated target tests pass for authentication, QR exactness, guests, tables, statuses, check-ins, concurrency, idempotency, permissions, audit, and Web login;
- the new backend and Web images build successfully;
- the new backend readiness endpoint and Web health route pass;
- an operator-approved rollback command is prepared and tested;
- final source/target row counts and business invariants are recorded.

The public domain is switched only after the new API and Web are running together. The old stack remains recoverable until post-cutover smoke tests pass.

## Testing

Tests must cover:

- source export integrity and checksum verification;
- deterministic mapping of email to target username;
- role and membership conversion;
- exact case-sensitive QR preservation and duplicate rejection;
- stable guest ownership and UUID preservation;
- table capacity and assigned invitation capacity;
- invitation statuses and admitted counts;
- historical and reversed check-ins;
- audit append-only behavior;
- importer replay/idempotency;
- API login, `/me`, refresh/logout behavior on the migrated target;
- Web login and protected route behavior through the new backend.

## Explicit non-goals

- No Android RemoteRepository work.
- No production data deletion before the cutover gates pass.
- No plaintext secret or QR export in Git.
- No runtime compatibility layer that keeps the old schema as a dependency.
