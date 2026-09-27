# HappiGuest Web — Client Officiel d'Administration & Contrôle d'Accès

Client Web officiel de la plateforme **HappiGuest**, conçu pour les administrateurs d'événements, les superviseurs et les agents de contrôle aux entrées.

Le backend existant (Kotlin/Ktor + PostgreSQL) constitue l'unique source de vérité. Le client Web respecte rigoureusement la spécification OpenAPI 1.1.0 et les directives de sécurité de `BACKEND_INTEGRATION.md`.

---

## 1. Fonctionnalités Clés

- **Authentification & Gestion de Session** :
  - Connexion avec gestion du rafraîchissement automatique de token JWT (`/api/v1/auth/refresh`).
  - Détection des comptes désactivés (`ACCOUNT_DISABLED`) et expiration de session.
  - Gestion du changement de mot de passe obligatoire (`PASSWORD_CHANGE_REQUIRED`).
  - Les access/refresh tokens ne sont jamais accessibles au JavaScript : le proxy Next les conserve dans des cookies `HttpOnly`, `Secure` en production et `SameSite=Lax`.

- **Contrôle d'Accès basé sur les Rôles (RBAC)** :
  - **ADMIN** : Gestion complète des invitations, tables, utilisateurs, annulations irréversibles et statistiques.
  - **SUPERVISOR** : Supervision des passages, consultation de l'audit immuable, blocage/déblocage d'invitations, annulation de passage (*reverse check-in*).
  - **AGENT** : Résolution de code QR, contrôle d'accès, validation d'admissions, enregistrement de refus et consultation de son propre historique.

