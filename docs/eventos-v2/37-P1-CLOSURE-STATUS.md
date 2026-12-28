# P1 — Registre de clôture et preuves

**Actualisation :** après le merge de la PR #82 sur `main`
**Source de vérité :** ce registre complète le backlog historique [08](08-BACKLOG-P1.md) et la roadmap [04](04-ROADMAP-ACCEPTATION.md).

## État synthétique

| Lot | État | Preuve actuelle |
|---|---|---|
| P1-01 — isolation et autorisations | `VALIDATED` | PR #72, intégrée dans PR #77 ; tests négatifs tenant/event et membership exécutés en CI |
| P1-02 — publication explicite | `VALIDATED` | PR #73, intégrée dans PR #77 ; transition de publication, droits, dates et audit testés |
| P1-03 — intégrité des tables | `VALIDATED` | PR #74, intégrée dans PR #77 ; migration forward-only V12 et tests d'intégrité PostgreSQL |
| P1-04 — admissions concurrentes | `VALIDATED` | PR #75, intégrée dans PR #77 ; capacité, idempotence et concurrence testées |
| P1-05 — exploitation et sécurité du déploiement | `BLOCKED_EXTERNAL` | Les scripts de preflight, monitoring, promotion et rollback sont testés ; aucune sauvegarde indépendante/restauration réelle ni bascule réseau n'est prouvée |
| P1-06 — contrat RSVP/admission | `VALIDATED` | PR #76, intégrée dans PR #77 ; réponses et comptages d'admission testés |
| P1-07 — sécurité, contrats et CI | `VALIDATED` pour le code | CI backend, Android, web et contrat API verte sur les merges P1/P2 ; les preuves d'exploitation P1-05 restent hors de ce statut |

**Verdict P1 : `BLOCKED_EXTERNAL` pour la clôture de phase.** Le socle applicatif P1 est validé, mais G1 ne peut pas être déclaré réussi tant que P1-05 n'est pas prouvé sur l'infrastructure réelle.

## Travail réalisé dans cette clôture

- Les scripts shell de `deploy/scripts/` sont forcés en LF par `.gitattributes`, afin d'être exécutables de manière identique depuis Windows/Git Bash et Linux.
- La Backend CI déclenche désormais aussi sur les scripts de déploiement et exécute les trois suites de sécurité opérationnelle :
  - `production-preflight.test.sh` ;
  - `production-monitor.test.sh` ;
  - `production-promotion.test.sh`.
- Les chemins négatifs vérifient notamment secret/environnement insuffisant, image mutable, backup absent ou trop ancien, off-site différé, échec de santé, promotion refusée et rollback de configuration.

## Preuves exécutées localement

Commande exécutée sous Bash :

```text
bash deploy/scripts/production-preflight.test.sh
bash deploy/scripts/production-monitor.test.sh
bash deploy/scripts/production-promotion.test.sh
```

Résultat observé :

```text
production preflight tests: PASS
production monitor tests: PASS
promotion: PASS
rollback: PASS (database downgrade not attempted)
production promotion tests: PASS
```

Ces tests utilisent des fixtures synthétiques. Ils ne constituent pas une restauration de la base de production, un test de liaison secondaire ou une preuve de secret réel.

## Preuves encore obligatoires pour G1

1. Créer une sauvegarde chiffrée de la base réelle dans une destination indépendante du VPS.
2. Vérifier son checksum et restaurer cette copie dans une base isolée sans toucher à la base primaire.
3. Mesurer et consigner RPO/RTO, version Flyway, intégrité des comptes et des contraintes.
4. Tester la perte du lien principal sur une liaison secondaire réellement indépendante.
5. Réaliser un rollback applicatif d'un build vers le précédent, avec smoke et readiness vérifiés.
6. Révoquer puis renouveler un secret fictif et vérifier les alertes sans exposer de valeur.

Tant que ces preuves ne sont pas déposées dans un espace opérationnel restreint, le statut reste `BLOCKED_EXTERNAL` et aucun GO de production ou commercial ne doit être annoncé.

## Rollback du changement de code

Le changement de cette clôture est réversible par revert de la PR correspondante. Il ne modifie aucune migration ni donnée. Le rollback de la base de production n'est jamais automatisé par les scripts applicatifs : il exige une sauvegarde vérifiée et une décision d'exploitation séparée.
