# Unified Web Login Experience Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Rebuild the web and organizer login screens as one high-quality, responsive HappiGuest experience while preserving every existing authentication behavior.

**Architecture:** Each independently deployable Next.js client will own a small login-shell component so neither client gains a runtime dependency on the other. Both shells will use the same layout contract, palette, spacing rhythm, logo treatment, typography fallback, and responsive breakpoints; only the portal-specific copy and existing auth integration will differ.

**Tech Stack:** Next.js 16, React 19, TypeScript, Tailwind CSS v4, Vitest, Testing Library, existing `lucide-react` icons.

**Spec:** `docs/superpowers/specs/2026-10-03-unified-web-login-design.md`

## Global Constraints

- No endpoint, payload, cookie, session-storage, or redirect behavior changes.
- `clients/web` keeps `useAuth`, `deviceId: 'happiguest-web-client'`, current validation, errors, and redirect to `/`.
- `clients/web-organizer` keeps `POST /api/auth/login`, existing error mapping, `router.replace('/events')`, `router.refresh()`, and return-path compatibility.
- The form must not be enclosed in a bordered/shadowed card.
- The shell must use at least `100dvh`, avoid horizontal overflow, and remain usable at narrow mobile, tablet, desktop, and browser zoom sizes.
- Only login pages/components, client-local style tokens, and focused login tests may change.

## Review Focus

- Empty or invalid credentials: existing field validation remains visible and submission is not sent; covered by each client’s login render test.
- API/network failure: the existing error surface remains accessible and retry/submission behavior remains available; covered by each client’s error test.
- Pending submission: fields and action are disabled without layout shift; covered by each client’s pending-state test.
- Narrow viewport: the two-zone shell stacks without horizontal overflow and keeps the form readable; covered by shell class assertions and production build verification.
- Authenticated web-admin user: the existing redirect still goes to `/`; covered by preserving the page-level redirect test/behavior during implementation.

---

### Task 1: Rebuild the operations login experience

**Files:**
- Create: `clients/web/components/auth/login-shell.tsx`
- Modify: `clients/web/components/auth/login-form.tsx`
- Modify: `clients/web/app/login/page.tsx`
- Modify: `clients/web/app/globals.css`
- Test: `clients/web/components/auth/login-form.test.tsx`

**Interfaces:**
- Consumes: existing `useAuth().login`, `StateError`, `next/navigation`, and `icon.svg`.
- Produces: an accessible operations login with the shared shell structure and unchanged login side effects.

- [ ] **Step 1: Write the failing operations login tests**

  Add focused Testing Library tests that render the real `LoginForm` with only the unavoidable auth/router boundaries stubbed and assert:

  - the role copy identifies “Opérations et accueil terrain” and the form exposes accessible username/password labels;
  - submitting valid values trims the username and calls `login` with the existing `deviceId`;
  - a rejected login renders the existing error component/title and leaves a retry-capable state;
  - the rendered shell includes the full-height responsive layout markers and no card-specific `shadow`/rounded container around the form.

- [ ] **Step 2: Run the focused tests and verify the expected RED state**

  Run `npm test -- --run clients/web/components/auth/login-form.test.tsx` from `clients/web`.

  Expected: FAIL because the new portal copy, shell structure, and testable layout are not implemented yet.

- [ ] **Step 3: Implement the operations shell and visual form**

  Create `LoginShell` with a two-zone desktop layout that stacks on mobile, a brand/context region, a borderless form region, the circular HappiGuest logo, generous spacing, visible focus states, and the operations-specific copy. Move only presentation markup/classes in `LoginForm`; retain its schema, `useAuth` call, `deviceId`, error handling, and `router.push('/')`. Add only the client-local color/typography tokens needed by the shell to `globals.css`.

- [ ] **Step 4: Run the focused tests and then the complete web test suite**

  Run `npm test -- --run clients/web/components/auth/login-form.test.tsx`, then `npm test` from `clients/web`.

  Expected: focused tests and the complete existing web suite pass with no authentication behavior regressions.

- [ ] **Step 5: Run web typecheck and lint**

  Run `npm run typecheck` and `npm run lint` from `clients/web`.

  Expected: both commands exit successfully.

