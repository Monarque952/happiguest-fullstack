# HappiGuest — spécification du site public

Date : 2026-10-02
Statut : approuvée pour planification

## Objectif

Créer le site vitrine public de HappiGuest sur `https://happinesskolwezi.com`.
Le site doit expliquer immédiatement la valeur de la plateforme, rassurer les
organisateurs et orienter chaque visiteur vers le bon espace sans modifier les
clients V1 existants.

## Publics et résultats attendus

- Organisateur : comprendre comment préparer et suivre un événement, puis
  accéder à l'espace Organizer.
- Équipe opérationnelle : comprendre le contrôle d'accès et accéder au portail
  opérateur.
- Invité : comprendre l'expérience RSVP et ouvrir le portail d'invitation.
- Visiteur institutionnel : percevoir une solution fiable, élégante et prête
  pour des événements réels.

Le succès se mesure par une compréhension du produit en moins de quelques
secondes, des appels à l'action visibles sur mobile et desktop, un rendu sans
débordement aux largeurs usuelles et un build reproductible.

## Direction visuelle

Direction « premium événementiel » :

- base ivoire chaude et surfaces blanches ;
- bleu HappiGuest pour la confiance et les actions principales ;
- terracotta pour les accents éditoriaux ;
- titres expressifs avec une police serif ou display locale au bundle, texte
  fonctionnel dans une sans-serif lisible ;
- rayons, ombres et animations modérés ;
- composition éditoriale généreuse, contrastée et accessible ;
- aucune dépendance à une photographie externe non licenciée : les premiers
  visuels seront des compositions CSS/SVG et des aperçus d'interface.

## Structure de page V1

1. Header : logo, navigation ancrée, accès aux portails et menu mobile.
2. Hero : promesse, sous-texte, CTA principal organisateur, CTA secondaire
   invité, visualisation abstraite de l'écosystème.
3. Bande de preuve : simplicité, contrôle, visibilité.
4. Fonctionnement : préparer, inviter, accueillir.
5. Produit : cartes dédiées à Organizer, contrôle terrain et RSVP invité.
6. Expérience événement : scénario avant / pendant / après l'événement.
7. Sécurité et fiabilité : API centrale, rôles, idempotence et absence de
   dépendance à un mode offline d'admission.
8. CTA final : démarrer une conversation ou accéder à un espace existant.
9. Footer : navigation, portails, contact, mentions et copyright.

Le site est une landing page multi-section en V1. Les pages pricing, blog,
inscription publique, formulaire commercial connecté au backend et espace
compte sont hors périmètre.

## Architecture technique

- Nouveau client isolé dans `clients/web-marketing`.
- Next.js App Router, TypeScript et CSS/Tailwind suivant les conventions déjà
  présentes dans les clients Web.
- Aucun appel authentifié à l'API métier.
- Les CTA utilisent des liens externes explicites :
  - `https://guest.happinesskolwezi.com/organizer` ;
  - `https://guest.happinesskolwezi.com` ;
  - `https://invite.happinesskolwezi.com`.
- Les assets sont versionnés, légers et autonomes.
- Le déploiement est indépendant des conteneurs Organizer, Guest Web et Web
  opérateur.

## Accessibilité, responsive et performance

- HTML sémantique, navigation clavier, focus visible et contrastes WCAG AA.
- Menu mobile utilisable sans hover.
- Grille fluide de 320 px à grands écrans ; aucun conteneur figé qui crée une
  marge vide artificielle.
- `prefers-reduced-motion` respecté.
- Images non critiques différées ; pas de vidéo ou librairie d'animation lourde
  en V1.
- Métadonnées Open Graph, favicon, sitemap, robots et langue française.

## Contraintes de sécurité et de contenu

- Aucun secret, token, donnée d'invité ou identifiant de production dans le
  client.
- Ne pas promettre une fonctionnalité hors V1, notamment l'admission offline
  ou une synchronisation instantanée non contractuelle.
- Les mentions légales et la licence propriétaire existantes restent la source
  de vérité ; le site ne crée pas de nouvelle promesse juridique.
- Le site vitrine ne doit pas exposer l'API ou PostgreSQL.

## Validation et sortie

- tests de composants et liens critiques ;
- typecheck, lint et build Next.js ;
- vérification responsive aux largeurs mobile, tablette et desktop ;
- contrôle des métadonnées et des liens externes ;
- revue visuelle de la page rendue avant PR ;
- PR dédiée, CI verte, merge dans `main`, tag de release et déploiement séparé
  après validation publique.

## Hors périmètre explicite

- sauvegardes Hostinger ;
- modification des clients V1 ;
- création d'un CMS ;
- authentification marketing ;
- paiement, CRM ou formulaire connecté ;
- site multilingue ;
- portail invité ou Organizer, déjà traités par les clients existants.
