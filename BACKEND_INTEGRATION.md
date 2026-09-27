# HappiGuest — Backend Integration Contract

Ce document est le contrat Android ↔ API appliqué depuis la Phase 2 terminée. Android utilise les `RemoteRepository`, le client Ktor Android et le stockage de session Android Keystore ; les FakeRepository restent des implémentations de test et de développement, non l'implémentation active de production.

## Transport et contexte de requête

- Base métier : `/api/v1`.
- Santé : `GET /health`, disponibilité PostgreSQL : `GET /ready`, contrat : `GET /openapi.yaml`.
- JSON, UUID et dates UTC ISO-8601.
- Production publique derrière HTTPS ; HTTP peut être utilisé sur un réseau local isolé.
- `X-Request-ID` est accepté s'il est non vide, sans CR/LF et de longueur raisonnable. Sinon, le serveur génère un UUID. La même valeur est utilisée dans le logging, l'audit pertinent, le body d'erreur et la réponse `X-Request-ID`.
- `X-Event-ID` sélectionne l'événement actif pour les routes multi-événements qui n'ont pas d'`eventId` dans le chemin. Il doit être un UUID et la membership active de l'utilisateur est vérifiée côté serveur.
- Un UUID de chemin ou de body invalide produit `400 VALIDATION_ERROR`, jamais une erreur 500.
- Les listes conservent un tableau JSON pour compatibilité Android. Elles exposent les headers additifs `X-Page`, `X-Page-Size` et `X-Has-Next`. La page est indexée à partir de zéro, la taille par défaut est 50 et la taille maximale est 100. `X-Has-Next=true` signifie qu'une page suivante est possible lorsque la page est pleine.

## Organisations, événements et contexte actif

Le backend est multi-organisation et multi-événement. `GET /api/v1/me/events` liste les memberships de l'utilisateur courant. Les accès événementiels utilisent `X-Event-ID` ou un `eventId` de chemin ; une membership doit être `ACTIVE` et non expirée. Une membership `EXPIRED` ou `REVOKED` produit `403 FORBIDDEN`, et l'absence de sélection explicite produit `400 EVENT_CONTEXT_REQUIRED` lorsque la route exige un contexte.

Les statuts d'événement sont `DRAFT`, `ACTIVE` et `ARCHIVED`. L'archivage est idempotent, conserve les données d'audit et bloque les futures commandes opérationnelles. Les identifiants `organizationId` et `eventId` sont des UUID opaques et ne peuvent pas être utilisés pour traverser une autre organisation.

La gestion des memberships est réservée au rôle global ADMIN ou à une membership événementielle `ORG_ADMIN`, `EVENT_OWNER` ou `PLATFORM_ADMIN` active :

- `GET /api/v1/events/{eventId}/memberships` liste les memberships de l'événement ;
- `POST /api/v1/events/{eventId}/memberships` affecte un utilisateur actif avec un rôle événementiel et une expiration optionnelle ;
- `POST /api/v1/events/{eventId}/memberships/{membershipId}/revoke` révoque l'accès sans supprimer l'historique ;
- Les réponses de gestion contiennent `userId` et, lorsqu'ils existent, `username` et `displayName`. Aucun hash de mot de passe ni secret n'est exposé.
- `GET /api/v1/organizations/{organizationId}/events` liste les événements visibles par l'administrateur de plateforme ou les membres actifs de l'organisation.

Une membership révoquée reste visible dans `GET /api/v1/me/events` comme historique `REVOKED`, mais ne peut plus fournir de contexte actif ni autoriser une opération métier.

Pendant la migration des données historiques, `LEGACY_EVENT_ID` peut désigner un événement de compatibilité existant. Si des lignes opérationnelles ne possèdent pas encore de contexte, le serveur exige `LEGACY_EVENT_BOOTSTRAP_CONFIRM=true` avant toute association ; aucune donnée n'est réassignée silencieusement. La migration append-only V6 ajoute les colonnes de contexte sans modifier les QR, invités, check-ins ou acteurs d'audit.

