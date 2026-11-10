# 07 — Passation technique à Codex : protocole d'exécution

**Édition initiale :** 21 octobre 2026. Addenda documentaires jusqu'au 10 novembre 2026. Document de travail, non ordre de déploiement.
**Entrée de référence :** PR #67, branche planning/eventos-v2-phase0-20261021.
**État initial :** documentation disponible ; code V2 non implémenté sur le `main` de référence ; première phase de code seulement après revue du dossier et vérification du HEAD courant. Voir le rapport de préparation [33](33-PREPARATION-P1-2026-11-10.md) pour le dernier état vérifié.

## But de la mission de Codex

Implémenter HappiGuest EventOS V2 **incrémentalement**, à partir du système Kotlin/Ktor + PostgreSQL + Jetpack Compose + Next.js existant. Les documents 00 à 06 gouvernent la conception. L'ordre de livraison P1..P6 et les gates sont prescriptifs après validation de la documentation. **Commencer uniquement par P1-01**, sauf correction préliminaire indispensable découverte par les tests.

## Documents de départ (ordre)

1. README.md à la racine (limitations et architecture actuelle).
2. docs/eventos-v2/README.md puis 00-BASELINE-RISQUES.md.
3. docs/eventos-v2/01-PRODUCT-PRD.md et 02-ARCHITECTURE-ADR.md.
4. docs/eventos-v2/03-COMMERCE-UNIT-ECONOMICS.md (NE PAS transformer les hypothèses en barème contractuel).
5. docs/eventos-v2/04-ROADMAP-ACCEPTATION.md et 05-QUALITE-SECURITE-OPERATIONS.md.
6. docs/eventos-v2/06-DECISIONS-VALIDATIONS.md, 08-BACKLOG-P1.md, 09-UX-FLOWS.md et les documents 10 à 33, en respectant leurs règles de précédence.
7. Scripts, migrations, OpenAPI, CI et tests existants : vérifier effectivement l'état courant avant toute modification.

## Contrat de modification

- **Ne pas réécrire la plateforme** : préserver backend Kotlin/Ktor, PostgreSQL/Flyway/JDBC, Android natif Compose, Next.js et contrat API existant.
- **Ne pas déployer** sur production, modifier des secrets, lire des données personnelles réelles, ni exécuter des migrations destructives sans décision explicite et preuves de sauvegarde.
- **Ne jamais modifier les fichiers Flyway V1..V11 historiques** ; créer des versions additives numérotées après inventaire des migrations présentes au moment de coder.
- **Ne pas accélérer vers P2/P3/P5** avant gate P1 de sécurité et d'intégrité ; le support commercial ne peut masquer les défauts multi-tenant.
- **Ne pas supprimer l'authentification, le contrôle de capacité, l'idempotence et le SELECT FOR UPDATE** sous prétexte de refactoriser.
- Le QR V2 contient l'URL canonique à token opaque prévue par le document 32 ; traiter cette URL comme secret porteur et ne jamais l'exposer dans logs, analytics, Referer, erreurs, traces ou paramètres de requête. Conserver les formats QR V1 ; ne pas introduire Firebase ou dépendance cloud obligatoire.
- **Ne pas interpréter un retour navigateur comme paiement réussi** ; attendre preuve PSP serveur signée/rapprochée.
- **Ne pas traiter les envois de messages, tickets et prestations terrain comme illimités**.
- **Ne pas déclarer les tests verts** sans logs de la commande exécutée ; signaler tout test bloqué et son motif.
- Toute livraison suit branche dédiée, PR ciblée, fichiers modifiés, risques, migrations, tests de succès et tests négatifs.

## Ordre strict des premières livraisons

**L0 : établir la baseline sur la branche actuelle.** Vérifier git status, commits, migrations, workflows CI, tests backend, contrat OpenAPI, tests Android concernés et événements historiques ; inventorier divergences par rapport au commit 78e75f7. Ne pas supposer que l'état de production est identique.

**L1 : P1-01** — sécurité tenant et droits. Écrire d'abord tests inter-tenant et expirations des memberships. Corriger uniquement manquements prouvés. Inclure tests BOLA et authz pour une organisation sans appartenance aux événements.

**L2 : P1-02** — publication explicite d'événements, sans détour archive/restore. Contrat d'API et migration éventuelle des statuts après analyse des migrations en place.

**L3 : P1-03** — tables événementielles et références croisées. Analyser lignes legacy NULL, collisions, contrainte unique globale. Migration forward-only, clone/dry-run, tests.

**L4 : P1-04** — admissions, idempotence, cohérence des capacités en concurrence. Conserver la sémantique historique tant qu'ADR non validée.

**L5 : P1-06** — politique RSVP (DECLINED/PENDING/multi-invités) et tests de bout en bout.

**L6 : P1-07** — couverture sécurité, contrat, interface et CI. **P1-05 (exploitation)** est un gate parallèle : exiger preuves indépendantes sauvegarde/réseau/rollback ; ne pas simuler un GO.

## Fichiers prioritaires à examiner

