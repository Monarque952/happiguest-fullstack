# HappiGuest preproduction deployment

This runbook deploys the Kotlin/Ktor API and a dedicated PostgreSQL instance to `/srv/happiguest`. It does not replace the existing `/opt/happiguest/staging` or `/opt/happiguest/production` stacks.

## Production promotion bundle

The production promotion contract is defined separately in `deploy/compose.production.yml` and `deploy/production.env.example`. It is intentionally not a command to run against the preproduction stack: it uses a distinct PostgreSQL volume, immutable image references and candidate loopback ports (`PRODUCTION_API_PORT`, `PRODUCTION_ORGANIZER_PORT` and `PRODUCTION_GUEST_WEB_PORT`) so the release can be health-checked before the Nginx cutover. The actual production env file must be created outside Git with mode `0600`; see the production promotion design and plan under `docs/superpowers/` before provisioning it.

## Guest Web / PWA

The public invitation client is a separate service at `https://invite.happinesskolwezi.com`. It has no shared authentication cookies with Organizer and proxies only the public RSVP API through its own Next.js server route. Configure `PRODUCTION_GUEST_WEB_IMAGE`, `PRODUCTION_GUEST_WEB_PORT` and `GUEST_WEB_ORIGIN` in the root-owned production environment file. Install `deploy/nginx/happiguest-invite.https.conf` in the reverse proxy, provision the dedicated TLS certificate, then run `nginx -t` before reloading.

## HappiGuest onboarding SMTP

The production API requires the onboarding SMTP variables in its root-owned `0600` environment file. For Hostinger, the repository defaults to `smtp.hostinger.com` on port `587` with STARTTLS, and uses the complete mailbox address as both sender and username. Never put the mailbox password in Git, a command argument, shell history or chat. After the release scripts are installed on the VPS, configure it interactively with:

```bash
ssh -t kit-service 'sudo /opt/happiguest/production/ops/configure-production-smtp.sh'
```

The script asks for the password without echoing it, validates the Compose configuration, and writes only the root-owned `0600` environment file. It does not restart the API; restart the API separately after reviewing the change. Hostinger documents `smtp.hostinger.com` with SSL/465 or TLS/STARTTLS/587; this application uses the latter because its mail client requires STARTTLS.

The Guest Web shell is checked independently with:

```text
GUEST_BASE_URL=https://invite.happinesskolwezi.com node clients/web-guest/scripts/production-smoke.mjs
```

The smoke check validates the shell, manifest and service worker only. A real RSVP smoke test must use an organizer-created disposable invitation link and must never put that token in logs or committed files.

## Phase 4 security boundary

- Flyway uses `MIGRATION_DATABASE_USER` / `MIGRATION_DATABASE_PASSWORD`.
- The API uses `RUNTIME_DATABASE_USER` / `RUNTIME_DATABASE_PASSWORD`.
- The runtime role is not a superuser, cannot create databases or roles, and does not own application tables.
- `POSTGRES_USER` is reserved for controlled maintenance and is never injected into the API container.
- Run `source/deploy/scripts/provision-db-roles.sh` only after a verified backup.
- Backup and restore scripts use a protected temporary `.pgpass` inside PostgreSQL; passwords are not passed as `PGPASSWORD` command arguments.

## Fixed boundaries

- Public API hostname: `https://guest-api.happinesskolwezi.com`.
- API container is published only on `127.0.0.1:3501`.
- PostgreSQL has no host port and is reachable only on the Compose network.
- Secrets live in `/srv/happiguest/.env`, mode `0600`, and never in Git.
- The existing VPS proxy, containers, volumes, firewall rules, and ports remain untouched unless an explicit preproduction change is being applied.
- Do not run Docker-wide prune commands, volume prune commands, recursive deletion, firewall resets, or broad iptables flushes.

## First deployment

1. Verify the DNS A record `happiguest -> 89.116.38.87` has propagated.
2. Clone the requested branch into `/srv/happiguest/source` and copy `deploy/compose.preprod.yml` to `/srv/happiguest/`.
3. Create `/srv/happiguest/.env` from `deploy/.env.preprod.example` with random database/JWT/admin values and mode `0600`.
4. Run `docker compose --env-file /srv/happiguest/.env -f /srv/happiguest/compose.preprod.yml config` and review the rendered ports, volume, healthchecks, and restart policies.
5. Run `docker compose ... up -d --build` and wait for PostgreSQL migrations and `/ready`.
6. Log in once with the bootstrap admin, then remove the three `BOOTSTRAP_ADMIN_*` lines from `.env` and recreate only the API container. The existing user remains in PostgreSQL; future restarts cannot bootstrap another account.
7. Install the HTTP Nginx file, run `nginx -t`, reload Nginx, and request the certificate for the hostname with Certbot.
8. Replace the HTTP file with the HTTPS Nginx file, run `nginx -t`, reload Nginx, and verify the public HTTPS `/health` and `/ready` endpoints.
9. Install `deploy/systemd/happiguest-preprod-backup.service` and `.timer`, run `systemctl daemon-reload`, enable/start the timer, then execute one backup and one restore test manually.

## Release evidence

Record the source commit, image digest/id, migration output, `docker compose ps`, `/health`, `/ready`, TLS certificate subject/expiry, and the first backup checksum. This is preproduction evidence only; Phase 4 is still required before any production-ready claim.
