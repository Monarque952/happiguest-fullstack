# P2 — Clôture de l’intégration HappiGuest ↔ FairScale

**Date :** 29 décembre 2026 17:24 UTC+2  
**Périmètre :** backend HappiGuest uniquement  
**Statut :** `READY_FOR_REVIEW` côté intégration FairScale ; `NO-GO` pour la clôture commerciale globale

## Décision d’architecture

HappiGuest ne contacte jamais PawaPay. Le seul fournisseur appelé par le backend HappiGuest est FairScale, selon le contrat privé du tenant `happiguest` :

```text
HappiGuest backend → FairScale internal API → provider géré par FairScale
FairScale signed event → HappiGuest webhook
```

Les identifiants, callbacks, capacités, statuts provider, réconciliation, ledger et remboursements restent sous l’autorité de FairScale. Aucun code PawaPay n’est ajouté à HappiGuest.

## Vérifications exécutées

- `https://fairscale.monarquegrp.com/health` : HTTP 200.
- `https://fairscale.monarquegrp.com/ready` : HTTP 200.
- `https://guest-api.happinesskolwezi.com/health` : HTTP 200.
- `POST /v1/commerce-orders` FairScale sans authentification : HTTP 401.
- `POST /v1/quotes` FairScale sans authentification : HTTP 401.
- Route billing HappiGuest sans authentification : HTTP 401.
- Recherche statique du backend et du déploiement HappiGuest : aucune URL PawaPay ni variable `PAWAPAY_*`.
- Test local de contrat `FairScaleClientContractTest` : commandes, headers tenant/service et paiement idempotent vérifiés contre un serveur HTTP local neutre.
- Tests ciblés : `AppConfigTest`, `FairScaleRequestValidatorTest`, `FairScaleClientContractTest` et `PaymentWebhookVerifierTest` : `BUILD SUCCESSFUL`.
- `./gradlew ktlintCheck build -x test` : `BUILD SUCCESSFUL`.

## Durcissements livrés

- En dehors de `development` et `test`, `FAIRSCALE_BASE_URL` doit être HTTPS et posséder un hôte valide.
- `FAIRSCALE_INTERNAL_KEY` et `FAIRSCALE_WEBHOOK_SECRET` sont obligatoires et doivent contenir au moins 32 caractères.
- `FAIRSCALE_TENANT_CODE` est validé contre un format stable et non ambigu.
- Le contrat HTTP HappiGuest ↔ FairScale est couvert par un test local sans provider réel et sans donnée sensible.

## Limites non masquées

La suite complète `./gradlew test` n’a pas été déclarée réussie dans cet environnement : elle reste bloquée sur les tests d’intégration nécessitant Docker/Testcontainers. Les tests ciblés et le build hors tests ont réussi.

Une transaction sandbox authentifiée complète et un webhook FairScale réellement signé n’ont pas été exécutés depuis HappiGuest, car ils nécessitent la credential de service injectée hors du dépôt. Cette preuve relève de FairScale et ne doit pas exposer PawaPay à HappiGuest.

La readiness FairScale et les gates G2 restent l’autorité pour la réconciliation, les remboursements, les sauvegardes/restaurations, la conformité et l’activation commerciale. Ce document ne transforme pas un test local en preuve de production.

## Conclusion

Le périmètre de code HappiGuest ↔ FairScale est prêt pour revue et peut être transmis au frontend web comme contrat stable. La fermeture commerciale du paiement reste conditionnée aux preuves externes FairScale ; aucune modification PawaPay n’est requise ni autorisée dans HappiGuest.
