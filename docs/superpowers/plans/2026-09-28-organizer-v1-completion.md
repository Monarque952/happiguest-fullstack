# HappiGuest Organizer V1 Completion Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Finaliser le client web Organizer pour couvrir les parcours V1 de gestion d’événements, invitations, invités, tables, équipe et pilotage, sans opération lourde côté navigateur ni régression du back-office.

**Architecture:** Le client Next.js reste un BFF léger : les pages appellent `apiFetch`, le proxy serveur porte les cookies HttpOnly et transmet le contexte `X-Event-ID`, tandis que le backend reste l’autorité pour les permissions, transitions et agrégations. Les listes utilisent la pagination et la recherche serveur ; les mutations rechargent ou mettent à jour uniquement le contexte concerné.

**Tech Stack:** Next.js 16, React 19, TypeScript, Tailwind CSS, composants locaux inspirés de shadcn/ui, Vitest/Testing Library, Ktor/Kotlin/PostgreSQL pour les éventuels contrats backend ciblés, Docker.

**Spec:** `docs/superpowers/specs/2026-09-28-organizer-v1-completion-design.md`

## Global Constraints

- Aucun accès direct à PostgreSQL depuis le client.
- Aucun changement destructif de base de données.
- Aucun test mutatif contre la production.
- Aucun chargement global non paginé d’invitations, membres, tables ou historiques.
- Les recherches, pages et agrégations lourdes restent côté API/PostgreSQL.
- Le client conserve les données déjà affichées lorsqu’une requête échoue et affiche une action Réessayer.
- Le QR est fourni par l’organisateur, opaque, exact et jamais généré par le client.
- Les Guest IDs existants restent stables lors des modifications.
- Les permissions sensibles sont vérifiées par le backend.
- Le back-office `clients/web` et Android ne doivent pas être fonctionnellement modifiés.
- Chaque tâche se termine par son test ciblé et un commit atomique.

## Review Focus

- Réponse paginée supérieure à 50 invitations : le client ne doit ni tronquer silencieusement ni télécharger toute la collection.
- Session expirée pendant une mutation : une seule tentative de refresh, puis message de reconnexion sans boucle.
- Erreur réseau après données chargées : les anciennes données restent visibles et l’interface propose Réessayer.
- Guest ID d’une autre invitation : le backend doit refuser la mutation et l’interface doit afficher l’erreur sans modifier l’état local.
- QR contenant des caractères réservés : il doit rester inchangé et ne jamais apparaître dans une URL ou un log.

---

### Task 1: Stabiliser la fondation de session, API et états d’interface

**Files:**
- Modify: `clients/web-organizer/src/lib/api.ts`
- Modify: `clients/web-organizer/src/lib/session.ts`
- Modify: `clients/web-organizer/src/lib/auth-guard.ts`
- Modify: `clients/web-organizer/src/app/login/page.tsx`
- Modify: `clients/web-organizer/src/app/profile/page.tsx`
- Create: `clients/web-organizer/src/components/async-state.tsx`
- Test: `clients/web-organizer/src/lib/api.test.ts`
- Test: `clients/web-organizer/src/lib/session.test.ts`
- Test: `clients/web-organizer/src/lib/auth-guard.test.ts`

**Interfaces:**
- `apiFetch<T>(path, init?, context?)` reste l’unique point d’appel HTTP des pages.
- Ajouter un mapping explicite des erreurs `401`, `403`, `429`, `5xx`, `NETWORK_ERROR`.
- Les composants de liste reçoivent `data`, `loading`, `error` et `onRetry` sans déplacer la logique réseau dans les composants UI.

- [ ] Écrire les tests rouges pour refresh unique, session expirée, conservation des données et parcours `mustChangePassword`.
- [ ] Vérifier que les tests échouent pour la raison attendue.
- [ ] Implémenter la fondation minimale sans introduire de cache global ni de retry automatique non borné.
- [ ] Ajouter le parcours de changement obligatoire avant l’accès à `/events`.
- [ ] Exécuter les tests ciblés puis toute la suite Organizer.
- [ ] Commit: `fix(organizer): harden session and async error states`.

### Task 2: Compléter le cycle de vie des événements

**Files:**
- Modify: `clients/web-organizer/src/app/events/page.tsx`
- Modify: `clients/web-organizer/src/app/events/[eventId]/settings/page.tsx`
- Modify: `clients/web-organizer/src/app/events/[eventId]/layout.tsx`
- Create: `clients/web-organizer/src/app/events/new/page.tsx`
- Modify/Create: `clients/web-organizer/src/lib/api.ts`
- Test: `clients/web-organizer/src/lib/event-actions.test.ts`
- Backend only if required: `backend/src/main/kotlin/com/happiguest/backend/events/*`, `backend/src/test/kotlin/com/happiguest/backend/events/*`

