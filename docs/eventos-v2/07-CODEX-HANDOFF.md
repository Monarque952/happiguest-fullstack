# 07 — Passation technique à Codex : protocole d'exécution

**Édition :** 21 octobre 2026. Document de travail, non ordre de déploiement.
**Entrée de référence :** PR #67, branche planning/eventos-v2-phase0-20261021.
**État :** documentation disponible ; code V2 non implémenté ; première phase de code autorisable seulement après revue du dossier.

## But de la mission de Codex

Implémenter HappiGuest EventOS V2 **incrémentalement**, à partir du système Kotlin/Ktor + PostgreSQL + Jetpack Compose + Next.js existant. Les documents 00 à 06 gouvernent la conception. L'ordre de livraison P1..P6 et les gates sont prescriptifs après validation de la documentation. **Commencer uniquement par P1-01**, sauf correction préliminaire indispensable découverte par les tests.

## Documents de départ (ordre)

1. README.md à la racine (limitations et architecture actuelle).
2. docs/eventos-v2/README.md puis 00-BASELINE-RISQUES.md.
3. docs/eventos-v2/01-PRODUCT-PRD.md et 02-ARCHITECTURE-ADR.md.
4. docs/eventos-v2/03-COMMERCE-UNIT-ECONOMICS.md (NE PAS transformer les hypothèses en barème contractuel).
5. docs/eventos-v2/04-ROADMAP-ACCEPTATION.md et 05-QUALITE-SECURITE-OPERATIONS.md.
6. docs/eventos-v2/06-DECISIONS-VALIDATIONS.md, 08-BACKLOG-P1.md et l'ensemble des documents 10 à 24.
7. Scripts, migrations, OpenAPI, CI et tests existants : vérifier effectivement l'état courant avant toute modification.

## Contrat de modification

- **Ne pas réécrire la plateforme** : préserver backend Kotlin/Ktor, PostgreSQL/Flyway/JDBC, Android natif Compose, Next.js et contrat API existant.
- **Ne pas déployer** sur production, modifier des secrets, lire des données personnelles réelles, ni exécuter des migrations destructives sans décision explicite et preuves de sauvegarde.
- **Ne jamais modifier les fichiers Flyway V1..V11 historiques** ; créer des versions additives numérotées après inventaire des migrations présentes au moment de coder.
- **Ne pas accélérer vers P2/P3/P5** avant gate P1 de sécurité et d'intégrité ; le support commercial ne peut masquer les défauts multi-tenant.
- **Ne pas supprimer l'authentification, le contrôle de capacité, l'idempotence et le SELECT FOR UPDATE** sous prétexte de refactoriser.
- **Ne pas stocker** QR brut dans logs/analytics/URL publique ; ne pas introduire Firebase ou dépendance cloud obligatoire.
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

La PR #67 (commit c1ba9e76c828a9ccfed33372f676340c42871b03) a déclenché le 21 octobre 2026 le workflow Android CI n° 39642488428, conclu en échec : https://github.com/jupi-z/happiguest-fullstack/actions/runs/39642488428 . Le job affichait une liste d'étapes vide dans l'API et le téléchargement des logs renvoyait un 404 BlobNotFound ; **la cause n'a pas pu être établie par les logs disponibles ; le propriétaire indique un blocage de quotas GitHub Actions, qu'il réglera lui-même**. Le workflow Android CI de main au 6 octobre 2026 était noté successful dans GitHub Actions, ce qui n'établit pas l'état présent des dépendances/runner. Ne pas relancer les workflows avant résolution du quota par le propriétaire. Les tests de code P1 devront ensuite être exécutés ; la revue documentaire peut progresser malgré le blocage sans déclarer CI verte.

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
- CI : dispense documentaire explicitée par le propriétaire (quota déclaré), mais requalification et exécution obligatoire avant tout GO de code ; ne pas déclarer les builds verts.
- Documentation 00..24 accessible sur branche fusionnée ou branch de travail de Codex.
- Préférence : commencer un lot technique à la fois, et ne pas donner une instruction unique « implémenter tout EventOS ».

## Passation complémentaire — 7 novembre 2026

