# Guest Web / PWA — rapport de préparation

Date : 2026-10-02

> Rapport historique de préparation. La production et le scénario RSVP E2E ont depuis été exécutés ; voir `2026-10-02-v1-closure-status.md` pour l’état courant.

## Périmètre livré

Le client public invité est isolé dans `clients/web-guest` et prévu pour `https://invite.happinesskolwezi.com`. Le parcours permet de résoudre un lien opaque, consulter les informations publiques autorisées, répondre présent/absent, sélectionner les invités affectés, renseigner les préférences activées, confirmer puis modifier une réponse.

Le backend ne conserve que le hash du jeton. Les mutations exigent un bearer correspondant à l’invitation, une clé `Idempotency-Key`, une vérification de statut, de délai, de capacité et de version. Organizer peut configurer les informations publiques, créer/rotater/révoquer les liens et consulter le résumé RSVP.

## Vérifications exécutées

| Surface | Vérification | Résultat |
|---|---|---|
| Backend | `backend/gradlew.bat test ktlintCheck` | PASS |
| Organizer Web | tests, typecheck, lint, build | PASS — 28 tests |
| Guest Web | tests, typecheck, lint, build | PASS |
| Android | `gradlew.bat test` | PASS |
| Déploiement | Compose config, preflight, monitor, promotion/rollback tests | PASS |
| Hygiène Git | `git diff --check`, artefacts `.next`/`node_modules` exclus | PASS |

## Limites avant production (état historique)

Ce rapport valide le code et le bundle de déploiement, pas une bascule de production. Il reste à construire et publier les images digest-pinnées, installer le serveur Nginx avec le certificat TLS dédié, renseigner les secrets hors dépôt, puis exécuter le smoke-test sur l’instance publiée. Le smoke-test RSVP métier doit utiliser un lien jetable créé depuis Organizer, sans consigner le jeton.

Les clients existants ne sont pas routés par le nouveau host : `guest.happinesskolwezi.com/organizer` et `guest-api.happinesskolwezi.com` restent inchangés.
