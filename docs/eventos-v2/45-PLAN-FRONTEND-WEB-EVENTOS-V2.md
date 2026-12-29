# 45 — Plan complet de construction du frontend Web EventOS V2

**Version :** 1.0.0  
**Date :** 29 décembre 2026  
**Référence de code auditée :** `main@77e3b6415a3fa759ca9d8df7f4072176cae6586c`  
**Périmètre :** `clients/web`, `clients/web-organizer`, `clients/web-guest` et leurs contrats consommés  
**Hors périmètre :** modification du site public `clients/web-marketing`, backend, Android et intégration directe PawaPay

## 1. Décision et état initial

Le frontend Web V1 existe déjà sous la forme de quatre clients distincts :

| Client | Rôle | État constaté |
|---|---|---|
| `clients/web` | portail Opérations / administration | base V1 exploitable ; couverture V2 incomplète |
| `clients/web-organizer` | préparation organisateur | base fonctionnelle ; commerce et V2 partiels |
| `clients/web-guest` | RSVP et expérience invité | RSVP de base présent ; espace invité V2 incomplet |
| `clients/web-marketing` | site public | référence éditoriale et visuelle ; non modifié par ce plan |

Le frontend Web ne doit donc pas être réécrit. Il doit être complété progressivement à partir des contrats backend stabilisés, sans inventer d’API, de données, de prix ou de modèles graphiques.

La matrice EventOS V2 reste la source de vérité pour les phases produit. Le chiffre global de progression n’est pas un pourcentage de frontend : il inclut le backend, Android, l’exploitation et les dépendances externes. Il ne peut pas servir seul à déclarer un client Web terminé.

## 2. Principes non négociables

1. Le backend demeure l’autorité pour l’organisation, l’événement, les rôles, les quotas, les capacités, les paiements, les réservations et les admissions.
2. Aucun client Web ne contacte PawaPay. Le frontend consomme uniquement le contrat HappiGuest/FairScale prévu.
3. Aucun endpoint fictif, état simulé ou paiement marqué comme réussi depuis un simple retour navigateur.
4. Aucun PDF, PNG, JPEG ou WebP final ne doit être généré, stocké, mis en cache ou journalisé par le serveur. Le rendu final est local à l’appareil client.
5. Un seul QR UQR opaque HTTPS est utilisé pour le RSVP et l’accès lorsque le droit d’entrée existe.
6. Toute mutation sensible doit gérer l’idempotence, les erreurs réseau, les permissions et les conflits.
7. Le site public reste inchangé et sert de référence visuelle et éditoriale pour les autres clients.
8. Une branche ou une PR ne couvre qu’une tranche testable et réversible. Aucun worktree ou branche temporaire ne reste après fusion validée.

## 3. Matrice de couverture actuelle

| Domaine | Opérations | Organisateur | Invité/PWA | État cible |
|---|---|---|---|---|
| Authentification et session | présent | présent | lien invité | harmoniser et qualifier |
| Multi-événement | présent | présent | événement du lien | qualifier isolation et transitions |
| Invitations V1 | présent | présent | lecture | préserver et compléter |
| Import V2 / groupes / quotas | absent ou partiel | absent | non applicable | construire |
| RSVP et consentement versionné | partiel | partiel | RSVP de base | construire de bout en bout |
| UQR RSVP / accès | fondation scanner | intégration partielle | lecture RSVP | terminer et tester UQR-01..16 |
| Scanner / check-in | présent | lien accès | non applicable | qualifier terrain et concurrence |
| Zones, portes, sessions | partiel | partiel | information | construire l’expérience complète |
| Billets / pass / accréditations | absent | absent | absent | construire après P4 |
| Commerce / commandes / FairScale | absent ou partiel | page commerce initiale | absent | intégrer le contrat officiel |
| Réservations / ressources / prestataires | absent | absent | absent | construire après P5 backend |
| Analytics V2 | dashboard V1 | absent ou partiel | absent | compléter par rôle |
| Rendu local Figma | absent | absent | absent | bloqué jusqu’à livraison Figma |
| Responsive et accessibilité | base présente | base présente | base présente | audit multi-client requis |

Les mentions « présent » décrivent l’existence de routes et de composants dans le dépôt, pas une validation complète de production.

