# 48 — F0 : registre des endpoints et couverture frontend Web

**Statut :** `READY_FOR_REVIEW` — inventaire statique du backend et des clients  
**Référence :** [46 — baseline et traçabilité](46-F0-FRONTEND-BASELINE-TRACEABILITY.md)

L’existence d’une route backend ne signifie pas qu’une interface Web existe. La colonne « couverture actuelle » indique uniquement ce qui a été identifié dans les clients au commit audité.

| Domaine | Endpoints backend identifiés | Client(s) qui les consomment actuellement | Couverture Web |
|---|---|---|---|
| Auth | `/auth/login`, `/auth/refresh`, `/auth/logout`, `/auth/me`, `/auth/change-password` | Opérations, Organisateur | présente |
| Onboarding | `/auth/signup`, `/auth/verify`, `/auth/recovery`, `/auth/reset` | Organisateur partiel | à compléter |
| Organisations | `/organizations`, `/{id}`, `/{id}/archive`, `/{id}/restore`, `/{id}/events` | Opérations, Organisateur partiel | partielle |
| Événements | `/events/{eventId}`, `/publish`, `/archive`, `/restore` | Opérations, Organisateur | présente V1 |
| Membres | `/me/events`, `/events/{eventId}/memberships/*` | Opérations, Organisateur | présente/partielle |
| Invitations V1 | `/invitations`, `/{id}`, `/resolve`, `/{id}/block`, `/{id}/unblock`, `/{id}/cancel` | Opérations, Organisateur partiel | présente |
| Import V2 | `/events/{eventId}/invitations/import/preview`, `/commit` | aucun écran dédié identifié | absente |
| RSVP public | `/public/invitation-links/resolve`, `/public/invitations/{accessId}/rsvp` | Guest Web | présente de base |
| RSVP organisateur | `/events/{eventId}/public-settings`, `/rsvp-summary`, `.../guest-link/*`, `.../unified-credential/rotate` | Organisateur partiel/non démontré | à compléter |
| Tables | `/tables`, `/{id}` | Opérations, Organisateur | présente V1 |
| Check-in V1 | `/check-ins`, `/{id}/reverse`, `/access-refusals` | Opérations | présente |
| Accès P4 | `/events/{eventId}/access/zones`, `.../gates`, `.../resolve-qr`, `.../check-in`, `.../invitations/{id}/sessions` | Opérations/Organisateur partiel | à compléter |
| Audit | `/audit` | Opérations | présente |
| Statistiques | `/statistics/dashboard` | Opérations | présente V1 |
| Analytics | `/events/{eventId}/invitations/analytics` | aucun écran V2 identifié | absente |
| Utilisateurs | `/users`, `/{id}`, `disable`, `enable`, `reset-password` | Opérations | présente |
| Planning | organisations `venues`, événements `sessions`, annuler/restaurer | Organisateur partiel | à compléter |
| Délégations | organisations `delegations`, accept, revoke | Organisateur partiel | à qualifier |
| Commerce | catalogue, offres, quotes, orders, entitlements, reconciliation, payments, checkout flag | Organisateur `/commerce` partiel | à compléter |
| FairScale | `/organizations/{id}/billing/checkout*`, `/{billingId}`, webhook serveur | aucun parcours Web complet identifié | à construire/qualifier |
| Feature flags | `/organizations/{id}/feature-flags*` | aucun écran dédié identifié | gouvernance interne |
| Billetterie | `/events/{eventId}/tickets/categories`, `orders`, delete order, transfer | aucun écran dédié identifié | absente |
| Opérations P5 | `/events/{eventId}/operations/tasks`, `providers`, `resources`, `reservations`, `summary` | aucun écran dédié identifié | absente |

## Règles de couverture

Pour qu’un endpoint soit déclaré consommé par un client, il faut retrouver :

1. un service ou helper typé ;
2. une route ou un composant appelant ce service ;
3. un traitement d’erreur métier ;
4. une permission/capability associée ;
5. un test positif et un test négatif ;
6. une preuve de build et, si applicable, une preuve E2E.

Un endpoint présent dans le backend mais absent de ce parcours reste `NON COUVERT` côté frontend.

## Écarts à traiter en premier

1. Import V2 et RSVP organisateur ;
2. endpoints P4 zones/portes/sessions ;
3. analytics événementiels ;
4. commerce et contrat FairScale ;
5. billetterie et opérations P5 ;
6. rendu local, après livraison Figma.
