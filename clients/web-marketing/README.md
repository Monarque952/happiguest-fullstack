# HappiGuest — site public

Landing page publique de HappiGuest, servie sur `https://happinesskolwezi.com`.
Ce client ne possède aucune session métier et ne contacte pas l'API : ses appels
à l'action redirigent vers les portails V1 existants.

```powershell
npm ci
npm test
npm run typecheck
npm run lint
npm run build
```

## Déploiement

Le site est volontairement isolé du compose V1. Le fichier
[`deploy/compose.marketing.yml`](../../deploy/compose.marketing.yml) lance
l’image sur `127.0.0.1:3604`, et
[`deploy/nginx/happinesskolwezi.https.conf`](../../deploy/nginx/happinesskolwezi.https.conf)
publie `happinesskolwezi.com` après installation du certificat TLS.

Exemple de lancement sur l’hôte de production, depuis le répertoire de
déploiement :

```bash
export PRODUCTION_MARKETING_IMAGE=ghcr.io/<organisation>/happiguest-marketing:<version>
docker compose --env-file production.env -f compose.marketing.yml up -d
nginx -t && nginx -s reload
```

Le déploiement ne nécessite aucune variable applicative, aucun secret et aucun
accès à l’API HappiGuest.
