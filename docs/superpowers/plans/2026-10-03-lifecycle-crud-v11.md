# HappiGuest V1.1 — Cycle de vie et administration cohérents Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Compléter les cycles de vie administratifs de HappiGuest sans suppression physique dangereuse, avec un contrat backend, des permissions, des interfaces et des tests cohérents.

**Architecture:** Le backend Kotlin/Ktor reste l’autorité unique. Une migration ajoute l’état d’organisation; les services JDBC valident les transitions dans des transactions et écrivent l’audit. Les portails Web consomment uniquement les nouvelles routes documentées et exposent les actions autorisées avec confirmation explicite.

**Tech Stack:** Kotlin, Ktor, PostgreSQL/Flyway, OpenAPI, Next.js/React/TypeScript, Vitest/Testing Library, Gradle.

**Spec:** `docs/superpowers/specs/2026-10-03-lifecycle-crud-v11-design.md`

## Global Constraints

- Les invitations sont annulées, jamais supprimées.
- Les check-ins sont inversés avec motif, jamais supprimés.
- Les refus d’accès et les audits sont immuables.
- Les utilisateurs sont désactivés, jamais supprimés depuis l’interface métier.
- Les organisations et événements sont archivables/restaurables.
- Une organisation archivée ne peut plus créer d’événement ni recevoir de mutation métier.
- Un événement archivé ne reçoit plus de check-in, invitation, table ou RSVP public.
- Toute mutation métier est limitée au périmètre de rôle et d’organisation/événement de l’acteur.
- Les QR inconnus ne sont jamais journalisés ni affichés en clair.
- Les nouveaux endpoints doivent être ajoutés à l’OpenAPI et aux tests de contrat.

## Review Focus

- Une organisation archivée doit refuser création d’événement, modification et invitation, tout en restant lisible par un administrateur; test dans Task 1.
- La transition d’un événement DRAFT vers ACTIVE doit rester explicite et les dates invalides doivent être refusées; test dans Task 2.
- La réactivation d’une membership ne doit pas créer de doublon ni permettre la réactivation par un acteur non gestionnaire; test dans Task 3.
- Un refus d’accès doit exposer uniquement son empreinte QR et respecter le filtrage événementiel; test dans Task 4.
- Une interface Web doit refléter immédiatement les statuts et les erreurs de permission après mutation et rechargement; tests dans Tasks 5 et 6.

---

### Task 1: Cycle de vie et administration des organisations