- [ ] **Step 6: Commit the operations login implementation**

  ```bash
  git add clients/web/app/login/page.tsx clients/web/app/globals.css clients/web/components/auth/login-form.tsx clients/web/components/auth/login-shell.tsx clients/web/components/auth/login-form.test.tsx
  git commit -m "feat(web): redesign operations login experience"
  ```

### Task 2: Rebuild the organizer login experience on the same visual contract

**Files:**
- Create: `clients/web-organizer/src/components/auth/login-shell.tsx`
- Modify: `clients/web-organizer/src/app/login/page.tsx`
- Modify: `clients/web-organizer/src/app/globals.css`
- Test: `clients/web-organizer/src/app/login/login-page.test.tsx`

**Interfaces:**
- Consumes: existing organizer `Alert`, `Button`, `Input`, `appPath`, `getLoginErrorMessage`, and router behavior.
- Produces: an accessible organizer login with the same shell geometry and visual language as Task 1.

- [ ] **Step 1: Write the failing organizer login tests**

  Add focused tests that render the page with the existing router and fetch boundaries stubbed and assert:

  - the role copy identifies “Espace organisateur” and explains event preparation/invite management;
  - submit sends the same username/password payload to `appPath('/api/auth/login')`;
  - a non-OK response renders the existing mapped error message;
  - a successful response still calls `router.replace('/events')` and `router.refresh()`;
  - pending state disables the action and the shell uses the same full-height, borderless, responsive markers as the operations login.

- [ ] **Step 2: Run the focused tests and verify the expected RED state**

  Run `npm test -- --run src/app/login/login-page.test.tsx` from `clients/web-organizer`.

  Expected: FAIL because the new shell and organizer copy are not implemented yet.

- [ ] **Step 3: Implement the organizer shell integration**

  Create the same structural shell contract as Task 1 with organizer-specific copy, then place the existing controlled fields and submit logic inside its borderless form region. Preserve `fetch`, payload, error mapping, pending lifecycle, `router.replace('/events')`, `router.refresh()`, and all existing return-path behavior. Align organizer-local tokens with the public HappiGuest palette while keeping its existing global application styles intact.

- [ ] **Step 4: Run focused tests and the complete organizer test suite**

  Run `npm test -- --run src/app/login/login-page.test.tsx`, then `npm test` from `clients/web-organizer`.

  Expected: focused tests and the complete organizer suite pass.

- [ ] **Step 5: Run organizer typecheck and lint**

  Run `npm run typecheck` and `npm run lint` from `clients/web-organizer`.

  Expected: both commands exit successfully.

- [ ] **Step 6: Commit the organizer login implementation**

  ```bash
  git add clients/web-organizer/src/app/login/page.tsx clients/web-organizer/src/app/globals.css clients/web-organizer/src/components/auth/login-shell.tsx clients/web-organizer/src/app/login/login-page.test.tsx
  git commit -m "feat(organizer): harmonize login experience"
  ```

### Task 3: Cross-client production and responsive verification

**Files:**
- Modify: only files required by verified failures from Tasks 1–2.
- Test: existing client test suites and production build outputs.

**Interfaces:**
- Consumes: the completed login shells from Tasks 1–2.
- Produces: verified production builds and a reviewable diff limited to the login scope.

- [ ] **Step 1: Run both production builds**

  Run `npm run build` from `clients/web`, then `npm run build` from `clients/web-organizer`.

  Expected: both Next.js production builds exit successfully.

- [ ] **Step 2: Run the final scoped verification**

  Run the complete `npm test`, `npm run typecheck`, and `npm run lint` commands in both clients, then run `git diff --check` and `git status --short`.

  Expected: all checks pass, no whitespace errors exist, and the only tracked changes are the two login refactors, their local shell/style support, tests, and the plan/spec documents.

- [ ] **Step 3: Perform the visual review at three viewport classes**

  Start each client’s development server if needed and inspect `/login` at a narrow mobile viewport, tablet viewport, and wide desktop viewport. Confirm the desktop two-zone balance, mobile stacking, touch target spacing, no horizontal scroll, readable error/pending states, and absence of a form card.

- [ ] **Step 4: Commit only verified follow-up fixes**

  If visual or build verification finds a regression, add a focused failing test first, fix the smallest affected login-scope file, rerun both client suites, and commit with `fix(login): ...`. Otherwise leave the two implementation commits unchanged.

