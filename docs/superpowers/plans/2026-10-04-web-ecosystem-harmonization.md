# Plan — harmonisation et finalisation des clients Web métier HappiGuest

> Plan d’exécution : chaque étape doit produire ses preuves avant la suivante. Les branches utilisent le préfixe `monarque/`; aucune branche `codex` ne doit être créée.

## Base et contraintes

- Base de travail : branche `monarque/public-site-refinement` au commit `1312e2b`.
- Spécification : `docs/superpowers/specs/2026-10-04-web-ecosystem-harmonization-design.md`.
- `clients/web-marketing` est strictement hors périmètre : ne pas modifier son code, son contenu, ses assets ou ses dépendances. Il sert uniquement de référence visuelle et éditoriale en lecture seule.
- Le backend, Android et les contrats API restent inchangés sauf écart fonctionnel démontré.
- Les trois clients métier restent autonomes au runtime et conservent leurs hôtes, cookies et chemins de proxy.
- Toute modification de comportement suit RED → GREEN → suite complète.
- Les captures visuelles et rapports temporaires restent hors du dépôt, sauf rapport final utile.

## Étape 1 — Contrat visuel partagé dérivé du site public

**Fichiers indicatifs :** `brand/`, feuilles globales des quatre clients, composants de marque locaux.

- Formaliser les tokens HappiGuest à partir du site public existant : surfaces, texte, accent, succès, danger, warning, bordures, focus, rayons, ombres, conteneurs et typographies.
- Rendre `brand/happiguest-mark.svg` la source officielle du logo et de la favicon partout où le client le permet.
- Définir les primitives et règles d’usage sans créer de dépendance runtime entre clients.
- Ajouter des tests de contrat sur les tokens critiques, les liens de portail et les assets de marque.
- Vérifier les états clavier, disabled et reduced-motion.

**Validation :** tests ciblés, typecheck, lint, build des clients concernés, `git diff --check`.

## Étape 2 — Portail opérations (`clients/web`)

- Auditer puis refondre le shell, header, sidebar, login, dashboard, invitations, tables, contrôle QR, historique, audit, refus, utilisateurs, organisations et profil.
- Conserver les permissions, le contexte événementiel, les mutations, l’idempotence et les états réseau.
- Ajouter seulement les fonctions manquantes confirmées par les routes API : recherche/filtrage utile, feedback de synchronisation, erreurs récupérables, navigation mobile et raccourcis terrain.
- Vérifier les tableaux denses, le scanner caméra, la saisie manuelle et les actions superviseur/admin sur tactile et clavier.
- Ajouter les tests pour chaque correction fonctionnelle et les tests de non-régression des pages critiques.

**Validation :** `npm run test`, `npm run typecheck`, `npm run lint`, `npm run build`, captures 320/375/768/1024/1280/1440/1920 et contrôle d’overflow.

## Étape 3 — Espace organisateur (`clients/web-organizer`)

- Harmoniser login, shell, header, navigation événement, profil et toutes les pages d’événement.
- Revoir les parcours invitations, tables, équipe, réglages publics et RSVP sans changer les contrats d’authentification ni les droits.
- Remplacer les identifiants techniques visibles lorsque le contexte permet une dénomination compréhensible, sans supprimer les détails utiles à l’administration.
- Vérifier états de chargement, erreurs, confirmations, feedback de sauvegarde et affichage mobile.
- Compléter uniquement les actions prévues par l’API et absentes de l’interface.

**Validation :** `npm test`, `npm run typecheck`, `npm run lint`, `npm run build`, smoke local des routes publiques et authentifiées, captures responsive.

## Étape 4 — Espace invité / PWA (`clients/web-guest`)

- Harmoniser la marque, le rythme, les états d’ouverture, le flux RSVP et le footer avec le site public sans transformer l’expérience en back-office.
- Vérifier le parcours 320 px en priorité, les boutons tactiles, les erreurs de lien, les conflits, l’édition de réponse et la persistance mémoire du token.
- Compléter les manques UX prouvés : progression claire, résumé avant envoi, confirmation compréhensible et reprise réseau sans double mutation.
- Vérifier manifest, service worker, icône, portée de cache et absence de données privées mises en cache.

**Validation :** tests Vitest, typecheck, lint, build, test de non-persistance du token, captures mobile/tablette/desktop.

## Étape 5 — Qualification transversale et intégration

- Construire une matrice de routes et d’états pour les trois clients métier.
- Capturer chaque route métier aux largeurs de référence et relever : débordement, texte coupé, contraste, focus, navigation, espace perdu, incohérence de token et action absente.
- Comparer visuellement les résultats au site public en lecture seule ; aucune modification ne doit être faite dans `clients/web-marketing`.
- Rejouer les tests métier existants, les smoke tests et les builds de production.
- Vérifier les liens inter-portails et l’absence de régression sur les URLs de production.
- Faire une revue Git finale : aucun secret, aucune branche `codex`, commits atomiques, diff propre, documentation à jour.
- Créer une PR par lot logique ou une PR finale limitée et cohérente, attendre toutes les validations GitHub, puis fusionner dans `main`.

## Critères de sortie

- Les trois clients métier utilisent le même langage visuel et la même marque que le site public de référence.
- `clients/web-marketing` est inchangé et vérifié par comparaison uniquement.
- Chaque page existante a été revue fonctionnellement et visuellement.
- Tout manque ajouté est justifié, testé et compatible avec les permissions et l’API.
- Les sept largeurs de référence et le zoom 200 % ne présentent aucun défaut bloquant.
- Tests, typecheck, lint, build et CI sont verts pour chaque client modifié.
- Le dépôt est propre, documenté et prêt pour la validation de production.
