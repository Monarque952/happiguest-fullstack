# Scanner QR caméra du portail opérateur — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ajouter au portail opérateur un vrai parcours de scan QR par caméra, avec fallback manuel, sans modifier le contrat API ni les règles métier backend.

**Architecture:** Isoler l’accès caméra dans un adaptateur testable basé sur `@zxing/browser`, puis l’exposer à un composant d’interface dédié. Le panneau de résolution conservera la responsabilité de la résolution API, des erreurs métier et de la transition vers admission/refus. Le flux caméra n’enverra jamais de vidéo au serveur et émettra une valeur QR au maximum une fois par session de lecture.

**Tech Stack:** Next.js 16, React 19, TypeScript strict, TanStack Query, Vitest, Testing Library, `@zxing/browser`, Tailwind CSS.

**Spec:** `docs/superpowers/specs/2026-10-03-operator-qr-camera-control-design.md`

## Global Constraints

- Le QR reste opaque, exact et sensible à la casse.
- Le flux vidéo reste dans le navigateur et n’est jamais envoyé au backend.
- La résolution continue d’utiliser `POST /api/v1/invitations/resolve`.
- Les permissions d’admission et de refus restent celles du backend.
- Les actions critiques conservent leurs clés d’idempotence.
- Le mode manuel reste disponible lorsque la caméra est indisponible.
- Aucun QR ou bouton de démonstration ne doit être visible en production.
- Aucune modification backend, offline queue ou WebSocket dans ce plan.

## Review Focus

1. Permission caméra refusée : le mode manuel doit rester immédiatement utilisable — test d’intégration du panneau avec l’état `permission-denied`.
2. Double lecture pendant une résolution : une seule valeur doit parvenir au callback — test du verrou de résolution.
3. Caméra absente ou navigateur incompatible : le panneau doit afficher le fallback manuel — test de l’adaptateur et du rendu d’erreur.
4. QR sensible à la casse : la valeur reçue doit être transmise sans normalisation — test de callback avec valeur mixte.
5. Arrêt du flux en quittant ou réinitialisant le contrôle : aucun flux ne doit rester actif — test du nettoyage du composant.

---

## File Map

- Modify: `clients/web/package.json` — ajouter la dépendance de lecture QR.
- Modify: `clients/web/package-lock.json` — verrouiller la dépendance.
- Create: `clients/web/lib/qr/qr-camera-reader.ts` — adapter la bibliothèque caméra vers une interface HappiGuest testable.
- Create: `clients/web/lib/qr/qr-camera-reader.test.ts` — tester la normalisation des erreurs et le contrat de l’adaptateur.
- Create: `clients/web/components/checkins/qr-camera-scanner.tsx` — gérer caméra, permissions, caméra sélectionnée, torche optionnelle et cycle de lecture.
- Create: `clients/web/components/checkins/qr-camera-scanner.test.tsx` — tester les états utilisateur et le nettoyage.
- Modify: `clients/web/components/checkins/qr-resolver-panel.tsx` — intégrer le scan caméra, conserver le manuel et supprimer le QR de référence.
- Create: `clients/web/components/checkins/qr-resolver-panel.test.tsx` — tester la résolution via QR détecté et via saisie manuelle.
- Modify: `clients/web/app/checkins/control/page.tsx` — vérifier l’intégration du nouveau panneau sans changer les transitions métier.

### Task 1: Installer et isoler l’adaptateur QR caméra

**Files:**
- Modify: `clients/web/package.json`
- Modify: `clients/web/package-lock.json`
- Create: `clients/web/lib/qr/qr-camera-reader.ts`
- Create: `clients/web/lib/qr/qr-camera-reader.test.ts`

**Interfaces:**
- Produces `QrCameraErrorCode = 'permission-denied' | 'not-supported' | 'no-camera' | 'camera-error'`.
- Produces `QrCameraDevice = { deviceId: string; label: string }`.
- Produces `QrCameraReaderHandle = { stop: () => void; setTorch: (enabled: boolean) => Promise<boolean> }`.
- Produces `listQrCameras(): Promise<QrCameraDevice[]>`.
- Produces `startQrCamera(options: { video: HTMLVideoElement; deviceId?: string; onDetected: (value: string) => void; onError: (code: QrCameraErrorCode) => void }): Promise<QrCameraReaderHandle>`.

