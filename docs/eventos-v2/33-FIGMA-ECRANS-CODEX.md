# 33 — Inventaire Figma EventOS V2, livraison pour Codex

> **Statut : conception Figma existante — non implémentée ni testée en production.** 8 novembre 2026.
> **Fichier maître :** https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt
> **Branche de planification :** `planning/eventos-v2-figma-coverage-20261108` (aucun code de production modifié).

**Écrans UX principaux réellement présents : 343.** Cet inventaire liste les IDs Figma vérifiés, non des écrans prévus fictifs.
Les états transversaux sont listés séparément dans `34-FIGMA-ETATS-CRUD-ET-PROTO.md`. Les dialogues CRUD sont complémentaires aux pages 01–19.

## Règle d'implémentation pour Codex

1. Reprendre les **frames Figma référencées** comme source de vérité visuelle (typographie, géométrie, composants, affichages adaptatifs). Ne pas concevoir d'interfaces de remplacement sur simple intuition.
2. Implémenter les composants réutilisables existants (page 15) et les logos vectoriels officiels (page 16), puis brancher chaque écran aux contrats métier approuvés, sans modifier les droits serveur sur la seule base d'un prototype.
3. Pour chaque écran, produire les états LOADING, EMPTY, SUCCESS, VALIDATION_ERROR, CONFLICT, OFFLINE_TIMEOUT, FORBIDDEN, EXPIRED, CANCELED, SYSTEM_ERROR, RETRY_SAFE ; cas métier supplémentaires lorsque pertinents.
4. Les maquettes peuvent afficher des contenus fictifs. Les valeurs de prix, statut paiement, quotas, permissions, accès, disponibilité et statistiques proviennent **exclusivement du backend ou du PSP confirmé**.
5. Opérations sensibles : confirmer les effets avant émission, réémission, archivage, rotation de QR, admission, transfert, annulation, remboursement et suppression métier ; écrire un audit et employer une idempotence serveur.
6. Une invitation avec RSVP donne un **QR unique HTTPS opaque** : navigateur ordinaire → page RSVP/information sans entrée ; scanner authentifié → service d'admission, vérification et transaction séparée.
7. **Fichiers personnels PDF/PNG/JPEG/WebP exclusivement rendus et enregistrés sur appareil client.** Aucune création, stockage, cache, CDN, job ou aperçu nominatif sur serveur HappiGuest. Données métier structurées autorisées côté serveur.
8. Adapter l'affichage pour 320/360/390 px, tablette, bureau, zoom 200 %, texte long, clavier ouvert, hors ligne et permissions. Les tests UX réels restent nécessaires.
9. Les échanges entre fichiers/clients doivent conserver les routes et comportements V1 tant que la migration n'est pas formellement approuvée.

## Inventaire exhaustif des écrans principaux

### 01 — Compte, connexion & récupération — 25 écrans

| Code | Appareil | Écran réel | Figma |
|---|---|---|---|
| `01A` | WEB DESKTOP | Connexion | [4:3](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=4-3) |
| `01B` | WEB MOBILE | Connexion | [4:31](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=4-31) |
| `01C` | MOBILE | Identifiants incorrects | [4:51](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=4-51) |
| `01D` | MOBILE | Vérification email | [4:73](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=4-73) |
| `01E` | MOBILE | Récupération de compte | [4:99](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=4-99) |
| `01F` | TABLETTE | Créer un compte | [4:116](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=4-116) |
| `01G` | WEB | Session expirée | [4:137](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=4-137) |
| `01H` | Règles de validation et cas limites | 01H / Règles de validation et cas limites | [4:142](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=4-142) |
| `01I` | DESKTOP | Créer un compte organisateur | [103:324](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-324) |
| `01J` | DESKTOP | Compte en attente de vérification | [103:465](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-465) |
| `01K` | DESKTOP | Profil, sessions et sécurité | [103:608](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-608) |
| `01L` | MOBILE | Ouvrir un compte | [103:751](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-751) |
| `01M` | MOBILE | Code de vérification expiré | [103:822](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-822) |
| `01N` | MOBILE | Changer mon mot de passe | [103:903](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-903) |
| `01O` | MOBILE | Tentatives limitées | [103:974](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-974) |
| `01P` | TABLET | Mes accès et appareils | [103:1055](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-1055) |
| `01Q` | DESKTOP | Corriger l'inscription | [130:650](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-650) |
| `01R` | MOBILE | E-mail confirmé | [130:727](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-727) |
| `01S` | MOBILE | Réinitialisation expirée | [130:800](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-800) |
| `01T` | DESKTOP | Récupérer l'accès au compte | [130:872](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-872) |
| `01U` | MOBILE | Définir un nouveau mot de passe | [130:949](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-949) |
| `01V` | DESKTOP | Sessions et appareils connectés | [130:1020](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-1020) |
| `01W` | MOBILE | Fermeture de session | [130:1099](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-1099) |
| `01X` | DESKTOP | Suppression ou fermeture du compte | [130:1172](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-1172) |
| `01Y` | MOBILE | Connexion temporairement limitée | [130:1251](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-1251) |

