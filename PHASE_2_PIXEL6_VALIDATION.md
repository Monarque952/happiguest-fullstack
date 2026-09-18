# HappiGuest — Phase 2 Pixel 6 validation

Date de référence : 2026-09-18
Commit Android/backend intégré : `54f5ca5` (`fullstack-v1-integrated`)
Backend local : Docker Compose, Ktor + PostgreSQL, `http://127.0.0.1:8080`
Configuration Android debug : `adb reverse tcp:8080 tcp:8080`

## Device

Validation physique observée pendant la Phase 2 :

- modèle : Google Pixel 6 (`Pixel_6`) ;
- Android : 17 ;
- serial : `1828…0JQ` (partiellement masqué) ;
- package : `com.happiguest.app`.

Lors de la dernière reprise de validation, `adb devices -l` ne listait plus le Pixel. Les scénarios marqués `BLOCKED` n’ont donc pas été requalifiés artificiellement.

## Scénarios PASS

### Validation locale et instrumentée

- `./gradlew clean test lintDebug assembleDebug` — PASS ;
- `./gradlew connectedDebugAndroidTest` sur Pixel 6 — PASS, 1 test ;
- backend `backend/gradlew clean test build` — PASS ;
- Docker image et endpoints `/health` + `/ready` — PASS.

### Android réel

- installation de l’APK debug — PASS ;
- démarrage de `com.happiguest.app` — PASS ;
- login ADMIN avec le backend réel — PASS ;
- affichage Dashboard — PASS ;
- recherche manuelle distante — PASS ;
- sélection d’une invitation sans QR exposé au flux AGENT — PASS ;
- confirmation d’un check-in distant — PASS ;
- résultat UI `ENTRÉE VALIDÉE !` — PASS ;
- vérification backend : `admittedCount=1`, `remainingCount=0`, `status=USED` — PASS ;
- correction Android Keystore AES/GCM testée sur le device — PASS.

### API PostgreSQL réelle exécutée pendant la reprise

- login ADMIN — PASS ;
- refresh avec rotation du refresh token — PASS ;
- création utilisateur SUPERVISOR et AGENT — PASS ;
- création invitation — PASS ;
- résolution QR AGENT sans `qrValue` complet — PASS ;
- check-in AGENT — PASS ;
- replay idempotent du check-in avec la même clé — PASS ;
- historique AGENT — PASS ;
- block SUPERVISOR — PASS ;
- unblock avec recalcul `PARTIALLY_USED` — PASS ;
- reverse SUPERVISOR — PASS ;
- cancel ADMIN — PASS ;
- cancel SUPERVISOR refusé — PASS ;
- access refusal idempotent — PASS ;
- dashboard AGENT — PASS ;
- logout — PASS.

## Scénarios non requalifiés

`BLOCKED` signifie que le scénario exigeait le Pixel physique et que celui-ci n’était plus visible lors de la reprise. Ce statut ne signifie pas que le scénario a échoué.

- scan caméra physique ML Kit avec QR présenté sur support externe — BLOCKED ;
- check-in partiel `0/2 → 1/2 → 2/2` entièrement via scanner Pixel — BLOCKED ;
- USED / AlreadyUsed via scanner Pixel — BLOCKED ;
- block/unblock et cancel observés dans l’UI Pixel — BLOCKED ;
- reverse depuis l’historique UI Pixel — BLOCKED ;
- refus depuis l’UI Pixel — BLOCKED ;
- panne backend et retry depuis l’UI Pixel — BLOCKED ;
- expiration réelle de l’access token depuis l’UI Pixel — BLOCKED ;
- process death/restauration de session sur Pixel — BLOCKED ;
- rotation/lifecycle sur les écrans critiques — BLOCKED ;
- scan logcat final réalisé pendant cette reprise — BLOCKED.

Les invariants correspondants sont toutefois couverts par les tests backend, les tests Android, le test instrumenté de démarrage et les vérifications API réelles listées ci-dessus. Ils doivent être rejoués sur le Pixel reconnecté avant une nouvelle qualification physique complète.

## Sécurité observée

- aucun token n’a été ajouté au dépôt ;
- le stockage de session utilise Android Keystore ;
- les réponses AGENT ne contiennent pas le QR complet ;
- le backend reste l’autorité pour rôle, capacité, statut et check-in ;
- le QR de test n’est pas écrit dans les logs applicatifs backend ;
- le cleartext est limité au build debug ;
- aucune URL de production n’est hardcodée.

## Limitation actuelle

Le Pixel 6 doit être reconnecté et réapparaître dans `adb devices -l` pour clôturer les scénarios physiques marqués `BLOCKED`. Aucun résultat physique supplémentaire n’est affirmé tant que cette condition n’est pas satisfaite.