**Files:**
- Create: `backend/src/main/resources/db/migration/V10__organization_lifecycle.sql`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/organizations/OrganizationModels.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/organizations/OrganizationService.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/organizations/JdbcOrganizationService.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/organizations/OrganizationRoutes.kt`
- Test: `backend/src/test/kotlin/com/happiguest/backend/organizations/OrganizationLifecyclePostgresTest.kt`

**Interfaces:**
- Produces `OrganizationStatus { ACTIVE, ARCHIVED }`, `UpdateOrganizationRequest(name, slug)`, `GET /organizations`, `PATCH /organizations/{id}`, `POST .../archive`, `POST .../restore`.
- Toutes les mutations prennent l’acteur et le `requestId`, et retournent `OrganizationDto` enrichi avec `status` et `archivedAt`.

- [ ] **Step 1: Write the failing PostgreSQL tests** pour migration par défaut ACTIVE, modification validée, archivage/restauration, refus de création d’événement sur organisation ARCHIVED, permission ADMIN et slug dupliqué.
- [ ] **Step 2: Run the focused test** avec `.gradlew.bat test --tests '*OrganizationLifecyclePostgresTest'` et confirmer les échecs liés aux routes/service absents.
- [ ] **Step 3: Add the Flyway migration** avec les colonnes, contraintes et index exacts définis dans la spec.
- [ ] **Step 4: Implement service and routes** avec validation nom/slug, contrôle ADMIN, verrouillage transactionnel, transitions idempotentes et audit `ORGANIZATION_UPDATED`, `ORGANIZATION_ARCHIVED`, `ORGANIZATION_RESTORED`.
- [ ] **Step 5: Run the focused test** et vérifier que tous les scénarios passent.
- [ ] **Step 6: Commit** `feat: add organization lifecycle management`.

### Task 2: Modification et transitions d’événements

**Files:**
- Modify: `backend/src/main/kotlin/com/happiguest/backend/events/EventModels.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/events/EventService.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/events/JdbcEventService.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/events/EventRoutes.kt`
- Test: `backend/src/test/kotlin/com/happiguest/backend/events/EventLifecyclePostgresTest.kt`

**Interfaces:**
- Produces `UpdateEventRequest(name, startsAt, endsAt)` et `PATCH /api/v1/events/{eventId}`.
- Les transitions archive/restore existantes restent idempotentes, mais refusent les acteurs hors périmètre et les mutations d’événement archivé.

- [ ] **Step 1: Write failing tests** pour modification nominale, dates ISO invalides, fin avant début, événement archivé immuable, organisation archivée et permissions par rôle.
- [ ] **Step 2: Run the focused test** avec `.gradlew.bat test --tests '*EventLifecyclePostgresTest'` et confirmer le RED attendu.
- [ ] **Step 3: Implement validation and PATCH route** en transaction avec audit `EVENT_UPDATED`.
- [ ] **Step 4: Renforcer les garde-fous** de création, archivage/restauration et accès public afin qu’un événement d’organisation archivée ne soit pas opérationnel.
- [ ] **Step 5: Run focused and existing event tests** et vérifier la compatibilité des fixtures.
- [ ] **Step 6: Commit** `feat: complete event lifecycle management`.

### Task 3: Gestion complète des memberships

**Files:**
- Modify: `backend/src/main/kotlin/com/happiguest/backend/memberships/MembershipModels.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/memberships/MembershipService.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/memberships/JdbcMembershipService.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/memberships/MembershipRoutes.kt`
- Test: `backend/src/test/kotlin/com/happiguest/backend/platform/MembershipLifecyclePostgresTest.kt`

**Interfaces:**
- Produces `UpdateEventMembershipRequest(role, expiresAt)` et `PATCH /api/v1/events/{eventId}/memberships/{membershipId}` ainsi que `POST .../{membershipId}/restore`.
- Restore réutilise la membership existante, remet `ACTIVE`, efface `revoked_at` et valide l’expiration.

- [ ] **Step 1: Write failing tests** pour changement de rôle, expiration, réactivation REVOKED/EXPIRED, doublon impossible, auto-révocation interdite et acteur non gestionnaire refusé.
- [ ] **Step 2: Run focused tests** avec `.gradlew.bat test --tests '*MembershipLifecyclePostgresTest'` et confirmer RED.
- [ ] **Step 3: Implement update/restore** avec verrouillage de ligne, validation de rôle, utilisateur actif et audit `MEMBERSHIP_UPDATED`/`MEMBERSHIP_RESTORED`.
- [ ] **Step 4: Run focused and existing membership tests** et vérifier la sélection d’événement côté Android.
- [ ] **Step 5: Commit** `feat: complete event membership lifecycle`.

### Task 4: Utilisateurs détaillés et historique des refus

**Files:**
- Modify: `backend/src/main/kotlin/com/happiguest/backend/users/UserRoutes.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/users/UserService.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/checkins/CheckInRoutes.kt`
- Modify: `backend/src/main/kotlin/com/happiguest/backend/checkins/CheckInService.kt`
- Modify: `backend/src/main/resources/openapi/happiguest.yaml`
- Test: `backend/src/test/kotlin/com/happiguest/backend/users/UserReadPostgresTest.kt`
- Test: `backend/src/test/kotlin/com/happiguest/backend/checkins/AccessRefusalHistoryPostgresTest.kt`

**Interfaces:**
- Produces `GET /api/v1/users/{id}` et `GET /api/v1/access-refusals?page=&size=` avec filtre `eventId` facultatif via contexte `X-Event-ID`.
- Les DTO refus contiennent identité d’invitation non sensible, empreinte QR, motif, agent, appareil et date; jamais la valeur QR brute.

- [ ] **Step 1: Write failing tests** pour lecture ADMIN, refus AGENT/SUPERVISOR adaptés au rôle, pagination, filtre événement, et absence de QR brut.
- [ ] **Step 2: Run focused tests** avec `.gradlew.bat test --tests '*UserReadPostgresTest' --tests '*AccessRefusalHistoryPostgresTest'`.
- [ ] **Step 3: Implement routes/services** avec pagination standard, `X-Event-ID`, permissions et audit inchangé.
- [ ] **Step 4: Update OpenAPI** et exécuter le test de snapshot/contract.
- [ ] **Step 5: Commit** `feat: expose user details and refusal history`.

### Task 5: Clients API et portail administrateur

**Files:**
- Modify: `clients/web/lib/api/events.service.ts`
- Modify: `clients/web/lib/api/users.service.ts`
- Create/Modify: `clients/web/lib/api/refusals.service.ts`
- Modify: `clients/web/types/event.types.ts`
- Modify: `clients/web/types/organization.types.ts`
- Modify: `clients/web/types/user.types.ts`
- Create/Modify: `clients/web/app/organizations/page.tsx`
- Create/Modify: `clients/web/app/organizations/[id]/page.tsx`
- Create/Modify: `clients/web/app/users/[id]/page.tsx`
- Create/Modify: `clients/web/app/access-refusals/page.tsx`
- Test: `clients/web/tests/lifecycle-services.test.ts`
- Test: pages/components concernés sous `clients/web/components/**`

**Interfaces:**
- Les services TypeScript utilisent le client API centralisé et les mêmes types d’état que l’OpenAPI.
- Les pages n’exposent que les actions compatibles avec le rôle et demandent confirmation avant archive/restauration.

- [ ] **Step 1: Write failing service/component tests** pour les nouveaux appels, le mapping des statuts et l’affichage des erreurs 403/409.
- [ ] **Step 2: Run focused Vitest tests** avec `npm --prefix clients/web test -- --run lifecycle-services` et confirmer RED.
- [ ] **Step 3: Implement types/services** et invalidation des caches après mutation.
- [ ] **Step 4: Implement pages and confirmation flows** sans action de suppression physique.
- [ ] **Step 5: Run focused then full web tests/typecheck/lint/build** avec `npm --prefix clients/web test`, `npm run typecheck`, `npm run lint`, `npm run build`.
- [ ] **Step 6: Commit** `feat: expose lifecycle administration in web portal`.

### Task 6: Portail organisateur et qualification multi-client

**Files:**
- Modify: `clients/web-organizer/src/types/**`
- Modify: `clients/web-organizer/src/app/events/[eventId]/settings/page.tsx`
- Modify: `clients/web-organizer/src/app/events/[eventId]/team/page.tsx`
- Modify: `clients/web-organizer/src/lib/api.ts`
- Test: `clients/web-organizer/src/app/events/[eventId]/settings/page.test.tsx`
- Test: `clients/web-organizer/src/app/events/[eventId]/team/page.test.tsx`
- Modify: `scripts/production-e2e-qualification.mjs`

**Interfaces:**
- Le portail expose l’édition d’événement, la modification/réactivation de membership et reflète les réponses backend après rechargement.
- Le smoke E2E crée une organisation/événement temporaire, teste ces mutations, puis révoque le lien, annule l’invitation, supprime la table et archive l’événement et l’organisation.

- [ ] **Step 1: Write failing UI tests** pour édition d’événement, changement de rôle, restauration et affichage des états non actifs.
- [ ] **Step 2: Run focused tests** avec `npm --prefix clients/web-organizer test -- --run settings team`.
- [ ] **Step 3: Implement organizer API calls and UI** avec confirmation, messages d’erreur lisibles et rafraîchissement cohérent.
- [ ] **Step 4: Extend production E2E fixture** aux nouveaux endpoints et à l’archivage organisationnel; ne jamais imprimer de secret ou QR.
- [ ] **Step 5: Run all web tests, smoke tests and Android tests**; vérifier aucun impact sur l’application mobile.
- [ ] **Step 6: Commit** `feat: complete organizer lifecycle workflows`.

### Task 7: Intégration, revue et déploiement contrôlé

**Files:**
- Modify: `.github/workflows/*.yml` uniquement si nécessaire pour les nouveaux tests.
- Modify: `docs/API_GAPS.md` ou documentation équivalente pour supprimer les écarts résolus.
- Test: suites backend, web, organizer, guest et Android.

- [ ] **Step 1: Run all backend tests** avec `.gradlew.bat test`.
- [ ] **Step 2: Run all client checks** : tests, typechecks, lint et builds des portails.
- [ ] **Step 3: Run `git diff --check` et les scans de secrets** sans afficher de credentials.
- [ ] **Step 4: Run production public smoke et qualification E2E** avec fixture temporaire et vérifier le nettoyage.
- [ ] **Step 5: Review migration, permissions, OpenAPI et diff complet** avant commit final.
- [ ] **Step 6: Commit** `chore: finalize lifecycle v1.1`.
- [ ] **Step 7: Push sur une branche `monarque/`, ouvrir une PR, attendre tous les workflows verts, fusionner dans `main`, supprimer la branche distante et ne pas déployer de runtime avant validation des checks.

## Vérification du plan

- Couverture : chaque section de la spécification est couverte par au moins une tâche.
- Cohérence : les DTO, routes et noms de tests sont alignés entre les tâches backend et clients.
- Risques : transitions d’état, permissions, dates invalides, doublons, fuite de QR et absence d’événement actif sont explicitement testés.
- Proportion : les tâches restent séparées par sous-système et chaque tâche possède un cycle RED/GREEN/commit.
