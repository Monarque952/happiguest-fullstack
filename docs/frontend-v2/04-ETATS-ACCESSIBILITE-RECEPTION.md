# 04 — États, accessibilité et critères de réception

## 1. Matrice d'états obligatoire

Tout écran métier doit être modélisé au minimum dans ces états :

| État | Attendu UX |
|---|---|
| `loading` | skeleton ou progression claire ; aucune mutation destructive |
| `ready` | données, contexte et actions autorisées |
| `empty` | explication honnête et prochaine action utile |
| `error` | message compréhensible, code de requête si disponible, retry borné |
| `forbidden` | permission insuffisante, aucune donnée révélée |
| `not-found` | ressource absente ou non visible, sans fuite d'existence |
| `session-expired` | tentative unique de refresh puis retour login avec destination |
| `network-offline` | lecture clairement datée ; mutation bloquée ou explicitement différée |
| `rate-limited` | attente et retry borné, jamais de boucle infinie |
| `conflict` | état serveur affiché, rechargement avant nouvelle mutation |
| `success` | confirmation utile et invalidation des données dépendantes |

Les parcours transactionnels ajoutent : `camera-unavailable`, `invalid-input`, `capacity-reached`, `already-used`, `revoked`, `payment-pending`, `payment-failed`, `consent-required` et `unsaved-changes`.

## 2. Scénarios d'erreur à dessiner explicitement

### Opérations

- caméra refusée par le navigateur ;
- code vide, illisible, non canonique ou expiré ;
- événement/session/porte non configuré ;
- décision `DENY` avec motif ;
- décision `REVIEW` avec intervention attendue ;
- réseau coupé après l'envoi ;
- double clic ou conflit d'idempotence ;
- session expirée pendant le contrôle.

### Organisateur

- brouillon incomplet ;
- publication refusée par une condition métier ;
- organisation sans événement ;
- membre déjà invité, expiré ou révoqué ;
- import CSV partiellement invalide ;
- devis expiré ;
- commande en attente, échouée, annulée ou à réconcilier ;
- capacité ou session en conflit.

### Invité

- lien inconnu, expiré, révoqué ou déjà traité ;
- consentement obligatoire ;
- RSVP fermé ou capacité atteinte ;
- réponse en attente puis confirmation serveur ;
- modification non autorisée.

## 3. Accessibilité cible

- navigation clavier complète ;
- ordre de focus logique et focus restauré après drawer/dialog ;
- labels persistants, jamais un placeholder comme seul label ;
- messages d'erreur associés au champ et annoncés ;
- contrastes vérifiés pour texte, bordures, focus et statuts ;
- zones tactiles d'au moins 44 × 44 px ;
- zoom 200 % sans perte d'action ni scroll horizontal involontaire ;
- responsive testé à 320, 360, 390, 768, 1024 et 1440 px ;
- préférence de mouvement réduit respectée ;
- lecteur d'écran : titres, régions, boutons, statuts et tableaux annoncés ;
- texte extensible d'au moins 30 % et noms de 120 caractères testés ;
- date, heure, devise et nombre affichés avec libellé explicite et locale cohérente.

## 4. Critères de sécurité UI

- le token UQR complet n'apparaît pas dans l'URL, le titre, le Referer, une télémétrie ou un message d'erreur ;
- les secrets et données financières sensibles ne sont jamais maquetés en clair ;
- les invitations, tickets et accréditations ne sont pas interchangeables visuellement ou fonctionnellement ;
- un retour navigateur ne peut pas afficher `PAID` sans confirmation serveur ;
- un état `ADMIT` n'est jamais affiché sur simple succès local ou hors ligne ;
- les données de l'événement précédent sont vidées au changement de contexte ;
- une permission refusée n'est pas contournée par masquage visuel seulement : le backend reste l'autorité.

## 5. Checklist de réception Figma

Le designer fournit pour chaque flow :

- chemin nominal complet ;
- tous les états de la matrice ;
- permission et rôle de chaque action ;
- données nécessaires et endpoint contractuel prévu ;
- comportement à 320/360/768/1024/1440 px ;
- variante zoom 200 % ou annotation de reflow ;
- navigation clavier et focus ;
- contenu long et traduction française ;
- erreurs, retry et conflits ;
- annotations de sécurité et confidentialité ;
- liens entre écran et identifiant de traçabilité.

## 6. Tests de réception après implémentation

La maquette ne clôt pas un écran. L'équipe frontend devra ensuite produire des preuves séparées :

1. test composant des états ;
2. typecheck, lint, tests et build du client concerné ;
3. capture ou inspection navigateur aux breakpoints ;
4. test clavier et lecteur d'écran ;
5. E2E positif et négatif avec backend ;
6. vérification CI sur le commit exact ;
7. vérification production uniquement après déploiement autorisé.
