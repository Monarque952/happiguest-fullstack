# Guest Web / PWA — déploiement production

Date : 2026-10-02

> Rapport initial de déploiement. L’image Guest Web a ensuite été reconstruite avec le correctif healthcheck du commit `6147190`; l’état courant et la qualification E2E sont documentés dans `2026-10-02-v1-closure-status.md`.

## Release activée

La release `e990100` a été construite sur le serveur, vérifiée, puis activée dans la stack `happiguest-production` avec des images locales référencées par digest :

- API : `sha256:b5cd1143167138a2174c9d7deeb2de8f6f7db85acbd4a3d35b36ce84bda0371a`
- Organizer : `sha256:90df5c03d90157736e927d1ee9aae8a381fff2361fefbe164cf0e2138484f613`
- Guest Web : `sha256:9e788f19203a0f64ef8f94baf97179e46728c454576170c958d6a702a57f70b7`

La migration Flyway V9 a été appliquée avec succès. Le volume PostgreSQL existant `happiguest-production_happiguest_production_postgres` a été conservé ; aucun volume de données applicatif n’a été remplacé.

## Contrôles production

| Contrôle | Résultat |
|---|---|
| `https://invite.happinesskolwezi.com/` | HTTP 200 |
| Manifest PWA | HTTP 200 |
| Service worker | HTTP 200 |
| `https://guest.happinesskolwezi.com/organizer/login` | HTTP 200 |
| API `/health` et `/ready` | HTTP 200 |
| Résolution d’un jeton invalide via le proxy invité | HTTP 404 structuré `INVITATION_LINK_NOT_FOUND` |
| Route API non publique via le proxy invité | HTTP 404 |
| Nginx `-t` et reload | PASS |
| TLS `invite.happinesskolwezi.com` | Valide jusqu’au 2026-12-31 |
| Services Compose | API, Organizer, Guest Web et PostgreSQL running |

Le smoke-test automatisé `clients/web-guest/scripts/production-smoke.mjs` passe sur l’URL publique. Le scénario RSVP positif de bout en bout doit encore être exécuté avec un lien invité jetable créé depuis Organizer ; ce jeton ne doit pas être placé dans Git ou les logs.