- backend/src/main/kotlin/com/happiguest/backend/events/JdbcEventService.kt et EventRoutes.kt.
- backend/src/main/kotlin/com/happiguest/backend/organizations/JdbcOrganizationService.kt et OrganizationRoutes.kt.
- backend/src/main/kotlin/com/happiguest/backend/invitations/InvitationService.kt.
- backend/src/main/kotlin/com/happiguest/backend/tables/TableService.kt.
- backend/src/main/kotlin/com/happiguest/backend/checkins/CheckInService.kt et CheckInRoutes.kt.
- backend/src/main/kotlin/com/happiguest/backend/publicrsvp/PublicRsvpService.kt.
- backend/src/main/resources/db/migration/V1__initial_schema.sql, V5__multi_tenant_foundation.sql, V6__legacy_event_context.sql, V8__guest_rsvp_foundation.sql.
- backend/src/main/resources/openapi/happiguest.yaml.
- backend/src/test/kotlin/com/happiguest/backend/platform/TenantIsolationHttpTest.kt ; AuthorizationPolicyPostgresTest.kt ; EventLifecycleHttpTest.kt.
- backend/src/test/kotlin/com/happiguest/backend/database/MultiTenantMigrationPostgresTest.kt.
- scripts/production-e2e-qualification.mjs, clients/web-organizer, app.

## Qualification initiale CI : vigilance

La PR #67 a déclenché le 21 octobre 2026 des workflows Android en échec, sans étapes/logs récupérables ; le propriétaire a rapporté un problème de quota, mais cette cause n'a pas été confirmée par les journaux. Cet historique ne prouve pas l'état actuel de GitHub Actions. Au 10 novembre, le workflow Android de la PR #69 (documentation) est réussi, tandis que la #68 échoue sans logs ; aucun de ces résultats ne qualifie le backend. Contrôler le workflow Backend CI sur toute PR de code P1 et consigner le run réel ; ne pas interpréter l'échec sans logs comme une cause racine établie.

## Format imposé pour la restitution de chaque lot

1. **Étendue** : exigences couvertes et non couvertes, fichiers modifiés.
2. **Constat reproductible** : état initial, test qui échouait, cause établie.
3. **Implémentation** : API/DB/SDK/Android/Web, contrat et migration.
4. **Preuves** : commandes exactes, tests passés/échoués, résultats CI et limites.
5. **Risques** : compatibilité, données legacy, deployment/rollback, sécurité.
6. **Décision** : ready for review, blocker, ou NO-GO ; jamais « terminé » par simple présence du code.
7. **Prochaine dépendance** : bloc à ouvrir seulement après clôture du gate pertinent.

## Critère de transfert effectif à Codex

- Revue du dossier PR #67.
- CI : les anciennes erreurs sans logs ne prouvent pas une cause de quota ; un Android CI ultérieur a réussi, mais le backend reste à qualifier. Exécuter les workflows pertinents et citer leurs résultats avant de déclarer un lot validé.
- Documentation 00..33 accessible sur la branche de travail, avec le cadrage #69 et le rapport de préparation 33 consolidés et relus.
- Préférence : commencer un lot technique à la fois, et ne pas donner une instruction unique « implémenter tout EventOS ».

## Passation complémentaire — 7 novembre 2026

Lire maintenant [25](25-TAXONOMIE-EVENEMENTS-DROITS.md), [26](26-RENDU-PDF-IMAGE-PARTAGE.md), [27](27-CONTRATS-DONNEES-POLITIQUES.md), [28](28-PARCOURS-METIER-COMPLETS.md), [29](29-GATES-ROADMAP-ET-DECISIONS.md) **avant** la conception des lots P2-P5. Le premier travail reste exclusivement **P1-01** ; ne pas construire les nouveaux exports, tickets ou interfaces dans cette PR. Les cas TAX/MEDIA/DOM/UX-C sont des exigences non exécutées. Une nouvelle fonction requiert ADR, OpenAPI, schéma compatible, tests positifs/négatifs et preuve de revue.

## Décision impérative : génération locale et catalogue Figma — 7 novembre 2026

**Directive P3 et ultérieure impérative :** consulter [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md) et [31](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md). Ne jamais implémenter de générateur PDF/image serveur, stockage privé d'invitations, worker renderJob, CDN d'artefacts, ou endpoint d'artefact. Générer/sauvegarder seulement dans client Web/Android ; backend renvoie données/credential sous droits. Les modèles Figma sont les seules sources de gabarits initiaux, **pas encore fournis**. P1-01 demeure le seul premier lot de code, aucun nouveau périmètre.


## QR unifié RSVP / accès — norme prioritaire du 7 novembre 2026

**Contrainte Codex P2/P3/P4 :** respecter [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md) : le QR d'une invitation RSVP est une URL HTTPS canonique commune aux lecteurs standards et au scanner Android. **Ne pas créer deux QR ni faire suivre l'URL par l'application de contrôle** ; les APIs RSVP et admissions restent séparées. En P3 fournir le rendu local stable et page RSVP, en P4 parser strictement URL, protéger l'accès, tester V1/legacy et UQR-01..16. P1-01 reste inchangé.
