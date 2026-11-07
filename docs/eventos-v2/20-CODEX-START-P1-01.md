# 20 — Instruction de démarrage Codex (copiable et autonome)

## Statut

Ce document ne déclenche pas l'exécution ; il fournit une instruction prête à utiliser une fois la documentation présente sur main. Il respecte la limite : **un seul premier lot P1-01**, pas une reconstruction simultanée des phases P1 à P6.

## Instruction à confier à Codex

> Tu travailles sur le dépôt `jupi-z/happiguest-fullstack` pour préparer HappiGuest EventOS V2. Lis d'abord `AGENTS.md`, `README.md`, `docs/eventos-v2/README.md`, les documents `00` à `24`, particulièrement `07-CODEX-HANDOFF.md`, `08-BACKLOG-P1.md`, `04-ROADMAP-ACCEPTATION.md`, `05-QUALITE-SECURITE-OPERATIONS.md`, `11-API-CONTRACTS-BLUEPRINT.md`, `12-DATABASE-MIGRATION-STRATEGY.md` et `19-TRACEABILITY-GATES.md`.
>
> **Mission exclusive : P1-01 — examiner puis renforcer l'isolation multi-organisations/multi-événements et les autorisations côté backend.** Commence par l'inventaire réel des routes/services/test existants et la baseline de la branche. Écris des tests d'intégration négatifs, reproductibles et ciblés avec deux organisations, deux événements, agents et propriétaires séparés ; essaie les lectures, listings, mutations, la référence table d'un autre événement, les memberships expirés/révoqués et le rôle global ADMIN sans mandat métier. Ne déclare une vulnérabilité avérée qu'après reproduction ; corrige seulement les violations démontrées en préservant les protections existantes. Mets à jour les contrats API et SDK concernés si nécessaire.
>
> **Interdits** : ne touche pas à la production, aux secrets, aux données client réelles ni aux migrations V1..V11. Ne développe pas encore P1-02/P1-03, inscription, paiement, billetterie ou refonte visuelle. Conserve l'idempotence et les transactions d'admission existantes. Aucune admission offline réputée confirmée. Aucun nouveau framework obligatoire.
>
> Travail en **branche dédiée avec PR limitée à P1-01**. Donne la liste des fichiers modifiés, la nature de chaque constat, les commandes de tests exécutées et leurs résultats réels, les limites (notamment CI Actions bloquée par quotas gérés par le propriétaire), les impacts rétrocompatibilité et migration. Si tu ne peux pas exécuter des tests faute d'environnement, expose le blocage et n'annonce pas la phase finie. Les critères sont TEN-01, TEN-02, TEN-03, TEN-05, TEN-06 et SEC-G1.
>
> À la fin, prépare un rapport factuel de revue, les cas encore ouverts et la recommandation READY FOR REVIEW / BLOCKED. **N'enchaîne pas automatiquement sur P1-02 ou une autre phase.**

## Pourquoi ce point de départ

La correction d'un problème de données inter-tenant évite que les nouveaux parcours self-service et financiers exposent des données ou privilèges des autres organisateurs. Publication événement et migrations d'unicité de tables passent ensuite en P1-02/P1-03, avec leurs propres tests et PR.

## Condition avant exécution

- Dossier EventOS V2 présent sur la branche de travail choisie et lisible.
- Branche de travail propre depuis main ; vérifier si P0 est fusionné et si des commits non prévus ont changé le schéma.
- La CI peut être indisponible pour quotas ; le travail local testé reste possible, mais aucune qualification finale CI/production avant son rétablissement.

## Note de compatibilité P1-01 — 7 novembre 2026

Les documents 25..29 ajoutent des règles de documents PDF/image, sessions, groupes et agences, **sans changer l'instruction principale de ce fichier**. Codex doit les lire pour éviter les régressions futures mais sa première PR reste strictement P1-01 : isolation, autorisations et tests. Aucune livraison P3 ou P5, aucun changement de flux de paiement, et aucune déclaration de tests verts sans exécution.

## Règles complémentaires prioritaires — 7 novembre 2026

**Lecture additionnelle obligatoire** : [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md) et [31](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md). Aucune génération PDF/image sur serveur ni nouveau code de catalogue dans P1-01 ; l'ajout de normes ne change pas la mission initiale d'isolation tenant.


## Exigence prioritaire de QR unifié à double usage — 7 novembre 2026

Lire [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md) pour connaître la cible double usage, tout en gardant **P1-01 inchangé** et sans coder le QR dans cette première PR. P3/P4 devront conserver le comportement des QR importés V1 et des anciens liens RSVP, et produire les preuves UQR-01..16 avant commercialisation.
