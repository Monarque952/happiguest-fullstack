# HappiGuest

HappiGuest est une application Android native de gestion et de contrôle d’invitations par QR code pour un événement, accompagnée de son backend Kotlin/Ktor.

```text
HappiGuest
├── app/       Android Compose stabilisé (baseline frontend-v1-baseline)
└── backend/   API Kotlin/Ktor + PostgreSQL (Phase 1)
```

HappiGuest utilise des QR codes existants, déjà imprimés sur les invitations. Il ne génère jamais de QR. `qrValue` est opaque, unique, immuable et sensible à la casse.

## Frontend Android

Le frontend conserve Compose, CameraX, ML Kit, AppContainer, AppViewModelFactory, les FakeRepository, les rôles AGENT/SUPERVISOR/ADMIN, la préparation ADMIN-only, le contrôle, le reverse check-in et les invariants de capacité. La baseline figée est `frontend-v1-baseline`.

La CI Android se trouve dans `.github/workflows/android-ci.yml` et exécute `clean test lintDebug assembleDebug` avec JDK 21.

## Backend Phase 1

Le backend est autonome dans `backend/` et utilise Kotlin/JDK 21, Ktor, PostgreSQL, HikariCP, Flyway, JDBC transactionnel, Argon2id, JWT, refresh tokens hashés/rotatifs, audit append-only, idempotence, verrouillage PostgreSQL, Testcontainers, Docker Compose et OpenAPI.

```powershell
cd backend
./gradlew clean test
./gradlew build
docker compose up --build -d
curl http://localhost:8080/health
curl http://localhost:8080/ready
docker compose down
```

La configuration locale est documentée dans `backend/.env.example` et `backend/README.md`. Les endpoints techniques sont `/health`, `/ready` et `/openapi.yaml`; les routes métier sont sous `/api/v1`.

La branche de hardening Phase 2.1b renforce l'idempotence par intention utilisateur, la conservation de session lors des erreurs transitoires, la visibilité QR par rôle, les read models enrichis, la pagination multi-pages, les états d'erreur UI et la politique de sauvegarde Android. Cette branche ne crée pas de nouvelle API Android et ne débute pas la Phase 3.

Le contrat précis pour la future connexion Android se trouve dans `BACKEND_INTEGRATION.md`. Android n’utilise pas encore cette API : aucun RemoteRepository, Retrofit, Ktor Client Android ou base URL n’est introduit en Phase 1.