- [ ] **Step 1: Write failing adapter tests**

  Add tests proving that permission denial maps to `permission-denied`, an unavailable media API maps to `not-supported`, device enumeration returns stable IDs/labels, and a detected mixed-case QR is emitted unchanged.

- [ ] **Step 2: Run the focused tests and verify the expected failure**

  Run from `clients/web`: `npm test -- lib/qr/qr-camera-reader.test.ts`

  Expected: FAIL because the adapter module and its exported functions do not yet exist.

- [ ] **Step 3: Add `@zxing/browser` and implement the adapter**

  Install the dependency with the repository package manager, implement the exported types/functions, map browser/media errors to the four public error codes, and ensure `stop()` is safe to call more than once.

- [ ] **Step 4: Run focused tests and verify they pass**

  Run: `npm test -- lib/qr/qr-camera-reader.test.ts`

  Expected: all adapter tests pass with no unhandled media stream.

- [ ] **Step 5: Commit the isolated adapter**

  ```bash
  git add clients/web/package.json clients/web/package-lock.json clients/web/lib/qr
  git commit -m "feat(web): add QR camera reader adapter"
  ```

### Task 2: Build the camera scanner interface

**Files:**
- Create: `clients/web/components/checkins/qr-camera-scanner.tsx`
- Create: `clients/web/components/checkins/qr-camera-scanner.test.tsx`

**Interfaces:**
- Consumes `listQrCameras` and `startQrCamera` from Task 1.
- Exports `QrCameraScannerProps = { disabled?: boolean; onDetected: (value: string) => void; onStatusChange?: (status: QrCameraStatus) => void }`.
- Exports `QrCameraStatus = 'idle' | 'starting' | 'scanning' | 'detected' | 'permission-denied' | 'not-supported' | 'no-camera' | 'camera-error'`.

- [ ] **Step 1: Write failing component tests**

  Add tests for the idle start action, scanning state, permission-denied fallback message, camera list selector when multiple cameras exist, optional torch control, one-shot detection, and cleanup on unmount.

- [ ] **Step 2: Run the focused tests and verify the expected failure**

  Run: `npm test -- components/checkins/qr-camera-scanner.test.tsx`

  Expected: FAIL because the component does not exist.

- [ ] **Step 3: Implement the minimal scanner component**

  Render an accessible video region, explicit start/stop controls, camera selector when applicable, a torch control only when supported, status text for every public error, and call `onDetected` once before stopping the reader. Do not render raw QR values in diagnostic text.

- [ ] **Step 4: Run focused component tests and verify they pass**

  Run: `npm test -- components/checkins/qr-camera-scanner.test.tsx`

  Expected: all scanner states pass and cleanup invokes the reader handle’s `stop()`.

- [ ] **Step 5: Commit the scanner component**

  ```bash
  git add clients/web/components/checkins/qr-camera-scanner.tsx clients/web/components/checkins/qr-camera-scanner.test.tsx
  git commit -m "feat(web): add operator camera QR scanner"
  ```

### Task 3: Integrate camera and manual resolution

**Files:**
- Modify: `clients/web/components/checkins/qr-resolver-panel.tsx`
- Create: `clients/web/components/checkins/qr-resolver-panel.test.tsx`
- Modify: `clients/web/app/checkins/control/page.tsx`

**Interfaces:**
- Consumes `QrCameraScanner` from Task 2.
- Preserves the existing `QrResolverPanelProps` callbacks.
- Preserves `invitationsService.resolveQr` as the only resolution call.

- [ ] **Step 1: Write failing integration tests**

  Add tests proving that a camera detection invokes the same resolution path as manual submission, that a failed camera state leaves the manual form available, that two detections during an active resolution produce one API call, and that the “Tester QR de référence” control is absent.

- [ ] **Step 2: Run focused integration tests and verify the expected failure**

  Run: `npm test -- components/checkins/qr-resolver-panel.test.tsx`

  Expected: FAIL because the panel does not render the camera scanner and still exposes the reference QR action.

- [ ] **Step 3: Integrate the scanner into the resolver panel**

  Add the camera scanner as the primary action, route its exact detected value into the existing `handleResolve` path, preserve manual input and API error rendering, remove the production test button, and reset the scanner when the parent control page resets the resolved invitation.

