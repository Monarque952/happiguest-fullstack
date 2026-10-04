# HappiGuest Web — design d’harmonisation et de finalisation

Date : 2026-10-04

## Intention

Faire des trois clients Web métier HappiGuest un écosystème lisible et cohérent, dont le site public constitue la référence esthétique, tout en conservant la spécialisation de chaque espace et en complétant les fonctions réellement nécessaires à son usage. Le site public est une référence strictement en lecture seule dans cet objectif : son code, son contenu et son rendu ne doivent pas être modifiés.

## Clients concernés

| Client | Rôle principal | Priorité produit |
|---|---|---|
| `clients/web` | opérations terrain, contrôle QR et accueil | parcours jour J et fiabilité opérationnelle |
| `clients/web-organizer` | préparation, invitations, tables, équipe et réglages événement | pilotage événementiel |
| `clients/web-guest` | consultation de l’invitation et RSVP | simplicité mobile et confiance |
| `clients/web-marketing` | référence publique existante | hors périmètre de modification |

Les trois clients métier restent déployables séparément. Aucun partage de session, cookie, stockage privé ou appel métier ne sera introduit entre eux. `clients/web-marketing` ne sera ni modifié ni intégré à la chaîne de changements, sauf contrôle comparatif en lecture seule.

## Référence visuelle

Le langage visuel existant du site public devient le contrat commun :

- marque circulaire HappiGuest issue de `brand/happiguest-mark.svg` ;
- violet HappiGuest comme accent d’action, bleu nuit pour l’ancrage et ivoire pour les surfaces ;
- typographie éditoriale lisible avec une hiérarchie forte et peu de capitales décoratives ;
- grille fluide, espaces généreux, bordures fines, rayons maîtrisés et profondeur discrète ;
- états interactifs visibles : hover, focus clavier, pressed, disabled, loading, success et error ;
- iconographie Lucide cohérente et libellés orientés action ;
- aucune interface critique enfermée dans une carte inutile ; les panneaux structurants restent ouverts et respirent.

## Architecture de design system

Créer un contrat de tokens versionné dans `brand/` puis l’adapter dans chaque client sans dépendance runtime entre applications. Le contrat couvrira : couleurs sémantiques, typographies, échelle d’espacement, rayons, ombres, conteneurs, breakpoints, tailles minimales tactiles et focus ring.

Chaque client conservera ses composants métier locaux, mais adoptera des primitives équivalentes : `BrandMark`, `PortalHeader`, `PortalSidebar` ou navigation mobile, `PageHeader`, `Button`, `Field`, `Panel`, `DataTable`, `EmptyState`, `ErrorState`, `LoadingState`, `StatusBadge` et `ConfirmDialog`. Les primitives ne masqueront jamais une permission ou une mutation backend.

## Contrat fonctionnel par client

### Opérations terrain

Préserver et vérifier le tableau de bord, le contexte événementiel, le scanner caméra, la saisie QR de secours, la résolution exacte, l’admission, le refus, l’historique, le reverse autorisé, l’audit et les états réseau. Compléter seulement les lacunes prouvées par l’API ou les critères terrain, notamment la visibilité du contexte actif, la reprise après erreur et l’usage clavier/tactile.

### Organisateur

Préserver et vérifier la sélection d’événement, le tableau de bord, les invitations et invités, tables, équipe, réglages publics RSVP, liens invités, résumé RSVP, organisations et profil selon les droits. Les actions destructives doivent rester explicites, réversibles quand le backend le permet et protégées par confirmation contextualisée.

### Invité / PWA

Préserver et vérifier l’accès par lien opaque, les états invalide/révoqué/expiré/annulé, l’affichage de l’événement, choix présent/absent, sélection des invités, préférences, modification de réponse, succès, conflit et reprise réseau. Le token reste en mémoire et aucune mutation n’est annoncée hors connexion.

### Site public

Préserver la vérité éditoriale de la V1 : trois espaces connectés, parcours organisateur/opérations/invité, RSVP public et contrôle d’accès. Vérifier chaque lien, chaque CTA, les métadonnées SEO, le contact, les mentions légales, les aperçus et le sélecteur de thème. Aucun texte ne doit annoncer une fonctionnalité non disponible.

## Responsive et accessibilité

Chaque route publique et chaque route métier sera examinée aux largeurs 320, 375, 768, 1024, 1280, 1440 et 1920 px, avec une vérification complémentaire à 200 % de zoom. Les contrôles doivent rester utilisables au tactile, sans débordement horizontal, sans texte coupé et sans actions cachées derrière un hover.

La revue couvrira aussi navigation clavier, ordre de focus, labels, annonces d’erreur, contraste, `prefers-reduced-motion`, états désactivés et ouverture/fermeture des menus mobiles.

## Stratégie de validation

Pour chaque client : tests ciblés des composants et services, typecheck, lint, build, contrôle des routes, captures Playwright aux largeurs de référence et inspection visuelle des états principaux. Les parcours métier restent couverts par les tests existants et par les smoke tests ; toute nouvelle fonction doit ajouter son test avant son implémentation.

Une modification ne sera intégrée que si :

1. les contrats API, permissions et chemins de déploiement restent inchangés ou sont explicitement testés ;
2. les tests du client passent ;
3. les captures responsive ne montrent pas de régression ;
4. le diff ne contient ni secret, ni donnée réelle, ni artefact généré ;
5. la CI GitHub est verte sur la PR dédiée.

## Ordre de réalisation

1. Contrat de tokens, marque et primitives communes, dérivé du site public sans le modifier.
2. Portail opérations terrain, parce qu’il est le plus sensible au jour J.
3. Espace organisateur et harmonisation de ses parcours de gestion.
4. Espace invité/PWA, avec priorité à la simplicité mobile.
5. Matrice visuelle complète des trois clients métier, comparaison en lecture seule avec le site public, tests croisés, documentation et intégration.

La refonte conserve les routes et les comportements validés lorsqu’aucun écart fonctionnel n’est démontré. Les fonctionnalités ajoutées doivent être justifiées par un besoin utilisateur observé et un contrat backend existant ou explicitement conçu et testé.
