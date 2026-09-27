# HappiGuest Web Admin Integration Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Integrate and validate the supplied Next.js HappiGuest web client under `clients/web` without changing Android or backend behavior.

**Architecture:** Keep the imported App Router UI and service boundaries, normalize its package/tooling for reproducible builds, and route browser API traffic through the existing Next.js proxy by default. Validate the public API contract and security-sensitive client behavior with focused unit/component tests plus a production build.

**Tech Stack:** Next.js App Router, React, TypeScript strict, Tailwind CSS as supplied, TanStack Query, React Hook Form, Zod, Vitest, ESLint.

**Spec:** `docs/superpowers/specs/2026-09-27-web-admin-integration-design.md`

## Global Constraints

- Do not modify Android or backend behavior.
- Do not import `.env.local`, secrets, credentials, build output, or generated caches.
- Do not retain Google AI Studio/Gemini/Firebase dependencies unless an actual client feature uses them; this client has no such feature.
- Use the existing OpenAPI contract as the only API authority.
- Keep `main` untouched; all work stays on `monarque/integrate-web-admin` until review and validation.
- Preserve QR opacity, case sensitivity, immutability, role-based visibility, event context, pagination, and idempotency semantics.

## Review Focus

- A browser session expires during a mutation: the client must not duplicate a non-idempotent write or show false success.
- An AGENT navigates directly to an ADMIN/SUPERVISOR URL: protected content and sensitive actions must not render.
- The backend is unreachable after data has loaded: old data must remain visible and the UI must expose a retry state, not an empty state.
- A user changes event context while a request is in flight: the request must not silently use the wrong event.
- The supplied archive contains accidental environment or AI Studio artifacts: none may enter the integrated tree or package output.

### Task 1: Import and sanitize the client

**Files:**
- Create: `clients/web/**` from the supplied archive, excluding `.env.local`, generated output, caches, and AI Studio metadata.
- Create: `clients/web/package-lock.json`
- Modify: `clients/web/package.json`
- Modify: `.gitignore`
- Modify: `clients/web/.env.example`
- Test: `clients/web/tests/archive-safety.test.ts`

**Interfaces:**
- Consumes: ZIP source and current repository OpenAPI contract.
- Produces: a self-contained `clients/web` project with no secret-like files and reproducible npm installation.

- [ ] **Step 1: Write the failing archive-safety test** asserting the integrated tree excludes `.env.local`, Gemini/Firebase package references, `node_modules`, `.next`, and credentials.
- [ ] **Step 2: Run the test to verify it fails** because the unclean source is not yet imported/sanitized.
- [ ] **Step 3: Import only the source tree, remove unused AI Studio/Firebase material, normalize scripts and lockfile, and add explicit web ignore rules.**
- [ ] **Step 4: Run the archive-safety test and `npm ci` to verify the sanitized project is reproducible.**
- [ ] **Step 5: Commit** `chore(web): import and sanitize admin client`.

### Task 2: Normalize API configuration and security-sensitive client behavior

**Files:**
- Modify: `clients/web/lib/config.ts`
- Modify: `clients/web/lib/api/client.ts`
- Modify: `clients/web/app/api/v1/[...path]/route.ts`
- Modify: `clients/web/context/auth-context.tsx`
- Modify: `clients/web/context/event-context.tsx`
- Test: `clients/web/tests/api-client.test.ts`
- Test: `clients/web/tests/auth.test.ts`

**Interfaces:**
- Consumes: `ApiError`, `apiClient`, auth services, event membership types.
- Produces: explicit proxy/direct configuration, stable request headers, safe refresh behavior, and deterministic session/event handling.

- [ ] **Step 1: Write failing tests** for default proxy URL construction, one request ID per request, refresh replay rules, event header propagation, and network errors preserving their error type.
- [ ] **Step 2: Run focused tests to verify the expected failures.**
- [ ] **Step 3: Implement the smallest configuration and client changes needed; keep writes non-retried unless they carry an idempotency key.**
- [ ] **Step 4: Run focused tests and the complete web test suite.**
- [ ] **Step 5: Commit** `fix(web): harden API session and event context handling`.

### Task 3: Verify route protection, permissions, data states, and API contract

**Files:**
- Modify: protected page boundaries and affected components only where tests identify a gap.
- Test: `clients/web/tests/permissions.test.ts`
- Test: `clients/web/tests/error-handling.test.ts`
- Test: `clients/web/tests/invitations.test.ts`
- Test: `clients/web/tests/checkins.test.ts`

**Interfaces:**
- Consumes: current role model and OpenAPI operation permissions.
- Produces: tested access behavior for dashboard, invitations, tables, users, check-ins, audit, QR, pagination, and error states.

- [ ] **Step 1: Add failing tests** for direct protected-route access, AGENT QR redaction, pagination beyond 100 items, retry after network failure, and preservation of previous data.
- [ ] **Step 2: Run focused tests to verify failures.**
- [ ] **Step 3: Correct only the identified page/action guards and state handling.**
- [ ] **Step 4: Run focused tests and the full web suite.**
- [ ] **Step 5: Commit** `test(web): cover permissions contract and resilient data states`.

### Task 4: Documentation and integration verification

**Files:**
- Modify: `clients/web/README.md`
- Create: `clients/web/API_GAPS.md` if needed after contract comparison.
- Modify: root `README.md` only to reference the web client.
- Test: `clients/web/tests/contract.test.ts`

**Interfaces:**
- Consumes: final client routes/services and repository OpenAPI.
- Produces: documented setup, environment variables, supported endpoints, known gaps, and a contract smoke test.

- [ ] **Step 1: Write the failing contract test** for the required API base paths and header behavior.
- [ ] **Step 2: Run it to verify the contract gap or missing mapping.**
- [ ] **Step 3: Align the client documentation and mappings without inventing endpoints.**
- [ ] **Step 4: Run YAML/OpenAPI checks, web lint, tests, and production build.**
- [ ] **Step 5: Commit** `docs(web): document integrated admin client contract`.

### Task 5: Whole-branch verification

- [ ] Run `npm ci` in `clients/web`.
- [ ] Run `npm run lint`.
- [ ] Run `npm test`.
- [ ] Run `npm run build`.
- [ ] Run root `git diff --check` and secret/artifact scans.
- [ ] Run the Android and backend validation commands already required by CI.
- [ ] Inspect the final diff and keep `main` unchanged.
- [ ] Commit only any verification-required fix with an atomic message.
