# 12 — Stratégie SQL, migration progressive et sécurité des données

**Référence source :** V1..V11 et services Kotlin vérifiés sur main au 6 octobre 2026. **Aucun script de migration ci-dessous n'est exécuté** et les exemples SQL doivent être adaptés après contrôle des schémas réels.

## 1. Contraintes existantes à préserver

- V1 définit event_tables.name unique global ; invitations.qr_value unique ; invitation.table_id référençant event_tables.id ; check-ins transactionnels et audits.
- V5 introduit organizations, events et memberships ; events.status DRAFT/ACTIVE/ARCHIVED ; V6 ajoute event_id nullable aux tables, invitations, check_ins, refus et audits. Ces champs n'ont pas tous des FK composites fortes garantissant même événement.
- Les requêtes actuelles acceptent parfois NULL eventId pour compatibilité legacy ; il faut en mesurer les effets avant NOT NULL.
- Les index globaux préexistants doivent être maintenus jusqu'à équivalent satisfaisant ; ne pas réécrire les migrations Flyway existantes.

## 2. Inventaire read-only obligatoire avant modification

Exécuter **sur un clone/staging validé** puis, pour métriques seules et sous contrôle d'accès, sur base production sans secrets exposés. **Ne jamais exporter en conversation des données personnelles**.

```sql
-- A: volumétrie et enregistrements hérités
SELECT COUNT(*) AS total, COUNT(*) FILTER (WHERE event_id IS NULL) AS legacy_unscoped FROM event_tables;
SELECT COUNT(*) AS total, COUNT(*) FILTER (WHERE event_id IS NULL) AS legacy_unscoped FROM invitations;
SELECT COUNT(*) AS total, COUNT(*) FILTER (WHERE event_id IS NULL) AS legacy_unscoped FROM check_ins;

-- B: noms doublons potentiels à l'intérieur de l'événement après normalisation
SELECT event_id, lower(btrim(name)) AS normalized, COUNT(*) AS n
FROM event_tables WHERE event_id IS NOT NULL
GROUP BY event_id, lower(btrim(name))
HAVING COUNT(*) > 1;

-- C: invitation assignée à une table d'un autre événement
SELECT COUNT(*) AS cross_event_assignments
FROM invitations i JOIN event_tables t ON t.id = i.table_id
WHERE i.event_id IS DISTINCT FROM t.event_id;
```

Les résultats sans event_id doivent être classés (legacy en production, import, orphelin, suppression) ; aucun backfill par « premier événement » arbitraire.

## 3. Plan de migration table unique (conceptuel)

1. Vérifier collisions intra-événement normalisées. Résoudre explicitement, journaliser décisions et liens vers anciens IDs.
2. Ajouter index `event_tables(event_id, lower(btrim(name)))` **unique pour event_id NOT NULL** ; stratégie SQL `CREATE UNIQUE INDEX CONCURRENTLY` nécessite migration Flyway non transactionnelle/configuration appropriée ; ne pas l'utiliser sans maîtrise transactionnelle.
3. Retirer `UNIQUE(name)` global **après** vérification du nouvel index, sans bloquer longtemps les écritures ; identifier le nom réel de la contrainte via catalogue PostgreSQL.
4. Décider de l'unicité pour event_id NULL : stratégie legacy en lecture seule, quarantaine ou partition compatible ; ne jamais permettre deux tables de même nom avec event_id NULL sans règle explicite.
5. Évaluer la contrainte de correspondance invitation/table : FK composite sur (table_id,event_id) requiert un index unique correspondant et migration des NULL ; alternative validateur dans chaque transaction avec lock cohérent. Éviter les lignes orphaned.
6. Mettre à jour service Tables et Invitation pour rejeter événement ou table inactifs et les références cross-event, avec gardes DB.

## 4. Cycle de vie événement

Ne pas changer brutalement la liste d'états SQL par simple ajout d'enum Kotlin. Prévoir un nouveau endpoint POST /events/{id}/publish conforme au status ACTIVE existant. Si READY/PUBLISHED/PAUSED/COMPLETED deviennent nécessaires, introduction par migration additive ultérieure + check contrainte mise à jour avec revue. Archiver et restaurer ne doivent pas être la voie de publication.

