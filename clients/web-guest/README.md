# HappiGuest Guest Web / PWA

Public invitation surface for `https://invite.happinesskolwezi.com`.

The invitation token is kept in memory only after the initial link is opened. The service worker caches only the static shell and never caches API responses or RSVP mutations. RSVP writes are online-only and use an `Idempotency-Key`.

Local commands:

```text
npm ci
npm test
npm run typecheck
npm run lint
npm run build
```

Smoke-test d’une instance publiée :

```text
GUEST_BASE_URL=https://invite.happinesskolwezi.com node scripts/production-smoke.mjs
```

Le déploiement doit fournir `HAPPIGUEST_API_BASE_URL` au serveur Next.js, `GUEST_WEB_ORIGIN` à l’API, un certificat TLS dédié et une règle Nginx séparée. Le jeton d’invitation est volontairement absent du smoke-test : il ne doit jamais être inventé ou consigné dans les logs.
