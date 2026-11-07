# 31 — Catalogue Figma initial : 30 modèles natifs par événement et nature de document

**Statut : cahier de production Figma, 7 novembre 2026.** Les 30 modèles sont les **modèles à demander au designer dans Figma** ; aucun fichier Figma n'a été reçu, créé, audité, ni intégré par cette spécification. Ne pas prétendre qu'un modèle existe avant livraison de son composant, de ses variantes et assets autorisés.

## Principes et comptage exact

**30 modèles éditoriaux distincts**, regroupés en **11 catégories**, à ne pas confondre avec les multiples formats/frames générés d'un modèle. Le nombre est un **choix de catalogue initial proposé et acté pour le travail de conception**, non une mesure du marché. Réduire/rallonger après pilotes est possible par décision datée.

- **INVITATION : 15** modèles de correspondance privée/événementielle ; RSVP/groupes/cérémonies variables.
- **TICKET : 8** modèles de titre gratuit ou payant (paiement vérifié pour payant), catégorie, zone, validité.
- **ACCREDITATION : 4** modèles de badge/bénéficiaire pour staff, intervenant, diplômé ou exposant ; rôles et zones obligatoires.
- **ACCESS_PASS : 1** modèle multi-jours/entrées ; nombre d'utilisations et fenêtres propres.
- **ANNOUNCEMENT : 2** modèles de simple annonce sans QR d'admission ni AccessEntitlement.

### Grille des formats Figma et dimensions de sortie

| Code | Support et orientation | Dimensions **du frame Figma** | Dimensions physiques de sortie | Règle |
|---|---|---:|---|---|
| D1 | Portrait « story », PNG/JPEG/WebP et PDF digital | **1080 × 1920 px**, 9:16 | PDF numérique à ratio équivalent, sans taille papier imposée | Invitation, annonce, programme ; aucun rognage au partage |
| D2 | Portrait « feed / pièce mobile » | **1080 × 1350 px**, 4:5 | PDF digital de ratio équivalent | Billet, badge, pass et alternative invitation |
| D3 | Carré partage social | **1080 × 1080 px**, 1:1 | PDF numérique carré optionnel | Annonce et invitation courte, **QR présent uniquement si document accordant accès** |
| P1 | Document papier vertical A5 | **1748 × 2480 px** à 300 ppp, approximation de cadre fini | **148 × 210 mm** hors fond perdu | Invitation ou annonce imprimée |
| P2 | Document papier vertical A6 | **1240 × 1748 px** à 300 ppp, approximation de cadre fini | **105 × 148 mm** hors fond perdu | Invitation compacte |
| T1 | Ticket papier paysage, taille de travail | **1890 × 827 px** à 300 ppp approximatifs | **160 × 70 mm** hors fond perdu | Code, catégorie, session ; taille finale à valider imprimeur |
| B1 | Badge nominatif portrait, taille de travail | **1063 × 1535 px** à 300 ppp approximatifs | **90 × 130 mm** hors fond perdu | Accréditation ; marge de perforation/attache à valider |
| P3 | Pass au format carte paysage, taille de travail | **1004 × 638 px** à 300 ppp approximatifs | **85 × 54 mm** hors fond perdu | QR, nom/zone, validité et réentrées ; à tester en impression |

**Important :** Figma travaille avec des frames en pixels ; l'unité mm concerne la sortie physique et le profil de composition. Les valeurs pixel 300 ppp sont **arrondies** et ne constituent pas des spécifications universelles d'imprimeur. Le fond perdu de **3 mm par côté** est une hypothèse initiale à faire confirmer : P1 = 154×216 mm, P2 = 111×154 mm, T1 = 166×76 mm, B1 = 96×136 mm, P3 = 91×60 mm si l'imprimeur exige ce fond perdu sur chaque côté. L'export PDF/impression se fait **localement sur l'appareil client** selon [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md). La qualité vectorielle des textes et du QR est privilégiée, sans promettre que le PDF exporté directement de Figma soit le moteur de personnalisation de production.

## Liste exhaustive des 30 modèles à livrer

