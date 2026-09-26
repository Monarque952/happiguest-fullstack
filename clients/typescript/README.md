# HappiGuest TypeScript API client

Client de référence minimal pour les applications web et Node.js. Il ne cache pas les règles serveur : les permissions, le statut, la capacité et l'idempotence restent décidés par l'API.

```bash
npm install
npm test
```

Les mutations `checkIn` et `recordRefusal` exigent une `Idempotency-Key` explicite. Réutiliser la même clé uniquement pour le même payload et la même intention ; générer une nouvelle clé dès que le payload change. Le client ne relance aucune mutation automatiquement.
