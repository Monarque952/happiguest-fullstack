# HappiGuest Android — refonte UX/UI multi-événement

## Objectif

Rendre l’application Android immédiatement compréhensible par un opérateur sans formation, tout en rendant le contexte d’événement impossible à confondre. La sélection d’événement reste volontairement dans Paramètres, conformément à la décision produit ; l’application affiche toutefois clairement l’événement actif dans les écrans opérationnels.

## Contraintes

- Le backend et le contrat `X-Event-ID` existants restent la source d’autorité.
- Aucune sauvegarde, migration de données ou modification d’infrastructure n’entre dans ce chantier.
- Aucun sélecteur d’événement dans le header.
- Les données opérationnelles ne doivent jamais être présentées sans contexte événementiel actif pour un utilisateur non administrateur.
- Les changements sont livrés sur une branche `monarque/...`, par commits atomiques, avec une version Android incrémentée et une note de release.

## Expérience cible

### Contexte événementiel

`RemoteEventContextRepository` reste le point unique de sélection. Paramètres expose une section « Événement actif » avec le nom, le rôle et l’état d’accès. Le changement d’événement est confirmé visuellement, réinitialise les modèles en mémoire, puis lance un rafraîchissement immédiat des données.

Tous les écrans opérationnels affichent un bandeau compact et non interactif indiquant l’événement actif. Ce bandeau n’est pas un sélecteur et renvoie vers Paramètres uniquement si l’utilisateur demande à changer de contexte.

Si l’utilisateur n’a aucun événement actif, l’application affiche un état guidé : explication simple, bouton vers Paramètres et aucun contenu opérationnel ambigu. Les routes d’authentification et de profil restent accessibles.

### Tableau de bord

Les informations statiques d’événement sont supprimées. Le titre, la date et le lieu du tableau de bord proviennent du membership et, si l’API ne fournit pas encore ces attributs, le tableau de bord affiche le nom réel de l’événement sans inventer de date ou de lieu.

Le tableau de bord hiérarchise une action principale (« Scanner une invitation »), puis les actions secondaires (rechercher, invitations, tables, statistiques, historique). Les états de chargement, vide, erreur réseau et réessai utilisent les composants de design system existants.

### Parcours opérationnels

Scanner, recherche manuelle, invitations, check-ins, tables, statistiques et audit reçoivent le même indicateur de contexte et les mêmes messages orientés action. Toute action d’écriture est désactivée ou redirigée vers la sélection d’événement si aucun contexte n’est actif.

### Paramètres et profil

La sélection d’événement est retirée du profil si elle y est dupliquée et devient une responsabilité claire de Paramètres. Le profil conserve l’identité, les rôles et la sécurité. Paramètres regroupe les préférences locales et l’événement actif, avec une explication du périmètre des données.

## Architecture technique

- Ajouter un composant Compose réutilisable `ActiveEventBanner`.
- Ajouter un état partagé de contexte exposant membership, événement sélectionné et disponibilité ; les ViewModels l’observent sans dupliquer la logique.
- Remplacer `EventInfo` et `AppSettings.eventName` statiques par des données dérivées du contexte sélectionné.
- Sur changement de contexte, vider les caches des repositories opérationnels avant le premier rafraîchissement du nouvel événement.
- Conserver le rafraîchissement foreground de 15 secondes et déclencher un `refreshOnce()` immédiatement après sélection.
- Ajouter des tests unitaires pour la sélection, l’absence de contexte, l’effacement des caches et l’envoi du header ; ajouter les tests de démarrage/navigation nécessaires.

## Versionnage et livraison

- Branche : `monarque/android-multi-event-ux`.
- Commits atomiques : contexte, design system, écrans, tests, version/release notes.
- Version cible : `1.1.0` / `versionCode 2`, car la refonte apporte une capacité utilisateur visible sans rupture de contrat.
- Ajouter une note de release Android et conserver l’historique existant ; aucun rebase destructif ni branche `codex`.
- Vérifier `test`, `lint`, `assembleDebug` et `assembleRelease` ; la signature officielle reste gérée par le workflow de release.

## Critères d’acceptation

1. Un utilisateur rattaché à plusieurs événements sait quel événement est actif depuis chaque écran opérationnel.
2. Il peut changer d’événement uniquement depuis Paramètres et voit les données se recharger sans mélange avec l’ancien événement.
3. Aucun écran opérationnel n’affiche de données statiques ou de données non contextualisées.
4. Un compte sans événement actif reçoit une instruction claire et ne peut pas effectuer d’écriture ambiguë.
5. Les tests couvrent le changement de contexte, la persistance, le rafraîchissement et les états principaux.
6. La release est versionnée, traçable et reproductible sans modification des sauvegardes.
