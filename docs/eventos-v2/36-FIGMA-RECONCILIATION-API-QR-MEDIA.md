# 36 — Réconciliation Figma : exploitation actuelle, Android et QR unifié V2

**État : maquettes et cartographie de référence, 8 novembre 2026. Aucune route proposée n'est réputée implémentée sans vérification dans le code et OpenAPI.**

**Fichier Figma** : https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt

## Précaution majeure : plusieurs surfaces coexistent

Le dépôt contient une V1 et un blueprint V2 ; les écrans documentés ne sont pas équivalents à des fonctionnalités déjà exécutables. Ne jamais remplacer une fonctionnalité V1 en supposant que son équivalent V2 est prêt.

- **Page 26** — opérations existantes/compatibilité : invitations, QR historiques, blocage, annulation, admissions, opérateurs, audit, tables. Construire les adaptations d'interface en observant d'abord les contrôleurs/DTOs réels.
- **Page 27** — cas Android et invité : mission, scan, admissions partielles, timeout ambigu, permissions caméra, fermeture et état de compte. Chaque décision vient du serveur.
- **Page 29** — cible V2 : un seul QR HTTPS opaque pour RSVP public + scanner authentifié ; rendu des pièces uniquement sur client. Les maquettes 29A–29P ne sont pas des preuves de livraison technique.
- **Page 25** — variantes critiques 320/360 px à intégrer au test responsive. La simple présence de ces spécimens ne prouve pas le comportement à 200 % de zoom en navigateur.

## A. Différence impérative entre QR actuel et QR V2

| Sujet | API actuelle (à inventorier) | Contrat V2 cible |
|---|---|---|
| QR historique | Conserver les valeurs existantes compatibles | URL HTTPS canonique opaque unique pour chaque credential logique RSVP/admission |
| Page invité | Consultation/RSVP selon accès autorisé | Consultation et RSVP uniquement, aucun check-in public |
| Scanner Android | Authentification et contrôle de mission | Parseur URL allowlist, résolution protégée avec événement, session, porte et agent |
| Admission | Ne pas remplacer les décisions V1 sans migration | ADMIT/DENY/REVIEW confirmés via serveur et transaction atomique |
| Rendu documentaire | Ne pas utiliser les fichiers V1 comme source d'autorité V2 | PDF/PNG/JPEG/WebP fabriqués sur l'appareil ; aucun binaire personnalisé serveur |
| Reprise | Vérifier statut serveur après interruption | Même identifiant logique, pas de double émission, paiement ni admission |

### Parcours de référence vérifiables dans Figma

