# HappiGuest Marketing Editorial Positioning Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Reposition the public HappiGuest site as an extensible event-management ecosystem while describing only the V1 capabilities that exist today.

**Architecture:** Keep the existing Next.js page tree, visual components, styling and navigation unchanged. Update only editorial strings and machine-readable metadata in the marketing client, then validate source-wide wording and the production build.

**Tech Stack:** Next.js App Router, TypeScript, React, static metadata, JSON-LD, `public/llms.txt`.

**Spec:** `C:\Users\MonarQue\.codex\attachments\44cc0ee9-491c-4403-90cf-e14aa31fa76e\goal-objective.md`

## Global Constraints

- Do not modify page structure, layout, visual components, colors, spacing, animations, images, navigation or portal behavior.
- Keep the brand promise broad and extensible; describe current invitations, guests, RSVP, accueil and access-control capabilities precisely.
- Do not claim future provider marketplace, venue booking, payments, contracts, full-service planning or global budgeting as available.
- Keep Kolwezi/Lualaba/RDC for origin, local SEO, contact and relevant examples, not as a product boundary.

## Review Focus

- Global metadata and JSON-LD must use the broad ecosystem positioning while remaining factually precise.
- Home and solution messaging must lead with the ecosystem, then explain the current V1.
- Functional pages must retain the actual four current stages and connected spaces.
- Models and local references must not imply geographic or format limitations.
- `llms.txt`, OpenGraph/Twitter descriptions and all public summaries must match the same positioning.

### Task 1: Audit and normalize marketing copy

**Files:**
- Modify: `clients/web-marketing/lib/portals.ts`
- Modify: `clients/web-marketing/lib/seo.ts`
- Modify: `clients/web-marketing/app/layout.tsx`
- Modify: `clients/web-marketing/public/llms.txt`
- Modify: relevant `clients/web-marketing/app/**/page.tsx` and component copy only

- [ ] Search all marketing copy for restrictive definitions and future-feature claims.
- [ ] Replace global and page-level positioning with the approved ecosystem language.
- [ ] Preserve all existing JSX structure, classes, props, links, images and component order.

### Task 2: Verify editorial and structural invariants

- [ ] Confirm no visual-only files changed.
- [ ] Confirm no future capability is presented as available.
- [ ] Run `git diff --check` and a source-wide editorial search.
- [ ] Run marketing lint and production build.
- [ ] Commit the editorial revision with an atomic `content(marketing): ...` message.
