# HappiGuest Web Admin Integration Design

## Goal

Integrate the supplied Next.js administration and access-control client into the HappiGuest monorepo as `clients/web`, without changing the Android application or backend behavior, and leave a reproducible, tested web client ready for later UX refinement.

## Confirmed constraints

- `main` remains untouched until the branch is fully validated.
- The backend API and its OpenAPI contract remain the source of truth.
- No endpoint, persistence layer, authentication rule, or business rule is invented in the web client.
- No real credentials, tokens, `.env.local`, generated build output, or temporary files enter Git.
- Existing Android and backend CI must remain green.
- Visual optimization is explicitly deferred until integration correctness is proven.

## Current ZIP findings

The supplied archive contains a substantial Next.js App Router client with authentication, event context, invitations, tables, users, check-ins, audit, statistics, tests, and an API proxy. It also contains `.env.local`, Google AI Studio/Gemini metadata and dependencies, an unnecessary Firebase CLI dependency, no `package-lock.json`, and a build configuration that ignores ESLint during `next build`. These artifacts are excluded or corrected during integration.

## Integration design

The client will live under `clients/web` beside the existing reference clients. The imported application will retain its existing component boundaries initially to minimize behavioral risk. Its HTTP client will use the existing HappiGuest OpenAPI paths, event context, correlation headers, pagination metadata, and idempotency semantics. The production API URL will be configuration-only; the checked-in examples will contain placeholders or the documented public URL, never credentials.

The server-side Next.js proxy will be the default browser path so the backend origin is not unnecessarily exposed to client-side code. Direct API access remains an explicit development option only when configured. The existing session behavior will be audited and tested during integration; no backend change is required in this phase.

Role guards will be verified at page boundaries and action boundaries. Sensitive QR values remain hidden for unauthorized roles. Existing API errors must remain distinguishable from empty results and must offer retry where the client already supports it.

## Acceptance criteria

- `clients/web` installs reproducibly with the selected package manager.
- No secret-like file or AI Studio/Gemini artifact remains in the integrated client.
- TypeScript, lint, unit tests, and production build pass.
- Authentication, event selection, role guards, pagination, idempotency, QR visibility, and network-error states have targeted tests.
- The app starts locally against the configured HappiGuest API without a fake backend.
- Android and backend source trees remain unchanged.
- Documentation explains setup, configuration, API contract, and known API gaps.
