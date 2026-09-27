# HappiGuest Organizer — design de finalisation V1

## Objectif

Finaliser le client web Organizer pour permettre à un organisateur de préparer et piloter un événement réel depuis un navigateur, sans reconstruire l’application, sans régression du back-office opérateur et sans connexion directe à PostgreSQL.

Le client restera un consommateur API-first. Les permissions, les transitions métier, les limites de capacité et la cohérence des données resteront décidées par le backend.

## Périmètre V1

### Authentification et compte

- connexion par nom d’utilisateur ;
- cookies HttpOnly isolés (`hgo_*`) ;
- refresh, logout et gestion des sessions expirées ;
- changement volontaire de mot de passe ;
- parcours obligatoire pour `mustChangePassword=true` ;
- routes privées protégées avant rendu du contenu sensible.

### Événements

- liste des événements accessibles ;
- création d’un événement pour un acteur authentifié autorisé par l’organisation côté serveur ;
- sélection et changement d’événement ;
- tableau de bord par événement ;
- paramètres, archivage et restauration ;
- contexte événement transmis à chaque requête métier.

### Invitations et invités

- recherche et pagination serveur ;
- création avec un `qrValue` existant, opaque, exact et jamais généré par le client ;
- détail et modification d’une invitation ;
- conservation des IDs Guest existants ;
- ajout, renommage, suppression et réordonnancement des invités ;
- téléphone, notes, type et capacité ;
- attribution et retrait de table ;
- blocage, déblocage et annulation avec confirmation ;
- affichage des QR limité aux permissions renvoyées par l’API.

### Tables

- liste paginée par l’API, avec une borne maximale serveur si le contrat l’impose ;
- création, modification et suppression contrôlée ;
- affichage des invitations affectées et des places assignées ;
- navigation vers les invitations d’une table.

### Équipe

- liste des membres de l’événement ;
- recherche d’utilisateurs via un répertoire serveur minimal et autorisé, sans saisie obligatoire d’UUID ;
- ajout, rôle événementiel, expiration et révocation ;
- confirmations et messages d’erreur pour les actions sensibles.

### Pilotage

- statistiques événementielles ;
- historique des check-ins et refus accessible selon permission ;
- activité récente utile à l’organisateur ;
- filtres et pagination serveur ;
- aucun export volumineux dans le navigateur pendant cette V1.

## Contraintes techniques

- aucun changement destructif de base de données ;
- aucune suppression ou modification de données de production pendant les tests ;
- aucune nouvelle dépendance lourde sans justification ;
- aucun chargement global non paginé d’invitations, membres, tables ou historiques ;
- les recherches utilisent les paramètres API et non un filtrage complet côté navigateur ;
- les agrégations et statistiques restent côté backend/PostgreSQL ;
- le client conserve les données déjà affichées lors d’une erreur réseau et propose `Réessayer` ;
- les mutations utilisent les contrats API existants, les IDs stables et les requêtes idempotentes lorsqu’elles sont prévues ;
- le design existant est conservé et reste responsive sans débordement ;
- aucune modification du scanner Android, des FakeRepository Android ou de la connexion Android au backend.

## Contrats backend à vérifier ou compléter

Le client réutilisera les routes existantes. Si un besoin V1 ne possède pas de contrat suffisant, seuls les ajouts ciblés suivants pourront être réalisés :

- création d’événement exposée au contexte d’organisation autorisé ;
- recherche d’utilisateurs limitée au répertoire nécessaire à la gestion d’équipe ;
- modification d’événement si absente ;
- pagination et filtres d’historique si absents ;
- DTO d’invitation permettant une édition sûre des invités et de la table.

Tout ajout backend devra avoir ses tests HTTP/RBAC et ne devra pas modifier les règles de sécurité existantes.

## Tests et validation

- tests unitaires des helpers de formulaire, pagination, session et mapping d’erreurs ;
- tests de composants pour les formulaires et confirmations sensibles ;
- tests API/HTTP des nouveaux contrats et permissions ;
- tests E2E des parcours connexion, événement, invitation, table, équipe et session expirée ;
- typecheck, lint, tests, build et image Docker ;
- smoke test production non destructif sur `/health`, `/ready`, login sans secret exposé et routes publiques ;
- aucune fusion dans `main` si une validation critique échoue.

## Découpage de livraison

1. fondations de session, navigation et composants d’état ;
2. événements et tableau de bord ;
3. invitations, invités et tables ;
4. équipe et contrats de répertoire ;
5. historique, activité et pagination ;
6. tests E2E, responsive et durcissement ;
7. validation de production et intégration contrôlée dans `main`.

Chaque lot doit être livrable, testé et commité séparément.

## Conditions d’arrêt

La livraison est arrêtée et signalée comme non prête si :

- un écran déclenche une opération lourde ou non paginée ;
- une permission est décidée uniquement par le frontend ;
- un QR est transformé, généré ou exposé sans permission ;
- un Guest existant perd son identité ;
- une erreur réseau est présentée comme une liste vide ;
- une migration destructive ou une manipulation de production est nécessaire ;
- un test critique, un build ou un smoke test échoue ;
- le client Organizer ou le back-office régressent.

La V1 est terminée uniquement lorsque tous les parcours du périmètre sont fonctionnels, testés, responsive, déployables et que `main` correspond exactement à la version validée.
