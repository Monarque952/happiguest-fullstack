# P2 — PawaPay : état de la tranche technique

**Statut au 28 décembre 2026 : READY_FOR_REVIEW — parcours sandbox rapproché et idempotence vérifiée**

## Décisions prises

1. PawaPay est ajouté comme adaptateur backend optionnel. Il reste désactivé par défaut (`PAWAPAY_ENABLED=false`) afin de préserver le comportement existant.
2. Une tentative PawaPay est créée côté serveur avant l'appel fournisseur, avec un `depositId` UUID réutilisable en cas de retry. La commande reste `PENDING` tant qu'un callback signé et un état fournisseur vérifié n'ont pas été reçus.
3. Le callback est accepté uniquement après : validation du `Content-Digest`, validation de la signature RFC 9421 ECDSA P-256, contrôle de l'expiration, récupération des clés publiques PawaPay, puis comparaison avec `GET /v2/deposits/{depositId}`.
4. Seul l'état fournisseur `COMPLETED` crédite les droits commerciaux. Les callbacks non finaux sont acceptés sans émission de droits. Les événements sont dédupliqués par fournisseur, identifiant externe, tentative et type.
5. Le règlement partagé entre SANDBOX et PAWAPAY conserve la même transaction, les mêmes contrôles de montant/devise, l'idempotence et les mêmes écritures d'audit.

## Configuration prévue

Variables secrètes à fournir uniquement par l'environnement d'exécution :

- `PAWAPAY_ENABLED=true`
- `PAWAPAY_ENVIRONMENT=sandbox` ou `production`
- `PAWAPAY_API_TOKEN=<secret non versionné>`
- `PAWAPAY_CALLBACK_URL=https://<hôte-backend>/api/v1/webhooks/pawapay/deposit`
- `PAWAPAY_API_BASE_URL` et `PAWAPAY_PUBLIC_KEYS_URL` sont optionnelles ; les URLs officielles de l'environnement choisi sont utilisées par défaut.

Le callback saisi dans le dashboard doit être exactement celui de `PAWAPAY_CALLBACK_URL`. Aucun token n'est stocké dans Git, les logs ou cette documentation.

## Vérifications exécutées

- `./gradlew ktlintCheck test build` dans `backend/` : **BUILD SUCCESSFUL** avant le déploiement du correctif de décodage.
- Tests ciblés après le correctif (`./gradlew ktlintFormat test --tests '*PawaPay*' --tests '*CommerceIntegrationTest'`) : **BUILD SUCCESSFUL**.
- Tests PawaPay et suite backend complète avec PostgreSQL Testcontainers : **65 tests exécutés, 0 échec** lors de la validation précédente ; la suite complète doit être rejouée sur le commit final avant merge.
- Test négatif de signature : corps modifié refusé.
- Test de configuration : token exigé seulement lorsque PawaPay est activé.
- Test d'intégration commerce existant : règlement SANDBOX et idempotence toujours validés.

## Configuration sandbox réalisée

- Les quatre callbacks PawaPay (checkouts, deposits, payouts, refunds) pointent vers `https://guest-api.happinesskolwezi.com/api/v1/webhooks/pawapay/deposit`.
- Le token sandbox est installé uniquement dans l'environnement root-owned du VPS et n'est pas versionné.
- Le backend de production utilise l'image immuable `sha256:0d86b8c3e20fcf99f6d26bd86f28d15c1bad3cad1357861bf73b1ee4360b3c9b` avec `PAWAPAY_ENABLED=true`.
- L'appel authentifié PawaPay `active-conf` a répondu HTTP 200 ; les fournisseurs COD disponibles ont été détectés.
- Le callback public non signé a été refusé HTTP 401, ce qui confirme que la route n'accepte pas un POST arbitraire.
- Un dépôt sandbox réel a été initié puis contrôlé chez PawaPay ; sa réponse d'état enveloppée (`data`) a révélé et permis de corriger le décodage client.
- Après déploiement du correctif, le callback signé rejoué par PawaPay a été accepté HTTP 202 et rapproché : `PENDING -> PAID`, `PENDING -> CAPTURED`, une autorisation commerciale émise.
- Le même callback a été rejoué une seconde fois : l'état est resté `PAID|CAPTURED` et le nombre d'événements est resté à `1`, preuve d'idempotence sur ce parcours.
- Les six lignes temporaires créées pour le test ont été supprimées et vérifiées absentes. Le dépôt sandbox reste dans l'historique du fournisseur et n'est pas supprimable depuis HappiGuest.

## Limites et gate restant

- Le remboursement PawaPay et la réconciliation périodique provider restent à implémenter avant le gate G2.
- La mise en production reste **NO-GO** tant que le contrat PSP, la configuration merchant, les sauvegardes/restauration, le runbook de rollback et les validations juridiques ne sont pas prouvés.

## Retour arrière

Désactiver `PAWAPAY_ENABLED` et retirer `PAWAPAY_CALLBACK_URL` de l'environnement. Le code conserve le chemin SANDBOX de test et ne modifie aucune migration Flyway existante.
