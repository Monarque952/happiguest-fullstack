# 46 — F0 : baseline et traçabilité du frontend Web

**Statut :** `READY_FOR_REVIEW` pour l’inventaire documentaire  
**Date :** 29 décembre 2026  
**Commit audité :** `main@77e3b6415a3fa759ca9d8df7f4072176cae6586c`  
**Plan directeur :** [45 — Plan complet du frontend Web EventOS V2](45-PLAN-FRONTEND-WEB-EVENTOS-V2.md)

## 1. Résultat de F0

L’inventaire statique des quatre clients Web a été réalisé à partir des routes Next.js, des services API, des types et des tests présents dans le dépôt.

F0 établit :

- les routes existantes par client ;
- les services API actuellement consommés ;
- les rôles manipulés par chaque client ;
- les fonctions V1 déjà représentées par une interface ;
- les fonctions V2 sans interface Web identifiée ;
- les premières divergences de contrat et de gouvernance à traiter ;
- le backlog frontend priorisé avant toute refonte fonctionnelle.

F0 ne valide pas encore les parcours E2E, la production, l’accessibilité complète, le responsive réel ni la conformité commerciale.

## 2. Inventaire des routes Web

### 2.1 Portail Opérations — `clients/web`

| Route | Fonction | État d’inventaire |
|---|---|---|
| `/login` | authentification | présente |
| `/change-password` | changement obligatoire ou volontaire | présente |
| `/` | tableau de bord/statistiques | présente |
| `/profile` | profil et événements associés | présente |
| `/organizations` | organisations | présente |
| `/invitations` | liste, filtres, actions | présente |
| `/invitations/new` | création | présente |
| `/invitations/[id]` | détail | présente |
| `/invitations/[id]/edit` | modification | présente |
| `/tables` | liste et capacité | présente |
| `/tables/new` | création | présente |
| `/tables/[id]/edit` | modification | présente |
| `/checkins` | historique | présente |
| `/checkins/control` | résolution et contrôle d’accès | présente |
| `/access-refusals` | historique des refus | présente |
| `/audit` | journal d’audit | présente |
| `/users` | administration utilisateurs | présente |
| `/users/new` | création utilisateur | présente |
| `/403` | refus d’autorisation | présente |
| `/health`, `/ready` | probes techniques | présentes |

### 2.2 Portail Organisateur — `clients/web-organizer`

| Route | Fonction | État d’inventaire |
|---|---|---|
| `/login` | authentification organisateur | présente |
| `/onboarding` | démarrage organisation/événement | présente |
| `/events` | sélection multi-événements | présente |
| `/events/new` | création événement | présente |
| `/events/[eventId]` | vue événement | présente |
| `/events/[eventId]/settings` | paramètres | présente |
| `/events/[eventId]/planning` | planning | présente |
| `/events/[eventId]/team` | équipe et memberships | présente |
| `/events/[eventId]/invitations` | invitations | présente |
| `/events/[eventId]/tables` | tables | présente |
| `/events/[eventId]/access` | accès | présente |
| `/commerce` | commerce initial | présente, couverture V2 incomplète |
| `/profile` | profil/session | présente |
| `/403` | refus d’autorisation | présente |

### 2.3 Guest Web / PWA — `clients/web-guest`

| Route | Fonction | État d’inventaire |
|---|---|---|
| `/` | page d’accueil/information | présente |
| `/i/[token]` | résolution d’invitation et RSVP | présente |
| `/api/backend/*` | proxy limité aux routes publiques | présent |

La route invitée couvre le RSVP de base. Aucun espace invité authentifié, module billet/pass, centre d’informations événementielles ou interface de droit d’accès complet n’a été identifié dans ce client.

### 2.4 Site public — `clients/web-marketing`

Routes inventoriées : `/`, `/solution`, `/fonctionnalites`, `/organisateur`, `/operations`, `/invite`, `/modeles`, `/contact`, `/conditions`, `/confidentialite`.

Ce client est documenté comme référence publique. F0 n’autorise aucune modification de son contenu ou de son style dans les phases frontend métier.

## 3. Services API actuellement consommés

### 3.1 Portail Opérations

