# HappiGuest

« HappiGuest est la propriété intellectuelle exclusive d'Ameno Kizele Mwine. Copyright © 2026 Ameno Kizele Mwine. Tous droits réservés. »

HappiGuest est le produit événementiel de l’écosystème Connect. Monarque Connect est le Core partagé de référence pour les capacités transversales appropriées; aucune intégration runtime n’est déclarée par cette mention. Les éléments tiers restent soumis à leurs licences. Les documents de propriété et accords sont centralisés dans le dépôt privé Ameno-IP-Vault.

HappiGuest est une **plateforme propriétaire de gestion d’invitations et de contrôle d’accès événementiel**. Elle réunit une application Android native pour les opérations terrain, un backend central Kotlin/Ktor + PostgreSQL, un portail Web d’administration et de contrôle d’accès, ainsi qu’un portail Web destiné aux organisateurs.

Le backend constitue l’unique source de vérité pour les utilisateurs, les rôles, les événements, les invitations, les tables, les admissions, les refus, l’audit et les statistiques.

```text
HappiGuest
├── app/                  Application Android native Jetpack Compose
├── backend/              API Kotlin/Ktor + PostgreSQL
├── clients/web/          Portail Web administration & contrôle d'accès
├── clients/web-organizer Portail Web organisateur
├── clients/web-guest     Portail public invité / PWA RSVP
├── clients/typescript/   Client API TypeScript de référence
└── clients/kotlin/       Client API Kotlin/JVM de référence
```

## État actuel

HappiGuest n’est plus un simple prototype Android : le dépôt contient aujourd’hui l’ensemble de la plateforme applicative et de son socle d’exploitation.

L’API et le portail Organizer ont été déployés sur une stack de production dédiée avec des images immuables, PostgreSQL séparé, contrôle de santé/readiness et bascule Nginx contrôlée. Le système est exploitable et le déploiement actuel est documenté comme **déployé avec risque opérationnel accepté**.

Certains contrôles d’exploitation restent volontairement ouverts avant de pouvoir déclarer une préparation opérationnelle totalement close, notamment :

- sauvegarde off-site automatisée et restauration depuis cette destination ;
- connexion réseau secondaire indépendante et test de bascule terrain ;
- monitoring complet dépendant de la présence d’une sauvegarde de production vérifiée ;
- drills opérationnels restants et inventaire final des opérateurs de production.

Le détail le plus récent de ces points est conservé dans [`docs/superpowers/reports/2026-09-30-organizer-production-promotion.md`](docs/superpowers/reports/2026-09-30-organizer-production-promotion.md).

Les anciennes mentions de « Phase 2 » ou « Phase 4 » restent utiles comme historique technique, mais ne décrivent plus à elles seules l’état actuel du produit.

## Capacités principales

### Invitations et QR

HappiGuest utilise des **QR codes existants**, fournis par l’organisateur et généralement déjà imprimés sur les invitations. Le système ne génère pas de QR dans son fonctionnement courant.

`qrValue` est :

- obligatoire à la création d’une invitation ;
- opaque ;
- unique ;
- immuable ;
- sensible à la casse ;
- jamais placé dans une URL ;
- jamais journalisé en clair.

La résolution sécurisée passe par `POST /api/v1/invitations/resolve`.

### Contrôle d’accès

Le système prend en charge :

- résolution d’une invitation par QR ;
- vérification du statut et de la capacité restante ;
- admission d’une ou plusieurs personnes ;
- prévention des dépassements de capacité ;
- refus d’accès avec motif ;
- blocage et déblocage d’invitations ;
- annulation définitive d’invitations ;
- reverse check-in avec conservation de l’historique ;
- historique des passages ;
- statistiques opérationnelles ;
- journal d’audit append-only.

Les écritures critiques sont idempotentes et les admissions concurrentes sont protégées transactionnellement côté PostgreSQL.

### Rôles et autorisations

Les rôles opérationnels principaux sont :

- **AGENT** — résolution QR, contrôle d’accès, admissions, refus et historique personnel ;
- **SUPERVISOR** — fonctions Agent + supervision globale, audit, block/unblock et reverse check-in ;
- **ADMIN** — administration complète des invitations, tables, utilisateurs et opérations événementielles autorisées.

