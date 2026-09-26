# HappiGuest Backend

Backend autonome de HappiGuest, construit en Kotlin/Ktor avec PostgreSQL, HikariCP, Flyway et JWT. Il constitue l’autorité serveur pour l’authentification, les rôles, les invitations, les tables, les check-ins, les refus, l’audit et les statistiques.

Le frontend Android utilise déjà les `RemoteRepository`, le client Ktor Android et la session distante. Le backend reste autonome et le module Android n’est pas compilé comme une dépendance du backend.

## Pré-requis

- JDK 21
- PostgreSQL 16+ pour l’exécution locale
- Docker Desktop pour l’environnement compose et les tests PostgreSQL

## Configuration

Copier `.env.example` vers `.env` uniquement en local et définir les valeurs hors Git. En dehors de `development`, `JWT_SECRET` doit contenir au moins 32 caractères.

Si la base est vide et que les trois variables `BOOTSTRAP_ADMIN_*` sont renseignées, un premier administrateur est créé avec un hash Argon2id. Le mot de passe n'est jamais journalisé et l'utilisateur n'est jamais recréé sur une base déjà peuplée.

En dehors de `development`, `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD`, `MIGRATION_DATABASE_USER` et `MIGRATION_DATABASE_PASSWORD` sont obligatoires. Une base vide sans configuration complète `BOOTSTRAP_ADMIN_*` bloque le démarrage plutôt que de lancer une API sans administrateur.

## Lancement

```powershell
./gradlew clean test
./gradlew build
./gradlew run
```

Flyway applique automatiquement les migrations au démarrage. Les endpoints techniques sont `GET /health` et `GET /ready`.

## Docker

```powershell
docker compose up --build -d
curl http://localhost:8080/health
curl http://localhost:8080/ready
docker compose down
```

La configuration de production publique doit placer Ktor derrière HTTPS. Le backend peut aussi fonctionner sur un réseau local sans service SaaS externe.

## Sécurité et transactions

Les access tokens JWT sont courts. Les refresh tokens sont aléatoires, stockés uniquement sous forme de hash et renouvelés par rotation. Les rôles sont dérivés du token vérifié, jamais du body client. Les QR ne sont pas exposés dans les URLs et ne sont pas écrits en clair dans les logs.

Les admissions verrouillent l’invitation avec `SELECT ... FOR UPDATE`, vérifient la capacité, écrivent le check-in, recalculent le statut, auditent et enregistrent la réponse d’idempotence dans une seule transaction PostgreSQL.

## Organisations et événements

Le backend possède une fondation multi-organisation/multi-événement : `organizations`, `events` et `event_memberships` sont créées par Flyway. Les memberships actives sont vérifiées depuis PostgreSQL et les accès à un autre événement sont refusés côté serveur. `GET /api/v1/me/events`, la création d'organisation, la création d'événement et l'archivage sont documentés dans OpenAPI.

L'administration événementielle permet également à un administrateur de plateforme, administrateur d'organisation ou propriétaire d'événement de lister, créer et révoquer les memberships via `/api/v1/events/{eventId}/memberships`. Une révocation conserve l'historique mais retire immédiatement l'accès opérationnel.

Pour rattacher explicitement l'ancien jeu de données à un événement, configurer `LEGACY_EVENT_ID` vers un événement existant puis activer ponctuellement `LEGACY_EVENT_BOOTSTRAP_CONFIRM=true`. Sans cette confirmation, les lignes historiques non contextualisées restent intactes et le démarrage est refusé plutôt que de les attribuer silencieusement.

## API et intégration Android

Le contrat complet se trouve dans `../BACKEND_INTEGRATION.md`. L’intégration Android ↔ API est active sur le frontend actuel ; toute évolution doit préserver l’autorité serveur sur les rôles, la capacité, les statuts, la concurrence et l’audit.

## Collection Bruno

La collection versionnée se trouve dans `backend/bruno/happiguest`. Elle couvre `/health`, `/ready`, `/openapi.yaml`
et la connexion. Ouvrir ce dossier dans Bruno, sélectionner l’environnement `local`, puis définir les identifiants
uniquement dans l’environnement local non versionné. Démarrer auparavant la stack avec `docker compose up --build`.

## Licence et code source

Le code original du backend est sous GNU AGPL v3.0 ou ultérieure. Voir `../LICENSE` et `../NOTICE`. Une version modifiée exécutée comme service réseau doit proposer aux utilisateurs distants le code source correspondant à cette version. Les secrets, les données PostgreSQL et les fichiers `.env` ne font pas partie du code source publié et ne doivent jamais être commités.
