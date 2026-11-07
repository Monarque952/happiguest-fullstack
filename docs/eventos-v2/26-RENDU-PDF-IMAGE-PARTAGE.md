# 26 — Rendu d'invitations, billets et accréditations en PDF et en image

**Statut : spécification normative de conception, 7 novembre 2026 ; aucun moteur de rendu V2 livré.**
**Décision impérative : génération et sauvegarde 100 % sur appareil ; zéro fichier individuel rendu, temporaire ou archivé sur serveur, conformément à [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md).**

## Matrice de sorties

| Support | Profils prévus | Usage | Définition de livraison |
|---|---|---|---|
| PDF digital | portrait ou format natif adapté, page(s) bornée(s) | partage/archivage individuel | PDF téléchargé avec typographie, informations et QR lisibles |
| PDF impression | A6/A5 ou format BAT approuvé, fonds perdus/CMJN selon imprimeur | impression physique | PDF prépresse validé, spécification imprimier, version et BAT |
| PNG | portrait 9:16, carré 1:1, vertical 4:5, éventuellement format personnalisé borné | partage WhatsApp/réseaux en conservant détails | image raster sans compression avec QR scannable |
| JPEG | mêmes ratios | partage léger de visuels photographiques | qualité paramétrée et contrôlée, sans artefacts invalidant QR |
| WebP | mêmes ratios sous réserve de compatibilité des canaux ciblés | téléchargement et partage léger | fallback PNG/JPEG si app réceptrice incompatible |

Profils initiaux de référence : 1080×1920 (story vertical), 1080×1350 (4:5) et 1080×1080 (carré). Ce sont des **profils proposés**, pas une garantie que toute application de messagerie conserve sans recadrage ni compression. Le client choisit le profil en voyant un aperçu réel ; le système ne génère pas aveuglément un carré par découpe d'un portrait. Chaque ratio dispose de règles de layout/reflow propres.

Aucune vidéo animée, GIF, auto-publication sur réseau social ou distribution WhatsApp automatisée n'est incluse dans ce lot. Ces canaux nécessitent des fournisseurs, coûts et validations distincts. L'envoi manuel ne peut jamais être marqué « livré » sans confirmation d'un prestataire.

## Pipeline obligatoire : émission serveur, fichier généré exclusivement sur l'appareil

1. Le backend valide les droits, quotas, états de paiement éventuels et émet **uniquement des enregistrements métier et le credential** ; aucun PDF ou image généré côté API.
2. Le backend fournit à une session autorisée un **payload JSON métier** versionné et minimisé avec template/version, événement, session, destinataire et secret QR si dûment autorisé. Réponse HTTPS no-store, pas de fichiers, secrets jamais journalisés.
3. Le **client Web/Android** génère en mémoire le PDF/PNG/JPEG/WebP depuis ses ressources Figma statiques et un moteur local ; les aperçus n'ont pas de QR actif.
4. Le **client enregistre le fichier sur l'appareil** via téléchargement ou sélecteur natif et peut le partager lui-même ; le serveur ne voit et ne conserve aucun binaire généré.
5. Des exports différents d'une émission ne consomment pas plusieurs droits. Après révocation, l'ancien fichier peut encore exister chez un tiers, mais son QR sera refusé par le backend.
6. Pour régénérer depuis un autre appareil, nouveau contrôle d'autorisation et nouveau rendu local depuis les données structurées ; pas de bibliothèque d'artefacts serveur. Politique d'accès aux credentials et de rotation explicite.

**Cette politique prévaut sur toute suggestion de rendu asynchrone, job serveur, stockage privé, URL d'artefact ou CDN en documentation antérieure.** Détails et interdits en [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md). Formats Figma en [31](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md).

## Sûreté du QR dans les fichiers partageables

- Le QR unifié d'une invitation RSVP **encode intentionnellement une URL HTTPS tokenisée** qui sert au portail invité et au contrôle sécurisé : c'est un **secret porteur**. Ne pas révéler l'URL/son token en nom de fichier, logs/proxy, analytics, Referer, EXIF ni métadonnées publiques ; empêcher indexation/cache/tiers sur la page invitée. Une image envoyée peut être copiée, recadrée ou retransmise. Voir [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).
- Préserver zone de silence et contraste ; ne jamais superposer décoration, logo ou texte au-dessus des modules QR.
- Réserver une zone minimale vérifiée par essais papier et téléphones ; privilégier une tuile QR à fond clair dans les templates sombres.
- Tester décodage après export direct ET après compression/transmission de plusieurs applications cibles sur appareils réels. La version JPEG peut être refusée par validation si le QR dégradé devient illisible ; offrir PNG/PDF.
- Une invitation, un billet et une accréditation affichent des métadonnées différentes : billets : catégorie, session, conditions et référence non secrète ; invitations : hôtes, cérémonie(s), groupe, RSVP ; accréditations : rôle/zone/durée et visibilité minimale.
- Pour les images publiques promotionnelles sans accès : aucun QR d'admission réel. Si un QR d'information existe, il ne doit pas être confondu avec le credential.
- Le fichier nominatif n'est créé que sur un appareil habilité. L'API contrôle le droit de récupérer le payload JSON et, si nécessaire, le credential ; aucune URL publique de fichier généré ne doit exister.

