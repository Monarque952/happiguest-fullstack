# HappiGuest — Contexte événementiel et synchronisation inter-clients

## Statut

Conception retenue pour harmoniser Android, le Web opérateur et le Web Organizer autour du même événement actif et d'une synchronisation quasi temps réel. La cible est le périmètre V1 actuel, sans introduire de WebSocket, de broker ou de push avant qu'un besoin mesuré ne le justifie.

## Objectif

Faire fonctionner les trois clients sur la même donnée serveur, dans le même périmètre événementiel, avec une visibilité des changements en moins de 15 secondes lorsque le client est visible et connecté.

Le système doit rester sûr lorsqu'un compte est déconnecté, désactivé, révoqué d'un événement, lorsqu'un événement change ou lorsqu'un endpoint devient temporairement indisponible.

## État de départ établi

- Le backend est l'autorité métier et expose déjà `GET /api/v1/me/events` ainsi que le contexte `X-Event-ID`.
- Le Web opérateur sélectionne un événement et transmet déjà `X-Event-ID`.
- Le Web Organizer sélectionne un événement dans l'URL et transmet déjà `X-Event-ID`.
- Android rafraîchit ses read models toutes les 15 secondes lorsqu'il est au premier plan, mais ne sélectionne pas d'événement et ne transmet pas `X-Event-ID`.
- Les deux clients Web rafraîchissent principalement au montage, après mutation ou sur action manuelle.
- Les trois clients n'utilisent pas de flux serveur push. La synchronisation retenue est donc du polling visible, borné et annulable.

## Principes non négociables

1. PostgreSQL et le backend restent la source de vérité.
2. Aucun client ne peut choisir ou simuler un rôle, une permission, une capacité ou un statut autorisé.
3. Une donnée en mémoire est toujours associée à un `eventId` explicite lorsqu'elle est événementielle.
4. Un changement de contexte invalide immédiatement les read models de l'ancien événement.
5. Le rafraîchissement est actif uniquement lorsque l'interface est visible/active ; il est annulé en arrière-plan.
6. Une erreur d'un endpoint ne doit pas empêcher les autres domaines de se rafraîchir.
7. Les mutations critiques conservent leurs règles d'idempotence existantes.
8. Aucun secret, token ou compte réel n'est ajouté au dépôt.

## Architecture retenue

### Android

Ajouter un repository de contexte événementiel qui lit `/api/v1/me/events`, expose les memberships accessibles et persiste uniquement l'identifiant d'événement sélectionné dans les réglages locaux sécurisés. Après restauration de session ou connexion, l'application sélectionne l'événement mémorisé s'il est encore `ACTIVE`, sinon le premier événement actif ; si aucun événement actif n'est disponible, elle affiche un état explicite et n'envoie aucune requête métier ambiguë.

Le `RemoteHttpClient` reçoit le contexte événementiel courant et ajoute `X-Event-ID` aux requêtes métier. Les routes d'authentification et `/me/events` restent indépendantes du contexte. La sélection d'événement est modifiable depuis un écran dédié et provoque l'effacement/invalidation des listes locales avant le rechargement du nouvel événement.

Le coordinateur de rafraîchissement existant reste la mécanique de synchronisation : il ne démarre qu'après authentification et sélection d'un événement actif, rafraîchit les repositories avec le contexte courant et s'annule lorsque l'activité n'est plus visible ou que la session/contexte disparaît.

### Web opérateur

Conserver TanStack Query et son cache indexé par `eventId`. Activer le rafraîchissement visible de 15 secondes, le rafraîchissement au focus/retour de visibilité et l'arrêt en arrière-plan. Les mutations continuent d'invalider les queries liées à l'invitation, aux check-ins, aux tables et aux statistiques.

### Web Organizer

Ajouter un hook de rafraîchissement visible partagé par les pages événementielles. Il déclenche un chargement immédiat au montage, au retour de visibilité et au focus, puis un chargement borné toutes les 15 secondes uniquement lorsque la page est visible. Il est désactivé pendant une mutation et annulé au démontage. Les pages continuent d'effectuer un rechargement immédiat après leur propre mutation.

## Contrat de contexte Android

Le modèle Android doit représenter au minimum :

- `eventId` ;
- nom de l'événement ;
- organisation ;
- rôle événementiel ;
- statut de membership ;
- expiration éventuelle.

Le client ne doit pas utiliser silencieusement `LEGACY_EVENT_ID` lorsqu'un compte possède plusieurs événements ou lorsqu'aucune membership active n'existe. Une compatibilité contrôlée peut être conservée uniquement pour un compte legacy explicitement identifié par le backend, sans contourner une réponse `403` ou `EVENT_CONTEXT_REQUIRED`.

## Gestion des erreurs et transitions

- `401` définitif : effacer la session et arrêter le rafraîchissement.
- `403` lié à la membership : invalider l'événement sélectionné, recharger `/me/events` et afficher le sélecteur/état d'accès.
- `EVENT_CONTEXT_REQUIRED` ou événement inconnu : ne pas réessayer avec un autre événement automatiquement.
- erreur réseau ou `5xx` : conserver les données visibles, signaler l'état dégradé et réessayer au cycle suivant.
- changement d'événement : aucune donnée de l'ancien événement ne doit rester visible après l'état de transition.

## Validation attendue

### Tests unitaires

- sélection initiale et sélection persistée Android ;
- rejet d'un événement expiré/révoqué ;
- ajout de `X-Event-ID` sur les routes métier et absence sur les routes globales ;
- invalidation lors du changement d'événement ;
- cycle visible, focus, visibilité et annulation du polling Web ;
- absence de rafraîchissement en arrière-plan.

### Tests d'intégration

- deux événements accessibles au même utilisateur restent isolés ;
- une mutation backend est visible par un autre client au prochain cycle ;
- une membership révoquée bloque les requêtes opérationnelles ;
- login, refresh rotatif, changement de contexte et logout restent compatibles.

### Gates de production

- backend, OpenAPI et builds des trois clients validés ;
- API `/health` et `/ready` publiques valides ;
- APK release signé avec l'URL API HTTPS correcte ;
- Organizer sous `/organizer` et Web opérateur sous leur surface respective ;
- scénario de mutation croisée reproductible avec un seul appareil si nécessaire, puis validation physique Pixel dès qu'un second appareil est disponible.

## Hors périmètre

- WebSockets, SSE, Firebase Cloud Messaging ou broker externe ;
- synchronisation offline complète ;
- réécriture globale des DTO en génération OpenAPI ;
- nouveaux domaines métier Organizer ;
- modification des règles backend non nécessaire au contexte événementiel.