| Catégorie | ID Figma | Nom et intention | Type de pièce | Frames numériques | Sortie papier de référence |
|---|---|---|---|---|---|
| Mariage, dot, cérémonies familiales | **HG-M01** | Union classique | `INVITATION` | D1+D2 | P1 |
| Mariage, dot, cérémonies familiales | **HG-M02** | Dot / cérémonie traditionnelle | `INVITATION` | D1+D2 | P1 |
| Mariage, dot, cérémonies familiales | **HG-M03** | Famille et cérémonies multiples | `INVITATION` | D1+D2 | P2 |
| Mariage, dot, cérémonies familiales | **HG-M04** | Union prestige | `INVITATION` | D1+D2 | P1 |
| Mariage, dot, cérémonies familiales | **HG-M05** | Annonce / save the date | `ANNOUNCEMENT` | D1+D3 | P2 |
| Anniversaire et réception privée | **HG-S01** | Anniversaire moderne | `INVITATION` | D1+D3 | P2 |
| Anniversaire et réception privée | **HG-S02** | Réception et fête familiale | `INVITATION` | D1+D2 | P2 |
| Institutionnel et entreprise | **HG-C01** | Réception institutionnelle | `INVITATION` | D1+D2 | P1 |
| Institutionnel et entreprise | **HG-C02** | Lancement de produit | `INVITATION` | D1+D2 | P1 |
| Institutionnel et entreprise | **HG-C03** | Badge équipe / accès staff | `ACCREDITATION` | D2 | B1 |
| Conférence et séminaire | **HG-F01** | Invitation conférence | `INVITATION` | D1+D2 | P1 |
| Conférence et séminaire | **HG-F02** | Billet conférence standard | `TICKET` | D2 | T1 |
| Conférence et séminaire | **HG-F03** | Billet conférence VIP | `TICKET` | D2 | T1 |
| Conférence et séminaire | **HG-F04** | Badge intervenant | `ACCREDITATION` | D2 | B1 |
| Éducation et remise de diplômes | **HG-E01** | Invitation remise de diplômes | `INVITATION` | D1+D2 | P1 |
| Éducation et remise de diplômes | **HG-E02** | Accréditation organisation / diplômé | `ACCREDITATION` | D2 | B1 |
| Cérémonie religieuse | **HG-R01** | Invitation cérémonie privée | `INVITATION` | D1+D2 | P2 |
| Spectacle et arts culturels | **HG-U01** | Vernissage / première | `INVITATION` | D1+D2 | P1 |
| Spectacle et arts culturels | **HG-U02** | Billet spectacle | `TICKET` | D2 | T1 |
| Concert et festival | **HG-K01** | Billet concert standard | `TICKET` | D2 | T1 |
| Concert et festival | **HG-K02** | Billet festival VIP | `TICKET` | D2 | T1 |
| Concert et festival | **HG-K03** | Pass festival multi-jours | `ACCESS_PASS` | D2 | P3 |
| Salon, foire et exposition | **HG-X01** | Invitation inauguration salon | `INVITATION` | D1+D2 | P1 |
| Salon, foire et exposition | **HG-X02** | Billet visiteur salon | `TICKET` | D2 | T1 |
| Salon, foire et exposition | **HG-X03** | Badge exposant | `ACCREDITATION` | D2 | B1 |
| Gala et collecte de fonds | **HG-G01** | Invitation gala de prestige | `INVITATION` | D1+D2 | P1 |
| Gala et collecte de fonds | **HG-G02** | Billet gala | `TICKET` | D2 | T1 |
| Autres événements / générique | **HG-O01** | Invitation universelle | `INVITATION` | D1+D2 | P2 |
| Autres événements / générique | **HG-O02** | Billet universel | `TICKET` | D2 | T1 |
| Autres événements / générique | **HG-O03** | Annonce informative sans accès | `ANNOUNCEMENT` | D1+D3 | P1 |

### Quantité par catégorie

| Type d'événement | Nombre de modèles |
|---|---:|
| Mariage, dot, cérémonies familiales | **5** |
| Anniversaire et réception privée | **2** |
| Institutionnel et entreprise | **3** |
| Conférence et séminaire | **4** |
| Éducation et remise de diplômes | **2** |
| Cérémonie religieuse | **1** |
| Spectacle et arts culturels | **2** |
| Concert et festival | **3** |
| Salon, foire et exposition | **3** |
| Gala et collecte de fonds | **2** |
| Autres événements / générique | **3** |
| **Total** | **30** |

**Méthode de livraison** : 30 **masters** Figma, chacun avec **un frame numérique principal** (D1 pour INVITATION/ANNOUNCEMENT, D2 pour TICKET/ACCREDITATION/ACCESS_PASS), et le **frame alternatif** D2 ou D3 lorsque précisé dans la ligne. Chaque master inclut également un **frame de référence papier** P1/P2/T1/B1/P3. Cela représente **30 frames numériques principaux + 17 variantes numériques secondaires + 30 frames papier = 77 frames de référence** au total. Les frames ne sont pas 78 modèles différents : seules les 30 compositions maîtresses sont des entrées catalogue. Le moteur client peut exporter plusieurs formats PNG/JPEG/WebP/PDF à partir de ces compositions validées sans rendre de nouveaux fichiers Figma spécifiques à chaque MIME.

## Règles par `documentKind` et données variables

- **INVITATION** : titre, hôtes, programme par cérémonie, dates/lieux/itinéraires, destinataire/groupe, quota, RSVP séparé, catégorie/zone/table facultative, QR uniquement lorsque droit émis et actif.
- **TICKET** : événement/session/catégorie/prix (si affichage autorisé), conditions de transfert/revente, référence non secrète, QR validé après paiement réellement confirmé ou allocation gratuite autorisée ; pas de texte de cérémonie obligatoire.
- **ACCREDITATION** : identité professionnelle minimale, rôle, zones, journées/plages horaires, organisation, photo facultative sous justification, QR de permission révocable. Ne pas mettre d'information sensible dans un badge public.
- **ACCESS_PASS** : titulaire ou porteur selon politique, sessions/jours, quota de passages, limites de réentrée, zones, expiration, QR valide selon règle.
- **ANNOUNCEMENT** : titre/communication/date/lieu public ou autorisé, appel à réponse ou lien d'information facultatif, **aucun QR d'admission actif** ; si un QR d'information figure dans le design, il doit avoir un type visuel et sémantique distinct.

