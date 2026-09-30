# Qualification préproduction — Organizer

Date de référence : 2026-09-30 (Europe/Paris)

Révision backend qualifiée : `0ea6cf01787910844101d515f63cab83ab40029e`

Révision du harnais de qualification : `7ae4b25`

Révision frontend déployée : `main-5f5f803`

## Décision

**Go pour la livraison et la qualification préproduction de l’Organizer.**

Les scénarios anonymes, authentifiés, événementiels, permissions, mutations réversibles, chaîne Node 20, déploiement backend et contrôles opérationnels préproduction sont vérifiés. **No-Go pour une promotion production** tant que la stratégie de sauvegarde hors site, la connectivité secondaire et les gates de production dédiées ne sont pas établies.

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
| Session authentifiée complète | PASS | Fixture éphémère : login, changement de mot de passe obligatoire, restauration `me`, rotation refresh, logout et cookies scoped vérifiés via le proxy Organizer. |
| Isolation événementielle | PASS | Un `SUPERVISOR/EVENT_OWNER` reçoit 403 sur un second événement sans membership. |
| Permissions événementielles | PASS | Un membre `GUEST` peut lire les invitations mais reçoit 403 pour créer une table et lire les memberships. |
| Memberships | PASS | Un owner crée puis révoque une membership temporaire. |
| Mutation table | PASS | Création puis suppression d’une table via le proxy Organizer, sans résidu. |
| Mutation invitation | PASS | Avec un QR synthétique éphémère : création, modification et annulation via le proxy, puis nettoyage. |
| API `/health` et `/ready` | PASS | Les deux endpoints publics retournent 200 après bascule. |
| Image backend | PASS | `happiguest-backend:qualification-0ea6cf0`, container healthy. |
| Rollback | READY | L’image `happiguest-backend:main-5f5f803` et la configuration release précédente restent présentes. |
| Sauvegarde PostgreSQL | PASS | Dump custom créé le `20260929T235050Z`; checksum SHA-256 vérifié : `689799ec0e64486a3f0737acca17c95cfa9515658a7e96e1a52bcf36e560d6eb`. |
| Restauration PostgreSQL | PASS | Restauration dans une base temporaire puis suppression contrôlée; une ligne utilisateur restaurée et vérifiée. |
| TLS et disponibilité | PASS | Certificat `guest.happinesskolwezi.com` valide jusqu’au 2026-12-12; API `/health`, `/ready` et login Organizer répondent 200. |
| Capacité disque | PASS | `/` à 82 %, sous le seuil opérationnel de 90 %. |
| Sauvegarde hors site / réseau secondaire | NOT PRODUCTION-READY | Non configurés ou non prouvés dans cette qualification; restent des gates de promotion production. |
| Session authentifiée | PASS | Fixture éphémère créée via API officielle, utilisée, puis supprimée avec ses tokens et audits associés. |
| Isolation événementielle et permissions | PASS | Fixtures owner/guest et second événement contrôlées, refus 403 observés. |
| Invitations, tables, équipe | PASS | Lectures, mutations réversibles et refus de permissions observés sur fixture contrôlée. |
| Validation frontend Node 20 fraîche | PASS | Sur le serveur préproduction, `node:20-alpine` a exécuté `npm ci`, 9 tests Vitest, typecheck, lint et `next build --webpack` avec succès; le build Docker a également produit `happiguest-organizer:qualification-5f5f803`. L’hôte Windows reste non représentatif car npm n’y est pas disponible. |

## Écart corrigé

`POST /api/v1/auth/login` avec un JSON incomplet déclenchait une exception Ktor non mappée et répondait 500. Le handler `BadRequestException` renvoie désormais 400 avec un code `VALIDATION_ERROR` et conserve le `requestId`. Une régression HTTP a été ajoutée et `test`, `ktlintCheck` et `build` passent dans la branche isolée.

## Contrôles avant promotion production

1. Configurer et tester une rétention hors site des backups.
2. Documenter et tester la connectivité secondaire et la procédure de bascule.
3. Refaire une revue de changement avec les artefacts de release et l’image frontend réellement retenue.
4. Ne pas interpréter ce Go préproduction comme une autorisation de production.

Les valeurs de tokens, mots de passe et QR ne sont pas consignées dans ce rapport.