### 02 — Organisation, équipe & agences — 27 écrans

| Code | Appareil | Écran réel | Figma |
|---|---|---|---|
| `02A` | WEB DESKTOP | Nouvelle organisation | [7:4](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=7-4) |
| `02B` | MOBILE | Créer organisation | [7:28](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=7-28) |
| `02C` | MOBILE | Choisir une organisation | [7:48](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=7-48) |
| `02D` | MOBILE | Accès client révoqué | [7:65](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=7-65) |
| `02E` | Matrice de couverture | 02E / Matrice de couverture | [7:74](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=7-74) |
| `02F` | DESKTOP | Membres et collaborateurs | [103:1310](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-1310) |
| `02G` | DESKTOP | Créer un rôle d'équipe | [103:1453](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-1453) |
| `02H` | DESKTOP | Délégation à une agence | [103:1594](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-1594) |
| `02I` | DESKTOP | Révocation d'un collaborateur | [103:1737](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-1737) |
| `02J` | MOBILE | Inviter un collaborateur | [103:1880](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-1880) |
| `02K` | MOBILE | Mes équipes | [103:1951](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-1951) |
| `02L` | MOBILE | Invitation d'équipe refusée | [103:2032](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-2032) |
| `02M` | TABLET | Contrôle des rôles | [103:2113](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-2113) |
| `02N` | DESKTOP | Créer mon organisation | [128:500](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=128-500) |
| `02O` | MOBILE | Finalisation de l'organisation | [128:577](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=128-577) |
| `02P` | DESKTOP | Choisir l'organisation active | [128:650](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=128-650) |
| `02Q` | MOBILE | Organisation déjà enregistrée | [128:729](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=128-729) |
| `02R` | DESKTOP | Paramètres de l'organisation | [128:796](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=128-796) |
| `02S` | MOBILE | Aucun événement dans cet espace | [128:871](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=128-871) |
| `02T` | DESKTOP | Invitations des collaborateurs | [130:2057](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-2057) |
| `02U` | MOBILE | Accepter une invitation d'équipe | [130:2136](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-2136) |
| `02V` | MOBILE | Invitation de membre expirée | [130:2209](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-2209) |
| `02W` | DESKTOP | Modifier les autorisations d'un membre | [130:2281](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-2281) |
| `02X` | DESKTOP | Supprimer un membre de l'équipe | [130:2358](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-2358) |
| `02Y` | MOBILE | Changer d'organisation | [130:2437](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-2437) |
| `02Z` | DESKTOP | Transférer la propriété | [130:2510](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-2510) |
| `02AA` | MOBILE | Accès révoqué en cours de session | [130:2589](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-2589) |

### 03 — Créer, configurer & publier un événement — 26 écrans

| Code | Appareil | Écran réel | Figma |
|---|---|---|---|
| `03A` | WEB DESKTOP | Choisir objectif | [8:4](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=8-4) |
| `03B` | MOBILE | Choisir objectif | [8:30](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=8-30) |
| `03C` | MOBILE | Informations événement | [8:52](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=8-52) |
| `03D` | WEB DESKTOP | Relecture et publication | [8:76](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=8-76) |
| `03E` | MOBILE | Reprise d'un brouillon | [8:99](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=8-99) |
| `03F` | MOBILE | Changement de mode | [8:110](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=8-110) |
| `03G` | États et scénarios indispensables | 03G / États et scénarios indispensables | [8:121](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=8-121) |
| `03H` | DESKTOP | Tous les événements | [103:2462](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-2462) |
| `03I` | DESKTOP | Modifier un événement | [103:2605](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-2605) |
| `03J` | DESKTOP | Publication et contrôles | [103:2746](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-2746) |
| `03K` | DESKTOP | Archiver un événement | [103:2889](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-2889) |
| `03L` | MOBILE | Modifier le brouillon | [103:3032](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-3032) |
| `03M` | MOBILE | Événement prêt | [103:3103](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-3103) |
| `03N` | MOBILE | Publication non autorisée | [103:3184](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-3184) |
| `03O` | TABLET | Tableau de préparation | [103:3265](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-3265) |
| `03P` | MOBILE | Conflit de sauvegarde | [103:3353](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=103-3353) |
| `03Q` | DESKTOP | Assistant : objectif de l'événement | [130:3277](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-3277) |
| `03R` | DESKTOP | Assistant : dates et localisation | [130:3354](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-3354) |
| `03S` | MOBILE | Reprendre un événement inachevé | [130:3431](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-3431) |
| `03T` | DESKTOP | Passer au mode hybride | [130:3504](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-3504) |
| `03U` | DESKTOP | Étapes avant publication | [130:3588](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-3588) |
| `03V` | DESKTOP | Mettre un événement en pause | [130:3672](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-3672) |
| `03W` | DESKTOP | Annuler l'événement | [130:3751](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-3751) |
| `03X` | MOBILE | Publication bloquée | [130:3835](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-3835) |
| `03Y` | DESKTOP | Historique des versions | [130:3907](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-3907) |
| `03Z` | MOBILE | Dupliquer un événement | [130:3986](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-3986) |