Les permissions finales sont décidées côté backend. Le client ne peut jamais s’accorder un rôle supérieur en modifiant son payload ou son état local.

### Multi-organisation et multi-événement

Le backend possède une fondation multi-organisation/multi-événement basée notamment sur :

- `organizations` ;
- `events` ;
- `event_memberships` ;
- `X-Event-ID` pour le contexte événementiel lorsque nécessaire.

Les memberships sont vérifiées côté serveur. Une membership révoquée ou expirée ne peut plus fournir d’accès opérationnel.

## Application Android

L’application Android native utilise Jetpack Compose, CameraX et ML Kit. Elle est connectée au backend par les `RemoteRepository`; les FakeRepository restent réservés aux tests et au développement.

Fonctions actuellement intégrées :

- authentification distante ;
- sélection/contexte d’événement ;
- résolution QR ;
- check-in et refus ;
- historique ;
- tables ;
- statistiques ;
- audit selon rôle ;
- gestion des utilisateurs pour ADMIN ;
- reverse check-in ;
- protections de capacité et d’idempotence.

La CI Android exécute :

```bash
./gradlew clean test lintDebug assembleDebug
```

Le système **ne promet pas de mode d’admission offline global**. En cas de perte réseau, il ne faut pas enregistrer localement des admissions à rejouer plus tard comme si elles avaient déjà été validées par le serveur.

## Portail Web administration & contrôle d’accès

Le client officiel se trouve dans [`clients/web`](clients/web/).

Il utilise Next.js, TypeScript, TanStack Query et un proxy serveur same-origin. Les tokens d’authentification sont conservés dans des cookies `HttpOnly`; ils ne sont pas persistés dans `localStorage` ou `sessionStorage`.

Le portail couvre notamment :

- authentification et rotation de session ;
- tableau de bord opérationnel ;
- invitations ;
- tables ;
- utilisateurs ;
- contrôle d’accès ;
- check-ins et refus ;
- audit ;
- statistiques ;
- application des permissions par rôle.

Voir [`clients/web/README.md`](clients/web/README.md) pour le détail des écrans, endpoints utilisés et commandes de build.

## Portail Web organisateur

Le portail Organizer se trouve dans [`clients/web-organizer`](clients/web-organizer/).

Il est séparé du back-office opérateur et fournit aux organisateurs autorisés une interface pour gérer leur contexte événementiel sans accès direct à PostgreSQL.

Il couvre notamment :

- sélection des événements accessibles ;
- gestion des invitations ;
- gestion des tables ;
- gestion de l’équipe et des memberships ;
- création d’invitations avec QR existant fourni par l’organisateur ;
- révocation/suppression avec confirmation et motif ;
- sessions isolées du client Web principal.

Voir [`clients/web-organizer/README.md`](clients/web-organizer/README.md) pour les détails de configuration et de smoke-test.

## Backend

Le backend autonome se trouve dans [`backend`](backend/) et utilise notamment :

- Kotlin / JDK 21 ;
- Ktor ;
- PostgreSQL ;
- HikariCP ;
- Flyway ;
- JDBC transactionnel ;
- Argon2id ;
- JWT ;
- refresh tokens hashés et rotatifs ;
- idempotence persistée ;
- verrouillage PostgreSQL ;
- audit append-only ;
- Testcontainers ;
- Docker Compose ;
- OpenAPI.

Endpoints techniques :

- `GET /health`
- `GET /ready`
- `GET /openapi.yaml`

Les routes métier sont sous `/api/v1`.

Démarrage local du backend :

```bash
cd backend
./gradlew clean test
./gradlew build
docker compose up --build -d
curl http://localhost:8080/health
curl http://localhost:8080/ready
docker compose down
```

La configuration et les exigences de sécurité sont détaillées dans [`backend/README.md`](backend/README.md).

## Contrat API

La spécification machine-readable est :

[`backend/src/main/resources/openapi/happiguest.yaml`](backend/src/main/resources/openapi/happiguest.yaml)

Les clients doivent notamment gérer :

