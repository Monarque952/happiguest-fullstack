# 15 — Catalogue initial de modèles et pipeline de rendu invitations

**Statut :** spécification créative & technique, aucun visuel final validé ni pièce imprimée. Elle vise la création de templates réutilisables, premium et simples à personnaliser, sans dégâts de superposition ou de géométrie. Le code/canvas final relève de P3.

## 1. Architecture du template : contenu séparé de présentation

Chaque template possède :
- `id, slug, version, category, physicalEligible, minPriceTier, pageDimensions, margins, safeZones, bleed, fonts, colors, assets, schema, layoutRules, printOptions`.
- Données événement : titre, hôtes, date/heure, lieu, contact, dress code, annonce, image facultative, RSVP details.
- Contenu personnel : nom invités, groupe, siège/table, capacité de personnes, QR. Ces champs sont insérés dans des zones **bornées et contrôlées**, pas des calques au hasard.
- Variantes `digitalPortrait`, `digitalSquare`, `A6`, `A5` ou format imprimeur approuvé ; responsive avec dispositions propres, pas compression du même PNG.
- **Référence graphique** : logo officiel disponible sous brand/happiguest-mark.svg ; les thèmes d'événement sont personnalisables et ne doivent pas forcer le violet de l'administration sur chaque faire-part.

## 2. Catalogue des douze modèles d'amorçage

| Code | Nom du modèle | Cible | Direction / espace QR |
|---|---|---|---|
| HG-T01 | Ivory Promise | Mariage | Ivoire, typographie éditoriale, ligne dorée simulée, QR bas droit avec plage blanche |
| HG-T02 | Botanical Vow | Mariage nature | Arcs floraux discrets, vert sauge/ivoire, QR bas centré isolé |
| HG-T03 | Royal Indigo | Mariage premium | Indigo profond/ivoire, fine trame géométrique, QR sur panneau blanc |
| HG-T04 | Terra Celebration | Fête, dot, famille | Terre cuite, motifs abstraits inspirés de formes géométriques originales, QR bas droit |
| HG-T05 | Pure Minimal | Tous usages | Blanc, noir/gris encre, date dominante, QR structurel indépendant |
| HG-T06 | Golden Milestone | Anniversaire | Typographie grand nombre, texture or douce, QR bas en zone blanche |
| HG-T07 | Modern Conference | Conférence B2B | Titre et intervenants structurés, palette marque configurable, QR bande inférieure |
| HG-T08 | Heritage Gala | Gala/cérémonie | Bordure classique fine, illustration végétale à faible opacité, QR sous cartouche |
| HG-T09 | Night Premiere | Concert avant-première | Noir graphite, accent violet lumineux **hors zone QR**, métadonnées hiérarchisées |
| HG-T10 | Festival Pulse | Festival/show | Grande date/titre, formes dynamiques, partie QR blanche isolée |
| HG-T11 | Graduation Editorial | Remise diplôme | Typographie forte et ruban graphique, QR panel inférieur |
| HG-T12 | Corporate Exclusive | Invitation VIP/institutionnelle | Grille sobre, logo client si droit d'usage, QR panneau de contrôle |

Ces noms sont de travail. Les motifs doivent être originaux ou licenciés. Éviter l'appropriation de logos tiers, polices propriétaires, illustrations sous copyright sans licence. N'enregistrer aucune image d'invité réel dans les exemples de catalogue.

## 3. Zone QR, lisibilité et impression

- QR avec zone de silence conforme au générateur et au niveau de correction d'erreur documenté ; fond clair uniforme, premier plan très sombre, pas de dégradé, logo ni texture dans la matrice.
- Taille physique recommandée pour prototype : **au moins 25 × 25 mm** (à confirmer par tests réels de caméra, papier, finition et distance), avec calme visuel autour.
- Séparer `credential` / `accessToken` du lien RSVP ; la valeur de scan ne doit pas être publiée comme ressource web accessible par énumération.
- Format imprimé **A6 105 × 148 mm** avec **3 mm de fond perdu** par bord comme valeur de travail, si validée par imprimeur ; dimensions export avec bleed 111 × 154 mm. Adaptation à specs imprimeur obligatoire.
- Rasterisation à **300 ppp** pour les images imprimées, vectoriel/PDF pour textes, lignes, QR si possible ; 105 mm ≈ 1240 pixels et 148 mm ≈ 1748 pixels pour le cadre fini à 300 ppp, données indicatives.
- Zone de sécurité typographique initiale **5 mm** à l'intérieur du format fini, plus si besoin selon modèle ; aucune coordonnée critique entre coupe et bord perdu.
- Couleurs PDF : conversion CMJN/ICC dépend imprimier et papier ; ne pas simuler qu'un rendu RGB sur écran est identique à une épreuve imprimée.
- PDF haute qualité avec polices légalement intégrables ou contours selon exigences imprimeur ; pas de redistribution de fichiers de fontes.
- Pour un modèle numérique 9:16, viser haute résolution adaptable (ex. 1080 × 1920) sans texte rasterisé flou, proposer partage WhatsApp avec taille/compression mesurées.
- Contrôles automatiques min/max lignes, taille minimale de typo pour date/lieu, truncation visible interdite, libellé complet via variant layout, tests noms longs et français/anglais.