### 04 — Sessions, cérémonies, lieux & zones — 17 écrans

| Code | Appareil | Écran réel | Figma |
|---|---|---|---|
| `04A` | WEB DESKTOP | Vue d'ensemble des cérémonies | [83:15](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-15) |
| `04B` | WEB DESKTOP | Configurer une cérémonie | [83:158](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-158) |
| `04C` | WEB DESKTOP | Lieux, zones et portes | [83:299](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-299) |
| `04D` | WEB DESKTOP | Déplacement : revue des impacts | [83:442](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-442) |
| `04E` | MOBILE | Ajouter une cérémonie | [83:585](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-585) |
| `04F` | MOBILE | Programme invité par droits | [83:656](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-656) |
| `04G` | TABLET | Programme multi-jours | [83:737](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-737) |
| `04H` | ANDROID | Droit refusé sur une session | [83:825](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-825) |
| `04I` | MOBILE | Conflit de modification | [83:909](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-909) |
| `04J` | DESKTOP | Ajouter un lieu et un itinéraire | [130:4414](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-4414) |
| `04K` | DESKTOP | Répertoire des lieux | [130:4491](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-4491) |
| `04L` | DESKTOP | Créer une zone ou porte | [130:4570](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-4570) |
| `04M` | DESKTOP | Retirer une session publiée | [130:4647](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-4647) |
| `04N` | MOBILE | Calendrier multi-cérémonies | [130:4731](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-4731) |
| `04O` | MOBILE | Chevauchement d'horaires | [130:4804](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-4804) |
| `04P` | DESKTOP | Règles d'accès par session | [130:4876](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-4876) |
| `04Q` | MOBILE | Impacts du changement de lieu | [130:4955](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-4955) |

### 05 — Participants, familles & groupes — 21 écrans

| Code | Appareil | Écran réel | Figma |
|---|---|---|---|
| `05A` | WEB DESKTOP | Registre des participants | [83:991](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-991) |
| `05B` | WEB DESKTOP | Import CSV : vérification | [83:1134](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-1134) |
| `05C` | WEB DESKTOP | Créer un groupe familial | [83:1277](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-1277) |
| `05D` | WEB DESKTOP | Fiche groupe et droits | [83:1416](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-1416) |
| `05E` | WEB DESKTOP | Placement aux tables | [83:1559](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-1559) |
| `05F` | MOBILE | Participants en déplacement | [83:1693](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-1693) |
| `05G` | MOBILE | Réponse RSVP familiale | [83:1774](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-1774) |
| `05H` | MOBILE | Doublons ou conflit d'import | [83:1845](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-1845) |
| `05I` | ANDROID | Groupe : admission partielle | [83:1926](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-1926) |
| `05J` | DESKTOP | Importer une liste : associer les colonnes | [130:5382](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-5382) |
| `05K` | DESKTOP | Import de masse : erreurs par ligne | [130:5459](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-5459) |
| `05L` | DESKTOP | Fusionner deux participants | [130:5543](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-5543) |
| `05M` | DESKTOP | Affecter un groupe à une table | [130:5622](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-5622) |
| `05N` | DESKTOP | Plan de tables et capacités | [130:5699](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-5699) |
| `05O` | MOBILE | Table complète | [130:5783](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-5783) |
| `05P` | DESKTOP | Retirer une personne invitée | [130:5855](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-5855) |
| `05Q` | DESKTOP | Historique des RSVP | [130:5939](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-5939) |
| `05R` | MOBILE | Réaffecter une place | [130:6023](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-6023) |
| `05S` | DESKTOP | Recherche et filtres des participants | [130:6094](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-6094) |
| `05T` | MOBILE | Aucun résultat de recherche | [130:6178](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-6178) |
| `05U` | DESKTOP | Export des listes autorisées | [130:6251](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-6251) |

