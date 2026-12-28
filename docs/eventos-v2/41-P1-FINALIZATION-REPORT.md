# 41 — Rapport de finalisation P1

**Date :** 29 décembre 2026
**Base vérifiée :** `main` — `e6373dfa7026f23c9fd017674857881834401c02`

## Conclusion

Le code P1 est finalisé et stable. La phase P1 ne peut toutefois pas être déclarée entièrement `VALIDATED` : le lot P1-05 reste `BLOCKED_EXTERNAL` tant que les preuves d'exploitation réelle ne sont pas produites.

| Lot | État actuel |
|---|---|
| P1-01 — isolation et autorisations | `VALIDATED` |
| P1-02 — publication explicite | `VALIDATED` |
| P1-03 — intégrité des tables | `VALIDATED` |
| P1-04 — admissions concurrentes | `VALIDATED` |
| P1-05 — exploitation et sécurité du déploiement | `BLOCKED_EXTERNAL` |
| P1-06 — contrat RSVP/admission | `VALIDATED` |
| P1-07 — sécurité, contrats et CI | `VALIDATED` pour le code |

## Validations exécutées dans cette finalisation

Commandes lancées depuis le dépôt :

```text
bash deploy/scripts/production-preflight.test.sh
bash deploy/scripts/production-monitor.test.sh
bash deploy/scripts/production-promotion.test.sh
backend/gradlew ktlintCheck test build
```

Résultats observés :

```text
production preflight tests: PASS
production monitor tests: PASS
promotion: PASS
rollback: PASS (database downgrade not attempted)
production promotion tests: PASS
BUILD SUCCESSFUL
```

La CI GitHub de `main` est également verte pour l'Android et le backend sur les derniers commits de code. Les scripts de déploiement utilisent des fixtures synthétiques ; ils vérifient les garde-fous, pas une base de production réelle.

## Ce qui est définitivement traité côté dépôt

- isolation et autorisations tenant/événement ;
- publication et transitions d'événement ;
- intégrité des tables et migrations forward-only ;
- capacité, idempotence et concurrence des admissions ;
- contrat RSVP/admission ;
- sécurité, OpenAPI, tests et CI ;
- preflight, monitoring, promotion et rollback applicatif testés sur fixtures ;
- aucune migration existante modifiée ;
- aucun secret, QR ou identifiant financier ajouté aux preuves.

## Blocage P1-05 impossible à simuler

Les éléments suivants doivent encore être exécutés sur une infrastructure réelle et indépendante :

1. sauvegarde chiffrée de la base réelle hors VPS ;
2. checksum et restauration dans une base isolée ;
3. mesure RPO/RTO, contrôle Flyway, comptes et contraintes ;
4. perte du lien principal et bascule sur une liaison secondaire ;
5. rollback d'un build vers le précédent avec smoke test et readiness ;
6. révocation/rotation d'un secret fictif et vérification des alertes.

Sans ces éléments, le statut reste `BLOCKED_EXTERNAL`, G1 reste ouvert et aucun GO de production ou commercial ne doit être annoncé.

## Décision de suite

Aucun nouveau lot P3 ni travail frontend V2 ne doit être démarré automatiquement. Le prochain démarrage sera signalé après validation P1-05 et qualification des derniers éléments backend P2. La branche de cette documentation doit être supprimée automatiquement après fusion, conformément à la gouvernance Git.