| Service | Routes métier observées |
|---|---|
| Auth | login, logout, me, changement de mot de passe, événements de l’utilisateur |
| Events | organisations, événements, publication, archivage, restauration, memberships |
| Invitations | liste, détail, création, modification, blocage, déblocage, annulation, résolution QR |
| Tables | liste, détail, création, modification, suppression |
| Check-ins | historique, admission, reverse check-in |
| Refus | création et historique |
| Statistics | dashboard |
| Audit | consultation du journal |
| Users | liste, création, modification, activation, désactivation, reset password |

### 3.2 Portail Organisateur

Le client utilise un proxy backend et des helpers de session/contextualisation. Les routes détectées couvrent principalement :

- authentification, refresh et logout ;
- événements et memberships ;
- invitations et tables ;
- équipe et délégations ;
- planning, accès et paramètres ;
- onboarding et commerce initial.

Le dépôt ne contient pas encore, pour ce client, un module frontend identifié couvrant explicitement l’import V2, les credentials UQR, le ticketing P5, les réservations/ressources ou le rendu local Figma.

### 3.3 Guest Web / PWA

Le flux actuel consomme :

- résolution publique du lien d’invitation ;
- lecture de l’invitation ;
- écriture RSVP idempotente ;
- proxy public sans cache de réponses métier.

La gestion du token reste en mémoire côté flux après ouverture. Aucun endpoint de contrôle d’accès opérateur n’est exposé par le proxy invité, ce qui respecte la séparation de rôle.

## 4. Cartographie actuelle des rôles

### 4.1 Portail Opérations

Le type local `UserRole` et les tests de permissions couvrent :

| Rôle | Capacités UI actuellement représentées |
|---|---|
| `AGENT` | résolution QR, check-in, refus, statistiques autorisées, historique propre |
| `SUPERVISOR` | capacités agent, blocage/déblocage, reverse check-in, audit et historique élargi |
| `ADMIN` | capacités superviseur, invitations, tables, utilisateurs, organisations et annulations |

### 4.2 Portail Organisateur

Le module d’équipe expose :

`EVENT_MANAGER`, `SUPERVISOR`, `CHECKIN_AGENT` et `VENDOR`.

Les types événementiels du portail Opérations contiennent également `ORG_ADMIN`, `EVENT_OWNER`, `EVENT_MANAGER`, `SUPERVISOR` et `CHECKIN_AGENT`.

### 4.3 Divergence à traiter

Les deux clients ne disposent pas d’une taxonomie locale unique des rôles. Il faut donc :

1. prendre le backend comme source de vérité ;
2. publier un contrat de rôle commun pour les clients Web ;
3. définir les capacités par contexte organisation/événement ;
4. remplacer les listes locales divergentes par des capabilities dérivées du contrat ;
5. ajouter des tests négatifs pour chaque route et chaque mutation ;
6. ne pas déduire une autorisation à partir de l’affichage d’un bouton.

Cette divergence est un risque F0 prioritaire et doit être résolue avant l’ajout de nouveaux écrans V2.

## 5. Matrice de traçabilité initiale

