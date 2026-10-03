# HappiGuest V1.1 — Cycle de vie et administration cohérents

## Contexte et objectif

L’audit de la V1 montre que les parcours opérationnels sont complets, mais que certaines ressources ne disposent pas encore d’un cycle de vie administratif cohérent. L’objectif de cette évolution est d’ajouter les opérations réellement utiles — consultation, modification, archivage, restauration et réactivation — sans introduire de suppression physique dangereuse ni casser l’audit.

La V1.1 doit rendre le backend, le contrat OpenAPI, le portail administrateur et le portail organisateur cohérents sur les mêmes règles métier et les mêmes permissions.

## Décisions de conception

### Conservation des données

- Les invitations ne sont jamais supprimées : elles sont annulées.
- Les check-ins ne sont jamais supprimés : ils sont inversés avec motif.
- Les refus d’accès sont append-only et deviennent consultables.
- Les utilisateurs sont désactivés, jamais supprimés depuis l’interface métier.
- Les organisations et événements sont archivables/restaurables.
- Une suppression physique d’organisation n’est pas une opération V1.1. Une organisation archivée reste récupérable et sert à conserver l’historique.

Cette stratégie protège les statistiques, l’audit et les historiques opérationnels.

### États

- Organisation : `ACTIVE`, `ARCHIVED`.
- Événement : `DRAFT`, `ACTIVE`, `ARCHIVED`.
- Membership : `ACTIVE`, `EXPIRED`, `REVOKED`.
- Les transitions invalides sont refusées avec une erreur métier explicite.
- Une organisation archivée ne peut plus créer d’événement ni recevoir de modification métier, mais peut être restaurée par un administrateur.
- Un événement archivé ne peut plus recevoir de check-in, invitation, table ou RSVP public.

### Permissions

- `ADMIN` : administration plateforme complète.
- `ORG_ADMIN` et `EVENT_OWNER` : modification des événements et gestion des memberships de leurs événements actifs.
- `EVENT_MANAGER` : gestion opérationnelle autorisée par les permissions existantes.
- `SUPERVISOR` : supervision et audit selon les règles existantes.
- `AGENT` : opérations de terrain uniquement.
- Un acteur ne peut jamais modifier ou archiver une ressource hors de son organisation/événement autorisé.
- Un utilisateur ne peut pas révoquer sa propre membership active.

## Contrat API cible

### Organisations

- `GET /api/v1/organizations` — liste réservée à `ADMIN`.
- `GET /api/v1/organizations/{organizationId}` — consultation autorisée.
- `POST /api/v1/organizations` — création réservée à `ADMIN`.
- `PATCH /api/v1/organizations/{organizationId}` — modification du nom et du slug par `ADMIN`.
- `POST /api/v1/organizations/{organizationId}/archive` — archivage par `ADMIN`.
- `POST /api/v1/organizations/{organizationId}/restore` — restauration par `ADMIN`.

Le modèle d’organisation expose `status` et `archivedAt`. Le slug reste unique et validé avant écriture.

### Événements

- `PATCH /api/v1/events/{eventId}` — modification du nom et des dates par un gestionnaire autorisé.
- Les dates sont validées comme ISO-8601 et `endsAt >= startsAt`.
- Une modification est refusée si l’événement est archivé.
- Les opérations existantes `archive` et `restore` sont conservées et auditées.

### Memberships

- `PATCH /api/v1/events/{eventId}/memberships/{membershipId}` — modification du rôle et de l’expiration.
- `POST /api/v1/events/{eventId}/memberships/{membershipId}/restore` — réactivation d’une membership révoquée ou expirée.
- Le rôle est contrôlé par une liste fermée et l’utilisateur cible doit être actif.
- Une seule membership par utilisateur et événement est conservée grâce à la contrainte existante.

### Utilisateurs

- `GET /api/v1/users/{id}` — consultation individuelle réservée à `ADMIN`.
- La désactivation révoque immédiatement les sessions de l’utilisateur.
- La suppression utilisateur reste volontairement absente.

### Refus d’accès

- `GET /api/v1/access-refusals` — historique paginé, filtré par événement et rôle.
- Les QR inconnus restent représentés uniquement par leur empreinte, jamais par leur valeur brute.
- Les refus restent immuables.

## Données et migration

Une migration ajoute à `organizations` :

- `status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'` avec contrainte `ACTIVE|ARCHIVED` ;
- `archived_at TIMESTAMPTZ NULL` ;
- une contrainte cohérente entre statut et date d’archivage ;
- un index sur `status`.

Les services JDBC effectuent les contrôles d’état dans la même transaction que l’écriture. Chaque mutation écrit un audit avec l’entité concernée et le `requestId`.

## Portails clients

### Portail administrateur (`clients/web`)

- Ajouter les méthodes API correspondant aux nouveaux endpoints.
- Ajouter une gestion lisible des organisations et de leur état.
- Permettre les actions archivage/restauration avec confirmation.
- Ajouter la consultation détaillée d’un utilisateur et l’historique des refus.
- Ne pas afficher d’action de suppression physique.

### Portail organisateur (`clients/web-organizer`)

- Ajouter l’édition du nom et des dates d’un événement dans les paramètres.
- Ajouter l’édition du rôle et de l’expiration d’un membre.
- Ajouter la réactivation d’une membership non active.
- Refléter immédiatement les nouveaux états après mutation et après rafraîchissement.

### Application Android

Aucune nouvelle capacité de suppression n’est ajoutée. Les modèles et le client réseau doivent seulement accepter les nouveaux statuts si une réponse les expose. Les tests de sélection d’événement doivent continuer à exclure les événements archivés des opérations terrain.

## Tests et critères d’acceptation

- Tests JDBC d’intégrité : migration, statuts, transitions et contraintes de dates.
- Tests de permissions pour `ADMIN`, `ORG_ADMIN`, `EVENT_OWNER`, `EVENT_MANAGER`, `SUPERVISOR` et `AGENT`.
- Tests de réactivation d’une membership sans duplication.
- Tests de pagination et de filtrage des refus d’accès.
- Tests de contrat OpenAPI synchronisés avec les routes réelles.
- Tests unitaires des clients Web et des états d’interface.
- Smoke-test de production enrichi pour vérifier les nouveaux endpoints sur une fixture temporaire, puis archiver la fixture.
- Tous les workflows GitHub doivent rester verts avant fusion.

## Hors périmètre

- Suppression physique générale des organisations, événements, invitations, utilisateurs, check-ins ou logs.
- Modification du protocole RSVP invité.
- Refonte graphique générale des clients.
- Nouvelle synchronisation temps réel : elle reste traitée par l’objectif WebSocket déjà séparé.

## Critère de sortie

La V1.1 est considérée comme terminée lorsque chaque ressource possède un cycle de vie explicite, que les mutations autorisées sont disponibles dans le backend et les portails concernés, que les mutations interdites sont testées, que l’OpenAPI est à jour et que les contrôles GitHub et de production sont verts.
