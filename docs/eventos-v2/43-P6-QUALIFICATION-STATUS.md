# 43 — P6 : registre de qualification et de lancement

**Mise à jour :** 29 décembre 2026
**Référence :** `main@38894e581cb09be50d47de5d783177212e64e6a7`
**État global :** `BLOCKED_EXTERNAL` — qualification préparée, GO commercial non autorisé

## Objet

Ce registre sépare les preuves exécutées dans le dépôt des validations qui exigent un environnement réel, un appareil, un fournisseur, un pilote, une sauvegarde indépendante ou une décision juridique. La présence d'un script, d'un test unitaire ou d'une documentation ne vaut pas preuve de lancement.

## Matrice P6

| Lot | État | Preuves vérifiées | Manque bloquant |
|---|---|---|---|
| P6-01 E2E, sécurité, charge | `IN_PROGRESS` | suites backend, Web, Android et API contract présentes ; qualification E2E pilotable via `scripts/production-e2e-qualification.mjs` ; tests négatifs tenant/UQR/check-in présents | exécution E2E sur un environnement de qualification, UQR-01..16 complet, charge 2/10/50 scanners, compression/impression et appareils réels |
| P6-02 UX, a11y, langues, réseau | `IN_PROGRESS` | tests UI/états et composants clients présents ; règles 320 px/zoom 200 % documentées | audit visuel multi-client, lecteur d'écran/clavier, langues, bas débit et appareils représentatifs à exécuter |
| P6-03 pilotes réels | `BLOCKED_EXTERNAL` | playbook opérateur et script E2E réversible disponibles | événement volontaire, consentements, coûts réels, incidents, satisfaction, marge et responsable de pilote non enregistrés |
| P6-04 exploitation | `BLOCKED_EXTERNAL` | preflight, monitor, backup/restore disposable et rollback scripts présents ; tests de scripts présents | backup chiffré hors site indépendant restauré, RPO/RTO mesurés, réseau secondaire et exercice de panne réels non prouvés |
| P6-05 juridique/service | `BLOCKED_EXTERNAL` | exigences GO/NO-GO et documents brouillons identifiés comme non publiables | CGV/DPA validés, fiscalité RDC, licence, contrat PSP/FairScale, remboursements, responsabilité fonds et capacité support |
| P6-06 rollout contrôlé | `BLOCKED_EXTERNAL` | feature flags organisationnels et CI post-fusion verts sur `main` | canary par zone, kill switch exercé, seuils SLO, responsables GO/NO-GO et rollback de release validés |

## Vérifications exécutées pour ce registre

- `backend`: `./gradlew test` — **PASS** sur la référence P5 fusionnée ;
- `backend`: `./gradlew ktlintCheck compileKotlin` — **PASS** ;
- OpenAPI : parse YAML — **PASS** ;
- PR #129 : checks GitHub — **PASS** ;
- `main@38894e5` : Backend CI, API Contract CI, Android CI et CodeQL post-fusion — **PASS** ;
- inspection statique des scripts `production-preflight`, `production-monitor`, `backup`, `restore-test`, `rollback` et qualification E2E — **PASS** comme présence de mécanismes, pas comme preuve d'exécution production ;
- aucun test E2E réel, pilote, restore hors site, réseau secondaire ou validation juridique n'est déclaré exécuté par ce document.

## Conditions de passage à G6

Le passage à `VALIDATED` exige un paquet de preuves signé et daté contenant au minimum :

1. matrice UQR-01..16, DOM, TEN, ADM, PAY, NS et CAT avec sorties et appareils utilisés ;
2. résultats de charge et SLO p95 pour résolution QR, check-in, RSVP et paiements ;
3. rapport de restauration depuis une copie hors site indépendante avec RPO/RTO ;
4. simulation réseau primaire indisponible et rollback de release sans downgrade DB ;
5. rapport de pilote réel avec coûts, incidents, marge et décision d'arrêt ;
6. validations juridique, PSP/FairScale, confidentialité, CGV/DPA et support ;
7. plan de canary, feature flags, kill switch et approbation GO/NO-GO par périmètre.

## Décision actuelle

**NO-GO commercial et NO-GO production globale.** Le code est suffisamment qualifié pour préparer les scénarios, mais les gates externes critiques ne sont pas prouvés. Aucun déploiement, migration de production, activation de paiement ou pilote réel n'est déclenché par ce registre.

## Rollback

Cette livraison est documentaire et réversible : supprimer ce registre et revenir à la version précédente de la matrice ne modifie ni API, ni DB, ni production. Toute future promotion devra conserver le commit, les images digestées, le rapport de backup/restauration et la procédure de retour applicatif.
