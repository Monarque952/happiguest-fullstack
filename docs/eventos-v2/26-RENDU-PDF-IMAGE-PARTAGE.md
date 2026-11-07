# 26 — Rendu d'invitations, billets et accréditations en PDF et en image

**Statut : spécification normative de conception, 7 novembre 2026 ; aucun moteur de rendu V2 livré.**
**Décision demandée : le choix de support est indépendant du type de pièce, du paiement et du droit d'accès.**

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

## Pipeline commun, peu importe INVITATION/TICKET/ACCREDITATION/PASS

1. Construire une source sémantique immuable et versionnée : DocumentDefinition, templateVersion, event/session/venue snapshots, destinataire autorisé, droit d'accès/credential associé et statut.
2. Prévisualiser (PREVIEW) sans émission, sans quota consommé et sans QR actif. Watermark visible ou QR volontairement non exploitable.
3. Valider contenu, date/fuseau, schéma, droit, crédits, dimensions, zone de QR et licence des assets.
4. Émettre (ISSUE) le document logique **une seule fois**, idempotence + transaction créant les droits et le credential nécessaires.
5. Déclencher RENDER_VARIANT en asynchrone si utile : type MIME, profil, langue, template, numéro de révision, source hash. Plusieurs exports du **même document émis** ne consomment pas plusieurs quotas d'émission, sauf option commerciale distincte clairement commandée.
6. Valider automatiquement fichiers + décodeur QR, dimensions, zones sûres et empreintes ; échec de rendu n'annule pas silencieusement le droit déjà émis et n'induit pas un nouveau débit.
7. Fournir téléchargement autorisé (lien signé court si nécessaire) et métadonnées de téléchargement sans secret QR dans l'URL ; stockage privé par organisation/événement.
8. Révision/réémission : distinguer correction de graphisme/texte sans changement de droit, changement d'identité ou session, et rotation de Credential. Les anciens artefacts sont marqués périmés lorsque les règles d'accès changent ; seule la décision serveur fait foi.

La même source logique doit rendre le PDF et les images ; aucun deuxième générateur autonome en UI ne réinterprète les droits, prix ou noms.

## Sûreté du QR dans les fichiers partageables

- Le QR de contrôle d'accès reste un credential sensible : ne jamais l'exposer dans un URL, nom de fichier, analytics, exif, journal ou métadonnée publique. Toute image envoyée peut être copiée, recadrée ou retransmise.
- Préserver zone de silence et contraste ; ne jamais superposer décoration, logo ou texte au-dessus des modules QR.
- Réserver une zone minimale vérifiée par essais papier et téléphones ; privilégier une tuile QR à fond clair dans les templates sombres.
- Tester décodage après export direct ET après compression/transmission de plusieurs applications cibles sur appareils réels. La version JPEG peut être refusée par validation si le QR dégradé devient illisible ; offrir PNG/PDF.
- Une invitation, un billet et une accréditation affichent des métadonnées différentes : billets : catégorie, session, conditions et référence non secrète ; invitations : hôtes, cérémonie(s), groupe, RSVP ; accréditations : rôle/zone/durée et visibilité minimale.
- Pour les images publiques promotionnelles sans accès : aucun QR d'admission réel. Si un QR d'information existe, il ne doit pas être confondu avec le credential.
- Le fichier peut être nominatif si la politique l'exige ; accès au téléchargement protégé avec vérification du destinataire et durée adaptée ; pas d'indexation de fichiers nominaux.

## Qualité visuelle et canaux

- Rendu reproductible et stabilisé : polices embarquées uniquement avec licence, images sous contrôle de provenance et de poids, mise en page fixée par template versionné, métadonnées minimisées, aucune dépendance à une police web réseau le jour J.
- Aucun texte essentiel ne doit être tronqué. Priorité dans les petites images : identité événement, date, lieu, catégorie/zone, bénéficiaire, QR ; afficher programme détaillé et CGV via page authentifiée ou pièce annexe plutôt que rendre le QR microscopique.
- Contrôles nom long, accents, langages directionnels si activés, plusieurs cérémonies, nombreuses sessions, groupes. Export impression et partage peuvent utiliser des compositions différentes mais garder les mêmes faits.
- Interdire la transformation automatique en PDF raster flou si le moteur sait rendre textes et QR vectoriels ; image raster en sRGB et vérification d'orientation.
- Budget de poids recommandé : paramétrable par canal, mesuré en pilote. Aucune limite ferme en Mo ne peut être prétendue universelle à WhatsApp/Email.
- UI mobile/Web : « Télécharger PDF », « Télécharger PNG », « Télécharger JPEG », « Partager » (API native si disponible ; fallback téléchargement et copie du lien approuvé). Jamais de bouton donnant à tort le statut « envoyé ».
- Les prévisualisations gratuites peuvent être enregistrées uniquement avec watermark/QR inactif et une politique anti-abus ; elles ne constituent pas un fichier d'accès final.

## Sécurité, stockage et conservation

Chaque variante : artifactId, documentId, documentRevision, templateVersion, format, profile, pixelWidth/Height si image, fileSize, contentHash, createdAt, status, storageKey privé, expiresAt et renderedFromHash. Ne pas conserver les rendus contenant PII au-delà d'une durée contractuelle justifiée ; séparer conservation d'audit non nominatif et suppression des artefacts. Re-rendu idempotent : clé (documentRevision, renderProfile, locale, format). Autorisation serveur à chaque récupération ; rate-limit/quotas d'export et antivirus/validation de toute image client uploadée.

## Cas d'acceptation MEDIA

- MEDIA-01 : un même document rendu PDF, PNG, JPEG et WebP => faits/permissions identiques, QR actif identique et valable ; aucune émission facturée plusieurs fois.
- MEDIA-02 : portraits 9:16, 4:5, carré : aucun recadrage de QR, lieu, date ou nom, aucune superposition.
- MEDIA-03 : QR lisible sur trois téléphones après export direct, et essais de partage/compression représentatifs ; noter toute incompatibilité.
- MEDIA-04 : prévisualisation sans QR actif, même en utilisant un téléchargement direct de l'aperçu.
- MEDIA-05 : dix replays asynchrones d'un rendu => un droit, un seul artifact logique par variante, aucune duplication de paiement/quota.
- MEDIA-06 : JPEG trop compressé => échec contrôlé avec PNG proposé, pas d'image dangereusement « livrée ».
- MEDIA-07 : révocation/rotation de credential => anciens fichiers ne donnent plus accès, historique inchangé.
- MEDIA-08 : URL, logs, EXIF et analytics ne révèlent ni secret QR ni contact personnel.
- MEDIA-09 : print A6 et format fourni par imprimeur avec fond perdu et BAT ; rendu stable sur sortie réelle.
- MEDIA-10 : billet, invitation, accréditation et annonce exportés avec champs obligatoires distincts.
- MEDIA-11 : erreur asynchrone et retry sûrs, téléchargement soumis au rôle/membership, liens expirés rejetés.
- MEDIA-12 : langues/accentuation/longs noms testés sur toutes les proportions.

## Découpage

P3-A : moteur sémantique + profils de rendu + previews PDF/PNG avant émission ; P3-B/P3-C : credential serveur et émission atomique ; P3-D : partage manuel et RSVP ; P3-E : impression/BAT. Réutiliser en P5 pour les billets et accréditations, pas de second moteur de rendu. P6 : tests canaux réels et charge.
