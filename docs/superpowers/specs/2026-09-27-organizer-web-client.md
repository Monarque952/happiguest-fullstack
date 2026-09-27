# HappiGuest — Portail Mariés et Organisateurs

## Statut

Spécification approuvée. Le socle initial est implémenté sur la branche `monarque/feat/organizer-portal` ; le client n'est pas encore déployé.

## Objectif

Créer un client web indépendant destiné aux mariés et aux organisateurs d'événements. Il complète le back-office opérateur existant sans le remplacer, ne modifie pas l'application Android et consomme uniquement l'API HappiGuest existante.

Le client doit rendre la préparation et le pilotage d'un événement compréhensibles sans formation, tout en restant suffisamment structuré pour gérer plusieurs événements et plusieurs membres d'équipe.

## État de la tranche initiale

Déjà implémenté : session HttpOnly avec renouvellement, garde de routes, sélection d'événement, dashboard, invitations, tables, lecture de l'équipe, archivage/restauration des événements, profil et changement de mot de passe, proxy API, états réseau, icône d'application et CI dédiée.

Limites contractuelles explicites : les mutations d'équipe ne sont pas exposées par le contrat backend actuel avec un `userId` exploitable, et les mutations d'invitations/tables restent soumises aux permissions globales ADMIN du backend. L'interface n'invente donc pas de boutons qui échoueraient ou contourneraient l'autorité serveur. La revue visuelle locale a été effectuée sur desktop et mobile ; une validation HTTP contre une API de test reste à faire avant déploiement.

## Périmètre fonctionnel initial

- connexion et déconnexion ;
- restauration de session ;
- sélection de l'organisation et de l'événement ;
- tableau de bord de l'événement courant ;
- consultation et gestion des invitations selon les permissions API ;
- consultation des invités et des tables ;
- statistiques événementielles ;
- gestion des membres de l'événement selon les permissions API ;
- paramètres de l'événement ;
- profil et changement de mot de passe ;
- états chargement, vide, erreur réseau, authentification expirée et réessai.

Le MVP ne comprend pas :

- un accès direct à PostgreSQL ;
- une nouvelle API parallèle ;
- une modification du backend métier non nécessaire au contrat ;
- la connexion ou le remplacement du client Android ;
- la gestion de contrôle d'accès opérateur en temps réel ;
- l'affichage libre de QR complets.

## Publics et autorisations

Le client cible principalement les membres événementiels autorisés par l'API : organisateur, propriétaire d'événement et administrateur d'organisation. Le serveur reste l'autorité finale sur l'identité, le rôle, l'appartenance, l'état du compte et les permissions.

Le client peut masquer une action non autorisée pour améliorer l'UX, mais chaque route et chaque mutation doivent aussi être refusées proprement par l'API. Un changement de rôle ou de membership doit être reflété sans faire confiance à un état local obsolète.

## Architecture cible

Créer une application indépendante dans `clients/web-organizer/` :

- Next.js et TypeScript ;
- Tailwind CSS ;
- shadcn/ui comme base de composants ;
- React Hook Form pour les formulaires ;
- TanStack Query pour les lectures, invalidations et états réseau ;
- client API typé aligné sur OpenAPI, sans duplication manuelle incontrôlée des DTO ;
- proxy serveur et cookies sécurisés selon le modèle du client web existant ;
- aucune dépendance au code interne de `clients/web` pendant le MVP.

Le client doit sélectionner l'événement avec `X-Event-ID` et utiliser les routes existantes documentées dans `BACKEND_INTEGRATION.md` et l'OpenAPI. Les réponses et erreurs doivent être mappées dans une couche API unique.

## Navigation initiale

- `/login` : authentification ;
- `/events` : choix de l'organisation et de l'événement ;
- `/events/[eventId]` : tableau de bord ;
- `/events/[eventId]/invitations` : invitations et invités ;
- `/events/[eventId]/tables` : tables et affectations ;
- `/events/[eventId]/team` : membres de l'événement ;
- `/events/[eventId]/settings` : réglages autorisés ;
- `/profile` : profil et changement de mot de passe ;
- `/403`, `/404` et écran d'erreur réseau : retours explicites et récupérables.

Les écrans doivent fonctionner avec un événement vide, un événement chargé partiellement et une API temporairement indisponible. Une erreur de lecture ne doit pas transformer des données déjà chargées en état vide.

## Direction visuelle approuvée

Direction « Wedding Command Center » : interface lumineuse, sobre et éditoriale, avec une hiérarchie typographique nette et des séparateurs fins. L'interface évite les cartes omniprésentes, les ombres décoratives et les gradients arbitraires.

Principes :

- grille régulière et symétrique ;
- contenu dense mais respirant ;
- layouts fluides mobile, tablette et desktop ;
- actions primaires explicites ;
- tableaux transformables en listes utilisables sur petit écran ;
- animations courtes uniquement pour les transitions, chargements et confirmations ;
- focus clavier visible et contrastes accessibles ;
- composants shadcn/ui adaptés au design plutôt que utilisés comme un thème par défaut.

Composants de base prévus : Button, Input, Label, Select, Dialog, Sheet, Table, Tabs, Badge, Alert, DropdownMenu, Sidebar, Breadcrumb, Skeleton, Toast et Pagination. Les composants doivent rester locaux au nouveau client jusqu'à preuve qu'un package partagé est réellement nécessaire.

## Sécurité et données sensibles

- aucun token dans `localStorage` ;
- cookies HttpOnly, Secure et SameSite adaptés à l'environnement ;
- aucune donnée d'identité ou de permission déduite d'un paramètre client ;
- aucun QR brut dans les logs, URLs ou messages d'erreur ;
- validation et affichage des erreurs API sans fuite de stack trace ;
- `X-Request-ID` propagé pour le diagnostic ;
- réauthentification ou redirection contrôlée en cas de session expirée ;
- mutations protégées par les contrats d'idempotence existants lorsque l'API l'exige.

## Critères d'acceptation

Le client ne sera considéré prêt pour une PR que si :

1. il est isolé de l'application web opérateur et du module Android ;
2. il compile en production avec TypeScript sans erreur ;
3. les routes protégées refusent une session absente ou insuffisante ;
4. la sélection d'événement transmet toujours le bon `X-Event-ID` ;
5. les états loading, empty, error et retry sont testés ;
6. les données existantes restent visibles lorsqu'un rafraîchissement échoue ;
7. les formulaires valident les erreurs métier renvoyées par l'API ;
8. l'interface reste utilisable sur mobile, tablette et desktop ;
9. aucun secret, token ou environnement de production n'est commité ;
10. la CI Android, Backend et le client web existant restent inchangées et vertes ;
11. aucune modification de données de production n'est effectuée pendant le développement ;
12. une revue visuelle et une revue du contrat API sont réalisées avant déploiement.

## Décision de déploiement

Le nouveau client sera d'abord livré par PR et validé hors production. Son domaine et son déploiement seront définis après validation fonctionnelle et CI. Aucun changement de production n'est inclus dans cette construction initiale.