Lire maintenant [25](25-TAXONOMIE-EVENEMENTS-DROITS.md), [26](26-RENDU-PDF-IMAGE-PARTAGE.md), [27](27-CONTRATS-DONNEES-POLITIQUES.md), [28](28-PARCOURS-METIER-COMPLETS.md), [29](29-GATES-ROADMAP-ET-DECISIONS.md) **avant** la conception des lots P2-P5. Le premier travail reste exclusivement **P1-01** ; ne pas construire les nouveaux exports, tickets ou interfaces dans cette PR. Les cas TAX/MEDIA/DOM/UX-C sont des exigences non exécutées. Une nouvelle fonction requiert ADR, OpenAPI, schéma compatible, tests positifs/négatifs et preuve de revue.

## Décision impérative : génération locale et catalogue Figma — 7 novembre 2026

**Directive P3 et ultérieure impérative :** consulter [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md) et [31](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md). Ne jamais implémenter de générateur PDF/image serveur, stockage privé d'invitations, worker renderJob, CDN d'artefacts, ou endpoint d'artefact. Générer/sauvegarder seulement dans client Web/Android ; backend renvoie données/credential sous droits. Les modèles Figma sont les seules sources de gabarits initiaux, **pas encore fournis**. P1-01 demeure le seul premier lot de code, aucun nouveau périmètre.


## QR unifié RSVP / accès — norme prioritaire du 7 novembre 2026

**Contrainte Codex P2/P3/P4 :** respecter [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md) : le QR d'une invitation RSVP est une URL HTTPS canonique commune aux lecteurs standards et au scanner Android. **Ne pas créer deux QR ni faire suivre l'URL par l'application de contrôle** ; les APIs RSVP et admissions restent séparées. En P3 fournir le rendu local stable et page RSVP, en P4 parser strictement URL, protéger l'accès, tester V1/legacy et UQR-01..16. P1-01 reste inchangé.


## Complément de passation Figma — 8 novembre 2026

Le fichier Figma EventOS actuel dispose maintenant de maquettes natives et de manifestes d'IDs exploitables. **Le premier lot de code reste P1-01 et tous les gates P1 précédents restent bloquants.** L'inventaire UX n'autorise pas l'implémentation anticipée des phases P2–P5.

- [33 — écrans métier vérifiés](33-FIGMA-ECRANS-CODEX.md) : 343 écrans de base, liens directs vers les frames Figma.
- [34 — états UX et CRUD](34-FIGMA-ETATS-CRUD-ET-PROTO.md) : 212 états de parcours et 160 dialogues desktop/mobile.
- [35 — modèles de documents Figma](35-FIGMA-TEMPLATES-MANIFEST.md) : **30 masters et 77 références de format existent désormais dans Figma**. Ils ne constituent pas un moteur PDF/PNG opérationnel ni une validation des tests CAT/NS.
- [36 — réconciliation API, Android, QR et responsive](36-FIGMA-RECONCILIATION-API-QR-MEDIA.md) : 76 écrans complémentaires, pages 25/26/27/29.
- [37 — contrat Codex et recette](37-CODEX-CONTRATS-UX-ET-RECETTE.md) : données conceptuelles, transitions sécurisées, autorité et critères de tests.

**Fichier source :** https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt. Les frames Figma restent des maquettes et non une preuve de disponibilité des APIs. Éviter toute reconstruction graphique libre ; signaler et valider les écarts Figma↔contrats API. QR des invitations RSVP à accès unique (norme UQR), rendus personnalisés strictement locaux (norme NS). Ne pas altérer les flux V1 sans stratégie approuvée de migration.


**Extension UX du 8 novembre — scanner Android et icônes :** consulter [39 — Iconographie et parcours scanner](39-FIGMA-ICONES-SCANNER-ANDROID.md), ainsi que la page Figma 31 pour les interfaces natives CameraX/ADMIT/DENY/REVIEW et la page 30 pour les 66 icônes vectorielles. Les écrans principaux 11 et 27 ont été actualisés en conservant les identifiants. Les prototypes Figma ne sont pas des transactions d'admission et ne remplacent aucun gate P1/UQR/NS.
