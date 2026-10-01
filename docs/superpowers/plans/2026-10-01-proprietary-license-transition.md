# HappiGuest Proprietary License Transition Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make future HappiGuest releases proprietary and keep original HappiGuest business/source code closed while preserving all third-party license obligations.

**Architecture:** Replace the repository-wide AGPL notice for original HappiGuest code with a proprietary license, keep third-party software under its original licenses, document the resulting compliance model, and add a CI guard that blocks newly introduced strong-copyleft/source-available npm dependencies while flagging weak-copyleft packages for review. No application behavior, API contract, database schema, deployment behavior, or build dependency versions are changed.

**Tech Stack:** Kotlin/JDK 21, Android/Compose, Ktor, PostgreSQL, Next.js/TypeScript, npm, GitHub Actions.

**Spec:** User directive dated 2026-10-01: “HappiGuest est un logiciel propriétaire et son code métier reste fermé”.

## Global Constraints

- Do not modify application behavior.
- Do not change dependency versions as part of this transition.
- Do not merge directly to `main`; work only on `legal/proprietary-transition` until review/CI is complete.
- Third-party software remains governed by its own license.
- LGPL dependencies are permitted subject to their own compliance obligations.
- New AGPL, GPL strong-copyleft, SSPL, BUSL/Business Source, Commons Clause, and non-commercial dependencies must be blocked pending explicit review.
- Historical grants under earlier AGPL releases are not purported to be revoked retroactively.

## Review Focus

- Ensure the proprietary license applies only to original HappiGuest code and does not attempt to relicense third-party dependencies.
- Ensure no AGPL source-offer language remains in current project documentation after transition.
- Ensure the npm policy does not falsely classify LGPL as GPL.
- Ensure license CI fails on blocked licenses but only reports weak-copyleft licenses for review.
- Ensure no runtime source or deployment behavior changes are present in the branch.

---

### Task 1: Proprietary licensing documents

**Files:**
- Modify: `LICENSE`
- Modify: `NOTICE`
- Modify: `README.md`
- Create: `THIRD_PARTY_NOTICES.md`
- Create: `docs/legal/OPEN_SOURCE_POLICY.md`
- Create: `docs/legal/PROPRIETARY_TRANSITION.md`

**Interfaces:**
- Consumes: current repository licensing statements and dependency manifests.
- Produces: authoritative licensing/compliance documentation for future releases.

- [ ] Replace AGPL repository license with a proprietary license covering original HappiGuest code only.
- [ ] Preserve third-party license rights explicitly.
- [ ] Update README/NOTICE to remove the AGPL network-source obligation for future proprietary versions.
- [ ] Document known weak-copyleft/compliance-review components.
- [ ] Record the non-retroactive treatment of historical AGPL copies.

### Task 2: npm license policy guard

**Files:**
- Create: `scripts/check-npm-license-policy.mjs`
- Create: `scripts/check-npm-license-policy.test.mjs`
- Create: `.github/workflows/license-policy-ci.yml`

**Interfaces:**
- Consumes: `clients/web/package-lock.json`, `clients/web-organizer/package-lock.json`.
- Produces: CI failure for blocked license classes and review output for weak copyleft.

- [ ] Add tests for permissive, weak-copyleft, and blocked license classes.
- [ ] Verify tests fail before implementation and pass after implementation.
- [ ] Add CI workflow running the unit tests and both lockfile audits.

### Task 3: Verification

**Files:**
- No production-source changes.

**Interfaces:**
- Consumes: Tasks 1–2.
- Produces: reviewable branch/PR with no application runtime changes.

- [ ] Compare branch against `main` and confirm only legal/compliance/CI files changed.
- [ ] Run the policy tests and audit current npm lockfiles.
- [ ] Open a draft PR so repository CI can validate the branch before any merge.
