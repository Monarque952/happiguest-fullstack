# HappiGuest — Backend Integration Contract

Contrat de la future Phase 2 Android ↔ API. La Phase 1 construit le backend mais ne modifie pas les FakeRepository et ne crée aucun client réseau Android.

## Base et transport

- Base métier : `/api/v1`.
- Endpoints techniques : `GET /health`, `GET /ready`, `GET /openapi.yaml`.
- JSON uniquement ; dates/heures UTC ISO-8601 ; identifiants UUID.
- Production publique derrière HTTPS. HTTP local est accepté pour un réseau d’événement isolé.
- Chaque requête reçoit `X-Request-ID` ou en génère un ; l’ID apparaît dans les erreurs et l’audit.

## Authentification

`POST /api/v1/auth/login` reçoit `{username,password,deviceId?}` et renvoie `{accessToken,refreshToken,accessTokenExpiresAt,user}`. Les access tokens JWT durent par défaut 15 minutes et contiennent l’ID utilisateur, le rôle, l’émetteur, l’audience, l’émission et l’expiration. Aucun secret ou mot de passe n’est placé dans le JWT.

`POST /api/v1/auth/refresh` reçoit le refresh token et effectue une rotation. Le token brut n’est jamais stocké en base. `POST /api/v1/auth/logout` révoque la session. `GET /api/v1/auth/me` renvoie l’utilisateur authentifié.

Les rôles serveur sont strictement `AGENT`, `SUPERVISOR`, `ADMIN`. Le rôle du body client n’est jamais une preuve d’autorisation.

## Règles QR et invitations

`qrValue` est required, unique, opaque, immutable, case-sensitive et conservé exactement. Le backend ne génère jamais de QR. Exemple exact :

```text
I1.yCOwiaPXkVxmnoUpqAK-V9kN48_U5IsAoKoyGO0l3Q4
```

Les QR ne sont jamais normalisés avec `lowercase`, `uppercase`, `trim` ou comparaison insensible à la casse. Ils ne sont pas transportés dans une URL et ne doivent pas apparaître dans les logs.

`POST /api/v1/invitations/resolve` reçoit `{qrValue}` et compare exactement. Un QR inconnu renvoie `UNKNOWN_INVITATION`.

`GET /api/v1/invitations?query=&page=&size=` recherche les champs humains : libellé, invité, table et téléphone. `POST /api/v1/invitations` est ADMIN-only. Le PATCH `/api/v1/invitations/{id}` ne possède aucun champ `qrValue`; le serveur conserve toujours l’original.

Les invités portent `{id, invitationId, name}`. Un ID fourni est conservé, un invité sans ID reçoit un UUID et un invité absent est supprimé explicitement.

Statuts : `ACTIVE`, `PARTIALLY_USED`, `USED`, `BLOCKED`, `CANCELLED`. `remainingCount = capacity - admittedCount`, borné à zéro pour la représentation. BLOCKED et CANCELLED refusent tout nouveau check-in.

## Tables et permissions

- `GET /api/v1/tables`, `GET /api/v1/tables/{id}` : rôles authentifiés.
- `POST`, `PATCH`, `DELETE /api/v1/tables...` : ADMIN-only.
- `POST /api/v1/invitations/{id}/block` et `/unblock` : SUPERVISOR ou ADMIN.
- `POST /api/v1/invitations/{id}/cancel` avec `{reason}` : ADMIN-only.
- `GET /api/v1/users`, `POST /api/v1/users`, `PATCH`, `/disable`, `/enable`, `/reset-password` : ADMIN-only.

Une table référencée ne peut pas être supprimée. Les opérations sensibles sont auditées.

## Check-in et idempotence

`POST /api/v1/check-ins` reçoit `{invitationId,persons,deviceId?,clientRequestId?}`. L’identité de l’agent vient exclusivement du JWT. `Idempotency-Key` est prévu pour la Phase 2 et `clientRequestId` est persisté pour l’admission.

La transaction PostgreSQL verrouille l’invitation avec `SELECT ... FOR UPDATE`, recharge le statut et le compteur, vérifie `persons > 0` et la capacité, insère le passage, incrémente le compteur, recalcule le statut, écrit l’audit et stocke la réponse idempotente. Deux admissions concurrentes sur 0/1 donnent exactement une réussite et une erreur, jamais 2/1.

Résultats métier : `Success`, `AlreadyUsed`, `CapacityExceeded`, `Blocked`, `Cancelled`, `UnknownInvitation`, `Conflict`, `Unauthorized`, `ServerError`. Les erreurs HTTP sont enveloppées dans `{error:{code,message,requestId,details}}`.

`POST /api/v1/check-ins/{id}/reverse` est SUPERVISOR/ADMIN et exige une raison. Le check-in original reste en base avec `reversedAt`, `reversedBy` et `reverseReason`; un second reverse renvoie `CONFLICT`.

`POST /api/v1/access-refusals` persiste un refus. Pour un QR inconnu, seul un fingerprint SHA-256 est stocké. Les mots de passe, tokens et QR bruts ne sont jamais mis dans les logs ou métadonnées d’audit.

## Historique, audit et statistiques

- `GET /api/v1/check-ins` : historique paginé, autorisation selon rôle.
- `GET /api/v1/audit?page=&size=&action=` : SUPERVISOR/ADMIN, append-only, sans endpoint de suppression.
- `GET /api/v1/statistics/dashboard` : SUPERVISOR/ADMIN, agrégats PostgreSQL : invitations, personnes attendues/admisses/restantes, statuts et refus.

Actions d’audit : `LOGIN`, `LOGOUT`, `USER_CREATED`, `USER_UPDATED`, `USER_DISABLED`, `INVITATION_CREATED`, `INVITATION_UPDATED`, `INVITATION_CANCELLED`, `INVITATION_BLOCKED`, `INVITATION_UNBLOCKED`, `CHECKIN_CREATED`, `CHECKIN_REVERSED`, `TABLE_CREATED`, `TABLE_UPDATED`, `TABLE_DELETED`, `UNKNOWN_QR_SCANNED`, `ACCESS_REFUSAL`.

## Erreurs

Le backend utilise notamment `VALIDATION_ERROR`, `UNAUTHORIZED`, `FORBIDDEN`, `NOT_FOUND`, `UNKNOWN_INVITATION`, `ALREADY_USED`, `CAPACITY_EXCEEDED`, `BLOCKED`, `CANCELLED`, `CONFLICT`, `IDEMPOTENCY_CONFLICT`, `INVALID_CREDENTIALS`, `ACCOUNT_DISABLED`, `RATE_LIMITED` et `INTERNAL_ERROR`.

## Phase 2

La Phase 2 implémentera les RemoteRepository Android, la session distante, la configuration réseau HTTPS, le mapping des réponses et les retries/idempotence côté client. Elle ne doit pas déplacer l’autorité des permissions, de la capacité, de la concurrence ou de l’audit hors du backend.