## Authentification et autorité serveur

`POST /api/v1/auth/login` reçoit `{username,password,deviceId?}` et renvoie `{accessToken,refreshToken,accessTokenExpiresAt,user}`. `POST /api/v1/auth/refresh` effectue une rotation ; `POST /api/v1/auth/logout` révoque la session ; `GET /api/v1/auth/me` renvoie l'utilisateur courant.

Les access tokens JWT sont courts et signés. Le JWT identifie la session, mais le serveur recharge l'utilisateur en PostgreSQL à chaque requête authentifiée sensible. `active` et `role` en base sont l'autorité finale : un compte désactivé reçoit `401 ACCOUNT_DISABLED`, et un changement de rôle prend effet immédiatement sans attendre l'expiration du JWT. Le rôle fourni par le client ou celui du JWT ne peut jamais accorder une permission supérieure au rôle courant en base.

Le rate limit du login est partagé entre les instances via PostgreSQL. Un client doit traiter `429 RATE_LIMITED` comme une erreur temporaire et appliquer un délai avant nouvelle tentative. Les clients web doivent utiliser une origine explicitement autorisée par `CORS_ALLOWED_ORIGINS`; aucun wildcard CORS n'est accepté.

Rôles stricts : `AGENT`, `SUPERVISOR`, `ADMIN`.

## Matrice de permissions

| Fonction | AGENT | SUPERVISOR | ADMIN |
|---|---:|---:|---:|
| Résoudre/rechercher une invitation | oui | oui | oui |
| Check-in/refus | oui | oui | oui |
| Dashboard opérationnel | oui | oui | oui |
| Historique global | non, seulement ses propres passages | oui | oui |
| Block/unblock | non | oui | oui |
| Reverse check-in | non | oui | oui |
| Audit | non | oui | oui |
| Créer/modifier/annuler une invitation | non | non | oui |
| Tables d'administration | lecture | lecture | écriture |
| Administration utilisateurs | non | non | oui |

## QR et invitations

`qrValue` est obligatoire à la création, unique, opaque, immuable et sensible à la casse. Il existe avant HappiGuest ; le backend ne génère jamais de QR et ne normalise jamais la valeur. Exemple exact :

`I1.yCOwiaPXkVxmnoUpqAK-V9kN48_U5IsAoKoyGO0l3Q4`

Le QR n'est jamais placé dans une URL. `POST /api/v1/invitations/resolve` reçoit `{qrValue}` et compare exactement. Le QR brut n'est jamais écrit dans les logs, erreurs ou audits. Les réponses AGENT et SUPERVISOR omettent `qrValue`; ADMIN peut le recevoir selon le mapping privilégié.

Endpoints :

- `GET /api/v1/invitations?query=&page=&size=` : recherche par libellé, invité, table, téléphone ou QR exact ; pas de consommation. La réponse est un tableau et porte les headers de pagination.
- `GET /api/v1/invitations/{id}` : détail selon rôle.
- `POST /api/v1/invitations` : ADMIN global ou membership événementielle active disposant de `MANAGE_EVENT` (`PLATFORM_ADMIN`, `ORG_ADMIN`, `EVENT_OWNER`, `EVENT_MANAGER`) ; le QR est fourni par l'appelant.
- `PATCH /api/v1/invitations/{id}` : ADMIN global ou membership événementielle active disposant de `MANAGE_EVENT` ; le DTO ne contient pas `qrValue`.
- `POST /api/v1/invitations/{id}/block` : SUPERVISOR/ADMIN.
- `POST /api/v1/invitations/{id}/unblock` : SUPERVISOR/ADMIN.
- `POST /api/v1/invitations/{id}/cancel` avec `{reason}` : ADMIN uniquement.

