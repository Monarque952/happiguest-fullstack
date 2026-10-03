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

Les contrôles opérationnels et la récupération disposable sont disponibles sans modifier une base de production :

```powershell
./backend/scripts/smoke.ps1
./backend/scripts/load-test.ps1 -Requests 100
./backend/scripts/backup.ps1 -OutputFile $env:TEMP\happiguest.dump
./backend/scripts/restore-disposable.ps1 -BackupFile $env:TEMP\happiguest.dump -ConfirmDisposable
```

La restauration exige explicitement `-ConfirmDisposable`; elle ne doit être utilisée que contre une base jetable dédiée aux tests ou à la reprise contrôlée.

La configuration de production publique doit placer Ktor derrière HTTPS. Le backend peut aussi fonctionner sur un réseau local sans service SaaS externe.

Le rate limit des connexions est persisté dans PostgreSQL (`login_rate_limits`) et verrouillé dans la transaction : il est partagé par plusieurs instances du backend. CORS est désactivé par défaut et n'autorise que les origines explicitement listées dans `CORS_ALLOWED_ORIGINS`; le wildcard `*` est interdit.

## Sécurité et transactions

Les access tokens JWT sont courts. Les refresh tokens sont aléatoires, stockés uniquement sous forme de hash et renouvelés par rotation. Les rôles sont dérivés du token vérifié, jamais du body client. Les QR ne sont pas exposés dans les URLs et ne sont pas écrits en clair dans les logs.

Les logs incluent le `X-Request-ID` de corrélation et les erreurs renvoient le même identifiant. Les sauvegardes PostgreSQL et leur restauration doivent être exécutées vers une cible disposable avec les scripts d'exploitation documentés dans `backend/scripts`.

Les admissions verrouillent l’invitation avec `SELECT ... FOR UPDATE`, vérifient la capacité, écrivent le check-in, recalculent le statut, auditent et enregistrent la réponse d’idempotence dans une seule transaction PostgreSQL.

## Organisations et événements

Le backend possède une fondation multi-organisation/multi-événement : `organizations`, `events` et `event_memberships` sont créées par Flyway. Les memberships actives sont vérifiées depuis PostgreSQL et les accès à un autre événement sont refusés côté serveur. `GET /api/v1/me/events`, la création d'organisation, la création d'événement et l'archivage sont documentés dans OpenAPI.

L'administration événementielle permet également à un administrateur de plateforme, administrateur d'organisation ou propriétaire d'événement de lister, créer, modifier, révoquer et restaurer les memberships via `/api/v1/events/{eventId}/memberships`. Une révocation conserve l'historique mais retire immédiatement l'accès opérationnel; la restauration réutilise la même ligne et ne crée pas de doublon.

Les organisations et événements disposent désormais d'un cycle de vie explicite: `GET/PATCH /api/v1/organizations`, `POST /api/v1/organizations/{id}/archive|restore` et `PATCH /api/v1/events/{eventId}`. Les utilisateurs sont désactivés plutôt que supprimés, les refus d'accès sont consultables via `GET /api/v1/access-refusals` avec empreinte QR uniquement, et aucune de ces opérations ne supprime physiquement l'historique d'audit.

Pour rattacher explicitement l'ancien jeu de données à un événement, configurer `LEGACY_EVENT_ID` vers un événement existant puis activer ponctuellement `LEGACY_EVENT_BOOTSTRAP_CONFIRM=true`. Sans cette confirmation, les lignes historiques non contextualisées restent intactes et le démarrage est refusé plutôt que de les attribuer silencieusement.

## API et intégration Android

Le contrat complet se trouve dans `../BACKEND_INTEGRATION.md`. L’intégration Android ↔ API est active sur le frontend actuel ; toute évolution doit préserver l’autorité serveur sur les rôles, la capacité, les statuts, la concurrence et l’audit.

## Collection Bruno

La collection versionnée se trouve dans `backend/bruno/happiguest`. Elle couvre `/health`, `/ready`, `/openapi.yaml`
et la connexion. Ouvrir ce dossier dans Bruno, sélectionner l’environnement `local`, puis définir les identifiants
uniquement dans l’environnement local non versionné. Démarrer auparavant la stack avec `docker compose up --build`.

## Licence et code source

Le code original du backend HappiGuest est propriétaire et est régi par la licence racine `../LICENSE`. Il n'est pas publié sous une licence open source et l'accès au service réseau ne confère aucun droit d'accès au code source HappiGuest.

Les dépendances tierces du backend restent soumises à leurs propres licences et obligations. Voir `../THIRD_PARTY_NOTICES.md` et `../docs/legal/OPEN_SOURCE_POLICY.md`. Les secrets, données PostgreSQL et fichiers `.env` restent confidentiels et ne doivent jamais être commités.
