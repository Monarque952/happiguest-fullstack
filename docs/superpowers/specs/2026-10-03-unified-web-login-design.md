# Design — Interfaces de connexion web HappiGuest harmonisées

Date : 2026-10-03  
Périmètre : `clients/web` et `clients/web-organizer`  
Exclus : `clients/web-guest`, qui fonctionne par lien d’invitation et ne possède pas de connexion utilisateur classique.

## Intention

Refondre intégralement les interfaces de connexion web afin qu’elles partagent une même signature visuelle que le site public HappiGuest, tout en conservant le contexte métier propre à chaque portail. Les pages doivent être aérées, crédibles, responsives et sans formulaire enfermé dans une carte.

## Principes visuels communs

- Utiliser le symbole circulaire HappiGuest comme repère de marque.
- Reprendre la palette du site public : fond ivoire/blanc, navy profond, violet HappiGuest `#5a45fe`, lignes très légères et accents de statut sobres.
- Reprendre les familles typographiques déjà utilisées par le site public lorsque le client les embarque ; prévoir une pile locale stable dans les clients opérationnels.
- Utiliser une composition pleine hauteur, sans panneau de formulaire fermé par une card, sans ombre lourde et sans conteneur décoratif inutile.
- Structurer clairement la hiérarchie : marque, rôle du portail, titre, explication courte, champs, action principale, aide/sécurité.
- Prévoir un rythme d’espacement généreux, des zones de saisie hautes et des états de focus visibles.
- Préserver l’identité opérationnelle : précision et efficacité plutôt qu’un effet marketing excessif.

## Composition responsive

Sur écran large, le shell utilise deux zones fluides :

- une zone de contexte de marque et de rôle, avec un traitement éditorial léger inspiré de la hero du site public ;
- une zone de connexion libre, alignée et respirante, sans card fermée.

Sur écran mobile, les zones s’empilent : le contexte devient compact, le formulaire occupe la largeur utile, les actions restent accessibles sans défilement horizontal et les champs respectent les tailles tactiles.

Le shell doit occuper au minimum la hauteur de la fenêtre (`100dvh`) et s’adapter aux petits écrans, aux grands écrans et au mode zoom navigateur.

## Contenu par portail

### Portail opérationnel — `clients/web`

- Rôle affiché : espace opérations / contrôle d’accès.
- Promesse : accéder aux outils de suivi des invités et d’accueil terrain.
- Conserver l’authentification actuelle, `deviceId`, le traitement des erreurs et la redirection existante.
- Ne pas suggérer un accès invité ou une fonction non disponible.

### Portail organisateur — `clients/web-organizer`

- Rôle affiché : espace organisateur.
- Promesse : préparer les événements, gérer les invités et suivre les informations utiles à l’accueil.
- Conserver le login via `/api/auth/login`, la redirection vers `/events`, le rafraîchissement de route et les messages d’erreur existants.
- Préserver les paramètres de retour éventuels transmis par le proxy d’authentification.

## Contraintes fonctionnelles

- Aucun changement d’endpoint, de payload, de cookie, de stockage de session ou de logique de redirection.
- Les erreurs réseau, erreurs d’identifiants, états de chargement et validations de champs doivent rester visibles et accessibles.
- Les labels restent associés à leurs champs ; le clavier, les lecteurs d’écran et les états `disabled` doivent fonctionner.
- Les modifications doivent rester limitées aux pages/composants de login, aux tokens/styles nécessaires et aux tests UI ciblés.

## Validation attendue

- Tests existants des clients concernés.
- Typecheck et lint pour `clients/web` et `clients/web-organizer`.
- Builds de production des deux clients.
- Vérification responsive au minimum sur mobile étroit, tablette et desktop large.
- Vérification que les routes de connexion, erreurs, redirections et sessions n’ont pas changé.
- Diff Git limité au périmètre de la refonte ; aucune modification du backend, du Guest Web ou du site marketing public lui-même.