**Interfaces:**
- Utiliser `GET /api/v1/me/events` pour la sélection.
- Utiliser `POST /api/v1/organizations/{organizationId}/events` pour la création uniquement après obtention d’un contexte d’organisation autorisé.
- Utiliser `GET /api/v1/events/{eventId}`, `POST /archive` et `POST /restore` pour les paramètres.

- [ ] Écrire les tests rouges pour création, événements archivés, changement d’événement et erreur de contexte.
- [ ] Ajouter le formulaire de création avec validation locale légère et soumission serveur.
- [ ] Garder la liste d’événements paginée/bornée selon le contrat, sans précharger les dashboards.
- [ ] Ajouter confirmations et états pending pour archivage/restauration.
- [ ] Ajouter ou corriger uniquement les tests HTTP/RBAC backend nécessaires.
- [ ] Exécuter tests Organizer et tests backend ciblés.
- [ ] Commit: `feat(organizer): complete event lifecycle`.

### Task 3: Finaliser tables et affectation événementielle

**Files:**
- Modify: `clients/web-organizer/src/app/events/[eventId]/tables/page.tsx`
- Modify: `clients/web-organizer/src/app/events/[eventId]/invitations/page.tsx`
- Create: `clients/web-organizer/src/app/events/[eventId]/tables/[tableId]/page.tsx`
- Modify: `clients/web-organizer/src/lib/api.ts`
- Test: `clients/web-organizer/src/lib/table-actions.test.ts`

**Interfaces:**
- `GET/POST/PATCH/DELETE /api/v1/tables` avec `X-Event-ID`.
- `GET /api/v1/tables/{id}` pour le détail.
- L’affectation utilise le `tableId` du DTO PATCH invitation ; aucune liste complète n’est filtrée en mémoire.

- [ ] Écrire les tests rouges pour création, édition, suppression refusée si la table est utilisée et affectation d’une invitation.
- [ ] Ajouter édition et détail de table avec confirmation de suppression.
- [ ] Ajouter un sélecteur de table chargé par l’API dans le formulaire d’invitation.
- [ ] Recharger uniquement la page courante après mutation et conserver les données en cas d’échec.
- [ ] Tester `assignedGuestsCount` et la capacité affichée sans recalcul local approximatif.
- [ ] Commit: `feat(organizer): complete table management`.

### Task 4: Finaliser invitations, invités et états métier

**Files:**
- Modify: `clients/web-organizer/src/app/events/[eventId]/invitations/page.tsx`
- Create: `clients/web-organizer/src/app/events/[eventId]/invitations/[invitationId]/page.tsx`
- Create: `clients/web-organizer/src/app/events/[eventId]/invitations/[invitationId]/edit/page.tsx`
- Create: `clients/web-organizer/src/components/invitation-form.tsx`
- Modify: `clients/web-organizer/src/lib/organizer-actions.ts`
- Modify: `clients/web-organizer/src/lib/api.ts`
- Test: `clients/web-organizer/src/lib/organizer-actions.test.ts`
- Test: `clients/web-organizer/src/lib/invitation-form.test.tsx`

**Interfaces:**
- `GET /api/v1/invitations/{id}` et `PATCH /api/v1/invitations/{id}`.
- `POST /block`, `/unblock`, `/cancel` avec raison obligatoire selon le contrat.
- Les invités utilisent `{ id?: string, name: string }`; un ID existant est envoyé tel quel, un invité nouveau n’envoie pas d’ID.

- [ ] Écrire les tests rouges pour renommage, suppression, réordonnancement, nouvel invité, QR exact et capacité configurable.
- [ ] Construire un formulaire réutilisable avec une ligne éditable par invité et `tableId` contrôlé.
- [ ] Ne jamais rendre le `qrValue` complet aux rôles non autorisés ; afficher une représentation masquée si le DTO l’exige.
- [ ] Ajouter les actions de statut avec confirmation, pending, erreur récupérable et rechargement serveur.
- [ ] Ajouter pagination réelle avec `page`, `size`, `hasNext` et navigation explicite.
- [ ] Vérifier `SINGLE=1`, `COUPLE>=1`, `GROUP>=1` sans hardcode métier du couple.
- [ ] Exécuter les tests ciblés et toute la suite Organizer.
- [ ] Commit: `feat(organizer): complete invitation workflows`.

### Task 5: Compléter équipe et répertoire événementiel sécurisé

**Files:**
- Modify: `clients/web-organizer/src/app/events/[eventId]/team/page.tsx`
- Modify: `clients/web-organizer/src/lib/api.ts`
- Backend only if required: `backend/src/main/kotlin/com/happiguest/backend/memberships/*`, `backend/src/main/kotlin/com/happiguest/backend/users/*`
- Test: `clients/web-organizer/src/lib/team-actions.test.ts`
- Test: `backend/src/test/kotlin/com/happiguest/backend/memberships/*`