Les invités portent `id`, `invitationId` et `name`. Un ID fourni doit appartenir à l'invitation modifiée ; un ID étranger produit `409 CONFLICT` et ne peut jamais modifier une autre invitation. Un invité sans ID reçoit un nouvel UUID. Les invités absents du patch sont supprimés uniquement dans l'invitation courante.

## Machine d'état

Les statuts sont `ACTIVE`, `PARTIALLY_USED`, `USED`, `BLOCKED`, `CANCELLED`.

- `CANCELLED` est terminal : block, unblock, update opérationnel et check-in sont refusés.
- `BLOCKED` est un override temporaire ; unblock recalcule le statut opérationnel.
- `admittedCount == 0` → `ACTIVE`.
- `0 < admittedCount < capacity` → `PARTIALLY_USED`.
- `admittedCount >= capacity` → `USED`.
- Une capacité ne peut pas être inférieure à `admittedCount`.
- Un reverse recalcule le statut sauf si l'invitation reste `BLOCKED` ou `CANCELLED`.

## Tables

`GET /api/v1/tables`, `GET /api/v1/tables/{id}` sont accessibles aux utilisateurs authentifiés avec membership active. POST/PATCH/DELETE sont accessibles à ADMIN global ou à une membership événementielle active disposant de `MANAGE_EVENT`. Une table référencée par une invitation ne peut pas être supprimée de façon à casser l'intégrité référentielle.

Dans le DTO table, `assignedGuestsCount` signifie la somme des `capacity` des invitations affectées à la table, et non le nombre déjà admis. Un KPI d'admission, s'il est ajouté, doit avoir un nom distinct.

## Check-in, concurrence et idempotence

`POST /api/v1/check-ins` reçoit `{invitationId,persons,deviceId?,clientRequestId?}`. L'identité de l'agent vient du JWT et de l'utilisateur courant en base ; `agentId`, `agentName` et `role` du body sont ignorés comme preuves de sécurité.

`Idempotency-Key` est la clé HTTP canonique. `clientRequestId` reste un fallback de compatibilité si le header est absent. Si les deux sont présents, ils doivent être identiques, sinon `400 VALIDATION_ERROR`. La réservation est persistée en PostgreSQL avec contrainte unique, hash du payload et verrouillage de ligne. Deux requêtes simultanées avec même utilisateur, opération, clé et payload attendent le même résultat, avec un seul check-in. Même clé avec payload différent → `409 IDEMPOTENCY_CONFLICT`. Les entrées expirées peuvent être purgées selon la politique de rétention du serveur.

La transaction verrouille l'invitation avec `SELECT ... FOR UPDATE`, vérifie le statut, `persons > 0` et la capacité, insère le check-in, incrémente le compteur, recalcule le statut, écrit l'audit et persiste la réponse idempotente avant commit. Deux demandes concurrentes sur 0/1 ne peuvent jamais produire 2/1.

Endpoints :

- `GET /api/v1/check-ins?page=&size=` : AGENT voit uniquement ses propres passages ; SUPERVISOR/ADMIN voient l'historique global. Un `agentId` fourni par AGENT ne peut pas élargir le périmètre. Chaque ligne contient aussi `invitationName`, `agentName` et `tableName` (nullable) résolus par le serveur dans une seule lecture jointe ; Android ne doit pas effectuer de requêtes additionnelles par ligne. La réponse reste un tableau avec les headers de pagination.
- `POST /api/v1/check-ins` : tous les rôles authentifiés autorisés aux opérations Agent.
- `POST /api/v1/check-ins/{id}/reverse` avec une raison obligatoire : SUPERVISOR/ADMIN ; la ligne originale reste en base, marquée `reversedAt`, `reversedBy`, `reverseReason`. Un second reverse → `409 CONFLICT`.

Résultats métier : `Success`, `AlreadyUsed`, `CapacityExceeded`, `Blocked`, `Cancelled`, `UnknownInvitation`, `Conflict`, `Unauthorized`, `ServerError`.