### 06 — Atelier documentaire & modèles Figma — 19 écrans

| Code | Appareil | Écran réel | Figma |
|---|---|---|---|
| `06A` | DESKTOP | Catalogue des modèles | [89:15](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-15) |
| `06B` | DESKTOP | Personnaliser un document | [89:158](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-158) |
| `06C` | DESKTOP | Aperçu multi-formats | [89:299](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-299) |
| `06D` | DESKTOP | Texte trop long ou asset absent | [89:442](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-442) |
| `06E` | MOBILE | Choisir un modèle | [89:585](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-585) |
| `06F` | MOBILE | Adapter un modèle | [89:666](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-666) |
| `06G` | MOBILE | Rendu impossible | [89:737](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-737) |
| `06H` | TABLET | Comparer les compositions | [89:818](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-818) |
| `06I` | MOBILE | Bibliothèque de mes styles | [89:906](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-906) |
| `06J` | DESKTOP | Choisir la nature du document | [130:6685](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-6685) |
| `06K` | DESKTOP | Éditeur : champs dynamiques | [130:6769](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-6769) |
| `06L` | DESKTOP | Éditeur : typographie et couleurs | [130:6846](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-6846) |
| `06M` | DESKTOP | Texte long : ajuster la mise en page | [130:6930](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-6930) |
| `06N` | MOBILE | Aperçu portrait et carré | [130:7009](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-7009) |
| `06O` | MOBILE | QR hors zone sûre | [130:7082](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-7082) |
| `06P` | DESKTOP | Valider une version de template | [130:7154](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-7154) |
| `06Q` | DESKTOP | Manifeste des variantes | [130:7238](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-7238) |
| `06R` | MOBILE | Modèle incompatible | [130:7322](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-7322) |
| `06S` | DESKTOP | Remplacer un modèle déjà émis | [130:7394](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-7394) |

### 07 — Émettre, QR unifié, exporter & partager — 21 écrans

| Code | Appareil | Écran réel | Figma |
|---|---|---|---|
| `07A` | DESKTOP | Tableau d'émission et statuts | [89:1025](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-1025) |
| `07B` | DESKTOP | QR unifié et droits | [89:1168](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-1168) |
| `07C` | DESKTOP | Génération locale et export | [89:1311](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-1311) |
| `07D` | DESKTOP | Réémission et rotation du lien | [89:1452](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-1452) |
| `07E` | MOBILE | Document prêt à partager | [89:1595](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-1595) |
| `07F` | MOBILE | Enregistrer sur l'appareil | [89:1676](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-1676) |
| `07G` | MOBILE | Enregistrement impossible | [89:1747](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-1747) |
| `07H` | MOBILE | Lien expiré ou révoqué | [89:1828](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-1828) |
| `07I` | TABLET | Bon à tirer et impression | [89:1909](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-1909) |
| `07J` | ANDROID | Exporter depuis Android | [89:1997](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-1997) |
| `07K` | DESKTOP | Émission : récapitulatif des quotas | [130:7865](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-7865) |
| `07L` | DESKTOP | Documents : statuts d'émission | [130:7949](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-7949) |
| `07M` | MOBILE | Émission déjà effectuée | [130:8033](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-8033) |
| `07N` | MOBILE | Fichier enregistré sur l'appareil | [130:8106](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-8106) |
| `07O` | DESKTOP | Distribution multicanal | [130:8179](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-8179) |
| `07P` | DESKTOP | Partage : consentement et coûts | [130:8263](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-8263) |
| `07Q` | MOBILE | Fournisseur non disponible | [130:8342](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-8342) |
| `07R` | DESKTOP | Rééditer sans modifier les droits | [130:8414](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-8414) |
| `07S` | MOBILE | Navigateur non compatible avec l'export | [130:8493](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-8493) |
| `07T` | DESKTOP | Révoquer un QR compromis | [130:8565](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-8565) |
| `07U` | DESKTOP | Historique des exports locaux | [130:8649](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=130-8649) |

### 08 — Invité, invitation & RSVP — 18 écrans

