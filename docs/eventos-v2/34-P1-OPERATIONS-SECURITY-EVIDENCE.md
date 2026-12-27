# P1 — Qualification sécurité et exploitation

## Décisions et limites

Les accès événementiels exigent une appartenance active. Les comptes ADMIN gardent le provisionnement de plateforme, sans accès métier implicite. Les migrations sont additives et les QR historiques restent valides. Les journaux HTTP omettent les chemins et les exceptions brutes afin de limiter la divulgation de jetons.

## P1-05 — preuves opérationnelles à obtenir

| Contrôle | Procédure sur environnement isolé | État |
|---|---|---|
| OPS-01 | Restaurer une sauvegarde indépendante, contrôler Flyway et les comptes agrégés, mesurer RPO et RTO | Non exécuté |
| OPS-02 | Simuler la perte du lien principal, observer alerte et bascule, mesurer le délai | Non exécuté |
| OPS-03 | Déployer un build de test puis revenir au build précédent compatible avec le schéma | Non exécuté |
| OPS-04 | Révoquer un secret fictif et vérifier la rotation et les alertes | Non exécuté |

Deux exercices locaux ont réussi avec des données synthétiques dans Docker. Une restauration de 100 lignes a pris 801 ms. Une seconde restauration du schéma PostgreSQL issu des 12 migrations a pris 1 935 ms et a retrouvé une table de test et les deux déclencheurs d’intégrité. Ces mesures locales ne qualifient ni RPO/RTO réels ni une sauvegarde indépendante. OPS-01 à OPS-04 restent ouverts.

La suite backend locale a exécuté 58 tests sans échec ni exclusion, avec ktlint et build réussis. GitHub a refusé de démarrer les jobs de la PR #72 en signalant un problème de paiement ou de plafond de dépenses. Les résultats distants restent à obtenir après résolution de la facturation.

Avant une migration réelle, exécuter l’inventaire SQL P1-03 sur un clone et vérifier la restauration indépendante. Les données ambiguës arrêtent V12. Conserver les preuves dans un espace restreint, sans données personnelles ni secrets. Aucun GO production ou commercial ne découle des seuls tests locaux.

## P1-07 — contrôle de livraison

Exécuter `backend/gradlew test ktlintCheck build` avec JDK 21 et PostgreSQL Testcontainers. Vérifier les workflows backend et clients sur chaque PR. Les logs ne doivent pas contenir de jetons, QR ou en-têtes d’autorisation. Vérifier les contrats OpenAPI et les tests de non régression des clients concernés. Une CI qui ne démarre pas ne fournit aucune preuve de validation.
