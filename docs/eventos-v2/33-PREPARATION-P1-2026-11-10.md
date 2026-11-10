# 33 — Rapport de préparation avant P1 (10 novembre 2026)

**Nature :** rapport de vérification et de décisions éditoriales ; non-implémentation. Ce document ne déclenche pas P1, ne certifie pas la CI et n'autorise aucune action production.

## Décisions prises pour consolider le cadrage

1. **Base documentaire :** conserver les décisions plus récentes de la PR #69 (7 novembre) comme base, car elle ajoute les normes 25–32 et les décisions produit données comme adoptées le 7 novembre. La PR #68 apporte une revue de reprise utile, mais sa branche est divergente et son document « 25 — Reprise » entre en collision de numérotation avec le document 25 de la #69. Les éléments de reprise utiles sont reportés ici sous le numéro 33 ; les anciennes références au document de reprise 25 sont remplacées.
2. **QR V2 :** retenir un QR unique à URL HTTPS tokenisée pour invitation RSVP et contrôle par l'application opérateur, comme décrit en 32. L'URL est un secret porteur : elle peut apparaître dans le QR autorisé, mais jamais dans logs, analytics, Referer, erreurs, traces ou paramètres de requête. Les pages RSVP publiques ne font jamais de check-in ; l'API de contrôle reste authentifiée. Les QR V1 gardent leur comportement.
3. **Fichiers personnalisés :** aucun PDF, image, aperçu nominatif ou artefact client n'est produit ou conservé sur un serveur HappiGuest, même temporairement. Le rendu et l'enregistrement se font sur l'appareil client ; le backend fournit uniquement les données métier/credentials autorisés.
4. **Phasage :** les IDs numériques P2-01..07, P3-01..06, P4-01..05, P5-01..06 et P6-01..06 de la roadmap 04 sont canoniques. Les anciens IDs alphabétiques de 16 sont obsolètes. P1-01 reste le premier et seul lot à ouvrir après l'acceptation du cadrage.
5. **Périmètre présent :** aucune modification V1, migration, action production, opération financière ou accès à des données personnelles réelles dans cette préparation.

## Vérifications observées

- `origin/main` consulté le 10 novembre : commit `ba5841bd313e5d9bdb2bad41f5a3fd7b04064a5b` (21 octobre). Le workspace ouvert était un snapshot détaché de travail Android, six commits devant ce `main` ; il n'est pas une base de branche P1.
- La PR #68 est un brouillon ouvert, en échec `Android CI`, sans étapes/logs récupérables. La PR #69 est ouverte, non brouillon, avec son contrôle Android réussi le 7 novembre et sans décision de revue enregistrée. Le diff de leurs branches est divergent ; elles ne doivent pas être fusionnées sans consolidation.
- `main` contient déjà `AuthorizationService`, les routes utilisant `requireEventPermission` et des tests Testcontainers pour l'isolation événementielle, l'expiration et le cycle de vie des memberships. La couverture statique ne démontre pas encore tous les cas négatifs P1-01 (listes/mutations inter-organisation, révocation à la mutation, rôle global sans mandat et références table/événement). Aucun défaut de sécurité n'est déclaré reproduit ici.
- L'environnement local observé utilise Java 25 ; le dépôt cible JDK 21. Le moteur Docker n'était pas joignable. Les tests Testcontainers n'ont pas été lancés ; la CI Android de la PR #69 ne remplace pas le workflow Backend CI.
- L'API GitHub a refusé la lecture des protections de branche `main` (HTTP 403, fonctionnalité indisponible sur le plan du dépôt). Les règles de protection n'ont donc pas pu être vérifiées.

## Conditions avant d'ouvrir P1-01

1. Revue/acceptation du cadrage consolidé et choix explicite de la version normative des PR #68/#69.
2. Branche dédiée issue du `main` alors à jour ; ne pas partir du snapshot Android.
3. JDK 21 et PostgreSQL/Testcontainers disponibles en local, ou confirmation que le workflow Backend CI exécute les tests d'intégration sur la PR.
4. Limiter la PR P1-01 aux tests et correctifs d'autorisations/isolation effectivement justifiés par reproduction. Aucun changement de schéma, migration, QR, RSVP, billing, UI ou production.

La sauvegarde/restauration et les autres preuves P1-05 restent indispensables avant les actions de production et le GO commercial ; elles ne sont pas une raison d'exécuter des tests locaux sur données réelles. Les validations externes commerciales/légales demeurent ouvertes.

## État

**État au commit de préparation `f28b367` :** dossier documentaire prêt à la revue ; P1-01 non commencé ; aucun test applicatif local exécuté ; aucun fichier de code modifié. À ce moment, les décisions consolidées n'étaient pas encore intégrées à `main`.

## Clôture de la préparation — mise à jour après fusion

- La PR #69, contenant cette consolidation, a été fusionnée dans `main` le 10 novembre 2026 à `10:25:54Z`, sous le commit `2528c2ec3669460539f067d7d1bc0ef06a8a5659`. La PR #68 a été fermée comme remplacée par la #69 à `10:26:30Z`.
- La CI Android de `main` a réussi (run `42799090414`) : tests unitaires, lint et build debug sous JDK 21.
- Le workflow Backend CI a été déclenché sur `main` (run `42800486612`) et a réussi : tests backend et contrôles statiques, puis construction de l'image Docker.
- Ces résultats GitHub lèvent le doute de capacité du runner backend observé avant la fusion. Ils ne prouvent pas une validation Android sur appareil, un déploiement production, une sauvegarde/restauration ou une acceptation commerciale/légale.
- P1-01 demeure non commencé. Il peut maintenant démarrer sur une branche dédiée issue du `main` fusionné, avec les tests d'autorisation négatifs listés plus haut comme premier travail. La protection de branche reste non vérifiée en raison du HTTP 403 GitHub consigné ci-dessus.
