# F1 Web Design System Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Establish and adopt a shared HappiGuest Web foundation across the Operations, Organizer and Guest clients without modifying the public marketing site or changing business/API behavior.

**Architecture:** Keep the existing three Next.js applications independent. Centralize only brand tokens and CSS foundation primitives in `brand/`, import that foundation from each métier client, and adopt the primitives in their shells and guest flow incrementally. No new runtime dependency, shared package, backend change or public-site edit.

**Tech Stack:** Next.js, React, TypeScript, Tailwind CSS v4, shared CSS variables, Vitest, npm scripts already present in each client.

**Spec:** `docs/eventos-v2/45-PLAN-FRONTEND-WEB-EVENTOS-V2.md`, `docs/eventos-v2/46-F0-FRONTEND-BASELINE-TRACEABILITY.md`, `docs/eventos-v2/47-F0-WEB-CAPABILITIES.md`, `docs/eventos-v2/49-F0-WEB-UI-STATES.md`

## Global Constraints

- Do not modify `clients/web-marketing`.
- Preserve existing API calls, navigation, roles, session handling and security boundaries.
- Do not introduce PawaPay access into any client.
- Keep the minimum layout width at 320 px and support zoom 200 % without horizontal page overflow.
- Preserve reduced-motion behavior and visible keyboard focus.
- Use the backend as the authority for roles and permissions.
- No secrets, QR bearer values or personal data in CSS, tests or logs.

## Review Focus

- 320 px viewport: navigation and controls remain usable without page-level horizontal scrolling.
- 200 % zoom: headers, sidebars, forms and actions do not overlap or hide content.
- Reduced motion: shared transitions do not force animation.
- Keyboard focus: every new shell control has a visible focus indicator.
- Cross-client drift: all three métier clients load the exact same foundation file.

### Task 1: Shared foundation contract

**Files:**
- Create: `brand/happiguest-web-foundation.css`
- Create: `clients/web/tests/design-system-foundation.test.ts`
- Modify: `clients/web/app/globals.css`
- Modify: `clients/web-organizer/src/app/globals.css`
- Modify: `clients/web-guest/src/app/globals.css`

**Interfaces:**
- Produces shared classes: `.hg-skip-link`, `.hg-page`, `.hg-panel`, `.hg-control`, `.hg-focus-ring`, `.hg-muted`, `.hg-eyebrow`.

- [ ] Write a test asserting all three global stylesheets import the same foundation and that required selectors/tokens exist.
- [ ] Run `npm test -- --run clients/web/tests/design-system-foundation.test.ts` from `clients/web` and observe the baseline failure before the import/foundation exists.
- [ ] Add the foundation CSS with accessible focus, control sizing, panel, page, typography and reduced-motion primitives.
- [ ] Import the foundation after the shared token file in all three métier clients.
- [ ] Run the targeted test and verify it passes.
- [ ] Commit `feat(web): add shared HappiGuest foundation styles`.

### Task 2: Operations and Organizer shell adoption

**Files:**
- Modify: `clients/web/app/layout.tsx`
- Modify: `clients/web/app/page.tsx` only if required for the skip link target
- Modify: `clients/web/components/layout/app-layout.tsx`
- Modify: `clients/web-organizer/src/components/organizer-shell.tsx`
- Modify: `clients/web-organizer/src/components/organizer-layout.ts`
- Test: existing layout/navigation tests plus foundation test

**Interfaces:**
- Consumes the classes produced by Task 1.
- Preserves `ProtectedRoute`, `AppHeader`, `AppSidebar`, organizer navigation and logout behavior.

- [ ] Add a keyboard-accessible skip link and stable `main` target to both authenticated shells.
- [ ] Apply shared page/focus/control classes to shell-level controls without changing labels or routes.
- [ ] Keep mobile drawer semantics, escape handling and backdrop behavior unchanged.
- [ ] Run `npm test -- --run`, `npm run typecheck` and `npm run lint` in `clients/web`.
- [ ] Run the same checks in `clients/web-organizer`.
- [ ] Commit `feat(web): adopt shared foundation in operational shells`.

### Task 3: Guest flow adoption

**Files:**
- Modify: `clients/web-guest/src/components/guest-rsvp-flow.tsx`
- Modify: `clients/web-guest/src/app/globals.css` only when required by the shared foundation
- Test: `clients/web-guest/src/components/guest-rsvp-flow.test.tsx`

**Interfaces:**
- Preserves `guestFetch`, token-in-memory handling, RSVP idempotency and current steps.

- [ ] Apply shared foundation classes to the guest page, brand, focus and action controls.
- [ ] Preserve the guest-specific invitation composition and responsive behavior.
- [ ] Add or update component assertions for the guest shell and accessible primary action.
- [ ] Run `npm test`, `npm run typecheck`, `npm run lint` and `npm run build` in `clients/web-guest`.
- [ ] Commit `feat(web): adopt shared foundation in guest flow`.

### Task 4: Cross-client verification and handoff

**Files:**
- Modify: `docs/eventos-v2/46-F0-FRONTEND-BASELINE-TRACEABILITY.md`
- Modify: `docs/eventos-v2/49-F0-WEB-UI-STATES.md` if the adopted classes require clarification
- Create: `docs/eventos-v2/50-F1-WEB-DESIGN-SYSTEM-STATUS.md`

- [ ] Run all available lint, typecheck, test and build commands for the three métier clients.
- [ ] Run `git diff --check` and inspect the exact changed file list.
- [ ] Verify `clients/web-marketing` is unchanged.
- [ ] Document commands actually executed, results, skipped visual checks and remaining responsive/a11y evidence.
- [ ] Perform a fresh whole-branch review before merge.
- [ ] Commit the F1 verification report.

