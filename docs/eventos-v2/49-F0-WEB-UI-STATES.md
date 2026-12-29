# 49 — F0 : registre des états UI frontend Web

**Statut :** `READY_FOR_REVIEW` — convention commune à implémenter et tester  
**Référence :** [46 — baseline et traçabilité](46-F0-FRONTEND-BASELINE-TRACEABILITY.md)

## États obligatoires de tout écran métier

| État | Comportement attendu |
|---|---|
| `loading` | skeleton ou indication claire ; aucune action destructive possible |
| `ready` | données et actions autorisées affichées |
| `empty` | explication et prochaine action utile, sans fausse donnée |
| `error` | message sûr, identifiant de requête si disponible, réessai contrôlé |
| `forbidden` | permission insuffisante ; aucune donnée d’une autre organisation/événement |
| `not-found` | ressource absente ou non visible ; pas de fuite d’existence |
| `session-expired` | renouvellement automatique si possible, sinon retour login avec destination conservée |
| `network-offline` | mutation bloquée ou explicitement différée ; aucune promesse offline non implémentée |
| `rate-limited` | attente et réessai borné, sans boucle infinie |
| `conflict` | explication et rechargement de la ressource avant nouvelle action |
| `success` | confirmation utile et invalidation des données concernées |

## États par domaine

| Domaine | Empty state | Erreurs à gérer | Mutation sensible |
|---|---|---|---|
| événements | aucun événement actif | accès refusé, organisation absente | publication/archivage |
| invitations | aucune invitation | inconnue, bloquée, annulée, capacité | création/import/annulation |
| RSVP | réponse non fournie | lien expiré, invitation inconnue, deadline | réponse et modification |
| UQR | caméra indisponible, saisie attendue | token invalide, hors événement, révoqué | rotation/émission selon rôle |
| check-in | aucun passage | déjà admis, capacité, refus, réseau | admission/reverse |
| tables | aucune table | capacité invalide, conflit | création/modification/suppression |
| équipe | aucun membre | rôle interdit, expiration, révocation | membership/délégation |
| commerce | aucun catalogue/devis | devis expiré, commande refusée, paiement en attente | commande/checkout |
| billets | aucune catégorie/commande | capacité, transfert interdit, paiement non confirmé | émission/transfert |
| opérations P5 | aucune tâche/ressource | conflit de capacité, réservation expirée | réservation/assignation |
| analytics | aucune donnée sur la période | filtre invalide, accès refusé | aucune |

## Contrat de rafraîchissement initial

- Après une mutation réussie : invalider la ressource et les agrégats dépendants.
- Après changement d’événement : vider les données de l’ancien événement avant de charger le nouveau.
- Au retour de visibilité : rafraîchir les états opérationnels sensibles, avec une fréquence bornée.
- Lors d’un `401` : tenter une rotation de session une fois, puis rediriger.
- Lors d’un `403` : ne pas retenter automatiquement.
- Lors d’un conflit d’idempotence : afficher l’état serveur et ne pas générer une seconde mutation arbitraire.
- En cas de perte réseau pendant une admission : ne jamais afficher une admission confirmée localement.

## Règles de confidentialité UI

- ne jamais afficher un bearer UQR complet à un rôle non autorisé ;
- ne jamais mettre un QR brut dans l’URL, le titre, le Referer, une télémétrie ou un message d’erreur ;
- ne jamais afficher de PAN, CVV, secret SMTP ou clé FairScale ;
- ne jamais révéler si une ressource existe lorsque la réponse backend est `403/404` indistinguable selon la politique ;
- ne jamais conserver une réponse RSVP sensible dans le service worker ou un cache partagé.

## Gate

Chaque nouvelle page doit référencer les états applicables dans la matrice de traçabilité. Les tests composants doivent couvrir au minimum `loading`, `empty`, `error`, `forbidden` et `success` ; les parcours transactionnels ajoutent `conflict`, `session-expired` et `network-offline`.
