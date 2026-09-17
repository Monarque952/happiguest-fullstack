# HappiGuest — Backend Integration Contract

Ce document prépare la Phase 1. Il ne décrit pas une implémentation présente : la Phase 0 utilise uniquement les FakeRepository locaux et ne contient aucun serveur, endpoint, PostgreSQL, JWT, client réseau ou RemoteRepository.

## Architecture contractuelle

L’UI Compose et les ViewModels dépendent des interfaces du domaine :

- `AuthRepository` : session courante, connexion username/password exacts et logout.
- `InvitationRepository` : observation, recherche, création, mise à jour, statut, annulation et association des invités.
- `CheckInRepository` : résolution/contrôle, refus, historique et reverse check-in.
- `TableRepository` : tables, capacité et compteurs d’occupation.
- `AuditRepository` : journal immuable des opérations sensibles.
- `StatisticsRepository` : statistiques dérivées des invitations, passages et tables.
- `SettingsRepository` : préférences locales de l’application.

La future implémentation distante devra seulement implémenter ces contrats et être fournie par `AppContainer`. Les écrans, la navigation et les ViewModels ne doivent pas être réécrits.

## Identifiant QR

`qrValue` est :

- required ;
- unique ;
- immutable après création de l’invitation ;
- opaque ;
- case-sensitive ;
- conservé exactement tel que scanné.

Exemple :

```text
I1.yCOwiaPXkVxmnoUpqAK-V9kN48_U5IsAoKoyGO0l3Q4
```

Le système ne génère jamais de QR. Le QR existe déjà sur le support d’invitation et sert d’identifiant de rapprochement. Les opérations `uppercase`, `lowercase`, `trim` appliquées à la valeur non vide et les comparaisons `ignoreCase` sont interdites. Les routes URI ne doivent pas transporter la valeur brute.

## Invitations et invités

Une invitation expose un identifiant interne, `qrValue`, libellé, type `SINGLE|COUPLE|GROUP`, capacité, nombre admis, table, invités, téléphone facultatif, notes et statut `ACTIVE|PARTIALLY_USED|USED|BLOCKED|CANCELLED`.

`remainingCount = max(0, capacity - admittedCount)`. Une mise à jour conserve les IDs des invités existants et crée un ID uniquement pour un nouvel invité ; chaque invité référence toujours le bon `invitationId`.

La création avec un QR déjà associé retourne un conflit. Une modification ne peut pas changer le QR. Une invitation `CANCELLED` ne peut jamais être admise.

## Contrôle et concurrence

Le scan et la recherche ne consomment rien. L’admission exige une confirmation humaine et transmet le QR exact ou l’identifiant interne selon le contrat du repository. L’opération doit être atomique : deux admissions concurrentes sur `0/1` ne peuvent pas produire `2/1`.

Résultats de contrôle futurs :

```text
Success
AlreadyUsed
CapacityExceeded
Blocked
Cancelled
UnknownInvitation
Conflict
Unauthorized
ServerError
```

`reverseCheckIn` ne supprime jamais silencieusement un passage : il le marque `REVERSED`, restaure la capacité correspondante et conserve le motif.

## Authentification et permissions

La session présente ouvre Dashboard, sinon Login. Logout invalide la session et la pile de navigation. Les rôles sont `AGENT`, `SUPERVISOR` et `ADMIN`. Les permissions doivent être contrôlées côté domaine/use-case et côté routes, pas seulement par masquage de boutons. Le QR complet est une donnée sensible et doit rester limité aux opérations administratives nécessaires.

## Audit obligatoire

Les actions normalisées sont :

```text
LOGIN
LOGOUT
INVITATION_CREATED
INVITATION_UPDATED
INVITATION_CANCELLED
INVITATION_BLOCKED
INVITATION_UNBLOCKED
CHECKIN_CREATED
CHECKIN_REVERSED
TABLE_CREATED
TABLE_UPDATED
TABLE_DELETED
UNKNOWN_QR_SCANNED
```

Chaque opération est journalisée une seule fois au niveau responsable de l’opération ; les ViewModels ne doivent pas dupliquer les événements émis par un repository.

## Phase 1

La Phase 1 pourra ajouter des DTO, une authentification distante, la gestion des erreurs réseau et des implémentations `RemoteRepository` derrière les interfaces existantes. Elle devra préserver les invariants QR, capacité, concurrence, audit, permissions et IDs invités définis ici.
