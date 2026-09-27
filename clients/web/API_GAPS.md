# Analyse des Écarts API & Contrat OpenAPI (API_GAPS.md)

Ce document répertorie les spécificités, limitations et écarts fonctionnels observés entre les besoins du client Web HappiGuest et la spécification OpenAPI 1.1.0 (`openapi.yaml`).

Conformément aux directives d'ingénierie :
- Aucun endpoint fictif n'a été créé ni simulé.
- Le client Web s'appuie exclusivement sur les routes documentées du backend Kotlin/Ktor.
- Les fonctionnalités non exposées sont clairement documentées ci-dessous avec des propositions techniques.

---

## 1. Contexte Événementiel et Multi-Événements

### Constat
- Le backend fournit `GET /api/v1/me/events` qui retourne la liste des adhésions actives, expirées ou révoquées de l'utilisateur connecté (`EventMembership[]`).
- Il n'existe pas d'endpoint global `GET /api/v1/events` pour lister tous les événements de la plateforme sans passer par une organisation (`/api/v1/organizations/{id}/events`).
- Pour les routes métier (`/api/v1/invitations`, `/api/v1/statistics/dashboard`), le backend attend l'en-tête HTTP `X-Event-ID`.

### Solution Implémentée dans le Client Web
- Le client Web initialise le contexte événementiel via `GET /api/v1/me/events`.
- L'événement sélectionné est injecté automatiquement dans l'en-tête `X-Event-ID` de toutes les requêtes pertinentes via le client HTTP centralisé (`lib/api/client.ts`).
- Si aucun événement n'est disponible ou si le compte n'a pas d'adhésion active, le client affiche un avertissement et permet la consultation des métriques autorisées.

### Proposition d'Évolution Backend
Ajouter un endpoint dédié de métadonnées d'événement actif :
`GET /api/v1/events/active` ou `GET /api/v1/events/current` permettant de valider les règles de l'événement en cours (dates, verrouillage, politique de check-in).

---

## 2. Visibilité du Code QR & Rôles

### Constat
- Le code QR est opaque, unique, sensible à la casse et immuable.
- Le backend n'expose `qrValue` qu'aux utilisateurs ayant le rôle `ADMIN`. Les rôles `AGENT` et `SUPERVISOR` reçoivent `null` ou la propriété est omise.

### Solution Implémentée dans le Client Web
- Le composant `QrDisplay` vérifie les droits réels de l'utilisateur (`hasRole('ADMIN')`).
- Pour `AGENT` et `SUPERVISOR`, le QR est masqué sous la forme `I1.yC••••••••••3Q4`.
- L'action de copie du QR est désactivée pour les rôles non autorisés.
- La résolution du QR se fait impérativement via `POST /api/v1/invitations/resolve` avec le QR dans le body JSON et jamais dans l'URL.

---

## 3. Schéma de Réponse pour `GET /api/v1/auth/me`

### Constat
- Le chemin `/api/v1/auth/me` est documenté dans OpenAPI avec une réponse `200` sans référence explicite à un schéma `$ref`.

### Solution Implémentée dans le Client Web
- Le client Web type la réponse avec l'interface `PublicUser` (`id`, `username`, `displayName`, `role`, `active`, `mustChangePassword`), identique à celle retournée lors du login.

---

## 4. Gestion de la Capacité "COUPLE"

### Constat
- La spécification accepte les types `SINGLE`, `COUPLE` et `GROUP` avec une capacité numérique entière `capacity >= 1`.
- Le contrat métier stipule que `COUPLE` a une valeur initiale recommandée de 2, mais doit rester configurable et ne pas être hardcodé comme une règle métier bloquante.

### Solution Implémentée dans le Client Web
- Lors de la création d'une invitation, la sélection de `COUPLE` préremplit la capacité à 2 mais laisse le champ de saisie numérique accessible et modifiable par l'administrateur.

---

## 5. Idempotence et En-tête `Idempotency-Key`

### Constat
- Les routes `POST /api/v1/check-ins` et `POST /api/v1/access-refusals` acceptent l'en-tête `Idempotency-Key` (max 200 caractères).
- Si le payload change avec la même clé, le backend renvoie `409 IDEMPOTENCY_CONFLICT`.

### Solution Implémentée dans le Client Web
- La classe `IdempotencyKeyManager` (`lib/api/idempotency.ts`) calcule un hash du payload :
  - Si le payload est identique (cas d'un retry réseau), la même clé UUID est conservée.
  - Si le payload est modifié par l'opérateur (ex: changement du nombre de personnes), une nouvelle clé UUID est automatiquement générée.

---

## 6. Codes d'Erreur Spécifiques Gérés

Le client Web gère explicitement l'ensemble des codes du contrat :
- `VALIDATION_ERROR` : Données invalides avec affichage des champs en erreur
- `UNAUTHORIZED` : Redirection automatique et renouvellement de session
- `FORBIDDEN` : Page et alerte 403
- `NOT_FOUND` / `UNKNOWN_INVITATION` : Badge ou invitation non trouvée
- `ALREADY_USED` : Invitation déjà totalement consommée
- `CAPACITY_EXCEEDED` : Dépassement de la capacité restante
- `BLOCKED` : Invitation bloquée
- `CANCELLED` : Invitation annulée de façon irréversible
- `IDEMPOTENCY_CONFLICT` : Conflit de clé d'idempotence
- `INVALID_CREDENTIALS` : Identifiants erronés
- `ACCOUNT_DISABLED` : Compte opérateur désactivé
- `RATE_LIMITED` : Limitation du nombre de requêtes
- `PASSWORD_CHANGE_REQUIRED` : Redirection forcée vers l'écran de changement de mot de passe
- `EVENT_CONTEXT_REQUIRED` : Avertissement de sélection d'événement
- `NETWORK_ERROR` : Alerte de connectivité avec conservation des données et bouton "Réessayer"
