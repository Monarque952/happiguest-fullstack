# HappiGuest

HappiGuest est une application Android native de gestion et de contrôle d’invitations par QR code pour un événement, accompagnée de son backend Kotlin/Ktor.

```text
HappiGuest
├── app/       Android Compose connecté à l'API (Phase 2 terminée)
├── backend/   API Kotlin/Ktor + PostgreSQL
└── clients/web/ Portail Web d'administration et de contrôle d'accès
```

HappiGuest utilise des QR codes existants, déjà imprimés sur les invitations. Il ne génère jamais de QR. `qrValue` est opaque, unique, immuable et sensible à la casse.

## Frontend Android

Le frontend conserve Compose, CameraX, ML Kit, AppContainer, AppViewModelFactory, les rôles AGENT/SUPERVISOR/ADMIN, la préparation ADMIN-only, le contrôle, le reverse check-in et les invariants de capacité. Les `RemoteRepository` Android sont actifs pour l'authentification, les invitations, les tables, les check-ins, l'audit et les statistiques ; les FakeRepository restent uniquement des implémentations de test/développement. La baseline frontend figée est `frontend-v1-baseline`.

La CI Android se trouve dans `.github/workflows/android-ci.yml` et exécute `clean test lintDebug assembleDebug` avec JDK 21.

## Backend API-first multi-événement

Le backend est autonome dans `backend/` et utilise Kotlin/JDK 21, Ktor, PostgreSQL, HikariCP, Flyway, JDBC transactionnel, Argon2id, JWT, refresh tokens hashés/rotatifs, audit append-only, idempotence, verrouillage PostgreSQL, Testcontainers, Docker Compose et OpenAPI. La fondation multi-organisation/multi-événement et les memberships événementielles sont additives et n'exigent pas de reconstruire l'application Android.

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

## Consommer l'API

Le contrat machine-readable est [OpenAPI](backend/src/main/resources/openapi/happiguest.yaml). Des clients de référence sont fournis sans dépendance métier Android :

- `clients/typescript` pour les applications web/Node (`npm ci && npm test`) ;
- `clients/kotlin` pour les applications JVM (`gradle test`) ;
- `backend/bruno/happiguest` pour les vérifications manuelles sans secret versionné.

Les clients doivent propager `X-Request-ID`, `X-Event-ID` lorsque le contexte événementiel est requis et `Idempotency-Key` pour les mutations rejouables. Les réponses de liste restent des tableaux compatibles Android et exposent leur pagination via `X-Page`, `X-Page-Size` et `X-Has-Next`.

Le premier client Web officiel se trouve dans `clients/web/`. Il utilise Next.js, TypeScript, TanStack Query et le contrat OpenAPI du backend :

```powershell
cd clients/web
npm ci
npm run typecheck
npm run lint
npm test
npm run build
```

En développement, renseignez `HAPPIGUEST_BACKEND_URL` dans `.env.local` et laissez `NEXT_PUBLIC_API_BASE_URL` vide afin d'utiliser le proxy same-origin Next.js. Le client Web ne doit jamais recevoir de secret backend ni de fichier `.env.local` versionné.

La branche de développement actuelle ajoute la fondation API-first multi-événement. `main` reste la version stable/production ; cette évolution doit être relue et validée par les CI avant intégration.

## Licence

Le code original de HappiGuest est distribué sous licence **GNU Affero General Public License v3.0 ou ultérieure**. Le texte complet se trouve dans [`LICENSE`](LICENSE), avec les informations complémentaires dans [`NOTICE`](NOTICE).

La licence couvre le code original Android et backend de ce dépôt. Les dépendances tierces conservent leurs propres licences et notices. La marque et le logo HappiGuest ne sont pas concédés par la licence logicielle.

Le code source correspondant à la version déployée est disponible dans ce dépôt. Toute version modifiée du backend qui reste accessible à des utilisateurs via le réseau doit leur proposer l'accès au code source correspondant, conformément à l'article 13 de l'AGPL v3.

## Phase 4 readiness status

La branche Phase 4 durcit les privilèges PostgreSQL, sépare Flyway du compte runtime, fait tourner les secrets de préproduction, sécurise les scripts de sauvegarde et consigne les preuves dans `PHASE_4_REPORT.md`. L'administration des utilisateurs est disponible depuis le profil ADMIN via l'écran `Utilisateurs` : création, rôles, activation/désactivation et réinitialisation de mot de passe. Elle ne constitue pas une déclaration production-ready : les données réelles, les identités opérateurs, la caméra physique, le réseau secondaire et la destination offsite automatisée restent à confirmer.

Le contrat Android/API effectivement utilisé se trouve dans `BACKEND_INTEGRATION.md`. La Phase 2 est terminée : Android utilise déjà les `RemoteRepository`, un client Ktor Android et sa configuration réseau de debug. Aucune nouvelle phase fonctionnelle n'est incluse ici.
