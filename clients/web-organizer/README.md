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
- frontières `/403`, `404` et erreur globale récupérables, avec navigation de retour vers les événements.
- sélection des événements regroupée par organisation lorsque plusieurs memberships sont disponibles ;
- les invitations basculent en cartes d'action sur mobile afin de rester lisibles sans défilement horizontal.
- confirmations de révocation/suppression et saisie des motifs intégrées au portail, avec support clavier et validation locale ;
- gestion d'équipe, création/révocation de memberships et création/suppression de tables via les routes événementielles autorisées ;
- création d'invitation avec QR existant fourni par l'organisateur, jamais généré par le client.

En production, ce client est prévu sous le chemin `https://guest.happinesskolwezi.com/organizer` afin de ne pas remplacer le back-office opérateur. Le `basePath` et les cookies `hgo_*` isolent ses routes et sa session du client principal.

## Smoke-test préproduction

Le smoke-test ne persiste aucun secret et ne journalise pas les réponses métier. Il vérifie d'abord le routage public et les frontières de session anonymes :

```bash
ORGANIZER_BASE_URL=https://guest.happinesskolwezi.com npm run smoke
```

Pour exécuter les contrôles authentifiés, fournir les variables uniquement dans l'environnement du terminal ou du job de qualification :

```bash
ORGANIZER_BASE_URL=https://guest.happinesskolwezi.com \
ORGANIZER_SMOKE_USERNAME='...' \
ORGANIZER_SMOKE_PASSWORD='...' \
ORGANIZER_SMOKE_EVENT_ID='...' \
npm run smoke
```

Le compte et l'événement doivent être approuvés pour la préproduction. `ORGANIZER_SMOKE_EVENT_ID` active les lectures événementielles des invitations, tables et memberships. Pour une fixture jetable, `ORGANIZER_SMOKE_TABLE_MUTATION=true` ajoute une création puis suppression de table réversible, et `ORGANIZER_SMOKE_INVITATION_MUTATION=true` ajoute création, modification et annulation d'une invitation avec un QR synthétique généré en mémoire. Les valeurs de test ne doivent jamais provenir d'un événement réel.
