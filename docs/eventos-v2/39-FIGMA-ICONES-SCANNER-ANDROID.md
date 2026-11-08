# 39 — Iconographie et parcours Android Scanner : références Figma pour Codex

**Source de conception :** https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt
**Date :** 8 novembre 2026. **Statut :** Figma éditable, pas une application Android fonctionnelle.

## Couverture vérifiée

- 66 composants d'icônes vectorielles 24 × 24 px, bibliothèque HappiGuest page 30.
- 35 écrans Android natifs détaillés, page 31, incluant variantes caméra, préférences et quantités.
- Écrans scanner existants des pages 11 et 27 mis à niveau en conservant les IDs Figma des parcours historiques.
- Navigations et états iconographiques déployés dans les parcours métier, l'atlas d'états UX, les dialogues CRUD, et les variantes 320/360 px.
- Des liens prototypes relient les actions non destructives et les états en attente ; ils ne déclenchent aucune entrée ni mutation réelle.

## Règles d'implémentation incontournables

1. Extraire les icônes **depuis les composants natifs de la page 30**, puis les utiliser comme ressources vectorielles partagées. Ne pas redessiner des pictogrammes approximatifs ou capturer les écrans comme images.
2. Réutiliser les dimensions 24×24, le trait arrondi ~1,8 px, les nuances du design system et le contraste adapté sur fond sombre. Prévoir explicitement les états active/inactive, disabled, loading, error, inverse et les descriptions d'accessibilité.
3. **Le viseur Figma est une représentation de placement**. L'aperçu vidéo réel, le focus, la torche et le changement de caméra doivent être implémentés avec les capacités natives Android et vérifiés sur appareils.
4. Conserver la distinction stricte entre reconnaissance du QR, résolution serveur du droit et transaction de présence. Ne jamais colorer un contrôle en succès sans décision autoritative.
5. Le QR V1 opaque et l'URL canonique HTTPS du QR unifié V2 doivent être distingués par les contrats et non déduits automatiquement du dessin. Respecter la stratégie de migration.
6. Ne pas ajouter un mode hors-ligne qui confirme des admissions. Le réseau coupé signifie statut inconnu et demande de reprise sûre.
7. Un RSVP familial partiel n'est pas une admission. Le sélecteur de quantité est borné par capacité, RSVP, consommation précédente et politique de session.
8. L'interface doit préserver les éléments tactiles accessibles, l'usage à une main, la lisibilité en faible lumière, les repères caméra et un retour visuel/haptique distinct pour ADMIT/DENY/REVIEW.
9. Utiliser la page 31 comme cible visuelle **prioritaire** pour le scanner moderne ; les frames 11C/27B ont été rafraîchies pour conserver les références historiques, mais leurs flux restent subordonnés aux tests Android et API.

## 35 écrans Android conçus

| Code | Écran natif | Figma |
|---|---|---|
| `31A` | Mes missions | [176:16](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-16) |
| `31B` | Préparer la porte | [176:118](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-118) |
| `31C` | Accès à la caméra | [176:232](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-232) |
| `31D` | Caméra indisponible | [176:311](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-311) |
| `31E` | Scanner les invitations | [176:389](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-389) |
| `31F` | Scanner · torche activée | [176:491](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-491) |
| `31G` | QR détecté | [176:593](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-593) |
| `31H` | Vérification sécurisée | [176:703](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-703) |
| `31I` | Droit reconnu | [176:778](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-778) |
| `31J` | Accès refusé | [176:898](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-898) |
| `31K` | Supervision nécessaire | [176:1006](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-1006) |
| `31L` | Admission familiale | [176:1110](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-1110) |
| `31M` | Confirmation en cours | [176:1236](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-1236) |
| `31N` | Entrée enregistrée | [176:1311](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-1311) |
| `31O` | Réseau indisponible | [176:1431](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-1431) |
| `31P` | Résultat inconnu | [176:1533](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-1533) |
| `31Q` | Droit déjà utilisé | [176:1637](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-1637) |
| `31R` | QR non reconnu | [176:1744](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-1744) |
| `31S` | Historique de la porte | [176:1852](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-1852) |
| `31T` | Demande de supervision | [176:1960](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-1960) |
| `31U` | Sortie et réentrée | [176:2066](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-2066) |
| `31V` | Clôturer la mission | [176:2168](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-2168) |
| `31W` | Recherche contrôlée | [176:2272](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-2272) |
| `31X` | Changer de porte | [176:2381](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=176-2381) |
| `31Y` | Mon profil agent | [188:919](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=188-919) |
| `31Z` | Réglages du scanner | [188:1027](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=188-1027) |
| `31AA` | Bien utiliser le scanner | [188:1146](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=188-1146) |
| `31AB` | Choisir la caméra | [188:1230](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=188-1230) |
| `31AC` | Lecture caméra interrompue | [188:1351](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=188-1351) |

| `31AD` | Réglages · Torche par défaut activée | [208:1101](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=208-1101) |
| `31AE` | Réglages · Retour haptique désactivé | [208:1205](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=208-1205) |
| `31AF` | Caméra frontale sélectionnée | [208:1312](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=208-1312) |
| `31AG` | Admission familiale · 1 sur 3 | [208:1414](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=208-1414) |
| `31AH` | Admission familiale · 2 sur 3 | [208:1539](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=208-1539) |
| `31AI` | Admission familiale · 3 sur 3 | [208:1664](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=208-1664) |

