# Organizer Client Finalization Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Finalize the organizer web client against the approved portal specification and acceptance criteria without changing Android, production data, or unrelated backend behavior.

**Architecture:** Keep the existing Next.js client and API proxy. Add missing user-facing boundary states as local App Router pages, centralize reusable validation/error presentation helpers, and make dense event data usable on small screens with responsive card/list variants while preserving desktop tables. Verify through unit tests, production build, and authenticated production smoke evidence.

**Tech Stack:** Next.js 16, React, TypeScript, Tailwind CSS, Vitest, Docker.

**Spec:** `docs/superpowers/specs/2026-09-27-organizer-web-client.md`

## Global Constraints

- The backend remains the authority for identity, memberships, roles, and mutations.
- No secrets or tokens are added to the repository.
- No Android, operator web client, or production data changes are included.
- Backups and off-site operational gates remain outside this objective by explicit user decision.
- Every behavior change gets a failing test before implementation.

## Review Focus

- Expired sessions must surface a recoverable authentication boundary rather than an empty data state.
- Forbidden and missing event routes must provide an actionable page.
- Mobile users must be able to inspect and act on invitations, tables, and team members without relying on an unreadable wide table.
- Form validation errors must not leave controls permanently pending or erase already loaded data.
- Public and authenticated route boundaries must remain intact after adding error pages.

---

### Task 1: Complete route and error boundaries

**Files:**
- Create: `clients/web-organizer/src/app/403/page.tsx`
- Create: `clients/web-organizer/src/app/error.tsx`
- Create: `clients/web-organizer/src/lib/ui-state.ts`
- Test: `clients/web-organizer/src/lib/ui-state.test.ts`

**Interfaces:**
- Produces `getApiBoundaryMessage(code: string): string` for consistent recoverable messages.

- [ ] Write failing tests for forbidden, not-found, and unknown error mapping.
- [ ] Run the focused test and confirm it fails because the helper is absent.
- [ ] Implement the helper and the 403/error pages with links to the event selector or login.
- [ ] Run the focused test and the full client suite.
- [ ] Commit the boundary changes.

### Task 2: Make dense event views mobile-complete

**Files:**
- Modify: `clients/web-organizer/src/app/events/[eventId]/invitations/page.tsx`
- Modify: `clients/web-organizer/src/app/events/[eventId]/tables/page.tsx`
- Modify: `clients/web-organizer/src/app/events/[eventId]/team/page.tsx`
- Create/modify: focused pure view-model helpers and tests as needed.

**Interfaces:**
- Existing API types and mutation handlers remain unchanged.
- Desktop table/list markup remains available at `md` and above; mobile cards expose the same values and actions.

- [ ] Add tests for mobile-safe row/card data projection and status/action visibility.
- [ ] Run the focused tests and confirm the new expectations fail.
- [ ] Add responsive cards with equivalent fields and actions, without duplicating mutation logic.
- [ ] Run the focused tests and full suite.
- [ ] Verify keyboard focus and no horizontal overflow at 320, 390, 768, and 1440 px.
- [ ] Commit the responsive views.

### Task 3: Harden form and session failure behavior

**Files:**
- Modify: `clients/web-organizer/src/app/login/page.tsx`
- Modify: `clients/web-organizer/src/lib/api.ts`
- Modify: affected form pages only where verification identifies a gap.
- Test: existing API/action tests plus new focused tests.

**Interfaces:**
- `apiFetch` keeps its current signature and remains the only authenticated API entry point.

- [ ] Add failing tests for network failure during login and refresh retry behavior.
- [ ] Implement bounded error handling and stable pending-state cleanup.
- [ ] Run the full unit suite, typecheck, lint, and production build.
- [ ] Commit the reliability changes.

### Task 4: Production qualification and evidence

**Files:**
- Modify: `clients/web-organizer/README.md` and a dated qualification report under `docs/superpowers/reports/`.

- [ ] Run all client tests, typecheck, lint, and build from the final commit.
- [ ] Build and digest-pin the organizer image.
- [ ] Deploy only the organizer service; verify API and PostgreSQL remain healthy.
- [ ] Run public route, session boundary, authenticated event, mutation, and responsive browser checks.
- [ ] Record PASS/OPEN evidence and only then close the goal.