Une catégorie d'événement n'est pas liée définitivement à un `documentKind` : le catalogue initial propose des designs adaptés au cas dominant, mais le moteur métier peut composer un document conforme à une autre catégorie dès lors qu'un template compatible existe et que les droits sont validés.

## Consignes obligatoires pour le projet Figma source

1. **Source Figma uniquement.** Le designer fournit les premiers composants, variantes et assets par fichier/projet Figma. Le développement ne dessine pas arbitrairement les mêmes modèles en code. **Ne jamais modifier un ancien projet Figma sans autorisation ciblée** ; importer ou référencer les modèles livrés après validation.
2. Un master = ID stable `HG-M01`... ; variante = `D1/D2/D3/P1/P2/T1/B1/P3`. Conserver l'ID et `templateVersion` ; renommer visuellement n'altère pas l'ID technique.
3. Champs dynamiques dans des zones balisées et contraintes, ex. `{{event.title}}`, `{{session.date}}`, `{{recipient.name}}`, `{{recipient.allowedCount}}`, `{{credential.qr}}` ; coordonnées de QR ne doivent pas être une image statique avec secret.
4. Chaque variante comporte **zones de protection QR** pour toutes les pièces à droit d'accès, découpes et zones sûres print, règles de multi-lignes/longs noms, variantes sur fonds clair et sombre, état aperçu sans QR actif.
5. Typographies, images, SVG et logos : provenance/licences et export/livraison autorisés ; pas de captures Figma raster en tant que modèle personnalisé en production.
6. Exportables au développeur : **manifeste de modèle versionné** (champs obligatoires, type de document, layout constraints, zones QR, ratios, dimensions, assets non personnels, licences), **ressources vectorielles statiques**, images de base, jeux de données fictifs et screenshots QA.
7. Respect de l'identité HappiGuest pour l'éditeur, tout en laissant les couleurs des modèles d'événement indépendantes ; pas de cartes/ombres décoratives obligatoires.
8. **Local-only** : le client charge les manifests/assets statiques approuvés, insère les données autorisées et génère le document chez l'utilisateur ; le serveur ne conserve jamais les fichiers générés.
9. **Test de rendu** obligatoire sur Web et Android pris en charge : mêmes informations sur chaque variante, PDF et PNG/JPEG/WebP conformes, QR après compression, impression/BAT selon prestataire, aucune fuite inter-organisation.
10. Si un modèle fourni par Figma ne respecte pas ses schémas, contraintes ou droits de reproduction, statut **BLOCKED** pour ce modèle et non substitution par un visuel inventé en production.

## Découpage conseillé de la production Figma

- **Vague design A (13 modèles)** : mariage/dot (5), anniversaire/réception (2), institutionnel (3), et conférence (3 premiers F01..F03). But : démonstrations et événements privés, sans publier de fonction backend non prête.
- **Vague design B (9 modèles)** : conférence intervenant F04 (1), éducation (2), religieux (1), culture (2), concert (3).
- **Vague design C (8 modèles)** : exposition (3), gala (2), génériques (3).

Les 30 modèles constituent le **catalogue initial visé** ; une entrée Figma validée ne suffit pas à rendre le document vendable, faute de générateur local, tests et gates P1–P6.

## Tests de réception Figma CAT

- CAT-01 : 30 IDs uniques, 11 catégories, décomptes exacts par documentKind, aucune frame manquante des 78.
- CAT-02 : schémas différents invitation, billet, accréditation, pass, annonce ; ANNOUNCEMENT sans QR d'accès.
- CAT-03 : QR jamais déformé/coupé sur toutes variantes ; zone de protection et case d'aperçu sans credential actif.
- CAT-04 : A5/A6/ticket/badge/pass aux dimensions précisées ou impossibilité documentée par imprimeur.
- CAT-05 : accents FR, prénoms longs, plusieurs cérémonies et RSVP/places sans chevauchement.
- CAT-06 : export assets source légal, manifest de composants, version stable ; pas de rasterisation totale d'un texte modifiable.
- CAT-07 : saisie local-only et comparaison visuelle des rendus sur plusieurs appareils, sans fichier serveur.


## Exigence prioritaire de QR unifié à double usage — 7 novembre 2026

**Politique QR commune aux 30 masters Figma :** sur chaque invitation émise avec RSVP et droit d'entrée, un **unique QR dynamique** `{{credential.unifiedQrUrl}}` porte la même valeur URL sur tous les profils D1/D2/D3/P1/P2. Aucun QR « RSVP » secondaire ; les tickets/badges/passes gardent leurs champs/flux propres, annonces sans droit ne reçoivent pas de QR d'admission. Le designer ne dessine jamais un vrai QR à token dans une maquette Figma, mais un placeholder inactif. QA UQR-01..16. [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).