- [ ] **Step 4: Run focused integration tests and verify they pass**

  Run: `npm test -- components/checkins/qr-resolver-panel.test.tsx`

  Expected: camera and manual flows pass without changing the existing invitation callbacks.

- [ ] **Step 5: Commit the integrated control flow**

  ```bash
  git add clients/web/components/checkins/qr-resolver-panel.tsx clients/web/components/checkins/qr-resolver-panel.test.tsx clients/web/app/checkins/control/page.tsx
  git commit -m "feat(web): integrate camera scanning into access control"
  ```

### Task 4: Responsive and accessibility hardening

**Files:**
- Modify: `clients/web/components/checkins/qr-camera-scanner.tsx`
- Modify: `clients/web/components/checkins/qr-resolver-panel.tsx`
- Modify: `clients/web/components/checkins/qr-camera-scanner.test.tsx`
- Modify: `clients/web/components/checkins/qr-resolver-panel.test.tsx`

**Interfaces:**
- Consumes the public scanner and resolver interfaces from Tasks 2–3.
- Produces the final mobile/tablet/desktop layout and accessible labels.

- [ ] **Step 1: Add failing accessibility assertions**

  Assert that start/stop, camera selection, torch control and manual fallback have accessible names, that status messages use a live region, and that disabled/loading states prevent duplicate actions.

- [ ] **Step 2: Run the focused tests and verify the expected failure**

  Run: `npm test -- components/checkins/qr-camera-scanner.test.tsx components/checkins/qr-resolver-panel.test.tsx`

  Expected: FAIL for any missing labels, live-region semantics or duplicate-action guard.

- [ ] **Step 3: Implement responsive and accessibility adjustments**

  Keep the camera viewport readable on narrow screens, avoid horizontal overflow, make the manual fallback visible without scrolling past the viewport, and preserve keyboard operation on desktop.

- [ ] **Step 4: Run focused tests and verify they pass**

  Run: `npm test -- components/checkins/qr-camera-scanner.test.tsx components/checkins/qr-resolver-panel.test.tsx`

  Expected: all focused tests pass.

- [ ] **Step 5: Commit the final UX hardening**

  ```bash
  git add clients/web/components/checkins/qr-camera-scanner.tsx clients/web/components/checkins/qr-resolver-panel.tsx clients/web/components/checkins/*.test.tsx
  git commit -m "fix(web): harden QR control responsive states"
  ```

### Task 5: Full verification and release readiness

**Files:**
- No product code expected unless verification reveals a regression.

- [ ] **Step 1: Run the complete portal test suite**

  Run from `clients/web`: `npm test`

  Expected: the complete suite passes with zero failures.

- [ ] **Step 2: Run static verification**

  Run: `npm run typecheck` and `npm run lint`

  Expected: both commands exit with code 0.

- [ ] **Step 3: Run the production build**

  Run: `npm run build`

  Expected: Next.js production build exits with code 0 and includes `/checkins/control`.

- [ ] **Step 4: Perform manual browser checks**

  Verify the control page at mobile, tablet and desktop widths; verify camera permission denied, no camera, camera selection, torch availability, a valid QR, an unknown QR and manual fallback. Use a disposable/test invitation only and do not expose real QR values in logs or screenshots.

- [ ] **Step 5: Review Git state and deployment handoff**

  Run `git diff --check`, `git status --short --branch` and `git log --oneline -8`. Confirm only intended commits are present, the pre-existing generated `clients/web-guest/next-env.d.ts` change remains untouched, and no deployment is performed until production approval is explicitly handled in the next release step.

- [ ] **Step 6: Commit any verification-only documentation if needed**

  Do not create a release commit for a clean verification. If manual checks reveal an issue, add a focused regression test before making the corresponding fix.

## Spec Coverage Check

- Camera scanning and manual fallback: Tasks 1–3.
- Permission, unsupported browser and no-camera states: Tasks 1–2 and 4.
- Exact QR preservation and no raw QR logging: Tasks 1 and 3.
- Single detection and cleanup: Tasks 2–3.
- Responsive and accessible UI: Task 4.
- Existing business outcomes and API contract: Task 3.
- Full verification and production readiness: Task 5.
- Explicitly excluded offline, WebSockets, backend changes and QR generation: Global Constraints; no task introduces them.