| Code | Appareil | Écran réel | Figma |
|---|---|---|---|
| `08A` | MOBILE | Consulter une invitation | [89:2078](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-2078) |
| `08B` | MOBILE | RSVP de groupe | [89:2159](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-2159) |
| `08C` | MOBILE | Réponse enregistrée | [89:2230](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-2230) |
| `08D` | MOBILE | Invitation déclinée | [89:2311](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-2311) |
| `08E` | MOBILE | Délai RSVP terminé | [89:2392](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-2392) |
| `08F` | MOBILE | Lien invalide ou révoqué | [89:2473](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-2473) |
| `08G` | DESKTOP | Invitation sur ordinateur | [89:2554](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-2554) |
| `08H` | TABLET | Programme de plusieurs cérémonies | [89:2697](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-2697) |
| `08I` | MOBILE | Invitation sans RSVP requis | [89:2785](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-2785) |
| `08J` | MOBILE | Réponse familiale partielle | [131:8996](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-8996) |
| `08K` | MOBILE | Modifier ma réponse RSVP | [131:9069](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-9069) |
| `08L` | MOBILE | RSVP fermé : lecture seule | [131:9142](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-9142) |
| `08M` | MOBILE | Lien d'invitation révoqué | [131:9214](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-9214) |
| `08N` | DESKTOP | Programme et itinéraires autorisés | [131:9286](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-9286) |
| `08O` | MOBILE | Refuser une invitation | [131:9365](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-9365) |
| `08P` | DESKTOP | Invitation en attente de réponse | [131:9438](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-9438) |
| `08Q` | MOBILE | Échec d'enregistrement RSVP | [131:9517](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-9517) |
| `08R` | MOBILE | Consulter les informations d'une annonce | [131:9589](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-9589) |

### 09 — Billetterie & paiement acheteur — 22 écrans

| Code | Appareil | Écran réel | Figma |
|---|---|---|---|
| `09A` | DESKTOP | Catalogue des billets | [89:2866](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-2866) |
| `09B` | DESKTOP | Configurer une catégorie | [89:3009](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-3009) |
| `09C` | DESKTOP | Commande et droits | [89:3150](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-3150) |
| `09D` | DESKTOP | Paiement encore en attente | [89:3293](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-3293) |
| `09E` | MOBILE | Réserver un billet | [89:3436](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-3436) |
| `09F` | MOBILE | Paiement confirmé | [89:3507](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-3507) |
| `09G` | MOBILE | Paiement échoué | [89:3588](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-3588) |
| `09H` | MOBILE | Cette catégorie est complète | [89:3669](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-3669) |
| `09I` | TABLET | Reçu et mes billets | [89:3750](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-3750) |
| `09J` | ANDROID | Billet remboursé au contrôle | [89:3838](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-3838) |
| `09K` | DESKTOP | Page publique d'un événement payant | [131:10054](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-10054) |
| `09L` | MOBILE | Choisir catégorie et places | [131:10138](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-10138) |
| `09M` | DESKTOP | Panier et frais détaillés | [131:10209](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-10209) |
| `09N` | MOBILE | Choisir le paiement | [131:10293](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-10293) |
| `09O` | MOBILE | Paiement en attente | [131:10366](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-10366) |
| `09P` | MOBILE | Billets après paiement confirmé | [131:10439](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-10439) |
| `09Q` | DESKTOP | Annuler une commande payée | [131:10512](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-10512) |
| `09R` | MOBILE | Demander un transfert de billet | [131:10591](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-10591) |
| `09S` | DESKTOP | Historique de remboursement | [131:10664](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-10664) |
| `09T` | MOBILE | Réservation de places expirée | [131:10743](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-10743) |
| `09U` | DESKTOP | Litige ou chargeback | [131:10815](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-10815) |
| `09V` | MOBILE | Paiement refusé avec panier préservé | [131:10899](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-10899) |

### 10 — Accréditations, passes & annonces — 18 écrans

| Code | Appareil | Écran réel | Figma |
|---|---|---|---|
| `10A` | DESKTOP | Registre des accréditations | [89:3922](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-3922) |
| `10B` | DESKTOP | Attribuer un badge | [89:4065](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-4065) |
| `10C` | DESKTOP | Pass multi-jours et réentrées | [89:4206](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-4206) |
| `10D` | DESKTOP | Révoquer un badge actif | [89:4349](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-4349) |
| `10E` | MOBILE | Mon badge professionnel | [89:4492](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-4492) |
| `10F` | MOBILE | Pass et nombre d'usages | [89:4573](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-4573) |
| `10G` | MOBILE | Annonce informative | [89:4654](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-4654) |
| `10H` | TABLET | Approbations en attente | [89:4735](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-4735) |
| `10I` | ANDROID | Badge expiré | [89:4823](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=89-4823) |
| `10J` | DESKTOP | Demandes d'accréditation | [131:361](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-361) |
| `10K` | DESKTOP | Définir des droits de badge | [131:445](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-445) |
| `10L` | MOBILE | Approuver une accréditation | [131:522](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-522) |
| `10M` | MOBILE | Accréditation refusée | [131:595](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-595) |
| `10N` | DESKTOP | Configurer un pass réutilisable | [131:667](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-667) |
| `10O` | MOBILE | Usage restant sur un pass | [131:744](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-744) |
| `10P` | DESKTOP | Révoquer une accréditation | [131:817](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-817) |
| `10Q` | MOBILE | Zone non autorisée sur badge | [131:896](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-896) |
| `10R` | DESKTOP | Annonces sans droit d'entrée | [131:968](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-968) |