| ID | Fonction | Client | Interface actuelle | API/service actuel | État | Prochaine preuve |
|---|---|---|---|---|---|---|
| WEB-AUTH-01 | connexion/session | Opérations | `/login`, layout protégé | Auth service/proxy | présent | E2E expiration/refresh |
| WEB-AUTH-02 | connexion/session | Organisateur | `/login`, routes auth | proxy auth/session | présent | E2E multi-session |
| WEB-EVENT-01 | sélection événement | Opérations | header/profile | `/me/events`, contexte | présent | isolation et changement rapide |
| WEB-EVENT-02 | sélection événement | Organisateur | `/events` | memberships | présent | isolation inter-organisation |
| WEB-INV-01 | CRUD invitations V1 | Opérations | `/invitations/*` | invitations service | présent | E2E RBAC complet |
| WEB-INV-02 | CRUD invitations V1 | Organisateur | `/events/[id]/invitations` | proxy événementiel | présent | E2E organisateur |
| WEB-INV-03 | import V2 | Opérations | non identifié | contrat P3 backend | à construire | preview/commit idempotent |
| WEB-INV-04 | import V2 | Organisateur | non identifié | contrat P3 backend | à construire | erreurs ligne et quotas |
| WEB-RSVP-01 | RSVP de base | Invité | `/i/[token]` | API publique RSVP | présent | UQR et états complets |
| WEB-RSVP-02 | consentement/politique RSVP | Invité | partiel/non identifié | contrat P3 | à compléter | consentement versionné |
| WEB-UQR-01 | résolution UQR | Opérations | scanner/saisie | resolver P4 | partiel | UQR-01..16 |
| WEB-UQR-02 | RSVP + accès même QR | Invité/Opérations | non démontré de bout en bout | UQR | à construire/qualifier | preuve sans second token |
| WEB-ACCESS-01 | admission contextualisée | Opérations | `/checkins/control` | check-in | partiel | porte/session/concurrence |
| WEB-ACCESS-02 | zones/portes | Organisateur | accès partiel | P4 | à compléter | CRUD et isolation |
| WEB-TICKET-01 | billets/pass | Organisateur | non identifié | P5 | à construire | émission après état serveur |
| WEB-TICKET-02 | billets/pass | Invité | non identifié | P5 | à construire | affichage et droit |
| WEB-COM-01 | catalogue/devis | Organisateur | `/commerce` partiel | P2 | à compléter | prix snapshot/expiration |
| WEB-COM-02 | paiement FairScale | Organisateur | non démontré complet | FairScale | à construire/qualifier | webhook confirmé uniquement |
| WEB-OPS-01 | ressources/réservations | Organisateur/Opérations | non identifié | P5 | à construire | capacité/concurrence |
| WEB-RENDER-01 | rendu local Figma | Organisateur/Invité | non identifié | payload autorisé | bloqué externe | 30 masters/77 frames |
| WEB-ANALYTICS-01 | analytics V2 | Opérations/Organisateur | dashboard V1 | analytics backend | à compléter | données par rôle |
| WEB-UX-01 | responsive/a11y | tous | composants présents | sans API | à qualifier | 320px, zoom 200 %, clavier |

## 6. Backlog F0 priorisé

### F0-01 — Contrat de capabilities Web

Définir une table backend → capability → client → action et supprimer les interprétations locales contradictoires.

**Priorité :** bloquante avant F2/F3/F4.

### F0-02 — Registre des endpoints Web

Associer chaque route d’interface à une méthode HTTP, un endpoint, un rôle minimal, un contexte requis et une politique d’erreur.

**Priorité :** bloquante avant chaque nouvelle interface.

### F0-03 — Registre des états UI

Pour chaque écran, enregistrer `loading`, `empty`, `error`, `forbidden`, `session-expired`, `network-retry`, `success` et `conflict`.

### F0-04 — Contrat de rafraîchissement

Documenter ce qui doit être actualisé par visibilité, action manuelle, mutation, événement serveur ou polling borné. Ne pas promettre du temps réel sans mécanisme effectivement livré.

### F0-05 — Baseline des tests

Associer chaque ligne de la matrice à un test existant ou à un test à écrire, avec distinction explicite entre test local, CI et preuve production.

### F0-06 — Baseline visuelle

Inventorier les captures à produire par client et par breakpoint. Cette tâche ne modifie pas le site public ; elle vérifie la conformité des clients métier à ses tokens de référence.

## 7. Checklist de sortie F0

- [x] quatre clients identifiés ;
- [x] routes Next.js inventoriées ;
- [x] services API principaux inventoriés ;
- [x] divergence de rôles documentée ;
- [x] fonctions V1/V2 séparées ;
- [x] fonctions sans interface identifiées ;
- [x] matrice initiale créée ;
- [x] backlog F0 priorisé ;
- [x] contrat capabilities initial documenté dans [47](47-F0-WEB-CAPABILITIES.md) ;
- [x] registre endpoint initial documenté dans [48](48-F0-WEB-ENDPOINT-COVERAGE.md) ;
- [x] registre des états UI documenté dans [49](49-F0-WEB-UI-STATES.md) ;
- [ ] baseline responsive/a11y exécutée ;
- [ ] preuves E2E exécutées.

## 8. Décision de passage

F0 est prêt pour revue documentaire. Les registres et la matrice sont produits ; les validations responsive/a11y et E2E restent volontairement ouvertes car elles nécessitent une exécution réelle dans les navigateurs et sur les appareils concernés.

Le prochain travail autorisé est `F0-01` à `F0-03` : stabiliser les capabilities, le registre endpoint et les états UI. Ensuite seulement, la première tranche de code frontend sera `F1` ou, si la priorité terrain est confirmée, `F2` avec les contrats F0 gelés.
