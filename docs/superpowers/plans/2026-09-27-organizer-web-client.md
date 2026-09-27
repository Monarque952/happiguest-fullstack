# Plan d'exécution — Client Web Mariés / Organisateurs

## Objectif de la branche

Construire `clients/web-organizer/` sur une branche dédiée à partir du dernier `main`, avec `shadcn/ui`, sans modifier le client opérateur, Android, les données de production ou les contrats backend sans nécessité prouvée.

## Contraintes non négociables

- aucune implémentation dans `main` directement ;
- aucune suppression ou réinitialisation destructive ;
- aucun accès direct à la base ;
- aucune nouvelle API parallèle ;
- aucun token persistant côté navigateur ;
- aucune exposition du QR complet sans autorisation API ;
- aucune régression du client `clients/web`, d'Android ou du backend ;
- aucune affirmation de réussite sans commande ou test réellement exécuté.

## Étape 1 — Préparer le socle

1. Vérifier le HEAD de branche et le diff par rapport à `fullstack-origin/main`.
2. Créer le squelette Next.js TypeScript dans `clients/web-organizer` sans écraser les clients existants.
3. Configurer Tailwind v4 et initialiser `shadcn/ui` avec les tokens de la direction « Wedding Command Center ».
4. Ajouter les scripts `dev`, `build`, `lint`, `typecheck`, `test` et un smoke test local.
5. Ajouter un README propre expliquant le client, ses variables d'environnement et ses limites.

Condition d'arrêt : le nouveau client démarre, se type-checke et se build sans dépendre des autres clients.

## Étape 2 — Contrat API et session

1. Relire l'OpenAPI et `BACKEND_INTEGRATION.md` contre les routes réellement nécessaires.
2. Définir les types API et un gestionnaire d'erreurs unique.
3. Implémenter le proxy/session sécurisé sur le modèle validé du client existant.
4. Implémenter login, logout, restauration de session et redirection après expiration.
5. Implémenter `GET /api/v1/me/events` et le choix d'événement.
6. Propager `X-Event-ID` et `X-Request-ID` sur les appels concernés.

Condition d'arrêt : une session absente, expirée, invalide ou sans membership ne peut pas voir un écran événementiel.

## Étape 3 — Shell et navigation

1. Construire le shell responsive avec shadcn/ui : header, navigation latérale ou basse selon largeur, sélecteur d'événement et menu utilisateur.
2. Ajouter les états globaux de chargement, erreur, offline et retry.
3. Ajouter les pages 403, 404 et erreur récupérable.
4. Vérifier clavier, focus, contraste et navigation tactile.

Condition d'arrêt : toutes les routes prévues sont accessibles, adaptatives et ne débordent pas sur mobile, tablette ou desktop.

## Étape 4 — Fonctionnalités événementielles

Implémenter dans cet ordre :

1. dashboard et statistiques ;
2. liste/recherche/pagination des invitations ;
3. détail invité/invitation selon permissions ;
4. tables et affectations ;
5. équipe événementielle ;
6. paramètres autorisés ;
7. profil et changement de mot de passe.

Chaque écran doit disposer de tests de rendu principaux, d'un état vide explicite, d'un état d'erreur avec réessai et de la conservation des données déjà chargées en cas d'échec de rafraîchissement.

Condition d'arrêt : chaque mutation autorisée est confirmée par l'API, les erreurs sont visibles et aucune action sensible n'est seulement protégée par le rendu conditionnel.

## Étape 5 — Tests et revue visuelle

- tests unitaires des mappings API, permissions et états réseau ;
- tests de composants des formulaires et erreurs ;
- tests de navigation protégée ;
- tests de pagination et sélection d'événement ;
- build de production ;
- audit visuel aux largeurs mobile, tablette et desktop ;
- vérification absence de secrets et de tokens dans le bundle ;
- smoke test contre une API de test, jamais contre la production avec des mutations non prévues.

Condition d'arrêt : les tests ciblés passent, le build passe et aucune anomalie bloquante de responsive ou d'accessibilité ne subsiste.

## Étape 6 — Intégration Git

Commits atomiques prévus :

1. `docs: define organizer web client architecture`
2. `chore(web-organizer): scaffold Next.js and shadcn client`
3. `feat(web-organizer): add secure session and event context`
4. `feat(web-organizer): add responsive organizer shell`
5. `feat(web-organizer): add event dashboard and invitation views`
6. `feat(web-organizer): add tables team and profile flows`
7. `test(web-organizer): cover protected navigation and network states`
8. `docs(web-organizer): document local validation and deployment boundary`

Avant chaque commit : `git diff`, `git diff --staged`, tests pertinents et `git diff --check`.

## Condition de fin de l'implémentation

Le travail s'arrête avant toute mise en production si l'un des points suivants n'est pas démontré :

- build de production réussi ;
- typecheck, lint et tests réussis ;
- contrat API vérifié ;
- routes protégées vérifiées ;
- responsive vérifié aux trois familles de largeur ;
- absence de secret et de dépendance involontaire au client opérateur ;
- CI applicable verte ;
- aucune régression Android, backend ou client web existant.

Après cette validation seulement, une PR sera préparée. Le déploiement de production fera l'objet d'une décision séparée et ne sera jamais implicite.
