# HappiGuest Kotlin API client

Client Kotlin/JVM de référence basé sur Ktor Client et kotlinx.serialization. Il peut servir de socle à un futur client Android, mais cette bibliothèque ne modifie pas le module Android existant.

```bash
./gradlew test
```

Les mutations qui peuvent être rejouées exigent une `Idempotency-Key`. La même clé est conservée seulement pour le même payload ; une nouvelle intention doit recevoir une nouvelle clé. Le serveur reste l'autorité pour les permissions, les statuts et la capacité.
