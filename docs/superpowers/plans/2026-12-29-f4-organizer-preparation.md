# F4 — Portail organisateur : préparation et publication

## Objectif

Permettre à un organisateur autorisé de préparer, publier et exploiter un événement depuis `clients/web-organizer`, sans basculer vers le portail opérations.

## Périmètre livré

- Import CSV V2 avec prévisualisation puis commit explicite.
- Blocage du commit en présence d'erreurs ou de doublons.
- Idempotence côté client et exclusion immédiate de `unifiedQrUrl` retourné par l'API.
- Accès depuis le parcours invitations, avec états de chargement, erreur et résultat.
- Configuration éditable du titre, de la description, des informations pratiques, du lieu, de la date limite RSVP et des préférences invité.
- Conservation des flux existants de brouillon, publication, archivage, restauration, planning, équipe, tables et contrôle d'accès.

## Contraintes

- Aucun changement backend, migration ou site public.
- Le backend reste l'autorité pour les permissions, la publication, les quotas et les credentials.
- Aucun token UQR complet ne doit être affiché, stocké dans l'état React ou copié par le client.

## Validation

- tests service import ;
- tests composant : erreurs bloquantes et commit valide sans fuite UQR ;
- lint, typecheck, build et suite Vitest de `clients/web-organizer` ;
- CI sur la tête exacte de la PR puis CI post-fusion sur `main`.

## Limites explicites

Le contrôle de production authentifié et l'acceptation métier d'un événement réel nécessitent un compte et une fixture approuvés ; ils ne sont pas simulés par ces tests.
