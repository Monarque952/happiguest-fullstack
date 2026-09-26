# HappiGuest — Architecture API-first et monolithe modulaire

## Statut

Proposition validée pour cadrage architectural. Cette spécification ne lance pas encore l’implémentation fonctionnelle.

## Objectif

Faire évoluer HappiGuest d’un outil de contrôle d’accès pour un mariage vers une plateforme événementielle complète, multi-organisation et multi-événements.

L’API est le produit central et la source d’autorité. Android, le web et les futures applications sont des clients remplaçables. Le backend doit rester opérationnel même lorsqu’aucun client n’est connecté.

## Principes non négociables

- API-first : toute capacité métier est d’abord définie par un contrat API versionné et testé.
- Autorité serveur : les permissions, transitions d’état, check-ins, invitations et audits sont décidés côté backend.
- Monolithe modulaire : une seule unité déployable au départ, avec des frontières de domaines strictes.
- Multi-tenant : les données d’une organisation ne sont jamais visibles par une autre.
- Multi-événements : plusieurs événements peuvent fonctionner simultanément dans la même organisation.
- Accès événementiel : les rôles opérationnels sont portés par une adhésion à un événement.
- Auditabilité : les actions sensibles sont append-only et conservent leur acteur, leur contexte et leur date.
- Évolution progressive : un module pourra être extrait plus tard sans changer les contrats clients.
- Déploiement autonome : API et PostgreSQL peuvent fonctionner sans dépendance obligatoire à un SaaS externe.

## Modèle d’identité et de périmètre

```text
Platform
└── Organization
    ├── User
    ├── Event
    │   ├── Membership
    │   │   ├── Role
    │   │   ├── Permissions
    │   │   └── expiresAt / revokedAt
    │   ├── Invitations
    │   ├── Guests
    │   ├── Tables
    │   ├── Vendors
    │   ├── Tasks
    │   └── Audit
    └── Organization settings
```

Un utilisateur possède une identité globale, mais ses droits métier sont déterminés par la membership active dans l’événement courant. Une même personne peut être organisateur dans un événement, prestataire dans un autre et agent de contrôle dans un troisième.

Les comptes ne sont pas supprimés automatiquement à la fin d’un événement. L’événement passe en état archivé et les memberships expirent ou sont révoquées. Cette stratégie conserve l’audit et permet de réinviter la même personne. Une politique séparée d’anonymisation ou de suppression différée pourra être définie pour les comptes réellement temporaires, après analyse légale et opérationnelle.

## Rôles initiaux

- `PLATFORM_ADMIN` : administration globale de la plateforme.
- `ORG_ADMIN` : administration d’une organisation.
- `EVENT_OWNER` : marié ou organisateur principal de l’événement.
- `EVENT_MANAGER` : coordination opérationnelle.
- `SUPERVISOR` : supervision, incidents, historique et corrections.
- `CHECKIN_AGENT` : recherche, résolution QR, contrôle et check-in.
- `VENDOR` : accès limité aux informations et tâches du prestataire.
- `GUEST` : accès limité à ses propres informations et actions autorisées.

Les permissions sont exprimées en capacités (`invitation.read`, `checkin.create`, `audit.read`, etc.) et non par des conditions dispersées dans les routes. Les rôles restent des regroupements configurés de permissions.

## Bounded contexts backend

Le backend reste une application déployable, mais ses packages et contrats sont séparés par domaine :

- `identity` : utilisateurs, sessions, authentification et récupération de compte ;
- `organizations` : organisations, paramètres et administration ;
- `events` : cycle de vie des événements et archivage ;
- `memberships` : rattachement utilisateur-événement, expiration et révocation ;
- `permissions` : rôles et politiques d’accès ;
- `invitations` : invitations, QR opaques, statuts et invités ;
- `tables` : tables et affectations ;
- `checkins` : admissions, refus, concurrence et reverse ;
- `vendors` : prestataires et visibilité limitée ;
- `tasks` : tâches et responsables ;
- `schedule` : planning et jalons ;
- `notifications` : email, SMS, push et préférences ;
- `audit` : journal append-only ;
- `reports` : statistiques et exports ;
- `files` : documents et médias, avec stockage abstrait.

Chaque domaine possède ses DTO, services, repositories, politiques et tests. Les autres domaines ne doivent pas manipuler directement ses tables internes.

## API publique

- Base path métier : `/api/v1`.
- Version suivante uniquement lors d’une rupture de contrat : `/api/v2`.
- JSON, UUID et dates UTC ISO-8601.
- OpenAPI versionnée et testée dans la CI.
- `X-Request-ID` unique par requête.
- `Idempotency-Key` obligatoire pour les commandes sensibles répétables.
- Enveloppe d’erreur stable avec code, message, requestId et détails sûrs.
- Pagination cursor-based pour les flux volumineux ; le format est commun à tous les domaines.
- Aucun secret, token, QR complet ou stack trace dans les réponses ou logs.