## 4. Phasage détaillé

### F0 — Baseline et gouvernance frontend

**Objectif :** disposer d’un inventaire exact avant toute construction.

**Travaux :**

- figer la liste des routes Web et des endpoints réellement consommés ;
- vérifier les contrats OpenAPI utilisés par chaque service TypeScript ;
- cartographier chaque rôle, permission, événement et organisation ;
- recalculer la matrice de progression depuis le commit courant ;
- identifier les composants dupliqués entre les portails ;
- définir les règles communes de session, erreur, réessai et idempotence ;
- créer une matrice de traçabilité par fonctionnalité.

**Livrables :** inventaire des routes, inventaire API, matrice RBAC, matrice de traçabilité et backlog frontend priorisé.

**Gate F0 :** aucune fonctionnalité ne commence sans contrat API et critère d’acceptation identifiés.

### F1 — Socle frontend partagé et harmonisation technique

**Objectif :** rendre les trois portails métier cohérents sans toucher au site public.

**Travaux :**

- centraliser les tokens visuels compatibles avec le site public ;
- harmoniser typographie, couleurs, focus, espacements et icônes ;
- uniformiser login, session persistante, logout, expiration et changement de mot de passe ;
- créer les composants communs d’états `loading`, `empty`, `error`, `forbidden`, `offline` et `retry` ;
- harmoniser les layouts, header, sidebar, navigation mobile et sélecteur d’événement ;
- garantir le clavier, le contraste, le focus visible et le zoom 200 % ;
- conserver les spécificités métier de chaque rôle.

**Livrables :** design tokens métier, composants communs documentés, règles de navigation et tests de non-régression visuelle.

**Gate F1 :** les parcours existants V1 restent fonctionnels sur les trois clients.

### F2 — Portail Opérations : fondation terrain

**Objectif :** rendre le portail Web utilisable seul sur le terrain.

**Travaux :**

- finaliser le scanner caméra navigateur et la saisie manuelle ;
- résoudre un UQR sans exposer le token dans l’URL, les logs ou les erreurs ;
- afficher clairement `ADMIT`, `DENY` et `REVIEW` ;
- gérer session, porte, zone et contexte opérateur ;
- ajouter la confirmation, le refus motivé et le reverse check-in ;
- afficher capacité restante, statut RSVP et raisons d’un refus ;
- sécuriser les retries et les doubles clics ;
- gérer réseau lent, perte réseau, expiration de session et reprise ;
- fournir un historique filtrable et un audit compréhensible.

**Livrables :** parcours `/events/{eventId}/access` complet, états d’admission, journal opérateur, tests négatifs RBAC et tests d’idempotence.

**Gate F2 :** un agent peut contrôler un invité avec caméra ou saisie manuelle ; aucune admission n’est décidée localement sans réponse serveur.

### F3 — Portail Opérations : invitations, capacité et import V2

**Objectif :** administrer des invitations réelles sans opérations manuelles hors système.

**Travaux :**

- ajouter l’import CSV avec prévisualisation puis commit ;
- afficher les erreurs ligne par ligne sans perdre le fichier local ;
- gérer déduplication par événement, groupes et quotas ;
- afficher et modifier les politiques RSVP ;
- afficher les consentements et leur version ;
- gérer les liens UQR et leurs statuts sans exposer le bearer ;
- mettre à jour tables, capacité et affectations ;
- afficher les analytics d’import, RSVP, admissions et refus.

**Livrables :** importateur complet, écrans d’erreurs et de résultat, tests d’idempotence et isolation inter-événement.

**Gate F3 :** un import rejoué ne crée ni doublon, ni consommation de quota supplémentaire, ni credential supplémentaire.

### F4 — Portail Organisateur : préparation et publication

**Objectif :** permettre à un organisateur de préparer et publier son événement sans assistance technique.

**Travaux :**

- compléter onboarding organisation/événement ;
- clarifier brouillon, publication, archivage et restauration ;
- compléter configuration de sessions, lieux, zones et portes ;
- terminer équipe, memberships, délégations et permissions ;
- importer et gérer les invitations ;
- configurer RSVP, consentements, capacités et quotas ;
- afficher les liens publics et le statut d’exploitation ;
- fournir des confirmations, prévisualisations et erreurs métier explicites.