### 11 — Scanner, portes & admissions terrain — 24 écrans

| Code | Appareil | Écran réel | Figma |
|---|---|---|---|
| `11A` | WEB DESKTOP | Supervision des portes | [83:2018](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-2018) |
| `11B` | ANDROID | Sélection de la mission | [83:2161](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-2161) |
| `11C` | ANDROID | Scanner QR — appareil | [83:2242](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-2242) |
| `11D` | ANDROID | Admission autorisée | [83:2328](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-2328) |
| `11E` | ANDROID | Admission refusée | [83:2412](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-2412) |
| `11F` | ANDROID | Admission groupe partielle | [83:2496](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-2496) |
| `11G` | ANDROID | Réseau indisponible | [83:2587](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-2587) |
| `11H` | ANDROID | QR révoqué ou expiré | [83:2671](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-2671) |
| `11I` | ANDROID | Conflit de lecture concurrente | [83:2755](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-2755) |
| `11J` | TABLET | Journal des incidents terrain | [83:2839](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=83-2839) |
| `11K` | ANDROID | Demander l'accès à la caméra | [131:1418](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-1418) |
| `11L` | ANDROID | Caméra refusée | [131:1499](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-1499) |
| `11M` | ANDROID | Vérification serveur en cours | [131:1580](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-1580) |
| `11N` | ANDROID | QR mal formé ou site non autorisé | [131:1661](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-1661) |
| `11O` | ANDROID | Revue manuelle d'un invité | [131:1742](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-1742) |
| `11P` | ANDROID | Décision REVIEW | [131:1823](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-1823) |
| `11Q` | ANDROID | Dérogation supervisée | [131:1904](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-1904) |
| `11R` | ANDROID | Historique des lectures | [131:1985](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-1985) |
| `11S` | ANDROID | Sortie et réentrée contrôlées | [131:2066](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-2066) |
| `11T` | ANDROID | Double lecture concurrente | [131:2147](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-2147) |
| `11U` | ANDROID | Admission partielle de groupe | [131:2228](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-2228) |
| `11V` | ANDROID | Service de décision indisponible | [131:2315](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-2315) |
| `11W` | DESKTOP | Jauges et occupation des portes | [131:2396](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-2396) |
| `11X` | DESKTOP | Correction d'une admission litigieuse | [131:2480](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-2480) |

### 12 — Planning, ressources & prestataires — 19 écrans

| Code | Appareil | Écran réel | Figma |
|---|---|---|---|
| `12A` | DESKTOP | Planning des opérations | [92:15](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-15) |
| `12B` | DESKTOP | Créer une mission | [92:158](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-158) |
| `12C` | DESKTOP | Gestion prestataire | [92:299](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-299) |
| `12D` | DESKTOP | Report et conséquences | [92:442](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-442) |
| `12E` | MOBILE | Mes missions | [92:585](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-585) |
| `12F` | MOBILE | Signaler un incident | [92:666](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-666) |
| `12G` | MOBILE | Mandat retiré | [92:737](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-737) |
| `12H` | TABLET | Bon à tirer | [92:818](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-818) |
| `12I` | ANDROID | Mission de terrain | [92:906](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-906) |
| `12J` | DESKTOP | Réserver du personnel terrain | [131:2914](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-2914) |
| `12K` | DESKTOP | Disponibilité des ressources | [131:2991](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-2991) |
| `12L` | DESKTOP | Prestation sous réserve | [131:3075](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-3075) |
| `12M` | MOBILE | Ressource indisponible | [131:3154](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-3154) |
| `12N` | DESKTOP | Commande d'impression | [131:3226](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-3226) |
| `12O` | DESKTOP | Contrôle qualité impression | [131:3310](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-3310) |
| `12P` | MOBILE | Checklist du jour J | [131:3389](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-3389) |
| `12Q` | MOBILE | Remplacer un agent absent | [131:3462](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-3462) |
| `12R` | DESKTOP | Historique des livraisons | [131:3535](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-3535) |
| `12S` | MOBILE | Incident pendant l'événement | [131:3614](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-3614) |

### 13 — Finances, commandes & rapports — 20 écrans