## 5. P2 nouveau domaine commercial (proposition de stockage)

Tables **à créer après revue P1**, nom exact à finaliser :
- catalog_offer_versions, catalog_price_versions, quotes, quote_lines ;
- orders, order_lines, payment_attempts, payment_events, payment_reconciliations ;
- commercial_entitlements, entitlement_ledger, usage_reservations ;
- delivery_jobs, message_outbox, compensation_actions ;
- tenant_account_owners ou organization_memberships (après rapprochement avec event_memberships existants) ;
- service_capacity, service_bookings, staff_assignments ;
- access_entitlements, credentials, admission_decisions (P4) ;
- ticket_types, tickets, ticket_order_links (P5).

Ne pas créer directement un deuxième registre d'identité rival ou un deuxième moteur admission sans adaptateur.

### Invariants DB à viser

- Chaque commande liée à une organisation et à son événement si applicable.
- Paiement unique par couple (provider, merchantAccountId, providerEventId), avec gestion de réessais.
- quote totals/line totals immuables dès ISSUED.
- Réservation et consommation des quotas uniques par origin operation/idempotency key.
- `reserved + consumed <= purchased` en transaction ; ledger append-only, zéro UPDATE direct de solde sans écriture compensatoire traçable.
- Chaque Credential pointe vers un seul AccessEntitlement actif ; rotation incrémente version et invalide précédent sans réutilisation.
- Tables/sessions/gates et entitlements ont toutes le même event_id, prouvé par SQL/test.
- Facture et avoir conservent devises, taxes et snapshots ; ne pas calculer « facture » par simples écrans sans exigences locales.
- Index paginés par tenant/event/status/time ; capacité de recherche sans scan global PII.

## 6. Plan expand / migrate / contract

**Expand :** nouvelles colonnes nullable/index/tables, dual-read contrôlé. **Migrate :** inventaires, backfill anonymisé test, feature flags, audit, lecture/ecriture compatibles pendant versionnement clients. **Contract :** supprimer legacy uniquement après métriques de non-usage, plan de rollback, fenêtre de coupure et validation.

Avant promotion : backup offsite restauré, RPO/RTO vérifié, smoke staging puis canary, métriques d'intégrité avant/après, procédure de retour à version applicative N-1. Une migration DB appliquée et non rétrocompatible n'a pas de rollback « app only » garanti.

## 7. Tests destructifs interdits sans cadre

Pas de DROP/truncate en production, pas de reset des check-ins, pas de suppression d'invitations historiques ni reprise non validée de membership. Les diagnostics doivent traiter les données réelles avec permission et anonymisation. Si un invariant ne peut pas être appliqué sans downtime, produire étude d'impact et decision gate.

## Schéma cible complémentaire (non migré) — 7 novembre 2026

Avant de créer de nouvelles tables, rapprocher les entités présentes et le modèle de [27](27-CONTRATS-DONNEES-POLITIQUES.md). Prévoir une évolution additive des sessions/lieux, groupes et RSVP partiel, sources d'AccessEntitlement par documentKind, versions DocumentDefinition et délégations d'agence ; **ne pas créer de tables DocumentArtifact/RenderJob contenant fichiers ou de moteur de rendu côté serveur**. Un Event historique doit rester lisible même sans nouvelle EventSession physique. Les documents rendus ne sont jamais une nouvelle invitation ou un nouvel accès ; le solde de quotas ne change pas avec l'export.

Même protocole forward-only : inventaire des données héritées, contraintes cohérentes tenant/event, migration sur clone, sauvegarde et rollback applicatif préparés, aucun changement aux migrations V1..V11. Aucun SQL de production modifié par ce cadrage.

## Règle de schéma : données métier, pas d'artefact binaire

Le backend pourra conserver event/session, quotas, propriétés de document, templateId/revision, credential protégé et opérations transactionnelles ; **aucune table, colonne blob, storageKey, URL de téléchargement ou file de rendu ne stocke un fichier final**. La sauvegarde client de PDF/image ne crée aucune ligne métier de nouvelle émission. Norme [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md).