**Livrables :** parcours organisateur complet, y compris état vide et reprise après erreur.

**Gate F4 :** un organisateur autorisé peut créer, configurer, publier et exploiter un événement sans accès au portail Opérations.

### F5 — Commerce Web et FairScale

**Objectif :** intégrer le commerce sans contact direct avec PawaPay.

**Travaux :**

- afficher catalogue, offre, devise, prix snapshot et conditions ;
- présenter les devis et leur expiration ;
- créer et suivre une commande idempotente ;
- rediriger ou initialiser le parcours FairScale selon le contrat ;
- afficher uniquement l’état confirmé par webhook/serveur ;
- traiter échec, expiration, annulation, remboursement et réconciliation ;
- afficher crédits, consommations et compensations ;
- séparer clairement réservation gratuite et commande payante.

**Livrables :** écrans commerce organisateur, états de commande, journal technique non sensible et tests de répétition/désordre des événements.

**Gate F5 :** aucun retour navigateur seul ne marque une commande payée ; aucune donnée PawaPay n’apparaît dans HappiGuest.

### F6 — Guest Web / PWA : espace invité complet

**Objectif :** fournir une expérience invité autonome, simple et mobile.

**Travaux :**

- enrichir la page d’invitation et le RSVP ;
- permettre modification ou annulation selon la politique publiée ;
- afficher sessions, horaires, lieu, consignes et statut ;
- afficher les billets/pass lorsque le droit correspondant existe ;
- utiliser le même UQR pour RSVP et accès, sans deuxième token ;
- gérer confirmation, consentement, expiration et invitation inconnue ;
- conserver uniquement le shell PWA, jamais les réponses métier sensibles ;
- produire des messages compréhensibles pour un invité non formé.

**Livrables :** parcours invité complet, responsive mobile, tests UQR et tests de confidentialité.

**Gate F6 :** un invité peut ouvrir son lien, comprendre son statut, répondre et retrouver les informations autorisées sans compte opérateur.

### F7 — Billetterie, pass et opérations élargies

**Objectif :** exposer les capacités P5 dans les clients Web.

**Travaux :**

- catégories et tarifs de billets ;
- capacité et réservation ;
- émission de billet gratuit ou après paiement confirmé ;
- credential UQR de billet ;
- transfert selon politique ;
- annulation et remboursement selon contrat ;
- contrôle et admission du billet ;
- tâches, prestataires et ressources ;
- synthèse opérationnelle par événement et session.

**Livrables :** modules Organisateur, Opérations et Invité raccordés aux routes backend P5.

**Gate F7 :** aucune émission de billet payant avant confirmation serveur et aucun dépassement de capacité sous concurrence.

### F8 — Rendu local et catalogue Figma

**Objectif :** permettre les exports finaux sans fichier serveur.

**Précondition bloquante :** livraison vérifiée des 30 masters Figma et 77 frames prescrits par le document 31.

**Travaux :**

- importer les modèles validés, sans inventer de substitut ;
- mapper chaque modèle à un type de droit autorisé ;
- rendre localement depuis un payload métier JSON autorisé ;
- sauvegarder et partager uniquement depuis l’appareil utilisateur ;
- vérifier QR, ratio, compression, lisibilité et confidentialité ;
- tester les scénarios sans double facturation et sans génération serveur.

**Livrables :** catalogue versionné, renderer Web local, previews, tests NS-01..10 et CAT-01..07.

**Gate F8 :** aucune image ou archive finale n’est créée dans l’API, un worker, un bucket, un CDN, un cache ou un backup serveur.

### F9 — Qualification globale et mise en production contrôlée

**Objectif :** démontrer que les clients fonctionnent ensemble en conditions réelles.

**Travaux :**

- exécuter les E2E authentifiés multi-client ;
- exécuter les tests négatifs tenant, rôle, événement, UQR et capacité ;
- tester 320 px, 360 px, tablette, desktop et zoom 200 % ;
- tester clavier, lecteur d’écran, contraste et focus ;
- tester réseau lent, coupure et reprise ;
- tester plusieurs portes et plusieurs scanners concurrents ;
- produire captures et preuves sur navigateurs et appareils représentatifs ;
- valider CI sur le commit exact, fusion, puis CI post-fusion ;
- déployer progressivement avec monitoring et rollback vérifié.

