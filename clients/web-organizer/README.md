# HappiGuest — Organizer Web Client

Client Next.js destiné aux mariés et organisateurs. Il est séparé du back-office opérateur de `clients/web` et consomme l'API HappiGuest via son proxy serveur.

## Démarrage

```bash
npm install
cp .env.example .env.local
npm run dev
```

La variable `HAPPIGUEST_API_BASE_URL` pointe vers l'API. Aucun secret ne doit être commité.

## Principes

- Next.js, TypeScript, Tailwind CSS et shadcn/ui ;
- session dans des cookies HttpOnly ;
- contexte événement transmis avec `X-Event-ID` ;
- permissions décidées par le backend ;
- aucun accès direct à PostgreSQL ;
- aucun QR complet affiché par défaut ;
- états d'erreur et réessai explicites.

Ce client est en construction et n'est pas encore déployé en production.