## Refus d'accès

`POST /api/v1/access-refusals` persiste `invitationId?`, `reason`, `deviceId?` et la clé d'idempotence. Pour un QR inconnu, seul son fingerprint SHA-256 est conservé. Une contrainte PostgreSQL et la réservation idempotente garantissent qu'un même refus concurrent ne crée qu'une ligne et renvoie le même résultat aux retries. Un payload différent avec la même clé produit `IDEMPOTENCY_CONFLICT`.

## Audit et statistiques

`GET /api/v1/audit?page=&size=&action=&actor=&entity=` est réservé à SUPERVISOR/ADMIN, paginé et append-only. La réponse reste un tableau avec les headers de pagination. `GET /api/v1/statistics/dashboard` est accessible à AGENT, SUPERVISOR et ADMIN pour les KPI opérationnels non sensibles.

Les actions couvrent notamment `LOGIN`, `LOGOUT`, `USER_CREATED`, `USER_UPDATED`, `USER_DISABLED`, `INVITATION_CREATED`, `INVITATION_UPDATED`, `INVITATION_CANCELLED`, `INVITATION_BLOCKED`, `INVITATION_UNBLOCKED`, `CHECKIN_CREATED`, `CHECKIN_REVERSED`, `TABLE_CREATED`, `TABLE_UPDATED`, `TABLE_DELETED`, `UNKNOWN_QR_SCANNED` et `ACCESS_REFUSAL`. Aucun mot de passe, token ou QR brut n'est stocké dans l'audit.

## Enveloppe d'erreur et retry

Toutes les erreurs utilisent :

```json
{"error":{"code":"CAPACITY_EXCEEDED","message":"...","requestId":"...","details":{}}}
```

Codes contractuels : `VALIDATION_ERROR`, `UNAUTHORIZED`, `FORBIDDEN`, `NOT_FOUND`, `UNKNOWN_INVITATION`, `ALREADY_USED`, `CAPACITY_EXCEEDED`, `BLOCKED`, `CANCELLED`, `CONFLICT`, `IDEMPOTENCY_CONFLICT`, `INVALID_CREDENTIALS`, `ACCOUNT_DISABLED`, `RATE_LIMITED`, `INTERNAL_ERROR`, `DATABASE_UNAVAILABLE`, `PASSWORD_CHANGE_REQUIRED`, `EVENT_CONTEXT_REQUIRED`.

Les clients peuvent retenter une mutation uniquement avec la même clé et le même payload. Ils doivent traiter `IDEMPOTENCY_CONFLICT` comme une erreur de requête et ne jamais répéter avec un payload différent sous la même clé.

## Contrat machine-readable

La spécification complète est `backend/src/main/resources/openapi/happiguest.yaml` et est servie par `GET /openapi.yaml`. Elle décrit les schémas JSON, le Bearer JWT, les permissions, `Idempotency-Key`, les codes d'erreur et la visibilité du QR.

## Outils clients et vérification

- Collection Bruno sans secrets : `backend/bruno/happiguest`. Renseigner uniquement l'environnement local de Bruno pour les appels authentifiés.
- Client TypeScript typé : `clients/typescript`, utilisable côté web ou Node avec `fetch`.
- Client Kotlin/JVM typé : `clients/kotlin`, utilisable par un client JVM ou comme base d'un client Android ultérieur.
- Les clients ne doivent pas changer la forme des mutations lors d'un retry : conserver la même `Idempotency-Key` pour la même intention, et générer une nouvelle clé pour un payload différent. Les GET peuvent être relancés après une erreur réseau ; les mutations ne sont pas relancées automatiquement sans clé idempotente.

La Phase 2 a implémenté les RemoteRepository Android, la session distante, la configuration réseau de debug et le mapping des réponses. Android ne doit jamais déplacer hors du backend l'autorité des permissions, de la capacité, de la concurrence ou de l'audit.
