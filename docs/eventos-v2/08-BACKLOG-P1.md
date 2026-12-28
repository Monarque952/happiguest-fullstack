# 08 — Backlog P1 prêt pour exécution

**Date :** 21 octobre 2026.  
**Statut :** backlog de critères ; le suivi d'exécution courant se trouve dans [37 — Registre de clôture et preuves P1](37-P1-CLOSURE-STATUS.md). Ne pas confondre checklist avec preuves de tests.
**Gestion :** GitHub Issues est désactivé pour ce dépôt (réponse API HTTP 410 au 21/10/2026) ; le présent fichier sert donc de backlog versionné. Si Issues est activé plus tard, migrer chaque ID sans changer l'ordre ni perdre ses critères de validation.

## P1-01 — Vérifier et corriger isolation multi-tenant et autorisations

**Priorité P0 / prérequis de tout le reste.**
- Commencer avec deux organisations et deux événements, comptes propriétaires/agents distincts, membership révoqué et expiré.
- Exercer chaque lecture/mutation/listing et identifiant manipulable entre tenants ; inspecter l'effet du global ADMIN et du header X-Event-ID.
- Cibles : JdbcEventService.kt, JdbcOrganizationService.kt, InvitationService.kt, CheckInRoutes.kt, memberships/policies.
- Réutiliser et étendre TenantIsolationHttpTest.kt, AuthorizationPolicyPostgresTest.kt et MembershipLifecyclePostgresTest.kt.
- Livrable : tests négatifs TEN-01, TEN-02, TEN-03, TEN-05, TEN-06, corrections limitées aux violations démontrées, OpenAPI/SDK si nécessaire.
- Gate : aucun tenant A ne peut lister/lire/muter données de B ; privilège support explicite et audité.

## P1-02 — Publication d'événement avec transition métier explicite

**Priorité P0 / après preuves d'autorisation.**
- Constats : DRAFT à la création ; seulement archive/restore visible dans EventRoutes.kt ; restore force ACTIVE.
- Définir transitions autorisées et conditions de publication, validation des dates, organisations, permissions ; idempotence et audit.
- Ajouter endpoint publish ou équivalent, adapter OpenAPI, clients, scripts e2e sans passer par archive/restore.
- Tests : EVT-01..04, négatif sur événement d'une autre organisation, RSVP après publication, compatibilité ARCHIVED.
- Gate : publication fonctionnelle directe et aucun contournement des règles via restore.

## P1-03 — Unicité des tables et références événementielles

**Priorité P0 / migration sensible.**
- Constats : V1 global unique(event_tables.name) ; V6 event_id nullable sur tables et invitations.
- Première livraison attendue : requêtes d'inventaire et diagnostics anonymisés de legacy, doublons, nulls, noms, associations cross-event.
- Deuxième livraison : migration additive (ne pas éditer V1..V11) et index event_id + nom normalisé, règle pour héritage et éventuelle quarantaine ; clé composite/garde transactionnelle tableId.
- Tests : TEN-03/04, capacité, lecture anciennes invitations, migration sur clone puis rollback applicatif documenté.
- Gate : deux événements avec « Table 1 » ; aucun rattachement croisé ; zéro perte historique.

## P1-04 — Admissions simultanées, inversions et capacité

**Priorité P1 / peut être testée en parallèle du P1-03.**
- Rejouer 2, 10, 50 scans Testcontainers avec UUID événements et devices distincts ; respecter l'idempotence.
- Tester reverse check-in, scan simultané, admission supérieure à capacité, invitation bloquée/annulée, changement de table/événement.
- Préserver locks PostgreSQL, garanties historiques et audit ; corriger seulement faits vérifiés.
- Tests : ADM-01/02 et SEC-G2.
- Gate : aucune double consommation d'usage unique, aucune capacité dépassée en état final.

## P1-05 — Exploitation et sécurité des déploiements

**Priorité P0 / gate de lancement parallèle aux travaux code.**
- Rapport du 30/09/2026 indique déploiement à risque accepté, avec off-site/monitoring/drills restant ouverts.
- Obtenir preuves actuelles et responsables opérationnels : backup chiffré offsite, test de restauration depuis source indépendante, réseau secondaire, rollback, monitoring.
- Mesurer RPO/RTO ; valider sans publication d'identifiants/PII.
- Tests : OPS-01/02/03 et SEC-G4 ; sans preuve, statut NO-GO.
- Blocage : nécessite accès infrastructure et ressources externes, non obtenus lors de la phase documentaire.

## P1-06 — Contrat RSVP et admission

**Priorité P1 / après inventaire comportement historique.**
- Définir traitement ACCEPTED, DECLINED, PENDING, groupe, réponses partielles, expirations.
- Proposition : DECLINED interdit par défaut, sauf intervention autorisée. Avant bascule, tester l'impact sur événements existants.
- Cibles : PublicRsvpService.kt, CheckInService.kt, V8/V9 ; publier ADR si politique évolue.
- Tests : RSVP-01/02 et non-régression invitations historiques.
- Gate : comportement documenté, cohérent dans API/Web/Android.

## P1-07 — Validation sécurité, contrats et CI

**Priorité P0 / après les correctifs précédents.**
- Repasser routes, proxies de confiance, logs QR/PII, droits support, OpenAPI et SDK ; adapter clients concernés.
- Exécuter backend tests/compilation, Android unit/lint/build, CI portail pertinent ; prouver tests d'intégration sur PostgreSQL.
- Décrire changements rétrocompatibilité, activation progressive et rollback.
- Gate : SEC-G1/G2/G5/G6 ; pas d'annonce P1 complète sans preuve de P1-05.

## P0-CI-01 — Anomalie du workflow Android sur la PR de planification

- Workflow : Android CI, run 39642488428, branche planning/eventos-v2-phase0-20261021, 21/10/2026, état failure.
- API expose job Validate Android frontend mais tableau steps vide ; log non accessible via l'outil (404 BlobNotFound), cause non confirmée par logs ; le propriétaire rapporte un problème de quotas GitHub Actions.
- Le propriétaire résoudra le problème de quotas séparément. Ne pas relancer les workflows de sa propre initiative ; diagnostic détaillé seulement après rétablissement.
- Critère de sortie : quotas rétablis par le propriétaire, relance effective et résultats enregistrés ; sinon blocker de qualification du code, sans blocage de revue documentaire.

## Définition de terminé d'un ticket

Tests négatifs et positifs, migration adaptée (si nécessaire), contrat mis à jour, PR revues, zéro secret, preuves d'exécution datées, étape suivante connue. Les statuts sont TODO -> IN PROGRESS -> REVIEW -> VALIDATED / BLOCKED, pas des pourcentages déclaratifs.

## Note de compatibilité — 7 novembre 2026

Le nouveau cadrage 25..29 ne modifie ni l'ordre ni les critères **P1-01**. Au fil des correctifs P1-03/04/06, conserver la possibilité de sessions, droits de groupes et RSVP partiel sans migration spéculative. La génération PDF/image multi-format, les modes agence et billetterie relèvent des phases ultérieures. Les nouveaux tests sont exigibles aux lots correspondants, non à une PR de sécurité isolée.