| Code | Appareil | Écran réel | Figma |
|---|---|---|---|
| `13A` | DESKTOP | Opérations financières | [92:987](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-987) |
| `13B` | DESKTOP | Établir un devis | [92:1130](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-1130) |
| `13C` | DESKTOP | Commande et facture | [92:1271](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-1271) |
| `13D` | DESKTOP | Remboursement | [92:1414](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-1414) |
| `13E` | MOBILE | Mes factures | [92:1557](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-1557) |
| `13F` | MOBILE | Confirmer un achat | [92:1638](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-1638) |
| `13G` | MOBILE | Paiement non confirmé | [92:1709](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-1709) |
| `13H` | TABLET | Rapport d'activité | [92:1790](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-1790) |
| `13I` | MOBILE | Accès financier refusé | [92:1878](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-1878) |
| `13J` | DESKTOP | Catalogue commercial détaillé | [131:4041](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-4041) |
| `13K` | DESKTOP | Devis multi-prestations | [131:4125](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-4125) |
| `13L` | DESKTOP | Vérifier le total avant paiement | [131:4202](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-4202) |
| `13M` | MOBILE | Choisir le moyen de paiement | [131:4286](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-4286) |
| `13N` | MOBILE | Confirmation de paiement en attente | [131:4359](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-4359) |
| `13O` | DESKTOP | Droits et quotas après règlement | [131:4432](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-4432) |
| `13P` | DESKTOP | Rapprochement des transactions | [131:4516](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-4516) |
| `13Q` | MOBILE | Devis expiré | [131:4600](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-4600) |
| `13R` | DESKTOP | Remboursement d'une prestation | [131:4672](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-4672) |
| `13S` | DESKTOP | Exporter les rapports financiers | [131:4756](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-4756) |
| `13T` | MOBILE | Paiement déjà traité | [131:4840](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-4840) |

### 14 — Assistance, erreurs & incidents — 17 écrans

| Code | Appareil | Écran réel | Figma |
|---|---|---|---|
| `14A` | DESKTOP | Centre d'assistance | [92:1959](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-1959) |
| `14B` | DESKTOP | Créer un signalement | [92:2102](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-2102) |
| `14C` | DESKTOP | Dossier d'incident | [92:2243](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-2243) |
| `14D` | DESKTOP | Recours après refus | [92:2386](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-2386) |
| `14E` | MOBILE | Centre d'aide | [92:2529](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-2529) |
| `14F` | MOBILE | Service indisponible | [92:2610](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-2610) |
| `14G` | MOBILE | Session expirée | [92:2691](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-2691) |
| `14H` | TABLET | Journal de sécurité | [92:2772](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-2772) |
| `14I` | ANDROID | Supervision demandée | [92:2860](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=92-2860) |
| `14J` | DESKTOP | Boîte des tickets d'assistance | [131:5258](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-5258) |
| `14K` | DESKTOP | Créer une demande d'assistance | [131:5342](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-5342) |
| `14L` | MOBILE | Escalader un refus d'accès | [131:5419](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-5419) |
| `14M` | DESKTOP | Chronologie de traitement | [131:5492](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-5492) |
| `14N` | MOBILE | Incident déjà traité | [131:5576](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-5576) |
| `14O` | DESKTOP | Clore un incident | [131:5648](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-5648) |
| `14P` | MOBILE | Historique de mes demandes | [131:5727](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-5727) |
| `14Q` | MOBILE | Service de support indisponible | [131:5800](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-5800) |

### 17 — Site public, découverte & conversion — 15 écrans

| Code | Appareil | Écran réel | Figma |
|---|---|---|---|
| `17A` | WEB DESKTOP | Accueil public | [99:16](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=99-16) |
| `17B` | WEB DESKTOP | Solutions et cas d'usage | [99:81](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=99-81) |
| `17C` | WEB DESKTOP | Offres et prestations | [99:146](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=99-146) |
| `17D` | WEB DESKTOP | Sécurité et fonctionnement | [99:211](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=99-211) |
| `17E` | MOBILE WEB | Accueil mobile | [99:276](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=99-276) |
| `17F` | MOBILE WEB | Solutions mobiles | [99:336](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=99-336) |
| `17G` | MOBILE WEB | Contacter HappiGuest | [99:396](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=99-396) |
| `17H` | MOBILE WEB | Aide et confidentialité | [99:459](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=99-459) |
| `17I` | TABLET | Offres et cas d'usage | [99:519](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=99-519) |
| `17J` | DESKTOP | Comprendre les offres EventOS | [131:6218](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-6218) |
| `17K` | MOBILE | Questions fréquentes | [131:6302](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-6302) |
| `17L` | DESKTOP | Demande de devis public | [131:6375](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-6375) |
| `17M` | MOBILE | Demande reçue | [131:6452](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-6452) |
| `17N` | MOBILE | Formulaire de contact incomplet | [131:6525](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-6525) |
| `17O` | DESKTOP | Conditions et confidentialité | [131:6597](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-6597) |

