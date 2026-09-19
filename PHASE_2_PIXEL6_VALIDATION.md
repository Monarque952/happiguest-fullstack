# HappiGuest — Phase 2 Pixel 6 validation

Date de référence : 2026-09-19
Commit Android/backend intégré : `f6e85ce` (`main`, tag `fullstack-v1-integrated-final`)
Backend local : Docker Compose, Ktor + PostgreSQL, `http://127.0.0.1:8080`
Configuration Android debug : `adb reverse tcp:8080 tcp:8080`

## Device

Validation physique observée pendant la Phase 2 :

- modèle : Google Pixel 6 (`Pixel_6`) ;
- Android : 17 ;
- serial : `1828…0JQ` (partiellement masqué) ;
- package : `com.happiguest.app`.

Le Pixel a été observé et utilisé le 18/09. Il a de nouveau été détecté le 19/09 (`adb devices -l`) et le test instrumenté a été relancé avec succès, mais l’écran était ensuite verrouillé par un schéma Android, empêchant la reprise automatisée des parcours UI. Les résultats ci-dessous distinguent les scénarios réellement observés sur l’appareil des scénarios couverts uniquement par l’API ou les tests automatisés.

## Scénarios PASS

### Validation locale et instrumentée

- `./gradlew clean test lintDebug assembleDebug` — PASS le 19/09 avec SDK Android local explicite ;
- `./gradlew connectedDebugAndroidTest` sur Pixel 6 — PASS le 19/09, 1 test exécuté sur `Pixel 6 - 17` ;
- backend `backend/gradlew clean test build` — PASS le 19/09 ;
- Android CI main `35433041520` sur `b23f81a` — SUCCESS ;
- Backend CI main `35433041573` sur `b23f81a` — SUCCESS ;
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
- restauration de session après `force-stop`/relance — PASS, Dashboard ADMIN restauré sans repasser par Login ;
- ouverture du scanner CameraX avec permissions caméra — PASS ;
- décodage réel d’un QR par ML Kit depuis la caméra du Pixel — PASS ;
- check-in distant via le flux caméra, `0/2 → 1/2`, écran `ENTRÉE VALIDÉE !` — PASS ;
- second check-in partiel via le même flux caméra, `0/2 → 1/2`, invitation `Pixel Camera Invitation` — PASS ;
- logout depuis l’écran profil — PASS ;
- après logout, l’écran Dashboard n’est plus accessible par le bouton Retour — PASS ;
- aucune occurrence sensible détectée dans les lignes logcat de `com.happiguest` — PASS.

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
- historique check-in enrichi (`invitationName`, `agentName`, `tableName`) sans cascade Android — PASS, test HTTP PostgreSQL ;
- Docker image backend sur le commit final — PASS via Backend CI.

## Scénarios non requalifiés physiquement

`NON_REQUALIFIÉ` signifie que le scénario n’a pas été entièrement parcouru dans l’UI du Pixel pendant cette session. Ce statut ne signifie pas que le backend ou le code a échoué.

- second passage jusqu’à `2/2` entièrement via scanner Pixel — NON_REQUALIFIÉ ;
- USED / AlreadyUsed observé dans l’UI Pixel — NON_REQUALIFIÉ ;
- block/unblock et cancel observés dans l’UI Pixel — NON_REQUALIFIÉ ;
- reverse depuis l’historique UI Pixel — NON_REQUALIFIÉ ;
- refus depuis l’UI Pixel — NON_REQUALIFIÉ ;
- panne backend et retry depuis l’UI Pixel — NON_REQUALIFIÉ ;
- expiration réelle de l’access token depuis l’UI Pixel — NON_REQUALIFIÉ ;
- rotation/lifecycle sur les écrans critiques — NON_REQUALIFIÉ.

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

La validation physique couvre désormais le démarrage, l’authentification distante, la restauration de session, le scanner, un check-in partiel et le logout. Les workflows d’administration et les scénarios réseau listés comme `NON_REQUALIFIÉ` restent à rejouer visuellement si une qualification physique exhaustive est exigée ; ils sont couverts par les tests backend/API et ne constituent pas une preuve de parcours UI Pixel. La dernière limitation est le verrouillage de l’appareil par schéma Android pendant la reprise automatisée.
