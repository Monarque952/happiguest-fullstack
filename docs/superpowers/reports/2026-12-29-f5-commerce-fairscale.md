# F5 — Commerce Web et FairScale

**État :** `READY_FOR_REVIEW` côté code — validation commerciale externe non clôturée

## Objectif

Rendre le parcours Commerce du portail organisateur réellement raccordé au contrat HappiGuest ↔ FairScale, sans appel direct à PawaPay et sans confirmation de paiement fondée sur le seul navigateur.

## Constats corrigés

- La page `/commerce` utilisait encore l’ancien chemin sandbox `orders` puis `payments`.
- Le montant de commande pouvait être construit côté client à partir de lignes envoyées au serveur.
- Aucun historique de statuts FairScale n’était disponible après rechargement de la page.
- Un webhook FairScale tardif pouvait potentiellement régresser un statut déjà terminal.

## Livraison

- Nouveau `POST /api/v1/organizations/{organizationId}/billing/checkout-quote` : le backend relit un devis HappiGuest non expiré, vérifie l’organisation et transmet à FairScale le montant snapshot autorisé par le serveur.
- Nouveau `GET /api/v1/organizations/{organizationId}/billing` : historique limité à des états non sensibles, sans identifiants de fournisseur exposés dans ce nouvel écran.
- La page organisateur affiche catalogue, devise, quantité, devis expirant, téléphone de paiement, états de commande et messages de confirmation différée.
- L’idempotence est liée au devis côté backend ; un retry ne crée pas une nouvelle commande FairScale pour le même devis.
- `FairScaleStatusPolicy` empêche une notification désordonnée de faire régresser un état terminal ; les doublons de webhook restent dédupliqués par identifiant d’événement.
- Le lien `Commandes` est accessible depuis l’espace organisateur.

## Sécurité et périmètre

- HappiGuest appelle uniquement FairScale via son client interne existant.
- Aucun endpoint, secret, identifiant de transaction ou payload PawaPay n’est ajouté dans HappiGuest.
- Le navigateur ne marque jamais une commande comme payée : seul le statut serveur alimenté par webhook est présenté comme confirmé.
- Aucun QR, donnée invité ou fichier de rendu n’est impliqué.
- Aucun site public, Android ou migration SQL n’a été modifié.

## Validation exécutée

- Backend : `./gradlew ktlintCheck test --no-daemon` — réussi.
- Tests FairScale ciblés : `./gradlew ktlintCheck test --tests 'com.happiguest.backend.fairscale.*' --no-daemon` — réussi.
- Portail organisateur : `npm run lint` — réussi.
- Portail organisateur : `npm run typecheck` — réussi.
- Portail organisateur : `npm run test -- --pool=forks --maxWorkers=1 --reporter=dot` — 16 fichiers, 41 tests réussis.
- Portail organisateur : `npm run build` — réussi.
- Contrat FairScale existant : les tests vérifient que les requêtes sortantes ne contiennent pas de payload PawaPay ni `depositId`.

## Limites et décision

Cette PR ne constitue pas une preuve de transaction sandbox authentifiée, de rapprochement, de remboursement, de contrat PSP, de conformité ou de production. Ces éléments restent sous l’autorité FairScale et des gates externes G1/G2/G5.

Décision : `READY_FOR_REVIEW`. Le code F5 est prêt pour revue et CI ; le GO commercial reste `NO-GO` tant que les preuves externes et l’E2E authentifié ne sont pas disponibles.

Rollback : revert du commit fusionné ; aucune migration n’est introduite.
