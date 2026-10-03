# Portail opérateur terrain — audit de clôture fonctionnelle

Date : 2026-10-04

## Objectif

Qualifier le portail opérateur avant la refonte visuelle : contrôler la couverture des parcours terrain, la cohérence avec l’API et le contexte multi-événements, puis laisser une base documentée et vérifiable pour le chantier d’harmonisation UI.

## Périmètre vérifié

Le portail `clients/web` couvre les parcours suivants :

- authentification, changement de mot de passe obligatoire et protection des routes ;
- sélection et persistance du contexte événement actif ;
- tableau de bord événementiel et indicateurs opérationnels ;
- résolution d’invitation par QR, caméra et saisie manuelle exacte ;
- sélection de caméra, torche, gestion des permissions et arrêt propre du flux caméra ;
- admission, contrôle de capacité, rejet d’un QR inconnu et consignation d’un refus ;
- historique des passages, pagination et reverse réservé aux superviseurs et administrateurs ;
- invitations : création, lecture, modification, blocage, déblocage et annulation selon le rôle ;
- tables : création, modification, consultation et suppression protégée contre les références ;
- journal d’audit, historique des refus, organisations et utilisateurs pour les rôles autorisés ;
- états de chargement, erreur, état vide, reprise réseau GET et invalidation des données après mutation.

## Contrôles exécutés

| Surface | Commande / contrôle | Résultat |
|---|---|---|
| Organizer Web | `npm run test` | PASS — 19 fichiers / 57 tests |
| Organizer Web | `npm run typecheck` | PASS |
| Organizer Web | `npm run lint` | PASS |
| Organizer Web | `npm run build` | PASS — routes de contrôle QR, historique, refus, invitations et tables générées |
| Backend | `backend\\gradlew.bat :compileKotlin :compileTestKotlin ktlintCheck` | PASS |
| Backend | test ciblé `ApiContractSnapshotTest` | PASS |
| Backend | `backend\\gradlew.bat test` sous Windows | BLOQUÉ par l’environnement local : Docker Desktop indisponible et une entrée PATH malformée (`GitHub CLI\\=\\Join-Path...`) est interprétée par Testcontainers |
| CI GitHub | contrôles backend, web, Android et contrat de la révision `main` | PASS lors de la dernière validation intégrée de la V1.1 |

Le blocage Windows intervient avant l’exécution métier, dans la détection du socket Docker par Testcontainers. Il ne signale pas une régression applicative. La validation d’intégration reste à exécuter dans l’environnement Linux de GitHub Actions, qui est l’environnement de référence du dépôt pour ces tests.

## Résultat de l’audit

Aucun manque fonctionnel bloquant n’a été identifié dans le périmètre du portail opérateur. Les contrôles de rôle sont cohérents entre l’interface et les routes backend, les opérations sensibles disposent d’un motif et d’une clé d’idempotence lorsque nécessaire, et les ressources terrain sont limitées par l’événement actif.

Le portail peut donc passer au prochain objectif sans ajout fonctionnel obligatoire : la refonte visuelle et l’harmonisation stylistique des clients Web avec le site public. Cette refonte devra conserver les contrats, permissions, états et parcours vérifiés dans ce rapport.

## Conditions de passage à la refonte

1. Ne pas modifier les contrats API ni les règles RBAC pendant la refonte sans test de non-régression associé.
2. Conserver le scanner caméra et le fallback manuel comme un même parcours de contrôle.
3. Conserver le contexte événement actif dans toutes les requêtes opérationnelles.
4. Rejouer les contrôles web et backend après chaque lot visuel.
5. Relancer la suite backend complète dans GitHub Actions/Linux avant toute mise en production.
