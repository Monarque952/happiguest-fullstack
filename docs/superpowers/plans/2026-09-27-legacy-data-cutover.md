# Plan d'exécution — migration contrôlée des données HappiGuest

## Objectif

Préserver intégralement les données du système actuellement en production, produire une sauvegarde locale vérifiée et hors dépôt, importer une copie contrôlée dans le backend Ktor/PostgreSQL canonique, puis préparer une bascule coordonnée du backend et du client Web sans connecter ni modifier l'application Android.

## Contraintes non négociables

- Ne jamais modifier ni supprimer la base source avant validation de la sauvegarde, de sa restauration et de l'import.
- Ne jamais versionner `.env`, secrets, hashes, tokens, QR bruts ou dumps de production.
- Ne jamais modifier les tags `frontend-v1-baseline` et `backend-v1-api-baseline`.
- Ne pas créer de RemoteRepository Android ni modifier le client Android.
- Ne pas supposer qu'un export est valide : vérifier checksum, restauration PostgreSQL et invariants métier.
- Toute migration doit être rejouable sur une base vide et idempotente par UUID/batch.
- Toute donnée ambiguë ou non récupérable bloque l'import ; aucune conversion silencieuse.
- La bascule ne sera autorisée qu'après tests de santé, authentification, autorisations, QR, invités, tables, check-in, idempotence, audit, Web et rollback.

## Étape 1 — état et inventaire

1. Vérifier `main`, `fullstack-origin/main`, les tags, les worktrees et l'état Git.
2. Inventorier le schéma source Prisma et le schéma cible Flyway.
3. Produire une matrice explicite de mapping : utilisateurs/rôles, événements, membres, tables, invitations, invités, QR, admissions, scans, audit.
4. Identifier les champs non mappables et les traiter comme rapport bloquant ou perte explicitement acceptée ; ne rien inventer.

## Étape 2 — sauvegarde source hors dépôt

1. Générer un dump PostgreSQL custom-format depuis le conteneur de production, sans exposer les valeurs d'environnement.
2. Copier le dump et son SHA-256 dans un répertoire local dédié hors repository.
3. Vérifier le checksum après transfert.
4. Capturer séparément les métadonnées non SQL nécessaires au fonctionnement (version d'image, commit source, état des migrations, inventaire des assets), sans secret.
5. Protéger le répertoire local et consigner le manifeste de sauvegarde.

## Étape 3 — restauration de preuve

1. Créer une instance PostgreSQL jetable et isolée.
2. Restaurer le dump sans toucher à la production.
3. Vérifier les tables, contraintes, volumes et comptes attendus.
4. Vérifier que la copie restaurée est exploitable et que le dump est réutilisable.

## Étape 4 — importeur contrôlé

1. Ajouter sous `backend/` un outil d'import explicite, exécuté uniquement avec une source et une cible fournies.
2. Implémenter `--dry-run`, manifeste de lot, journal non sensible et rapport d'erreurs.
3. Préserver les UUID source lorsque compatibles.
4. Mapper les rôles source vers `AGENT`, `SUPERVISOR`, `ADMIN`.
5. Mapper les emails vers les usernames cibles avec détection stricte des collisions.
6. Importer événements, memberships, tables, invitations, guests, QR, check-ins, refus et audit.
7. Déchiffrer les QR uniquement en mémoire avec les clés présentes sur l'environnement contrôlé ; ne jamais les écrire dans les logs ni rapports.
8. Refuser les QR manquants, dupliqués, invalides ou non déchiffrables.
9. Vérifier l'appartenance de chaque invité à la bonne invitation.
10. Rendre l'import rejouable : un second passage ne doit ni doubler ni déplacer les données.

## Étape 5 — cible et tests

1. Appliquer toutes les migrations Flyway sur une cible vide.
2. Exécuter le dry-run puis l'import dans la cible restaurée/jetable.
3. Vérifier les comptages source/cible et les invariants : QR uniques, capacités, admissions, statuts, guests, tables, audits, utilisateurs actifs.
4. Exécuter les tests backend existants et ajouter les tests de migration nécessaires.
5. Tester login, refresh, permissions, resolve QR, recherche, check-in, retry idempotent, reverse et statistiques via HTTP.
6. Construire et démarrer les images backend/Web candidates et valider `/health`, `/ready` et le parcours Web minimal.

## Étape 6 — répétition de bascule

1. Répéter l'export/import depuis la source sans arrêt destructif.
2. Mesurer la durée et vérifier l'absence d'écart de données.
3. Préparer un plan de rollback vers les images/conteneurs source et conserver les sauvegardes.
4. Ne procéder à la bascule réelle que si toutes les gates sont vertes et si l'état final est traçable.

## Étape 7 — bascule conditionnelle

1. Mettre l'accès en maintenance courte si nécessaire.
2. Prendre un dernier dump source et vérifier son checksum.
3. Importer ce dernier état dans la cible validée.
4. Démarrer le backend Ktor et le client Web avec variables de production séparées et secrètes.
5. Vérifier readiness, login, session, autorisations et un parcours métier non destructif.
6. Basculer le proxy uniquement après les vérifications précédentes.
7. Surveiller les logs redigés, erreurs HTTP et métriques.
8. En cas d'échec d'une gate, revenir aux conteneurs source et ne supprimer aucune donnée.

## Critères de fin

Le travail est terminé uniquement si :

- la sauvegarde locale est checksum-vérifiée et restaurable ;
- l'import dry-run et réel passent sans erreur non résolue ;
- les données et invariants sont réconciliés ;
- le nouveau backend et le Web démarrent et répondent ;
- les tests backend et validations Web passent ;
- le parcours d'authentification et les opérations sensibles sont vérifiés ;
- le rollback est possible et documenté ;
- aucun secret/QR n'est dans Git ;
- `main` reste inchangée tant qu'une validation et une intégration explicites ne sont pas acquises ;
- si une bascule réelle est impossible dans l'environnement courant, le résultat est déclaré `NOT READY` avec la preuve exacte du blocage.
