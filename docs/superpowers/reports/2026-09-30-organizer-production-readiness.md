# HappiGuest Organizer — production readiness audit

Date: 2026-09-30  
Scope: Organizer web client, HappiGuest API, PostgreSQL, reverse proxy and operational controls on the VPS.

## Decision

**DEPLOYED WITH RISK ACCEPTED. NO-GO FOR FULL OPERATIONAL SIGN-OFF.**

The Organizer client and the qualified backend release are now deployed in a dedicated `/opt/happiguest/production` stack with separate PostgreSQL storage and digest-pinned images. The public Organizer/API routes point to that stack. This deployment was explicitly made with the off-site backup and secondary-network gates deferred; it is not a full operational readiness sign-off.

The application is reachable, but the remaining external and operational gates below still require fresh evidence before a full production Go decision.

## Evidence completed

- Organizer routing and anonymous session boundaries: PASS.
- Authenticated event-scoped reads, permissions, membership create/revoke, reversible table mutation and reversible invitation workflow: PASS.
- Temporary qualification fixtures: removed; post-cleanup counters for temporary users, organizations and events: `0 | 0 | 0`.
- PostgreSQL backup: `/srv/happiguest/backups/happiguest-preprod-20260930T111827Z.dump` created by the scheduled service.
- Backup permissions and checksum: dump `0600`, checksum sidecar `0600`, `sha256sum -c`: PASS.
- Existing isolated restore proof: PASS.
- Public health/readiness and TLS certificate for `guest.happinesskolwezi.com` / `guest-api.happinesskolwezi.com`: valid and reachable.
- ACME renewal dry-run for the HappiGuest certificate: PASS after correcting the renewal webroot from `/var/www/acme` to the Nginx-served `/var/www/letsencrypt`.
- Root disk headroom: 18 GB available, 82% used at audit time.
- Production deployment: API, Organizer and PostgreSQL healthy on the dedicated stack; public anonymous smoke passed after atomic Nginx cutover. The full production monitor is blocked by the intentionally empty production backup directory; backup and monitoring timers remain disabled by explicit risk acceptance.

## Mobile device evidence

- Connected device: Google Pixel 6 Pro (`raven`), Android 17 / API 37.
- Installed package: `com.happiguest.app`, version `1.0.0`, target SDK 36.
- Existing authenticated session opened successfully; the dashboard displayed `Connecté` and loaded the active event context.
- Access-control scanner opened successfully; the camera preview initialized on-device without an application crash in the captured log window.
- This validates the current installed debug build's operator session and camera entry point. It does not qualify an Android release build: the installed package is version `1.0.0`, and the release URL/signing/immutable artifact still require a dedicated release evidence pass.

## Gates still open

| Gate | Current state | Required closure evidence |
|---|---|---|
| Real production stack and release target | DEPLOYED_RISK_ACCEPTED | Keep the dedicated stack healthy and complete rollback and operator sign-off |
| Remote/off-site backup | BLOCKED_EXTERNAL | Encrypted automated copy to an independently reachable destination plus restore test from that copy |
| Secondary network | BLOCKED_EXTERNAL | A genuinely independent Internet uplink and a tested operator procedure |
| Monitoring | BLOCKED_BY_BACKUP_GATE | First create and checksum a production backup, then install the timer and capture successful and failed alert evidence |
| TLS renewal | PASS for HappiGuest | Keep the corrected webroot; investigate the unrelated expired `orient.zingatia-agence.com` renewal so the global Certbot timer is not left failed |
| Production secrets/operators | OPEN | Final production secret inventory, rotation record, named operators and access verification |

## Operational corrections made during this audit

1. Repaired the preproduction backup script installation on the VPS: normalized the executable format and permissions, then ran the systemd service successfully.
2. Corrected the HappiGuest production certificate renewal webroot and verified a successful Let’s Encrypt dry-run for both production hostnames.
3. Disabled the two orphaned HappiGuest “production” timers that pointed to the deleted `/opt/happiguest/production/ops` directory. This prevents false monitoring/backup signals; it is not a production deployment.

## Next production objective

Complete the deferred Hostinger/off-site backup proof, install the production monitoring timer, execute the rollback rehearsal and obtain operator sign-off. Until those proofs exist, the correct status remains **deployed with risk accepted, not fully production-ready**.
