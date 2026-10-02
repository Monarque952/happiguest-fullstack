# HappiGuest V1 — état de clôture fonctionnelle

Date : 2026-10-02

## Décision

La V1 fonctionnelle est qualifiée sur son périmètre produit : API, Android existant, Organizer Web et Guest Web/PWA sont intégrés, testés et déployés. La clôture officielle de release reste conditionnée par la production d’un artefact Android release signé, l’intégration de cette branche dans `main` et la validation CI correspondante.

## Preuves exécutées

| Surface | Vérification | Résultat |
|---|---|---|
| Backend | `backend\\gradlew.bat test ktlintCheck` | PASS |
| Android | `gradlew.bat test` | PASS |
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

## Points encore ouverts

1. Le build Android release signé ne peut pas être produit dans ce workspace : `my-upload-key.jks`, `STORE_PASSWORD` et `KEY_PASSWORD` ne sont pas présents. Le workflow GitHub Actions est prêt à utiliser les secrets `HAPPIGUEST_RELEASE_KEYSTORE_B64`, `HAPPIGUEST_RELEASE_STORE_PASSWORD` et `HAPPIGUEST_RELEASE_KEY_PASSWORD`.
2. Le parcours E2E production exécuté utilise une fixture temporaire isolée en base. Un test manuel reste recommandé avec un événement actif et un lien généré par Organizer.
3. La branche doit être fusionnée dans `main`, puis la CI doit être verte avant création du tag V1.
4. Les sauvegardes externalisées, la restauration et la supervision restent un chantier d’exploitation séparé, explicitement différé vers Hostinger.

## Hors périmètre V1

Le site vitrine `happinesskolwezi.com` et les clients administrateur/statistiques avancés ne font pas partie du périmètre Guest Web/PWA V1. Ils restent candidats V2 ou à un chantier marketing séparé.