### 18 — Administration globale et conformité — 17 écrans

| Code | Appareil | Écran réel | Figma |
|---|---|---|---|
| `18A` | DESKTOP | Supervision de la plateforme | [101:16](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=101-16) |
| `18B` | DESKTOP | Gestion des organisations | [101:159](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=101-159) |
| `18C` | DESKTOP | Permissions et rôles | [101:302](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=101-302) |
| `18D` | DESKTOP | Go / No-Go commercial | [101:443](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=101-443) |
| `18E` | DESKTOP | Conservation et confidentialité | [101:586](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=101-586) |
| `18F` | TABLET | Table de supervision | [101:729](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=101-729) |
| `18G` | MOBILE | Vue d'ensemble mobile | [101:817](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=101-817) |
| `18H` | MOBILE | Permission insuffisante | [101:898](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=101-898) |
| `18I` | DESKTOP | Journal des actions privilégiées | [101:979](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=101-979) |
| `18J` | DESKTOP | Catalogue des organisations | [131:7029](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-7029) |
| `18K` | DESKTOP | Paramètres d'une offre | [131:7108](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-7108) |
| `18L` | DESKTOP | Débloquer un compte avec audit | [131:7185](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-7185) |
| `18M` | DESKTOP | Suivi des incidents de plateforme | [131:7269](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-7269) |
| `18N` | DESKTOP | Politique de conservation | [131:7353](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-7353) |
| `18O` | DESKTOP | Disponibilité des prestataires | [131:7437](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-7437) |
| `18P` | MOBILE | Accès aux données d'un autre tenant | [131:7521](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-7521) |
| `18Q` | DESKTOP | Gate de lancement commercial | [131:7593](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-7593) |

### 19 — Agences partenaires & délégations — 17 écrans

| Code | Appareil | Écran réel | Figma |
|---|---|---|---|
| `19A` | DESKTOP | Portefeuille de clients | [104:16](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=104-16) |
| `19B` | DESKTOP | Demander une délégation | [104:159](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=104-159) |
| `19C` | DESKTOP | Décision du propriétaire | [104:300](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=104-300) |
| `19D` | DESKTOP | Révoquer un mandat | [104:443](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=104-443) |
| `19E` | MOBILE | Choisir un dossier client | [104:586](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=104-586) |
| `19F` | MOBILE | Définir le périmètre | [104:667](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=104-667) |
| `19G` | MOBILE | Mandat expiré | [104:738](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=104-738) |
| `19H` | TABLET | Mandats et échéances | [104:819](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=104-819) |
| `19I` | ANDROID | Action hors périmètre | [104:907](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=104-907) |
| `19J` | DESKTOP | Dossiers clients délégués | [131:8032](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-8032) |
| `19K` | DESKTOP | Demande de mandat client | [131:8111](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-8111) |
| `19L` | DESKTOP | Valider une délégation | [131:8188](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-8188) |
| `19M` | MOBILE | Changer de client délégué | [131:8272](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-8272) |
| `19N` | DESKTOP | Modifier le périmètre d'un mandat | [131:8345](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-8345) |
| `19O` | MOBILE | Délégation révoquée | [131:8424](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-8424) |
| `19P` | DESKTOP | Commission et contrat d'agence | [131:8496](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-8496) |
| `19Q` | MOBILE | Renouveler un mandat expiré | [131:8580](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=131-8580) |

## Vérifications bloquantes avant livraison
- Conformité UQR-01..16, NS-01..10, TAX-01..10, UX-T01..10, UX-C01..10, CAT-01..07, et scénarios sécurité multi-tenant.
- E2E des parcours : inscription → organisation → brouillon → devis/commande → émission logique → rendu local → RSVP → admission → rapport.
- Validation sur Web et Android, sur appareils réellement utilisés et impression papier/QR décodable.
- Les écrans Figma existent, mais leur présence ne prouve ni le bon fonctionnement backend, ni le comportement responsive en navigateur, ni la complétude de conformité juridique.

## Références normatives du dépôt
- `01-PRODUCT-PRD.md` ; `09-UX-FLOWS.md` ; `10-OFFRES-CONDITIONS-NORMATIVES.md` ; `11-API-CONTRACTS-BLUEPRINT.md` ; `14-DESIGN-SYSTEM-UX-QUALITY.md`
- `25-TAXONOMIE-EVENEMENTS-DROITS.md` ; `28-PARCOURS-METIER-COMPLETS.md` ; `30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md` ; `31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md` ; `32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md`