## Bibliothèque des composants d'icônes

| Symbole | ID composant Figma |
|---|---|
| `home` | [175:16](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-16) |
| `layout-dashboard` | [175:19](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-19) |
| `calendar` | [175:25](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-25) |
| `users` | [175:29](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-29) |
| `user` | [175:33](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-33) |
| `ticket` | [175:37](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-37) |
| `badge-check` | [175:40](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-40) |
| `qr-code` | [175:44](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-44) |
| `scan-line` | [175:51](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-51) |
| `camera` | [175:54](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-54) |
| `flashlight` | [175:59](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-59) |
| `flashlight-off` | [175:62](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-62) |
| `switch-camera` | [175:65](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-65) |
| `arrow-left` | [175:69](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-69) |
| `arrow-right` | [175:72](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-72) |
| `chevron-left` | [175:75](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-75) |
| `chevron-right` | [175:78](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-78) |
| `search` | [175:81](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-81) |
| `settings` | [175:85](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-85) |
| `filter` | [175:89](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-89) |
| `menu` | [175:92](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-92) |
| `info` | [175:95](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-95) |
| `check-circle` | [175:99](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-99) |
| `x-circle` | [175:103](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-103) |
| `alert-triangle` | [175:107](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-107) |
| `help-circle` | [175:110](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-110) |
| `plus` | [175:114](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-114) |
| `minus` | [175:117](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-117) |
| `edit` | [175:120](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-120) |
| `trash` | [175:123](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-123) |
| `download` | [175:126](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-126) |
| `upload` | [175:129](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-129) |
| `printer` | [175:132](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-132) |
| `share` | [175:135](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-135) |
| `map-pin` | [175:141](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-141) |
| `clock` | [175:145](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-145) |
| `credit-card` | [175:149](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-149) |
| `wallet` | [175:153](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-153) |
| `list-check` | [175:156](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-156) |
| `lock` | [175:159](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-159) |
| `shield-check` | [175:163](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-163) |
| `eye` | [175:167](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-167) |
| `eye-off` | [175:171](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-171) |
| `building` | [175:174](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-174) |
| `clipboard` | [175:178](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-178) |
| `history` | [175:183](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-183) |
| `refresh` | [175:186](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-186) |
| `wifi` | [175:189](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-189) |
| `wifi-off` | [175:192](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-192) |
| `door-open` | [175:195](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-195) |
| `check` | [175:198](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-198) |
| `x` | [175:201](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-201) |
| `smartphone` | [175:204](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-204) |
| `chart` | [175:208](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-208) |
| `bell` | [175:211](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-211) |
| `more-horizontal` | [175:214](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-214) |
| `log-out` | [175:219](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-219) |
| `save` | [175:222](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-222) |
| `pause` | [175:225](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-225) |
| `play` | [175:228](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-228) |
| `user-plus` | [175:231](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-231) |
| `file-text` | [175:235](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-235) |
| `mail` | [175:238](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-238) |
| `phone` | [175:242](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-242) |
| `grid` | [175:245](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-245) |
| `table` | [175:251](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=175-251) |

## Garde-fous QA et recette

- Dernier contrôle statique Figma sur la page 31 : 35 frames, 509 instances d'icônes et 219 interactions de navigation, sans texte hors cadre dans le contrôle structurel.
- Les commandes affichées dans Figma sont des prototypes. Tests Android réels requis : disponibilité caméra, permissions runtime, focus, lecture petit QR, torche, changement de caméra, perte de réseau et échecs TLS.
- Contrôle de cadrage sur téléphone 360–412 px, tailles de police Android augmentées, zoom, rotation, gestes, navigation système, TalkBack et état clavier.
- Tester les 16 exigences UQR et les scénarios ADMIT/DENY/REVIEW de la documentation 32 avant lancement du scanner V2.
- Les valeurs de données et états d'écran utilisés à des fins de démonstration ne sont pas des exemples de données de production ni la preuve d'une API fonctionnelle.

## Autres documents

- [Inventaire des écrans V2](33-FIGMA-ECRANS-CODEX.md)
- [État UX / CRUD](34-FIGMA-ETATS-CRUD-ET-PROTO.md)
- [Manifeste des modèles documentaires](35-FIGMA-TEMPLATES-MANIFEST.md)
- [Réconciliation de l'API et Android](36-FIGMA-RECONCILIATION-API-QR-MEDIA.md)
- [Contrat d'implémentation Codex](37-CODEX-CONTRATS-UX-ET-RECETTE.md)
- [Audit de couverture antérieur, hors nouveaux écrans](38-AUDIT-COUVERTURE-FIGMA.md)

## Variantes interactives complémentaires

Les contrôles de réglages possèdent des représentations de torche activée/désactivée, vibration activée/désactivée et sélection de la caméra arrière/frontale. Le sélecteur de groupe possède les états 1, 2 et 3 personnes, avec boutons +/− visuellement désactivés aux bornes de capacité. Les liens Figma permettent de naviguer entre ces états de présentation uniquement ; les contraintes de quota et la transaction réelle doivent rester calculées côté serveur.