- `X-Request-ID` pour la corrélation ;
- `X-Event-ID` pour le contexte événementiel lorsque requis ;
- `Idempotency-Key` pour les mutations rejouables ;
- `X-Page`, `X-Page-Size` et `X-Has-Next` pour la pagination des listes compatibles Android.

Le contrat Android ↔ API actuellement appliqué est documenté dans [`BACKEND_INTEGRATION.md`](BACKEND_INTEGRATION.md).

## Sécurité et intégrité

Les principes structurants sont les suivants :

- mots de passe protégés avec Argon2id ;
- access tokens JWT courts ;
- refresh tokens aléatoires, hashés en base et renouvelés par rotation ;
- rôles et état des comptes vérifiés côté serveur ;
- cookies `HttpOnly`, `Secure` en production et `SameSite=Lax` pour les clients Web ;
- QR bruts exclus des URLs, logs et audits ;
- admissions transactionnelles avec `SELECT ... FOR UPDATE` ;
- idempotence des écritures critiques ;
- audit append-only ;
- PostgreSQL non exposé publiquement dans la topologie de production ;
- images de production figées par digest ;
- secrets exclus du dépôt ;
- sauvegardes et procédures de restauration documentées.

## Exploitation événementielle

Le runbook terrain est disponible dans [`DAY_OF_EVENT.md`](DAY_OF_EVENT.md).

Il couvre notamment :

- préparation T-24h et T-2h ;
- validation réseau principal/secondaire ;
- comptes opérateurs ;
- santé API/PostgreSQL ;
- sauvegardes et checksums ;
- préparation des appareils Android ;
- procédures pendant l’événement ;
- fermeture et sauvegarde finale.

## CI et qualité

Le dépôt dispose notamment de workflows pour :

- Android CI ;
- Backend CI ;
- API Contract CI ;
- License Policy CI.

La politique de licence npm classe automatiquement les dépendances bloquées et celles qui exigent une revue manuelle.

## Documentation de référence

- [`BACKEND_INTEGRATION.md`](BACKEND_INTEGRATION.md) — contrat Android ↔ API ;
- [`backend/README.md`](backend/README.md) — backend et exploitation locale ;
- [`clients/web/README.md`](clients/web/README.md) — portail administration/contrôle ;
- [`clients/web-organizer/README.md`](clients/web-organizer/README.md) — portail organisateur ;
- [`DAY_OF_EVENT.md`](DAY_OF_EVENT.md) — runbook terrain ;
- [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) — composants tiers et obligations connues ;
- [`docs/legal/OPEN_SOURCE_POLICY.md`](docs/legal/OPEN_SOURCE_POLICY.md) — politique de dépendances open source ;
- [`docs/superpowers/reports/2026-09-30-organizer-production-promotion.md`](docs/superpowers/reports/2026-09-30-organizer-production-promotion.md) — état récent du déploiement production.

## Licence et propriété intellectuelle

Le code original HappiGuest des versions propriétaires est un **logiciel propriétaire** régi par [`LICENSE`](LICENSE).

Le code source, la logique métier, l’application Android, le backend, les clients Web et les autres matériaux originaux HappiGuest ne sont pas publiés sous une licence open source par défaut.

Les droits sur le code original HappiGuest restent détenus par **KIZELE MWINE Ameno**.

HappiGuest est un produit spécialisé dans l’événementiel au sein de l’écosystème Connect. Monarque Connect est le Core partagé de référence pour les capacités transversales appropriées; aucune intégration runtime avec le Core n’est déclarée ici sans preuve. Les notices, contrats d’exploitation et éléments de provenance sont centralisés dans le dépôt privé Ameno-IP-Vault. Les droits historiques valablement accordés aux anciennes distributions restent inchangés.

Les dépendances et composants tiers conservent leurs propres licences et ne sont pas relicenciés par la licence propriétaire HappiGuest. Les obligations connues sont documentées dans [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) et [`docs/legal/OPEN_SOURCE_POLICY.md`](docs/legal/OPEN_SOURCE_POLICY.md).

Les éventuelles copies historiques validement distribuées sous une licence antérieure restent soumises à la licence qui accompagnait ces copies ; la transition propriétaire ne prétend pas révoquer rétroactivement des droits déjà accordés.

La marque, le logo et l’identité HappiGuest restent réservés.
