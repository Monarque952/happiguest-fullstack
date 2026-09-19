# HappiGuest — Android/backend integration notes

## Runtime wiring

`AppContainer` fournit les implémentations distantes derrière les interfaces de repository :

- `RemoteAuthRepository` ;
- `RemoteInvitationRepository` ;
- `RemoteCheckInRepository` ;
- `RemoteTableRepository` ;
- `RemoteAuditRepository` en lecture ;
- `RemoteStatisticsRepository`.

Les ViewModels ne dépendent pas du client HTTP ni des DTO réseau. Les FakeRepository restent disponibles pour les tests et fixtures, mais ne sont pas fournis par le runtime normal.

## Local debug

1. Démarrer le backend avec `docker compose -f backend/docker-compose.yml up --build -d`.
2. Vérifier `/health` et `/ready`.
3. Vérifier le Pixel avec `adb devices -l`.
4. Configurer `adb -s <SERIAL> reverse tcp:8080 tcp:8080`.
5. Construire l’APK debug.

L’URL debug par défaut est `http://127.0.0.1:8080/`. Elle est configurable par `HAPPIGUEST_API_BASE_URL`. Le cleartext n’est autorisé que dans le build debug ; une release doit utiliser HTTPS.

## Session

Le login utilise `username` et `password`. La session est chiffrée avec Android Keystore. Une restauration appelle `/api/v1/auth/me`; un `401` définitif, un compte désactivé ou un refresh révoqué vide la session. Une erreur réseau transitoire conserve une session dégradée sans autoriser de mutation hors ligne.

Le client renouvelle automatiquement un access token expiré une seule fois et réessaie la requête originale. Un `Mutex` évite les refresh concurrents inutiles.

## Mutations et idempotence

Les check-ins et refus génèrent une clé UUID par intention utilisateur. Un retry technique réutilise exactement la même `Idempotency-Key`. Les POST non idempotents ne sont pas rejoués aveuglément.

Les repositories distants parcourent les pages API jusqu'à la dernière page au lieu de supposer une limite fixe de 100 éléments. Après une mutation, ils invalident uniquement l'élément ou la collection concernée.

## Historique distant

`GET /api/v1/check-ins` renvoie un read model enrichi avec `invitationName`, `agentName` et `tableName` lorsque disponibles. `RemoteCheckInRepository` mappe directement ces champs ; il ne lance pas de requêtes supplémentaires par ligne.

## QR et autorité serveur

Le QR est opaque, sensible à la casse et n’est jamais généré par Android. Un AGENT peut résoudre un QR mais ne reçoit pas le credential complet. Les rôles, statuts, capacités et résultats de check-in viennent du backend.

Les actions block/unblock/cancel transmettent le motif exact saisi par l'utilisateur et le backend l'attache à l'audit. La suppression physique d'une invitation n'est pas proposée par le contrat ; l'annulation est l'état terminal prévu.

Les données de session ne sont pas incluses dans les sauvegardes Android (`allowBackup=false` et exclusions explicites des fichiers de session).

## Validation

Les commandes de validation Android sont :

```text
./gradlew clean test
./gradlew lintDebug
./gradlew assembleDebug
./gradlew connectedDebugAndroidTest
```

Le rapport physique associé est [PHASE_2_PIXEL6_VALIDATION.md](PHASE_2_PIXEL6_VALIDATION.md).
