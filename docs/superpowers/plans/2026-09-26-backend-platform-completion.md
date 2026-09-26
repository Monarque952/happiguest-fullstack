# HappiGuest Backend Platform Completion Plan

## Objective

Stabilize and complete the existing Kotlin/Ktor backend as an autonomous API-first platform baseline before any new web, guest, vendor, or Android client work. `main` remains the production branch and is changed only through a reviewed pull request after all gates pass.

## Scope

Included:

- authentication, sessions, password policy, active-user authority and RBAC;
- organizations, events and memberships;
- event-scoped invitations, guests, tables, check-ins, refusals, audit and statistics;
- PostgreSQL migrations, constraints, idempotency and concurrency;
- complete OpenAPI and Bruno HTTP collection;
- Docker, readiness, configuration, secret handling, observability and operational documentation;
- HTTP, PostgreSQL, concurrency, contract and smoke tests.

Explicitly excluded:

- new Android or Web clients;
- RSVP, vendor, tasks, schedule, notifications, files, marketplace and billing domains;
- RemoteRepository changes or client-side synchronization;
- production data reset or destructive migration.

## Stage gates

### Gate 1 — Audit baseline

Inventory every route, schema, migration, permission, environment variable and test. Stop if any production-facing route or migration is undocumented.

### Gate 2 — Contract completeness

OpenAPI must describe every implemented route, request, response, permission, pagination rule and error. A Bruno collection must exercise the same contract without secrets. Stop if a documented endpoint is absent or an implemented endpoint is undocumented.

### Gate 3 — Domain invariants

Prove with tests that event isolation, active memberships, invitation state transitions, guest ownership, QR opacity, capacity, reverse operations and idempotency are enforced by the server and PostgreSQL. Stop on any untested sensitive mutation.

### Gate 4 — Operational readiness

Prove clean migrations, upgrade migrations, health/readiness, bootstrap, password change, token rotation/revocation, rate limiting, redacted logs, Docker startup and controlled backup/restore on a disposable database. Stop if production configuration can start with weak secrets or if an operation has no safe retry/error behavior.

### Gate 5 — Integration validation

Run backend tests, static checks, Docker build, Docker smoke tests and Bruno scenarios against an isolated environment. Android CI must remain green. Stop before merge if any gate is red or only inferred.

### Gate 6 — Release freeze

Create a reviewed PR, verify CI on the merge commit, tag the validated backend baseline, and document remaining product domains. `main` is the only stable branch; no client work is merged as part of this objective.

## Execution order

1. Build the route/schema/permission/migration audit matrix.
2. Add failing tests for every contract or invariant gap found.
3. Implement the smallest backend corrections and append-only migrations.
4. Add and execute the Bruno collection against Docker.
5. Harden configuration, logs, readiness and operational runbooks.
6. Run all local/container/CI validations and create the PR only after evidence exists.

## Required evidence

- clean Git status and diff check;
- backend test, ktlint and build results;
- Android CI result on the final commit;
- Docker image build and isolated compose smoke results;
- Bruno collection result or exact blocked limitation;
- migration version and schema verification;
- no production database or secret touched;
- explicit list of deferred product domains.
