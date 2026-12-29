# 50 — F1 : état du socle frontend Web

**Statut :** `READY_FOR_REVIEW` pour le socle technique  
**Branche :** `feat/f1-web-design-system`  
**Périmètre livré :** Opérations, Organisateur et Guest Web  
**Site public :** inchangé

## Livré

- fondation CSS partagée dans `brand/happiguest-web-foundation.css` ;
- tokens d’espacement, hauteur de contrôles, panneaux, focus, titres et états de mouvement réduit ;
- import obligatoire de la fondation dans les trois clients métier ;
- test de contrat garantissant l’import commun et la présence des primitives ;
- skip link et cible de contenu stable dans le portail Opérations ;
- skip link et cible de contenu stable dans les deux shells Organisateur ;
- skip link, région principale nommée et focus partagé dans le flux Guest Web ;
- fond du portail Opérations aligné sur la surface HappiGuest commune ;
- conservation des routes, appels API, rôles, sessions et mutations existants.

## Vérifications exécutées

| Client | Commande | Résultat observé |
|---|---|---|
| Opérations | `npm test -- --run` | 22 fichiers, 67 tests réussis |
| Opérations | `npm run typecheck` | exit 0 |
| Opérations | `npm run lint` | exit 0 |
| Opérations | `npm run build` | build Next.js réussi, routes générées |
| Organisateur | `npm test -- --run` | 14 fichiers, 37 tests réussis |
| Organisateur | `npm run typecheck` | exit 0 |
| Organisateur | `npm run lint` | exit 0 |
| Organisateur | `npm run build` | build Next.js réussi, routes générées |
| Guest Web | `npm test -- --run` | 1 fichier, 1 test réussi |
| Guest Web | `npm run typecheck` | exit 0 |
| Guest Web | `npm run lint` | exit 0 |
| Guest Web | `npm run build` | build Next.js réussi, routes générées |
| Contrat partagé | `clients/web/tests/design-system-foundation.test.ts` | 2 tests réussis dans la suite Opérations |
| Hygiène diff | `git diff --check` | aucune erreur de whitespace |

## Limites restantes

F1 n’est pas une validation visuelle finale. Les contrôles suivants restent à exécuter avec un navigateur et des appareils représentatifs :

- captures à 320 px, 360 px, tablette et desktop ;
- zoom 200 % ;
- navigation clavier complète ;
- lecteur d’écran et ordre de focus ;
- menu mobile sur les deux portails authentifiés ;
- rendu PWA sur mobile réel ;
- comparaison visuelle avec le site public de référence ;
- smoke tests production après déploiement.

Ces limites ne sont pas masquées par les builds verts.

## Décision de passage

Le socle CSS et l’adoption technique F1 sont prêts pour revue et PR. La prochaine étape est l’audit visuel/accessibilité multi-client, puis l’ouverture de F2 sur le portail Opérations terrain avec les contrats F0/F1 gelés.
