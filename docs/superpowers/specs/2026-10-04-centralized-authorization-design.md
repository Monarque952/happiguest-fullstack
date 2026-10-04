# HappiGuest — Autorisation centralisée et contexte événementiel

## Objectif

Faire de l’API HappiGuest l’autorité unique et explicite pour les décisions d’accès de tous les clients opérationnels, afin qu’un refus soit déterminé par une règle unique et présenté avec une cause compréhensible.

Le site public marketing est hors périmètre et ne doit pas être modifié.

## Problème observé

Le système possède déjà un rôle global (`AGENT`, `SUPERVISOR`, `ADMIN`) et des rôles événementiels (`PLATFORM_ADMIN`, `ORG_ADMIN`, `EVENT_OWNER`, etc.). Toutefois, les contrôles sont répartis entre les routes, le contexte événementiel, `JdbcMembershipService`, les ensembles de rôles et le statut de l’événement.

Un événement archivé peut encore apparaître dans le sélecteur parce que la réponse `/me/events` expose l’état de la membership, tandis que la validation opérationnelle vérifie aussi que l’événement n’est pas archivé. Le client traduit alors plusieurs causes différentes en `FORBIDDEN` et affiche un message de permission trompeur.

## Décisions d’architecture

### 1. Service de décision unique

Ajouter un service backend focalisé sur la décision, par exemple `AuthorizationService`, qui reçoit :

- l’utilisateur courant ;
- l’identifiant d’événement demandé ;
- la permission métier requise.

Il résout le contexte et retourne une décision typée ou lève une `ApiException` avec une cause stable. Les routes ne doivent plus refaire elles-mêmes les mêmes comparaisons de rôle et de statut.

Le service doit distinguer au minimum :

- absence d’authentification ;
- rôle global insuffisant ;
- événement introuvable ;
- événement archivé ou non opérationnel ;
- membership absente, révoquée ou expirée ;
- permission événementielle insuffisante ;
- changement de mot de passe obligatoire.

### 2. Permissions conservées, règles regroupées

Les rôles existants et les permissions existantes sont conservés. Les ensembles de rôles (`CHECK_IN_ROLES`, `EVENT_MANAGER_ROLES`, `MEMBERSHIP_MANAGER_ROLES`, `AUDIT_ROLES`) deviennent la source unique de correspondance pour le service d’autorisation, au lieu d’être interprétés directement par chaque route.

`ADMIN` conserve son privilège global de plateforme, mais l’état de l’événement reste contrôlé. Un administrateur peut gérer les ressources selon les règles existantes ; il ne doit pas obtenir de statistiques opérationnelles d’un événement archivé simplement parce qu’il est `ADMIN`.

### 3. Codes d’erreur stables

Étendre le contrat d’erreur avec des codes distincts, notamment :

- `GLOBAL_ROLE_DENIED` ;
- `EVENT_NOT_FOUND` ;
- `EVENT_NOT_OPERATIONAL` ;
- `EVENT_ACCESS_DENIED` ;
- `EVENT_MEMBERSHIP_EXPIRED` ;
- `EVENT_PERMISSION_DENIED`.

Les codes historiques restent compatibles lorsque cela est nécessaire, mais les nouvelles décisions doivent utiliser le code le plus précis. Le message serveur reste non sensible et le `requestId` reste corrélable.

### 4. Contexte événementiel fiable

Le contrat de `/api/v1/me/events` doit permettre au client de distinguer au minimum :

- membership active ou non ;
- événement actif ou archivé ;
- événement sélectionnable pour les modules opérationnels.

Le portail opérations et le portail organisateur ne doivent proposer comme événements opérationnels que ceux qui sont réellement utilisables par l’API. Un événement archivé peut rester visible dans un écran d’historique ou de profil, mais il ne doit pas être présenté comme événement actif.

### 5. Clients cohérents

Le client Web principal, le client Web organisateur et le client Android doivent conserver l’autorité du backend. Ils doivent seulement :

- transmettre le contexte événementiel ;
- afficher les événements sélectionnables selon le contrat ;
- afficher le message correspondant au code d’erreur ;
- demander une actualisation de session/contexte lorsqu’un accès devient obsolète.

La logique cliente ne doit jamais remplacer le contrôle serveur ni s’accorder un rôle.

## Flux cible

```text
Requête authentifiée
  -> AuthorizationService
     -> utilisateur actif et mot de passe conforme
     -> événement existant et état opérationnel
     -> membership active et non expirée
     -> permission correspondant au rôle
  -> décision autorisée
  ou
  -> code d’erreur précis + requestId
```

## Périmètre fonctionnel

Les routes suivantes doivent utiliser la même décision d’autorisation :

- statistiques ;
- invitations ;
- tables ;
- check-in et refus ;
- historique des passages ;
- audit ;
- gestion des memberships ;
- gestion des utilisateurs et des événements lorsqu’elles utilisent un contexte événementiel.

Les routes purement plateforme ou d’authentification ne doivent être modifiées que si elles réutilisent actuellement une règle dupliquée.

## Tests et critères d’acceptation

Le changement est accepté uniquement si :

1. un `ADMIN` sur un événement actif obtient les statistiques ;
2. un `ADMIN` sur un événement archivé reçoit `EVENT_NOT_OPERATIONAL`, jamais un message générique de permission ;
3. une membership révoquée ou expirée est refusée, même si le rôle affiché était élevé ;
4. un rôle insuffisant reçoit `EVENT_PERMISSION_DENIED` ;
5. un utilisateur globalement insuffisant reçoit `GLOBAL_ROLE_DENIED` ;
6. l’événement archivé n’est pas proposé comme événement opérationnel dans les portails ;
7. le contexte `X-Event-ID` est vérifié à chaque route concernée ;
8. les clients Web et Android restent compatibles avec les réponses existantes non concernées ;
9. les tests backend, Web, Android et les contrôles de compilation passent ;
10. le site public marketing n’a aucun fichier modifié.

## Stratégie de livraison

Le changement sera livré en petites étapes vérifiables :

1. tests de caractérisation et contrat d’erreur ;
2. service central et migration des contrôles backend ;
3. exposition du statut événementiel et correction des sélecteurs ;
4. messages clients ;
5. tests de bout en bout et vérification de production.

Aucune donnée de production ne sera modifiée pour tester cette évolution. Les tests utiliseront des fixtures isolées ou des données temporaires explicitement nettoyées.