**Gate F9 :** tous les critères techniques, opérationnels, juridiques et d’exploitation requis par P6 sont prouvés. Un pourcentage de code ne suffit pas à obtenir le GO.

## 5. Matrice de traçabilité obligatoire

Chaque ligne du backlog frontend doit avoir les colonnes suivantes :

| ID | Phase | Exigence métier | Endpoint/contrat | Client | Route | Rôle | États UI | Test positif | Test négatif | Responsive/a11y | Preuve CI | Preuve production | Statut |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|

Règle : une ligne ne passe à `VALIDATED` que lorsque toutes les colonnes obligatoires sont remplies. `READY_FOR_REVIEW` signifie que le code est présent mais que la preuve finale manque. `BLOCKED_EXTERNAL` doit toujours nommer la dépendance externe précise.

## 6. Definition of Done d’un écran

Un écran est terminé uniquement si :

- son contrat API est documenté et vérifié ;
- ses permissions sont imposées par le backend et reflétées dans l’UI ;
- il possède des états chargement, vide, erreur, interdit et réessai ;
- les mutations sont idempotentes lorsqu’elles sont sensibles ;
- le bouton de retour, le rafraîchissement et la session expirée sont gérés ;
- aucun token, QR brut, secret ou donnée financière sensible n’est exposé ;
- il fonctionne à 320 px et au zoom 200 % ;
- clavier, focus et lecteur d’écran sont acceptables ;
- lint, typecheck, tests et build passent ;
- le parcours a été vérifié dans le navigateur ou sur appareil réel ;
- la preuve est attachée à la PR et à la matrice de suivi.

## 7. Gouvernance Git et livraison

Pour chaque phase :

1. créer une branche courte dédiée à une tranche cohérente ;
2. documenter le contrat et les critères avant le code ;
3. implémenter les tests positifs et négatifs avec le composant ;
4. exécuter les vérifications locales ;
5. ouvrir une PR unique et réversible ;
6. attendre une CI verte sur le head exact ;
7. fusionner dans `main` ;
8. vérifier la CI post-fusion et le SHA réellement déployé ;
9. supprimer la branche et le worktree après validation ;
10. mettre à jour la matrice et le journal de décision.

Aucune branche expérimentale, aucun worktree temporaire et aucun prototype HTML ne doit être conservé comme fonctionnalité de production après fusion.

## 8. Ordre recommandé d’exécution

L’ordre de travail est :

1. F0 — baseline et matrice ;
2. F1 — socle partagé ;
3. F2 — opérations terrain ;
4. F3 — invitations V2 et import ;
5. F4 — organisateur ;
6. F5 — commerce FairScale ;
7. F6 — Guest Web / PWA ;
8. F7 — billetterie et opérations élargies ;
9. F8 — rendu local après livraison Figma ;
10. F9 — qualification et rollout.

Cet ordre respecte la dépendance backend-first : le frontend ne doit pas créer de logique métier concurrente du backend et ne doit pas consommer des contrats encore instables.

## 9. Critère de clôture du frontend Web

Le frontend Web sera déclaré terminé uniquement lorsque :

- les trois portails métier couvrent les parcours V2 autorisés ;
- chaque capacité possède une route, un état UI et une preuve de test ;
- les contrats FairScale sont consommés sans contact PawaPay ;
- UQR-01..16 et les tests de fuite de token sont passés ;
- les tests d’isolation et de permissions sont passés ;
- le responsive et l’accessibilité sont vérifiés sur les tailles prévues ;
- le rendu local respecte les contraintes Figma et zéro fichier serveur ;
- les E2E Web/Android/backend sont réussis ;
- la CI est verte sur le commit fusionné ;
- la version déployée correspond exactement au commit validé ;
- les preuves d’exploitation, de rollback, de restauration et de production sont disponibles.

Avant ces conditions, le statut correct est `IN_PROGRESS`, `READY_FOR_REVIEW` ou `BLOCKED_EXTERNAL`, jamais « frontend terminé ».
