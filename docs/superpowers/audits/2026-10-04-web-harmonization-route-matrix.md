# Matrice de qualification Web HappiGuest

Date de révision : 2026-10-04
Branche : `monarque/web-harmonization`

Cette matrice couvre uniquement les trois clients métier. `clients/web-marketing`
reste une référence visuelle en lecture seule et n'est pas modifié.

## Couverture des routes

| Client | Route / parcours | Fonction principale | État de la revue |
|---|---|---|---|
| Opérations | `/login` | Connexion et contexte d'accès | Vérifié visuellement desktop/mobile |
| Opérations | `/` | Tableau de bord, KPI, actions rapides | Refactor visuel appliqué ; build validé |
| Opérations | `/checkins/control` | Scanner caméra, saisie QR, admission/refus | Refactor visuel appliqué ; tests QR verts |
| Opérations | `/checkins` | Historique et reverse check-in | Surfaces harmonisées ; parcours métier authentifié à rejouer |
| Opérations | `/invitations`, `/invitations/new`, `/invitations/[id]`, `/invitations/[id]/edit` | CRUD invitations et invités | Tables, filtres et formulaires harmonisés |
| Opérations | `/tables`, `/tables/new`, `/tables/[id]/edit` | CRUD tables et capacités | Table et formulaire harmonisés |
| Opérations | `/audit`, `/access-refusals` | Traçabilité et refus | Surfaces harmonisées ; parcours métier authentifié à rejouer |
| Opérations | `/users`, `/users/new`, `/organizations`, `/profile`, `/change-password` | Administration et compte | Surfaces harmonisées ; parcours métier authentifié à rejouer |
| Organisateur | `/login` | Connexion sans carte de formulaire | Vérifié desktop/mobile ; correction du bouton violet |
| Organisateur | `/events` | Sélection multi-événement | Shell pleine hauteur et état vide centrés |
| Organisateur | `/events/[eventId]` | Tableau de bord événement | Shell et primitives harmonisés ; contrôle authentifié à rejouer |
| Organisateur | `/events/[eventId]/invitations` | CRUD invitations et lien invité | Fonctionnel existant ; revue visuelle détaillée à rejouer |
| Organisateur | `/events/[eventId]/tables` | CRUD tables | Fonctionnel existant ; revue visuelle détaillée à rejouer |
| Organisateur | `/events/[eventId]/team` | Membres, rôles, révocation/restauration | Fonctionnel existant ; revue visuelle détaillée à rejouer |
| Organisateur | `/events/[eventId]/settings` | Réglages publics RSVP | Fonctionnel existant ; revue visuelle détaillée à rejouer |
| Organisateur | `/profile` | Profil et sécurité | Shell harmonisé ; contrôle authentifié à rejouer |
| Invité | `/` | Ouverture et présentation de l'espace invité | Vérifié desktop/tablette/mobile sans overflow |
| Invité | `/i/[token]` | Résolution opaque et flux RSVP | Tests de composant et build verts ; parcours réel à rejouer |

## Preuves déjà obtenues

- Design tokens partagés dans `brand/happiguest-web-tokens.css`.
- Aucun fichier de `clients/web-marketing` dans le diff de la branche.
- Tests finaux précédemment exécutés : opérations 64, organisateur 34, invité 1.
- Builds de production des trois clients réussis.
- Login opérations et organisateur vérifiés à `390×844` sans débordement horizontal.
- Landing invité vérifiée à `390×844` et `768×1024` sans débordement horizontal.
- Workflow GitHub dédié au client invité ajouté dans `.github/workflows/guest-web-ci.yml`.
- Formulaire de connexion opérations protégé contre l'exposition des identifiants dans la query string (`POST` explicite + test de régression).
- Contrôles GitHub déclenchés sur le dernier commit `2eb2255` : Web, Organizer Web et Guest Web passent, y compris les builds de conteneur organisateur.
- E2E production complet réussi avec `HAPPI_E2E_EXISTING_EVENT_ID` : RSVP invité, résolution QR exacte, check-in, inversion, proxy organisateur et nettoyage (lien révoqué, invitation annulée, table supprimée, événement réarchivé).

## Contrôles restant explicitement nécessaires

1. Capturer chaque route authentifiée aux largeurs 320, 375, 768, 1024, 1280, 1440 et 1920, ainsi qu'à 200 % de zoom.
2. Rejouer les parcours authentifiés avec un compte de qualification et vérifier les permissions par rôle.
3. Exécuter les smoke tests de production et le parcours E2E complet avec des fixtures temporaires nettoyées. Le script accepte `HAPPI_E2E_EXISTING_EVENT_ID` pour qualifier une production où la création/gestion d'organisations V1.1 n'est pas encore déployée.
4. Vérifier les exécutions GitHub Actions de la branche/PR, puis intégrer dans `main` uniquement après validation.

## Note de qualification production

Le smoke authentifié du portail organisateur a été rejoué avec le compte de qualification. La connexion, la rotation de session, l'utilisateur courant, les adhésions, la fiche événement et la déconnexion passent. Les deux adhésions retournées par la production sont `ACTIVE`, mais les deux événements référencés sont déjà `ARCHIVED` ; l'API renvoie donc correctement `403 FORBIDDEN` sur les lectures opérationnelles d'invitations, car un événement archivé ne possède plus d'accès opérationnel actif. Le smoke-test signale désormais explicitement ce cas comme un contrôle événementiel ignoré, et non comme une régression du client. La qualification complète des lectures invitations/tables/équipe et des CRUD réversibles nécessite encore un événement réellement `ACTIVE`.