- [Cartographie 08 — QR public et contrôle d'accès](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-6263) (11 étapes).
- [Cartographie 09 — Rendu local](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-6333) (5 étapes).

## B. Inventaire des vrais cadres ajoutés

### 26 — Exploitation réelle · Contrat API actuel — 20 cadres

| Code | Surface / écran | Figma |
|---|---|---|
| `26A` | DESKTOP / QR préexistant : liste | [157:301](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-301) |
| `26B` | DESKTOP / Créer invitation QR existant | [157:444](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-444) |
| `26C` | DESKTOP / QR en doublon | [157:585](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-585) |
| `26D` | DESKTOP / Détail d'invitation | [157:728](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-728) |
| `26E` | DESKTOP / Bloquer une invitation | [157:871](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-871) |
| `26F` | DESKTOP / Débloquer une invitation | [157:1014](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-1014) |
| `26G` | DESKTOP / Annulation définitive | [157:1157](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-1157) |
| `26H` | DESKTOP / Historique admissions et refus | [157:1300](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-1300) |
| `26I` | DESKTOP / Détail d'un check-in | [157:1443](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-1443) |
| `26J` | DESKTOP / Reverse check-in | [157:1586](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-1586) |
| `26K` | DESKTOP / Comptes et rôles | [157:1729](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-1729) |
| `26L` | DESKTOP / Créer ou modifier opérateur | [157:1872](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-1872) |
| `26M` | DESKTOP / Désactiver opérateur | [157:2013](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-2013) |
| `26N` | DESKTOP / Journal d'audit | [157:2156](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-2156) |
| `26O` | DESKTOP / Tables et capacités | [157:2299](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-2299) |
| `26P` | DESKTOP / Suppression table liée | [157:2442](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-2442) |
| `26Q` | DESKTOP / Sélection événement | [157:2585](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-2585) |
| `26R` | DESKTOP / Membership révoquée | [157:2728](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-2728) |
| `26S` | DESKTOP / Fermeture opérationnelle | [157:2871](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-2871) |
| `26T` | DESKTOP / Timeout admission ambiguë | [157:3014](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-3014) |

### 27 — Android terrain et cas limites invités — 20 cadres

| Code | Surface / écran | Figma |
|---|---|---|
| `27A` | ANDROID / Sélection d'événement autorisé | [157:4439](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-4439) |
| `27B` | ANDROID / Scanner un QR opaque existant | [157:4520](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-4520) |
| `27C` | ANDROID / Choisir la quantité à admettre | [157:4605](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-4605) |
| `27D` | ANDROID / Admission confirmée | [157:4696](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-4696) |
| `27E` | ANDROID / Refus avec motif | [157:4780](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-4780) |
| `27F` | ANDROID / Réseau interrompu | [157:4864](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-4864) |
| `27G` | ANDROID / Réponse d'admission inconnue | [157:4948](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-4948) |
| `27H` | ANDROID / Invitation bloquée | [157:5032](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-5032) |
| `27I` | ANDROID / Invitation annulée | [157:5116](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-5116) |
| `27J` | ANDROID / Double lecture concurrente | [157:5200](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-5200) |
| `27K` | ANDROID / Mon historique d'agent | [157:5284](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-5284) |
| `27L` | ANDROID / Supervision des passages | [157:5365](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-5365) |
| `27M` | ANDROID / Caméra refusée | [157:5446](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-5446) |
| `27N` | ANDROID / Compte désactivé | [157:5530](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-5530) |
| `27O` | ANDROID / Changement de mot de passe requis | [157:5614](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-5614) |
| `27P` | ANDROID / Préparation T-2h | [157:5698](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-5698) |
| `27Q` | ANDROID / Clôture de mission | [157:5779](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-5779) |
| `27R` | MOBILE / Rechercher une invitation | [157:5860](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-5860) |
| `27S` | MOBILE / Accès invité expiré | [157:5931](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-5931) |
| `27T` | MOBILE / Invitation de groupe | [157:6012](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-6012) |

### 29 — QR unifié, RSVP et rendu local · Flux spécialisés — 16 cadres

| Code | Surface / écran | Figma |
|---|---|---|
| `29A` | WEB MOBILE / Invitation accessible | [157:3158](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-3158) |
| `29B` | WEB MOBILE / Réponse partielle | [157:3239](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-3239) |
| `29C` | WEB MOBILE / Consultation après date limite | [157:3320](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-3320) |
| `29D` | WEB MOBILE / Cette invitation n'est plus accessible | [157:3401](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-3401) |
| `29E` | WEB MOBILE / Séance non disponible | [157:3476](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-3476) |
| `29F` | WEB MOBILE / Préparer un export local | [157:3551](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-3551) |
| `29G` | WEB MOBILE / Choisir où enregistrer | [157:3632](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-3632) |
| `29H` | WEB MOBILE / Fichier enregistré | [157:3713](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-3713) |
| `29I` | WEB MOBILE / Export interrompu | [157:3794](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-3794) |
| `29J` | ANDROID / Lecture en vérification | [157:3875](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-3875) |
| `29K` | ANDROID / Accès autorisé | [157:3956](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-3956) |
| `29L` | ANDROID / Accès refusé | [157:4037](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-4037) |
| `29M` | ANDROID / Contrôle à examiner | [157:4118](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-4118) |
| `29N` | ANDROID / Pas de décision hors ligne | [157:4199](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-4199) |
| `29O` | ANDROID / Droit déjà utilisé | [157:4280](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-4280) |
| `29P` | WEB DESKTOP / Prévisualisation sans émission | [157:4361](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-4361) |

### 25 — Responsive 320/360 · Tests de largeur et accessibilité — 20 cadres

| Code | Surface / écran | Figma |
|---|---|---|
| `RESP-AUTH-320` | MOBILE / Créer son compte | [150:16](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-16) |
| `RESP-AUTH-360` | MOBILE / Créer son compte | [150:82](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-82) |
| `RESP-ORG-320` | MOBILE / Créer l'organisation | [150:148](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-148) |
| `RESP-ORG-360` | MOBILE / Créer l'organisation | [150:214](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-214) |
| `RESP-EVENT-320` | MOBILE / Définir un événement | [150:280](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-280) |
| `RESP-EVENT-360` | MOBILE / Définir un événement | [150:346](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-346) |
| `RESP-RSVP-320` | MOBILE / Réponse familiale | [150:412](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-412) |
| `RESP-RSVP-360` | MOBILE / Réponse familiale | [150:478](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-478) |
| `RESP-TICKET-320` | MOBILE / Acheter un billet | [150:544](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-544) |
| `RESP-TICKET-360` | MOBILE / Acheter un billet | [150:610](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-610) |
| `RESP-EXPORT-320` | MOBILE / Exporter localement | [150:676](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-676) |
| `RESP-EXPORT-360` | MOBILE / Exporter localement | [150:742](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-742) |
| `RESP-SCAN-320` | MOBILE / Contrôle d'accès | [150:808](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-808) |
| `RESP-SCAN-360` | MOBILE / Contrôle d'accès | [150:874](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-874) |
| `RESP-IMPORT-320` | MOBILE / Vérifier un fichier CSV | [150:940](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-940) |
| `RESP-IMPORT-360` | MOBILE / Vérifier un fichier CSV | [150:1006](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-1006) |
| `RESP-REPORT-320` | MOBILE / Consulter un rapport | [150:1072](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-1072) |
| `RESP-REPORT-360` | MOBILE / Consulter un rapport | [150:1138](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-1138) |
| `RESP-AGENCY-320` | MOBILE / Délégation agence | [150:1204](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-1204) |
| `RESP-AGENCY-360` | MOBILE / Délégation agence | [150:1270](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-1270) |

## C. Sources techniques et ordre de vérité

1. L'OpenAPI et le code en place dans `backend/src/main/resources/openapi/happiguest.yaml` et les applications existantes établissent ce qui fonctionne actuellement ; **ne pas déduire des routes manquantes d'une maquette**.
2. `11-API-CONTRACTS-BLUEPRINT.md` est une **proposition**, pas un inventaire de routes déployées. Toute route candidate doit être confrontée au code au moment d'implémenter.
3. `32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md` définit la cible QR V2, notamment le traitement différencié selon lecteur.
4. `30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md` interdit stockage, cache, génération, CDN, backup ou jobs serveur contenant des documents personnalisés.
5. `09-UX-FLOWS.md`, `23-DESIGN-SYSTEM-NORMATIF.md` et `28-PARCOURS-METIER-COMPLETS.md` définissent les états et contrôles UI.

## D. Critères de passage vers le code

- Pour chaque lien Figma, documenter composant existant réutilisé, contrat API réel, état de chargement, contrôle de permission, reprise, erreur et test automatisé avant de déclarer l'écran implémenté.
- L'essai Figma n'exécute aucun paiement, admission, envoi réel, révocation, génération de PDF, ni capture caméra.
- Le QR Figma est un **placeholder** non scannable ; Codex doit créer la valeur canonique côté domaine autorisé et rendre le symbole localement.
- Les faux statuts SUCCESS/ADMIT ne peuvent pas être déclenchés par une transition locale de prototype ; leur source d'autorité est le backend.
- Privilégier une implémentation par tranche fonctionnelle après gate P1 (sécurité tenant, authentification, audit), puis parcours P2/P3/P4/P5.

## E. Traçabilité

- `33-FIGMA-ECRANS-CODEX.md` — inventaire 343 écrans métier de base.
- `34-FIGMA-ETATS-CRUD-ET-PROTO.md` — 212 variantes d'états et 160 vues CRUD desktop/mobile.
- `35-FIGMA-TEMPLATES-MANIFEST.md` — 30 masters / 77 cadres documentaires.
- `37-CODEX-CONTRATS-UX-ET-RECETTE.md` — points d'entrée, machines d'état, droits et contrôle qualité (à consulter avec ce document).