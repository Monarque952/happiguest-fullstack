# Qualification préproduction — Organizer

Date de référence : 2026-09-30 (Europe/Paris)

Révision qualifiée : `0ea6cf01787910844101d515f63cab83ab40029e`

Révision frontend déployée : `main-5f5f803`

## Décision

**No-Go pour la qualification opérationnelle complète.**

Le routage public, le proxy, les contrôles non authentifiés, le backend et le correctif de validation sont vérifiés. La qualification complète reste ouverte tant qu’une session Organizer approuvée et une fixture événementielle contrôlée ne permettent pas de rejouer les workflows authentifiés et les permissions.

## Preuves obtenues

| Gate | État | Preuve |
| --- | --- | --- |
| Routage `/organizer` | PASS | `/organizer` redirige vers `/organizer/login`; la page login retourne 200. |
| Pages protégées | PASS | `/organizer/events` redirige vers le login avec `returnTo`. |
| Proxy backend | PASS | `/api/v1/auth/me`, `/api/v1/me/events` et `/api/v1/invitations` retournent 401 sans session; les réponses incluent un identifiant de requête. |
| Validation du login | PASS | Un corps `{}` retourne publiquement 400 `VALIDATION_ERROR`, après déploiement du correctif `0ea6cf0`. |
| Identifiants invalides | PASS | Un compte fictif retourne 401 `UNAUTHORIZED`; aucun secret n’a été utilisé ni exposé. |
| Refresh sans session | PASS | `/organizer/api/auth/refresh` retourne 401 `Session expirée` sans cookie. |
| Logout sans session | PASS | `/organizer/api/auth/logout` retourne 200 et efface les trois cookies scoped `hgo_*`. |
| Smoke-test reproductible | PASS | `clients/web-organizer/scripts/production-smoke.mjs` valide le routage et les frontières anonymes; avec les variables d’environnement approuvées, il enchaîne login, current-user, memberships, lectures événementielles et logout sans journaliser les secrets. |
| API `/health` et `/ready` | PASS | Les deux endpoints publics retournent 200 après bascule. |
| Image backend | PASS | `happiguest-backend:qualification-0ea6cf0`, container healthy. |
| Rollback | READY | L’image `happiguest-backend:main-5f5f803` et la configuration release précédente restent présentes. |
| Sauvegarde PostgreSQL | PASS | Dump custom créé le `20260929T235050Z`; checksum SHA-256 vérifié : `689799ec0e64486a3f0737acca17c95cfa9515658a7e96e1a52bcf36e560d6eb`. |
| Session authentifiée | BLOCKED_EXTERNAL | Aucun compte/session Organizer approuvé disponible dans le contexte courant. |
| Isolation événementielle et permissions | BLOCKED_EXTERNAL | Nécessite des memberships owner/manager/agent et un cas de refus contrôlé. |
| Invitations, tables, équipe | BLOCKED_EXTERNAL | Nécessite une fixture préproduction isolée avec données de test approuvées. |
| Validation frontend Node 20 fraîche | PASS | Sur le serveur préproduction, `node:20-alpine` a exécuté `npm ci`, 9 tests Vitest, typecheck, lint et `next build --webpack` avec succès; le build Docker a également produit `happiguest-organizer:qualification-5f5f803`. L’hôte Windows reste non représentatif car npm n’y est pas disponible. |

## Écart corrigé

`POST /api/v1/auth/login` avec un JSON incomplet déclenchait une exception Ktor non mappée et répondait 500. Le handler `BadRequestException` renvoie désormais 400 avec un code `VALIDATION_ERROR` et conserve le `requestId`. Une régression HTTP a été ajoutée et `test`, `ktlintCheck` et `build` passent dans la branche isolée.

## Contrôles restants

1. Utiliser un compte Organizer de préproduction approuvé et redacter toute preuve réseau/storage.
2. Rejouer login, restauration de session, refresh, logout et séparation des cookies.
3. Rejouer sélection d’événement, `X-Event-ID`, refus cross-event et changements de membership.
4. Rejouer invitations, tables et équipe sur une fixture isolée, y compris erreur et retry.
5. Fournir la session Organizer approuvée et la fixture événementielle pour fermer les gates authentifiés.
6. Ne déclarer Go qu’après concordance entre la révision qualifiée et la révision frontend réellement déployée.

Les valeurs de tokens, mots de passe et QR ne sont pas consignées dans ce rapport.
