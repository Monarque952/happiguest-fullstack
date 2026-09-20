# HappiGuest — Validation Android/API — Pixel 6 Pro

Date de référence : 2026-09-20
Commit final vérifié : `6a41429f3381e738610b359a9ccb80953291358a` (`main`, documentation finale Pixel). L'APK installée a été produite par Android CI run `35525547409` sur le code applicatif `b0cc85471485f118e820f6bdb9db1dc988f4fd26` ; SHA-256 vérifié : `D3CDC917729A50D5F8EDBA905B0D6D6297427F0DBBC00BD4CEF294BF6A4864B4`.
Backend local : Docker Compose, Ktor + PostgreSQL, `http://127.0.0.1:8080`
Configuration Android debug : `adb reverse tcp:8080 tcp:8080`

## Device

Validation physique observée pendant cette reprise :

- modèle : Google Pixel 6 Pro (`Pixel_6_Pro`) ;
- Android : 17 ;
- serial : `1B171FDEE00BJC` (partiellement masqué) ;
- package : `com.happiguest.app`.

Le Pixel a été observé et utilisé le 20/09 (`adb devices -l`). Les résultats ci-dessous distinguent les scénarios réellement observés sur l’appareil des scénarios couverts uniquement par l’API ou les tests automatisés.

## Scénarios réellement vérifiés pendant cette passe

- Pixel 6 Pro détecté : PASS (`1B171FDEE00BJC`, Android 17) ;
- installation de `com.happiguest.app` : PASS ;
- démarrage et affichage Login sans crash : PASS ;
- connexion ADMIN contre PostgreSQL/Ktor local via `adb reverse tcp:8080 tcp:8080` : PASS sur l'APK local installé ;
- backend local Docker Compose : PASS (`/ready` 200, conteneurs API et PostgreSQL healthy) ;
- chargement distant des invitations, tables et audit avec reprise UI : PASS ;
- création d’invitation avec table distante et capacité COUPLE configurable à 3 : PASS ;
- changement de mot de passe obligatoire puis volontaire depuis Profil : PASS ;
- recherche manuelle QR exact et refus d’une invitation USED : PASS ;
- recherche manuelle d’une invitation ACTIVE, check-in distant 0/2 → 1/2 et vérification PostgreSQL : PASS ;
- replay API avec même Idempotency-Key et payload identique : PASS ; payload différent avec même clé : 409 `IDEMPOTENCY_CONFLICT` ;
- `force-stop` puis relance : session ADMIN restaurée sur le Dashboard avec données distantes : PASS ;
- pagination >100 : PASS ; 101 invitations de test ont été réparties en 100 + 9 côté API et 109 invitations ont été affichées dans l’application, puis les données de test ont été supprimées ;
- ouverture CameraX avec permission accordée : PASS ; le Pixel a décodé le QR réel `FINAL-PIXEL-20260919`, l’a résolu via Ktor/PostgreSQL et a affiché `Final Pixel E2E` / `INVITATION DÉJÀ UTILISÉE` : PASS ;

## Scénarios PASS hérités

Les scénarios ci-dessous sont des validations antérieures conservées comme historique ; ils ne constituent pas une nouvelle qualification physique du commit `c943159`.

### Validation locale et instrumentée

- `./gradlew clean test lintDebug assembleDebug` — PASS le 19/09 avec SDK Android local explicite ;
- `./gradlew connectedDebugAndroidTest` sur Pixel 6 — PASS le 19/09, 1 test exécuté sur `Pixel 6 - 17` ;
- backend `backend/gradlew clean test build` — PASS le 19/09 ;
- Android CI main `35442654270` sur `fa6f164` — SUCCESS ;
- Backend CI main `35442731838` sur `fa6f164` — SUCCESS ;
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
- recherche manuelle exacte par QR via le backend réel — PASS ; le QR a retrouvé l’invitation sans être renvoyé à l’AGENT ;
- check-in AGENT manuel distant `0/2 → 1/2` avec confirmation UI — PASS ;
- second check-in AGENT manuel distant `1/2 → 2/2`, vérifié en PostgreSQL avec deux check-ins distincts — PASS ;
- nouvelle tentative sur l’invitation consommée retournant `409 Conflict` côté API — PASS ;
- build Docker reconstruit après le correctif de recherche QR, puis `/ready` — PASS.
- refresh concurrent Android : deux requêtes 401 partagent un seul refresh et réessaient avec la session tournée — PASS, test `RemoteHttpClientTest` ;
- `connectedDebugAndroidTest` sur le Pixel 6 après ce durcissement — PASS, 1 test exécuté.
- blocage ADMIN depuis le détail invitation — PASS, confirmation UI puis action distante réussie ;
- déblocage SUPERVISOR — PASS, confirmation UI puis statut recalculé `ACTIVE` ;
- action d’annulation absente du détail SUPERVISOR — PASS, cohérente avec ADMIN-only ;
- reverse check-in SUPERVISOR depuis l’historique — PASS, raison obligatoire, trace marquée `Annulé / Reversé` et check-in original conservé ;
- annulation ADMIN depuis le détail invitation — PASS, raison obligatoire et statut UI `Annulée` ;
- permission caméra Android demandée puis accordée sur le Pixel — PASS ;
- QR inconnu en mode AGENT — PASS, écran `QR CODE INCONNU` puis enregistrement de la tentative invalide ;
- vérification backend de ce refus — PASS, `POST /api/v1/access-refusals` retourne `200 OK` ;
- panne API simulée en mode recherche manuelle — PASS, message `Impossible de joindre le serveur HappiGuest`, aucun succès fictif ;
- redémarrage API puis nouvelle interaction de recherche — PASS, service `/ready` revenu à `ready`.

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

## Scénarios non requalifiés physiquement sur le HEAD final

`NON_REQUALIFIÉ` signifie que le scénario n’a pas été entièrement parcouru dans l’UI du Pixel pendant cette session. Ce statut ne signifie pas que le backend ou le code a échoué.

- second passage jusqu’à `2/2` entièrement via scanner Pixel — NON_REQUALIFIÉ ; le passage `2/2` a été réalisé via la recherche manuelle ;
- libellé USED rafraîchi après retour dans l’UI Pixel — NON_REQUALIFIÉ ; l’état `2/2` et le refus `409` sont prouvés côté backend ;
- panne backend suivie d’un retry sur chaque écran de données — PARTIELLEMENT REQUALIFIÉ ; recherche manuelle prouvée, tous les écrans non rejoués ;

La rotation d’écran pendant la confirmation a été requalifiée PASS sur le Pixel : l’entrée a été confirmée après rotation, puis vérifiée côté API avec `admittedCount=1`, `remainingCount=0` et `USED`.

L’expiration réelle de l’access token a été requalifiée PASS : après expiration sur le Pixel, l’API a retourné `401`, le client a appelé `/api/v1/auth/refresh` avec succès, puis a rejoué `GET /api/v1/invitations` en `200`. L’écran a affiché l’erreur transitoire avant la reprise, puis le bouton `Réessayer` a confirmé le retour des données.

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

La validation physique couvre désormais le frontend connecté sur le Pixel 6 Pro pour le démarrage, l’authentification, les données distantes, la modification de mot de passe, les tables, la capacité COUPLE, la recherche QR manuelle, le décodage caméra d’un QR réel et un check-in réel. Restent à rejouer physiquement : l’expiration réelle du token et la rotation exacte pendant l’écran de confirmation.
