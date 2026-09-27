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
- gestion d'équipe, création/révocation de memberships et création/suppression de tables via les routes événementielles autorisées ;
- création d'invitation avec QR existant fourni par l'organisateur, jamais généré par le client.

En production, ce client est prévu sous le chemin `https://guest.happinesskolwezi.com/organizer` afin de ne pas remplacer le back-office opérateur. Le `basePath` et les cookies `hgo_*` isolent ses routes et sa session du client principal.
