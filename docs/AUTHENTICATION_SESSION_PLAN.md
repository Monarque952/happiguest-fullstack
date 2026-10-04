# Plan d’implémentation — Authentification et persistance de session

## Étape 1 — Tests de comportement

- Ajouter les tests backend de connexion avec variations de casse/espaces, création en doublon normalisé et limiteur partagé.
- Ajouter le test de migration/contrainte d’unicité.
- Ajouter les tests Web/Organizer du renouvellement après `401` et de la durée du cookie.
- Ajouter les tests Android de restauration et de renouvellement ; rendre le fake auth cohérent avec le backend.

## Étape 2 — Backend et base

- Introduire une fonction commune de normalisation d’identifiant.
- Normaliser la recherche de login, le bootstrap admin, les créations et les clés du rate limiter.
- Ajouter la migration Flyway avec index unique d’expression.
- Mettre à jour le contrat OpenAPI et les documents d’intégration.

## Étape 3 — Clients

- Aligner les constantes de cookie Web et Organizer sur 30 jours.
- Vérifier le retry `401` sans boucle et sans stockage de tokens dans Web Storage.
- Conserver le stockage chiffré Android et renforcer la gestion des erreurs définitives/transitoires.
- Normaliser les fakes et SDKs sans altérer les mots de passe.

## Étape 4 — Vérification

- Lancer les suites backend, Web, Organizer et Android disponibles localement.
- Lancer lint, typecheck et builds concernés.
- Vérifier les migrations sur une base de test et exécuter les smoke tests sans exposer de secrets.

## Étape 5 — Promotion

- Vérifier l’absence de collision en production en lecture seule.
- Déployer d’abord le backend/migration, puis les clients Web/Organizer.
- Vérifier la santé, les logs Flyway et les scénarios de connexion/refresh en production avec des identifiants fournis par l’environnement, sans les écrire dans Git ni les afficher.
- Documenter explicitement toute vérification non réalisable localement.

## Contrôle Git

- Ne pas modifier les fichiers préexistants hors périmètre.
- Créer un commit dédié et descriptif après vérification.
- Utiliser la branche de travail existante, puis intégrer proprement vers `main` selon le flux du dépôt ; aucune branche `codex` ne doit être créée.
