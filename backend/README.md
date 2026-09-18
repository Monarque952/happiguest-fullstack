# HappiGuest Backend

Backend autonome de HappiGuest, construit en Kotlin/Ktor avec PostgreSQL, HikariCP, Flyway et JWT. Il constitue l’autorité serveur pour l’authentification, les rôles, les invitations, les tables, les check-ins, les refus, l’audit et les statistiques.

Le module Android n’est pas connecté pendant la Phase 1. Aucun `RemoteRepository`, client Retrofit/Ktor Android ou URL backend n’est ajouté.

## Pré-requis

- JDK 21
- PostgreSQL 16+ pour l’exécution locale
- Docker Desktop pour l’environnement compose et les tests PostgreSQL

## Configuration

Copier `.env.example` vers `.env` uniquement en local et définir les valeurs hors Git. En dehors de `development`, `JWT_SECRET` doit contenir au moins 32 caractères.

Si la base est vide et que les trois variables `BOOTSTRAP_ADMIN_*` sont renseignées, un premier administrateur est créé avec un hash Argon2id. Le mot de passe n’est jamais journalisé et l’utilisateur n’est jamais recréé sur une base déjà peuplée.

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

## API et Phase 2

Le contrat complet se trouve dans `../BACKEND_INTEGRATION.md`. La Phase 2 pourra ajouter les `RemoteRepository` Android et l’authentification distante sans modifier les invariants métier du backend.
