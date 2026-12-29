# P5 — tranche backend billetterie (P5-01)

## Décision

Le ticketing est un domaine distinct des invitations et du commerce de prestations
`HG-INV-*`. Cette tranche introduit des catégories et des commandes de billets
scopées par événement, avec un verrouillage transactionnel de la capacité.

Les billets gratuits peuvent être émis dans la transaction de commande. Une
commande payante reste `PENDING` et ne crée aucun billet tant qu'un fournisseur
de paiement n'a pas confirmé le règlement côté serveur. Aucun retour navigateur,
aucun client et aucun écran ne peut créer un billet `PAID`.

## API livrée

- `GET /api/v1/events/{eventId}/tickets/categories`
- `POST /api/v1/events/{eventId}/tickets/categories`
- `GET /api/v1/events/{eventId}/tickets/orders`
- `POST /api/v1/events/{eventId}/tickets/orders`
- `DELETE /api/v1/events/{eventId}/tickets/orders/{orderId}`

Les routes sont protégées par l'autorisation événementielle existante. Les
catégories et commandes ne peuvent pas traverser un événement ou une
organisation. La clé `requestKey` rend la création d'une commande idempotente.

## Limites explicites

Cette tranche ne clôt pas P5 et ne prétend pas satisfaire G5. Il reste à
implémenter et prouver, dans des lots séparés :

1. confirmation FairScale/PawaPay et rapprochement, remboursement et chargeback ;
2. émission des billets payés et révocation transactionnelle après remboursement ;
3. credential UQR ticket et intégration au resolver/check-in P4 ;
4. transfert, anti-fraude, checkout participant et justificatif ;
5. tâches, prestataires, ressources, réservations et rapports ;
6. preuves terrain, concurrence multi-portes et tests de bout en bout G5.

Les fichiers PDF/images/QR finaux ne sont ni générés ni conservés côté serveur.

## Rollback

Le rollback applicatif consiste à retirer les routes de la release. La migration
`V23` est forward-only ; elle ne doit pas être éditée après application. Toute
suppression de données ticketing doit passer par une migration de compensation
approuvée, jamais par une suppression manuelle en production.