## 4. Pipeline de génération côté serveur

1. **PREVIEW** : prévisualiser avec données de démonstration/copie, sans QR émis ni consommation quota.
2. **VALIDATE** : schéma JSON, dates/zone, capacité, modèle permis, sources d'images licence, zones, débordements et lieu.
3. **RESERVE** : réserver quota de document et référence événement, transaction et idempotence.
4. **ISSUE** : génération cryptographique du credential unique, binding invitation/entitlement, état ISSUED, version immuable.
5. **RENDER** : produire digital/export print et vérifier intégrité QR, taille, empreinte fichier ; service asynchrone observable et relançable sans seconde consommation.
6. **DELIVER** : mise à disposition via lien authentifié à validité contrôlée, envoi via fournisseur optionnel après consentement, pas de QR sensible dans URL analytique.
7. **REISSUE** : rotation/révocation selon règle métier, journal et effets sur admissions.
8. **FULFILL PHYSICAL** : BAT -> APPROVED -> IN_PRODUCTION -> QA -> DISPATCHED -> DELIVERED ; jamais marquer livré sur simple génération.

## 5. Fichiers du catalogue et séparation des secrets

- Schéma template/version dans dépôt ; contenu spécifique de clients stocké en base/stockage privé par événement.
- Images modèles et motifs originaux sous `assets/templates/` ou stockage approuvé, avec manifeste de licence, alt-text, hash et tailles contrôlées.
- Rendus invités/QR individuels non committés dans Git ; URL signées courtes et permissions strictes.
- Si asset externe obligatoire à obtenir, fallback typographique neutre local, jamais page cassée.
- Prévisualisation image et PDF imprimé portent watermark explicite **APERÇU** et pas de QR réellement scannable.

## 6. Tests contractuels

| Cas | Vérification |
|---|---|
| TMP-01 | Titre 150 caractères et deux noms composés : aucune superposition |
| TMP-02 | 320 px et zoom 200 % : éditeur contrôlable, détails complets |
| TMP-03 | A6 bleed + safe zone : textes/QR 100 % dans zone autorisée |
| TMP-04 | Export RGB/CMJN selon imprimeur : dimensions et contrôle couleur |
| TMP-05 | QR généré 100k fois sur jeu synthétique : aucune collision observée, contrainte unique et entropie cryptographique |
| TMP-06 | Scan sur papier mat et brillant, 3 téléphones représentatifs : lisibilité testée |
| TMP-07 | Preview sans quota : aucune consommation |
| TMP-08 | 10 retries émission/rendu : un quota consommé, un QR actif |
| TMP-09 | Document révoqué : scanner refuse immédiatement |
| TMP-10 | Template conçu par client : droits d'utilisation et isolement tenant |
| TMP-11 | Impression non encore approuvée : pas de production ni charge physique définitive |
| TMP-12 | Toute image modèle a provenance/licence et champ alt/fallback approprié |

## 7. Condition de mise en vente

Le tarif 5 USD ne sera proposé sur une variante physique que si un imprimeur a accepté une fiche d'épreuve, un délai, un prix ferme et la politique de rebut ; les variantes hors coût validé restent « sur devis ».

## Sorties images / typologie documentaire — 7 novembre 2026

Les douze modèles listés demeurent des **concepts**. Le renderer futur doit proposer PDF numérique, PDF impression et PNG/JPEG/WebP pour partage, avec composition native selon 9:16 (1080×1920), 4:5 (1080×1350), 1:1 (1080×1080) — tailles candidates à tester par canal. On ne rogne pas mécaniquement un QR pour passer de portrait à carré.

Le template a un schéma par documentKind (INVITATION, TICKET, ACCREDITATION, ACCESS_PASS, ANNOUNCEMENT). PREVIEW ne produit aucun QR actif ; une émission peut donner plusieurs rendus sans multiplier droits ou quotas. Contrôler la lisibilité QR après compression, accents, longs noms, BAT et licences. Pour les détails normatifs, [26](26-RENDU-PDF-IMAGE-PARTAGE.md) prévaut sur la seule logique de format de ce catalogue.