L’API expose des endpoints techniques indépendants des clients (`/health`, `/ready`, métriques protégées) et des endpoints métier sous `/api/v1`. Les tâches planifiées et webhooks ne nécessitent pas qu’un client mobile soit ouvert.

## Flux asynchrones

Les opérations critiques écrivent leurs données métier et un événement d’outbox dans la même transaction PostgreSQL. Un worker consomme ensuite l’outbox pour les notifications, exports, synchronisations et traitements différés.

Une panne de worker ne doit pas annuler une opération métier déjà validée. Les événements sont idempotents, rejouables et observables. Aucun envoi externe ne doit être effectué directement dans la transaction métier.

## Clients

### Operations Android

Client de terrain pour scanner, rechercher, contrôler les entrées, gérer les incidents et travailler dans des conditions de mobilité. Il reste spécialisé dans les opérations événementielles rapides.

### Organizer Web

Interface principale des mariés et organisateurs : invitations, RSVP, tables, planning, tâches, prestataires, statistiques et suivi de préparation.

### Admin Web

Administration des organisations, utilisateurs, politiques, événements, plans d’abonnement éventuels et opérations de support.

### Guest Web / PWA

Accès individuel d’un invité : confirmation, informations pratiques, accompagnants, préférences et communications autorisées.

### Vendor Portal

Espace limité d’un prestataire : tâches qui lui sont assignées, horaires, documents et échanges nécessaires à l’événement.

Tous ces clients utilisent l’API et ne possèdent aucune règle métier d’autorité.

## Données et source de vérité

HappiGuest est l’autorité opérationnelle pour les données qu’il gère et qui ont été validées : invitations, RSVP, invités, tables, check-ins, tâches, prestataires, planning et audit.

Chaque donnée sensible doit avoir :

- un identifiant stable ;
- un propriétaire d’organisation et, si applicable, d’événement ;
- une date de création et de mise à jour ;
- un historique pour les changements sensibles ;
- une provenance ou un acteur lorsque la donnée provient d’une action utilisateur ou d’une intégration.

Une intégration externe ne remplace pas silencieusement une donnée validée : les conflits doivent être signalés et résolus par une commande explicite.

## Scalabilité et exploitation

La première version reste un monolithe modulaire stateless derrière un reverse proxy. Elle doit pouvoir être répliquée horizontalement avec :

- sessions et idempotence en PostgreSQL ;
- aucun état métier en mémoire JVM ;
- stockage objet abstrait pour les fichiers ;
- workers séparables du processus HTTP ;
- migrations Flyway append-only ;
- timeouts, retries bornés et circuit breakers pour les fournisseurs externes ;
- logs structurés, métriques et traces corrélées par request ID.

Redis, un broker externe ou l’extraction de services ne seront introduits que lorsqu’un besoin mesuré le justifie. Les contrats API et événements internes doivent rendre cette extraction possible sans réécrire les clients.

## Sécurité

- authentification serveur et revalidation de l’utilisateur actif ;
- permissions calculées avec l’organisation et l’événement courant ;
- isolation stricte des tenants ;
- QR opaques, sensibles à la casse et jamais écrits en clair dans les logs ;
- chiffrement TLS en production ;
- secrets uniquement par environnement sécurisé ;
- rotation et révocation des sessions ;
- audit append-only des commandes sensibles ;
- rate limiting et idempotence sur les endpoints exposés ;
- principe du moindre privilège pour chaque client.

## Stratégie d’évolution

1. Fondations multi-tenant : organisations, événements, memberships et permissions.
2. Portail Organizer Web et migration des workflows de préparation.
3. RSVP et Guest Web/PWA.
4. Prestataires, tâches et planning.
5. Notifications et outbox.
6. Rapports, exports et intégrations.
7. Optimisations d’échelle mesurées, éventuellement extraction d’un module.

La plateforme ne doit pas lancer tous ces domaines en même temps. Chaque étape doit fournir son contrat API, ses migrations, ses tests d’autorisation, ses tests d’isolation tenant et sa documentation client.

## Critères d’acceptation architecturaux

- l’API démarre et fonctionne sans client connecté ;
- deux organisations ne peuvent pas lire ou modifier les données l’une de l’autre ;
- les accès sont limités à l’événement et à la membership courants ;
- l’expiration d’un événement révoque l’accès sans supprimer l’audit ;
- Android et le web peuvent être déployés indépendamment ;
- les commandes sensibles sont idempotentes ;
- les événements asynchrones sont rejouables ;
- OpenAPI est la référence vérifiée par tests ;
- le backend peut être répliqué sans état local critique ;
- un module peut être extrait plus tard sans modifier les contrats clients.

## Hors périmètre immédiat

- microservices dès la première itération ;
- marketplace de prestataires ;
- facturation et abonnements ;
- IA générative ;
- synchronisation offline complexe ;
- intégrations externes non spécifiées ;
- suppression automatique irréversible des utilisateurs.