- **Gestion des Badges & Codes QR** :
  - Code QR opaque, unique, sensible à la casse et immuable (ex : `I1.yCOwiaPXkVxmnoUpqAK-V9kN48_U5IsAoKoyGO0l3Q4`).
  - Masquage automatique pour les rôles non-administrateurs.
  - Résolution sécurisée via `POST /api/v1/invitations/resolve` (jamais transmis dans l'URL).

- **Idempotence & Concurrence** :
  - Propagation automatique de `Idempotency-Key` sur les écritures critiques (`/check-ins`, `/access-refusals`).
  - Maintien de la même clé lors des réessais avec payload identique.
  - Génération d'une nouvelle clé si le payload est modifié.

- **Conformité UX & Design** :
  - Pas d'effets "card" (bordures franches, tables structurées, typographie épurée).
  - Pas de fenêtres modales popup intrusives (panneaux en ligne et interfaces dédiées).
  - Aucune émoticône (icônes SVG Lucide pures et conformes).

---

## 2. Prérequis & Installation

### Prérequis
- Node.js 20.9+ (requis par Next.js 16)
- npm 10+

### Installation des dépendances
```bash
npm ci
```

### Configuration des variables d'environnement
Copiez `.env.example` ou `.env.local.example` vers `.env.local` :
```bash
cp .env.local.example .env.local
```

Contenu de configuration :
```env
# URL backend utilisée par le proxy serveur Next.js
HAPPIGUEST_BACKEND_URL=https://happiguest.happinesskolwezi.com
```

---

## 3. Commandes Disponibles

### Lancement en développement
```bash
npm run dev
```
L'application est accessible à l'adresse [http://localhost:3000](http://localhost:3000).

### Validation du code (Linting)
```bash
npm run lint
```

### Vérification TypeScript
```bash
npm run typecheck
```

### Exécution des tests unitaires & composants
```bash
npm test
```

### Compilation de production (Build)
```bash
npm run build
```

### Démarrage en production
```bash
npm start
```
Le build utilise `output: standalone`; le serveur généré est donc démarré avec `.next/standalone/server.js`. Les variables `HOSTNAME` et `PORT` restent configurables par l'environnement d'exécution.

### Smoke test de production

Le smoke test ne stocke aucun secret. Il vérifie toujours la santé, la disponibilité PostgreSQL et l'OpenAPI. Pour vérifier également login, `me`, rotation du refresh token et logout, fournissez les identifiants uniquement dans l'environnement du processus :

```bash
HAPPIGUEST_BACKEND_URL=https://happiguest.happinesskolwezi.com \
HAPPI_SMOKE_USERNAME='<identifiant de test>' \
HAPPI_SMOKE_PASSWORD='<mot de passe de test>' \
npm run smoke:production
```

Sans ces deux variables, la partie authentifiée est explicitement signalée `SKIPPED`.

---

## 4. Endpoints API Utilisés

Toutes les requêtes sont préfixées par `/api/v1` et gérées par le client centralisé (`src/lib/api/client.ts`) :

| Méthode | Endpoint | Rôle minimum | Description |
|---|---|---|---|
| `POST` | `/auth/login` | Public | Authentification et obtention des jetons |
| `POST` | `/auth/refresh` | Public | Rotation des jetons JWT |
| `POST` | `/auth/logout` | Connecté | Révocation de session |
| `GET` | `/auth/me` | Connecté | Informations sur l'utilisateur connecté |
| `POST` | `/auth/change-password` | Connecté | Modification du mot de passe |
| `GET` | `/me/events` | Connecté | Adhésions événementielles de l'utilisateur |
| `GET` | `/invitations` | AGENT | Liste paginée et recherche d'invitations |
| `POST` | `/invitations` | ADMIN | Création d'invitation avec QR existant |
| `GET` | `/invitations/{id}` | AGENT | Détail de l'invitation |
| `PATCH` | `/invitations/{id}` | ADMIN | Mise à jour de l'invitation (sans QR) |
| `POST` | `/invitations/{id}/block` | SUPERVISOR | Blocage d'une invitation avec motif |
| `POST` | `/invitations/{id}/unblock` | SUPERVISOR | Déblocage d'une invitation avec motif |
| `POST` | `/invitations/{id}/cancel` | ADMIN | Annulation définitive avec motif |
| `POST` | `/invitations/resolve` | AGENT | Résolution exacte et sensible à la casse |
| `GET` | `/tables` | AGENT | Liste des tables et répartition des places |
| `POST` | `/tables` | ADMIN | Création d'une table |
| `GET` | `/tables/{id}` | AGENT | Détail d'une table |
| `PATCH` | `/tables/{id}` | ADMIN | Modification d'une table |
| `DELETE` | `/tables/{id}` | ADMIN | Suppression d'une table |
| `GET` | `/check-ins` | AGENT | Historique des passages (filtré pour AGENT) |
| `POST` | `/check-ins` | AGENT | Validation d'admission avec Idempotency-Key |
| `POST` | `/check-ins/{id}/reverse` | SUPERVISOR | Annulation d'un passage avec motif |
| `POST` | `/access-refusals` | AGENT | Consignation d'un refus d'accès |
| `GET` | `/statistics/dashboard` | AGENT | Métriques opérationnelles et jauges |
| `GET` | `/audit` | SUPERVISOR | Journal d'audit immuable |
| `GET` | `/users` | ADMIN | Liste des utilisateurs |
| `POST` | `/users` | ADMIN | Création d'un compte utilisateur |
| `PATCH` | `/users/{id}` | ADMIN | Modification d'un utilisateur |
| `POST` | `/users/{id}/disable` | ADMIN | Désactivation d'un compte |
| `POST` | `/users/{id}/enable` | ADMIN | Activation d'un compte |
| `POST` | `/users/{id}/reset-password` | ADMIN | Réinitialisation du mot de passe |

Pour l'analyse des limitations et propositions d'amélioration, consultez [API_GAPS.md](API_GAPS.md).

---

## 5. Structure du Projet

```text
├── app/                      # Next.js App Router (Pages et Layouts)
│   ├── page.tsx              # Tableau de bord opérationnel
│   ├── login/                # Page de connexion
│   ├── change-password/      # Changement de mot de passe
│   ├── invitations/          # Liste, création, détail et édition d'invitations
│   ├── tables/               # Liste, création et modification de tables
│   ├── users/                # Administration des utilisateurs (ADMIN)
│   ├── checkins/             # Historique et contrôle direct d'accès
│   ├── audit/                # Journal d'audit (SUPERVISOR/ADMIN)
│   ├── profile/              # Profil opérateur et adhésions
│   ├── 403/                  # Page d'erreur d'autorisation
│   ├── not-found.tsx         # Page 404
│   └── error.tsx             # Gestionnaire d'erreur global
├── components/               # Composants modulaires
│   ├── auth/                 # Formulaires d'authentification
│   ├── invitations/          # Tableaux, filtres et éditeurs d'invités
│   ├── tables/               # Formulaires et listes de tables
│   ├── users/                # Gestion des utilisateurs et réinitialisation
│   ├── checkins/             # Scanner QR, check-in et refus d'accès
│   ├── statistics/           # Grille et métriques KPI
│   ├── audit/                # Affichage du journal d'audit
│   ├── layout/               # En-tête, barre latérale et gardes de rôles
│   └── ui/                   # Composants d'état, boutons, badges et QR
├── context/                  # Contextes Auth et Événement
├── lib/
│   ├── api/                  # Client HTTP, erreurs, idempotence et services
│   ├── config.ts             # Configuration d'environnement
│   └── utils.ts              # Utilitaires de classes
├── types/                    # Interfaces et types TypeScript stricts
└── tests/                    # Tests unitaires et d'intégration Vitest
```

---

## 6. Déploiement

Le projet est configuré en mode `standalone` dans `next.config.ts`, idéal pour conteneurisation Docker ou hébergement Cloud Run / Vercel.

Par défaut, le navigateur utilise le proxy Next.js same-origin. Configurez uniquement `HAPPIGUEST_BACKEND_URL` côté serveur. Le client ne contient aucune donnée métier locale : les invitations, tables, utilisateurs, check-ins et statistiques viennent de l'API HappiGuest. Les JWT ne sont pas persistés dans `localStorage` ou `sessionStorage`.

Exemple Docker :
```bash
docker build -t happiguest-web .
docker run -p 3000:3000 -e HAPPIGUEST_BACKEND_URL=https://happiguest.happinesskolwezi.com happiguest-web
```
