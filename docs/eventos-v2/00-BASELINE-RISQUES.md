# 00 — État de référence, écarts et registre des risques

## Méthode et niveau de preuve

Examen statique du dépôt privé à la révision **78e75f7de3d87478bc8bd74b53bf86a181fd163a**, le 21 octobre 2026. Arborescence Git exhaustive renvoyée sans troncature ; fichiers métiers, migrations, interfaces et comptes rendus historiques inspectés. **Ni tests Gradle/Next.js, ni tests dynamiques de sécurité, ni inspection du serveur de production n'ont été exécutés dans cette phase.** Les rapports de septembre/octobre sont des preuves historiques, non un contrôle temps réel.

## Actifs éprouvés à préserver

- Backend Kotlin/Ktor/JDK 21, PostgreSQL, Flyway, JDBC transactionnel, HikariCP, authentification Argon2id et JWT, refresh rotatifs.
- Enregistrement des admissions avec verrouillage transactionnel, contrôle de capacité, audit et idempotence ; vérifier les tests de non-régression.
- Application Android native Jetpack Compose, CameraX et ML Kit pour le terrain.
- Portails Next.js distincts administration/opérations, organisateur, invité/RSVP et marketing, plus clients API.
- Fondation multi-organisation et multi-événement ; contrôle d'appartenance et sessions existantes.
- OpenAPI, pipelines de CI et scripts d'exploitation ; ne pas contourner ces contrats.

## Écarts confirmés par le code

| ID | Gravité | Constat et preuve | Mesure attendue |
|---|---|---|---|
| GAP-01 | Bloquant commercial | Création d'organisation limitée au rôle global ADMIN dans backend/src/main/kotlin/com/happiguest/backend/organizations/JdbcOrganizationService.kt ; l'authentification ne fournit pas d'inscription publique normale. | Création de compte vérifiée, création d'organisation par son propriétaire et rôle ORG_OWNER/ORG_ADMIN sans privilège plateforme. |
| GAP-02 | Bloquant métier | Création d'événement en DRAFT puis seule restauration ARCHIVED vers ACTIVE via JdbcEventService.kt. | Action explicite publier, transitions déterministes, préconditions et audit. |
| GAP-03 | Bloquant commercial | InvitationService.kt attend CreateInvitationRequest.qrValue obligatoire ; README précise les QR externes. | Génération cryptographique côté serveur, provisionnement, édition et émission sûrs ; compatibilité import legacy. |
| GAP-04 | Élevé, intégrité | V1__initial_schema.sql définit event_tables.name UNIQUE globalement. | Unicité normalisée par événement, migration des données anciennes validée et rollback/réparation. |
| GAP-05 | Risque à tester | InvitationService traite tableId ; vérifier systématiquement que table et invitation appartiennent au même événement et que les mutations restent autorisées après changement de membership. | Test inter-tenant rouge/vert, validations en transaction, garde SQL. Ne pas conclure à une exploitation prouvée sans test. |
| GAP-06 | Bloquant commercial | Pas de domaine commercial complet identifié dans les migrations/modules examinés : catalogue, commandes, encaissement, droits d'usage, remboursements, billetterie. | Modules Commerce et Payments à ajouter sans modifier directement les flux de check-in existants. |
| GAP-07 | Bloquant UX | clients/web-organizer/src/app/events/page.tsx liste les événements associés sans tunnel d'ouverture d'organisation/événement. Marketing renvoie à l'espace organisateur/contact. | Parcours d'onboarding autonome et vues d'achat/pilotage. |
| GAP-08 | Critique exploitation | README et rapport docs/superpowers/reports/2026-09-30-organizer-production-promotion.md notent sauvegarde off-site, lien secondaire, monitoring et drills non clos à cette date. | Réévaluer sur infrastructure réelle ; restaurer une sauvegarde indépendante avant extension commerciale. |
| GAP-09 | Important cadrage | README indique explicitement absence de garantie d'admission offline globale ; relecture de statut RSVP et règles d'accès nécessaire pour décisions de politique d'entrée. | Une politique unique de validation d'accès et une stratégie de continuité documentée. |
| GAP-10 | Potentiel juridique | LICENSE et README réservent les droits au titulaire et exigent une licence d'exploitation écrite pour la commercialisation par la société. | Vérifier chaîne de droits et documents contractuels avant lancement commercial. |

## Risques hiérarchisés

| Risque | Probabilité | Impact | Maîtrise/porte |
|---|---|---|---|
| Accès à des données d'un autre événement/organisation | À vérifier | Critique | Tests BOLA, invariants DB, vérifications membership, SEC-G1 |
| Double admission lors de la coupure réseau | Plausible en multi-appareil offline | Critique terrain | Online-first, mode dégradé non validant, réseau secondaire, SEC-G4 |
| Paiement marqué réussi sans fonds effectivement reçus | Plausible si confirmation frontale/webhook naïve | Élevé | Webhook signé, idempotence, rapprochement et états irréversibles contrôlés, SEC-G3 |
| Offre « accompagnement » vendue sans personnel disponible | Plausible | Élevé financier/réputation | Réservation et capacité logistique avant achat, COM-G2 |
| Prix affichés mais marge négative | Inconnu tant que coûts non mesurés | Élevé | Contribution nette par commande et par prestation, COM-G1 |
| Migration des tables héritées destructrice | Inconnu, dépend des données réelles | Élevé | Inventaire, dry-run, sauvegarde, migration additive, vérification de l'intégrité |
| Expédition numérique via fournisseur non validé | Plausible | Moyen/élevé | Limitation de débit, gestion consentement, confirmation coût/message et DPA fournisseur |
| Retard lié au scope « gestion complète » | Élevé | Élevé | Progressivité modulaire, sortie commerciale invitations avant planification exhaustive |

## Décision de séquencement

La capacité de facturer des prestations self-service ne suffit pas : elle dépend d'abord de l'isolation des tenants, de la publication propre des événements et de règles de quota sûres. Le P1 est donc prioritaire sur la billetterie et les enrichissements visuels.

## Préconditions avant modification SQL

1. Inventorier les événements et tables hérités (orphelins, doublons, organisation/event_id nul).
2. Écrire migration forward-only et stratégie de restauration séparée ; jamais éditer V1 déjà appliquée en production.
3. Exécuter sur clone anonymisé avec données représentatives ; vérifier index, locks, contraintes, perf et rollback applicatif.
4. Ne promouvoir que si backups, fenêtres de maintenance et responsables de décision sont identifiés.

## Références de code

- README.md ; backend/src/main/resources/db/migration/V1__initial_schema.sql ; V5__multi_tenant_foundation.sql ; V6__legacy_event_context.sql.
- backend/src/main/kotlin/com/happiguest/backend/organizations/JdbcOrganizationService.kt ; events/JdbcEventService.kt ; invitations/InvitationService.kt ; auth/AuthRoutes.kt.
- clients/web-organizer/src/app/events/page.tsx ; clients/web-marketing/components/HomeCta.tsx.
- docs/superpowers/reports/2026-09-30-organizer-production-promotion.md ; docs/superpowers/reports/2026-10-02-v1-closure-status.md.