**Interfaces:**
- Conserver `GET/POST /api/v1/events/{eventId}/memberships` et `POST /revoke`.
- Si la recherche manque, ajouter un endpoint événementiel minimal du type `GET /api/v1/events/{eventId}/user-directory?query=&page=&size=` renvoyant uniquement `id`, `username`, `displayName`, `active`, sans hash ni données sensibles.

- [ ] Écrire le test rouge de recherche bornée et de refus d’un utilisateur hors organisation.
- [ ] Implémenter le contrat backend seulement si l’audit confirme son absence, avec tests HTTP/RBAC.
- [ ] Remplacer la saisie libre d’UUID par une recherche avec résultats limités et sélection explicite.
- [ ] Ajouter rôle, expiration éventuelle, confirmation de révocation et reprise sur erreur.
- [ ] Commit: `feat(organizer): secure event team management`.

### Task 6: Ajouter pilotage, historique et pagination sans surcharge navigateur

**Files:**
- Create: `clients/web-organizer/src/app/events/[eventId]/history/page.tsx`
- Create: `clients/web-organizer/src/app/events/[eventId]/activity/page.tsx`
- Modify: `clients/web-organizer/src/app/events/[eventId]/page.tsx`
- Modify: `clients/web-organizer/src/components/organizer-shell.tsx`
- Modify: `clients/web-organizer/src/lib/api.ts`
- Backend only if required: `backend/src/main/kotlin/com/happiguest/backend/checkins/*`
- Test: `clients/web-organizer/src/lib/history-actions.test.ts`
- Test: `backend/src/test/kotlin/com/happiguest/backend/checkins/*`

**Interfaces:**
- `GET /api/v1/statistics/dashboard` pour les agrégats.
- `GET /api/v1/check-ins` avec filtres, page et size côté serveur.
- Si la V1 expose l’historique des refus, ajouter `GET /api/v1/access-refusals` avec le même bornage, le contexte événementiel et les permissions serveur ; la route d’écriture existante ne doit pas être modifiée.
- `GET /api/v1/audit` uniquement si la permission événementielle le permet ; sinon ne pas afficher une route inutilisable.

- [ ] Écrire les tests rouges pour pagination, filtres, permissions et conservation de la page lors d’une erreur.
- [ ] Ajouter les pages d’historique avec paramètres URL bornés et résultats paginés.
- [ ] Ajouter activité récente sans demander toute l’audit-log.
- [ ] Ajouter navigation uniquement pour les capacités autorisées par le backend.
- [ ] Commit: `feat(organizer): add event history and activity views`.

### Task 7: Validation intégrée, responsive et livraison

**Files:**
- Modify: `clients/web-organizer/src/app/globals.css` seulement si une correction responsive est démontrée
- Create/Modify: tests E2E sous `clients/web-organizer/e2e/*`
- Modify: `clients/web-organizer/README.md`
- Modify: `BACKEND_INTEGRATION.md` uniquement si un contrat a changé
- Modify: `.github/workflows/organizer-web-ci.yml` uniquement si nécessaire

- [ ] Ajouter des scénarios E2E non destructifs sur session, événement, invitation, table, équipe et erreur réseau.
- [ ] Vérifier les largeurs mobile, tablette et desktop avec aucune barre de défilement horizontale non intentionnelle.
- [ ] Exécuter `npm test`, `npm run typecheck`, `npm run lint` et `npm run build` pour Organizer.
- [ ] Exécuter les tests backend et validations Android existantes si aucun environnement externe ne les bloque.
- [ ] Construire et démarrer l’image Docker Organizer avec `HAPPIGUEST_API_BASE_URL` explicitement configurée.
- [ ] Effectuer uniquement les smoke tests production non mutatifs et vérifier le back-office existant.
- [ ] Inspecter `git diff --check`, secrets, artefacts temporaires et l’état du working tree.
- [ ] Commit: `test(organizer): validate v1 production workflows` puis revue finale.

## Final review checklist

- [ ] Chaque exigence de la spec est couverte par une tâche.
- [ ] Les opérations lourdes sont côté backend et toutes les collections sont paginées ou bornées.
- [ ] Aucun QR complet ne fuit dans les URLs, logs ou écrans non autorisés.
- [ ] Les Guest IDs et les statuts métier sont préservés par l’API.
- [ ] Les erreurs réseau ne deviennent jamais des listes vides.
- [ ] Le back-office, Android, l’API et les données de production restent inchangés hors contrats explicitement nécessaires.
