# 01 — Brief produit et direction UX

## 1. Promesse produit

HappiGuest relie trois moments d'un même événement : préparer, accueillir et participer. L'interface doit faire comprendre cette continuité sans mélanger les responsabilités :

1. **Organiser** : configurer l'événement, les sessions, les invités, les droits et les commandes.
2. **Accueillir** : contrôler les entrées rapidement et de manière fiable sur le terrain.
3. **Participer** : ouvrir une invitation, répondre et retrouver uniquement les informations autorisées.

Le système doit toujours rendre visible le contexte actif (organisation, événement, session ou porte) et l'autorité de la décision (backend, statut serveur, rôle de l'utilisateur).

## 2. Principes UX directeurs

### Clarté avant densité

Chaque écran répond à une question principale. Un tableau de bord résume et oriente ; il ne remplace pas les écrans de gestion détaillés. Les actions dangereuses sont explicites, expliquées et confirmées.

### Contexte avant action

Avant toute mutation, l'utilisateur voit l'événement concerné, son rôle, l'état serveur et l'impact de l'action. Aucun identifiant d'événement implicite ne doit être deviné depuis l'URL ou un cache local.

### Le serveur décide

L'UI ne déduit jamais une permission, une admission, un paiement, une capacité ou un droit depuis une couleur, une animation ou un état optimiste. Elle affiche la décision reçue et la raison exploitable.

### Progressif, pas simpliste

Les premiers écrans montrent l'essentiel. Les options avancées apparaissent dans un niveau secondaire clairement nommé. La complexité métier reste accessible sans obliger un nouvel utilisateur à suivre une formation.

### Continuité multi-client

Les mêmes termes, statuts, icônes sémantiques et règles de confirmation doivent être reconnaissables dans les trois portails. La composition peut varier selon le contexte : le scanner est prioritaire et contrasté, le portail organisateur est explicatif, l'espace invité est rassurant et minimal.

## 3. Publics et besoins

| Persona | Objectif | Risque UX principal | Réponse de conception |
|---|---|---|---|
| Organisateur | Préparer et publier un événement sans assistance | Ne pas savoir ce qui est prêt ou bloqué | progression, statuts, prévisualisation et prochaines actions |
| Responsable événement | Déléguer et suivre l'exploitation | Confondre rôle, événement et zone | contexte permanent, permissions lisibles, journal d'activité |
| Agent de contrôle | Décider en quelques secondes à l'entrée | Erreur de lecture, réseau ou double action | scanner prioritaire, décision ADMIT/DENY/REVIEW très visible |
| Superviseur | Corriger, auditer et gérer les incidents | Annuler une admission par erreur | historique, motif obligatoire, confirmation et audit |
| Invité | Comprendre l'invitation et répondre | Lien expiré, information ambiguë | parcours mobile direct, langage non technique, statut explicite |
| Administrateur plateforme | Superviser plusieurs organisations | Exposition excessive de données | séparation claire des périmètres et actions privilégiées |

## 4. Direction visuelle à transmettre au designer

Le site public fournit le ton de marque, pas un gabarit à recopier. Les portails métier doivent développer une expression produit cohérente :

- surfaces claires, structure plate et lignes nettes ;
- violet HappiGuest comme accent d'action, jamais comme unique signal de statut ;
- titres forts, texte secondaire lisible et espace généreux ;
- panneaux fonctionnels plutôt que cartes décoratives imbriquées ;
- une navigation stable et un contexte visible ;
- animations courtes, utiles et désactivables avec `prefers-reduced-motion` ;
- scanner et décisions terrain traités comme une interface critique, non comme une page marketing.

Le designer peut explorer la typographie, la composition, les illustrations, les transitions et les proportions tant que ces invariants restent respectés.

## 5. Ce qui ne doit pas être inventé

- aucun prix, délai, statut de paiement ou avantage commercial non confirmé ;
- aucun ticket, pass, accréditation ou export présenté comme disponible tant que le contrat backend n'existe pas ;
- aucun deuxième QR pour une invitation RSVP avec droit d'entrée ;
- aucun succès de paiement ou d'admission simulé par le navigateur ;
- aucun contact direct avec PawaPay ; le Web consomme le contrat HappiGuest/FairScale ;
- aucun PDF, PNG, JPEG ou WebP final généré ou stocké par le serveur ;
- aucun QR brut, token porteur, secret, PAN, CVV ou donnée inutile dans l'interface.

## 6. Priorité de conception

1. Système partagé et authentification.
2. Portail Opérations et scanner terrain.
3. Invitations, import et capacité.
4. Portail Organisateur et publication.
5. Commerce via FairScale.
6. Guest Web / PWA et RSVP.
7. Billetterie, pass, accréditations et opérations élargies.
8. Rendu local et catalogue des 30 masters Figma.