## Qualité visuelle et canaux

- Rendu reproductible et stabilisé : polices embarquées uniquement avec licence, images sous contrôle de provenance et de poids, mise en page fixée par template versionné, métadonnées minimisées, aucune dépendance à une police web réseau le jour J.
- Aucun texte essentiel ne doit être tronqué. Priorité dans les petites images : identité événement, date, lieu, catégorie/zone, bénéficiaire, QR ; afficher programme détaillé et CGV via page authentifiée ou pièce annexe plutôt que rendre le QR microscopique.
- Contrôles nom long, accents, langages directionnels si activés, plusieurs cérémonies, nombreuses sessions, groupes. Export impression et partage peuvent utiliser des compositions différentes mais garder les mêmes faits.
- Interdire la transformation automatique en PDF raster flou si le moteur sait rendre textes et QR vectoriels ; image raster en sRGB et vérification d'orientation.
- Budget de poids recommandé : paramétrable par canal, mesuré en pilote. Aucune limite ferme en Mo ne peut être prétendue universelle à WhatsApp/Email.
- UI mobile/Web : « Enregistrer PDF », « Enregistrer PNG », « Enregistrer JPEG/WebP », « Partager le fichier » depuis l'appareil ; aucun lien d'artefact serveur. Jamais de bouton donnant à tort le statut « envoyé ».
- Les prévisualisations gratuites peuvent être enregistrées uniquement avec watermark/QR inactif et une politique anti-abus ; elles ne constituent pas un fichier d'accès final.

## Sécurité : zéro fichier généré sur serveur

Aucun DocumentArtifact binaire, storageKey, lien serveur de téléchargement d'image/PDF, cache CDN, worker de rendu, fichier temporaire, archive ou backup contenant des fichiers d'invitation n'est autorisé en production. Le backend conserve uniquement les données métier structurées et les droits/credentials protégés. Métadonnées et état du rendu peuvent être conservés **localement sur appareil** ; les captures et pièces jointes automatiques de télémétrie sont interdites. L'utilisateur est informé que les fichiers enregistrés sur son appareil ne peuvent pas être restaurés par le serveur ; une réédition passe par nouveau rendu local autorisé.

Référence exhaustive [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md).

## Cas d'acceptation MEDIA

- MEDIA-01 : un même document rendu PDF, PNG, JPEG et WebP => faits/permissions identiques, QR actif identique et valable ; aucune émission facturée plusieurs fois.
- MEDIA-02 : portraits 9:16, 4:5, carré : aucun recadrage de QR, lieu, date ou nom, aucune superposition.
- MEDIA-03 : QR lisible sur trois téléphones après export direct, et essais de partage/compression représentatifs ; noter toute incompatibilité.
- MEDIA-04 : prévisualisation sans QR actif, même en utilisant un téléchargement direct de l'aperçu.
- MEDIA-05 : dix exports locaux du même document, même sur deux appareils autorisés : aucun nouveau droit, aucun rendu/fichier serveur, aucun débit additionnel.
- MEDIA-06 : JPEG trop compressé => échec contrôlé avec PNG proposé, pas d'image dangereusement « livrée ».
- MEDIA-07 : révocation/rotation de credential => anciens fichiers ne donnent plus accès, historique inchangé.
- MEDIA-08 : aucun PDF/image généré dans API, logs, caches, traces, backups ou CDN ; secret QR absent des URL, métadonnées et analytics.
- MEDIA-09 : print A6 et format fourni par imprimeur avec fond perdu et BAT ; rendu stable sur sortie réelle.
- MEDIA-10 : billet, invitation, accréditation et annonce exportés avec champs obligatoires distincts.
- MEDIA-11 : erreur, annulation, réessai et sauvegarde locale sûrs ; payload JSON autorisé, aucun téléchargement d'artefact serveur.
- MEDIA-12 : langues/accentuation/longs noms testés sur toutes les proportions.

## Découpage

P3-A : moteur de rendu **local** Web/Android à partir des modèles **fournis dans Figma**, previews PDF/images sans QR actif ; P3-B/C : émission métier/credential côté serveur sans fichier ; P3-D : partage manuel ; P3-E : PDF physique généré sur appareil et transmis volontairement à l'imprimeur ; P5 : même moteur local pour tickets et accréditations. P6 : NS-01..10 et CAT-01..07 plus tests MEDIA.


## QR unifié RSVP / accès — norme prioritaire du 7 novembre 2026

**QR unifié :** le renderer sur l'appareil encode **l'URL HTTPS canonique et tokenisée** exactement une fois par invitation RSVP donnant accès ; **même valeur** dans PDF/PNG/JPEG/WebP/print. L'URL portant un token est un **secret sensible** : exclure contenu URL/chemin tokenisé des logs, caches, analytics, Referer et télémétrie ; ne jamais placer ce secret en nom de fichier ou métadonnées. Aucun QR distinct RSVP vs entrée, aucun fichier rendu sur serveur. [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).
