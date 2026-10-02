# HappiGuest V1 — état de clôture fonctionnelle

Date : 2026-10-02

## Décision

La V1 fonctionnelle est qualifiée sur son périmètre produit : API, Android, Organizer Web et Guest Web/PWA sont intégrés, testés et déployés. La clôture de release est actée par l’artefact Android signé `1.1.0`, puis par la révision corrective `1.1.1` qui intègre le nettoyage d’état après invalidation de session.

## Preuves exécutées

| Surface | Vérification | Résultat |
|---|---|---|
| Backend | `backend\\gradlew.bat test ktlintCheck` | PASS |
| Android | `gradlew.bat test` | PASS |
| Android release | GitHub Actions `Android Release Validation` | PASS — APK signée `1.1.0`, Pixel 6 Pro installé et lancé |
| Android session invalidation | PR #47, CI Android | PASS — `main` intègre le correctif, CI verte |
| Organizer Web | tests Vitest | PASS — 12 fichiers / 28 tests |
| Organizer Web | typecheck, lint, build | PASS |
| Guest Web | tests Vitest | PASS |
| Guest Web | typecheck, lint, build | PASS |
| Production Guest Web | smoke test public | PASS |
| Production RSVP | resolve, lecture, accept, rejeu idempotent, lecture finale | PASS — HTTP 200 à chaque étape |
| Production PostgreSQL | état RSVP et nettoyage fixture | PASS — aucun résidu |
| Production Compose | API, Organizer, Guest Web, PostgreSQL | PASS — tous `healthy` |

## Release actuellement active

- Host public Guest Web : `https://invite.happinesskolwezi.com`
- Image Guest Web : `happiguest-guest-web@sha256:533e2ae89ce9b3d8783ea64be24af146f4687502e91a5d92794dbc08a382124b`
- Correctif healthcheck : `6147190 fix: make guest web healthcheck reliable`
- Branche de travail : `monarque/guest-web-foundation`, rebasée sur le dernier `origin/main`

## Clôture V1

1. La release Android signée `fullstack-v1.5.1-android-api-fix` a été publiée et testée sur le Pixel 6 Pro.
2. La correction de session Android a été fusionnée dans `main` par la PR #47 ; sa CI est verte.
3. Le parcours E2E Guest Web/RSVP a été exécuté avec une fixture temporaire isolée, puis nettoyé sans résidu.
4. La version Android corrective `1.1.1` est préparée pour la release finale V1.

Les sauvegardes externalisées, la restauration depuis Hostinger et la supervision d’exploitation restent explicitement hors de cet objectif, conformément à la décision opérateur.

## Hors périmètre V1

Le site vitrine `happinesskolwezi.com` et les clients administrateur/statistiques avancés ne font pas partie du périmètre Guest Web/PWA V1. Ils restent candidats V2 ou à un chantier marketing séparé.
