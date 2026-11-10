# 32 — Norme UQR : QR unifié à double usage (RSVP public + admission HappiGuest)

**Décision produit obligatoire — 7 novembre 2026. Statut : spécification normative, non implémentée ni testée.** Applicable à EventOS V2, en complément de [25](25-TAXONOMIE-EVENEMENTS-DROITS.md), [26](26-RENDU-PDF-IMAGE-PARTAGE.md), [27](27-CONTRATS-DONNEES-POLITIQUES.md), [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md) et [31](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md). Une PR de documentation n'est pas une preuve de fonctionnement.

## Exigence principale UQR-00 — UN SEUL QR ÉMIS, DEUX COMPORTEMENTS SELON LE LECTEUR

Pour toute **invitation qui accorde un droit d'accès et comporte un RSVP**, le PDF, le PNG, le JPEG, le WebP et le document papier contiennent **exactement la même matrice de QR et exactement la même valeur encodée** : une **URL HTTPS canonique d'invitation**, contenant un identifiant opaque cryptographiquement imprévisible. **Jamais deux QR distincts « RSVP » et « entrée »** sur cette invitation.

- **Caméra / lecteur QR ordinaire** : reconnaît l'URL et propose de l'ouvrir dans le navigateur. La page **invité** affiche uniquement les données accessibles au détenteur du lien, et présente le formulaire de confirmation/refus RSVP si cette prestation est activée et la période ouverte. Ne marque jamais une admission.
- **Scanner HappiGuest authentifié** : reconnaît l'URL comme **QR unifié HappiGuest**, extrait la valeur selon un parseur strict, transmet la preuve au **service d'accès sécurisé** avec événement/session/porte et agent authentifié, puis affiche ADMIT / DENY / REVIEW à partir de la décision serveur. **Ne lance pas le navigateur** et ne fait jamais de `GET` public RSVP à la place du contrôle.
- **Même invitation, même token, un seul droit/credential logique actif**, hors rotation/réémission explicitement déclenchée. Le RSVP et la tentative de check-in ne génèrent pas de nouveaux QR et ne changent pas le contenu de l'URL. Les variantes graphiques et appareils réutilisent la même valeur canonique.
- **Page publique et admission restent deux APIs distinctes** ; « un seul QR » ne signifie ni absence d'autorisation, ni fusion des permissions, ni admission sur la base d'un simple RSVP.

### Schéma logique de la valeur encodée

`https://<guest-origin-https-configuré>/i/<opaque-token>`

Le chemin `/i/{token}` est compatible avec la forme **du lien RSVP V1** observée dans `PublicRsvpService.kt` ; la décision précise la **cible V2** et n'affirme pas que la V1 enregistre déjà cette URL comme `invitations.qr_value`. Le host HTTPS provient d'une configuration vérifiée (liste d'origines autorisées ; déploiements/renommage par migration explicite), **pas d'une URL arbitraire fournie dans un QR**. Le token est une valeur porteuse secrète — **une URL à token n'est PAS publique ni non sensible** — sans nom, téléphone, eventId incrémental, PII, montant, rôle, statut ou droit lisible en clair. Éviter paramètres de requête et fragments pour la preuve d'accès.

La représentation du QR ne doit pas intégrer un mot de passe de compte, un cookie de session, ou le JWT de l'agent. Le système de contrôle reçoit le **contenu brut du QR** et la session authentifiée de l'agent dans des canaux séparés.

## Modèle de données et cycle d'émission

- Source commune : `Invitation` / `AccessEntitlement` / `UnifiedInvitationCredential` (noms indicatifs, à réconcilier avec le schéma V1 et OpenAPI). Un même credential est lié à une invitation, un événement propriétaire, des sessions autorisées, une capacité et des états d'activation/révocation.
- L'émission serveur, **en transaction idempotente**, crée le droit et le token de forte entropie généré côté serveur, **une seule fois** pour l'invitation active. Le rendu local reçoit l'URL exacte après permission, sans créer de nouveau token.
- Référence non sensible (UUID) et hash à sens unique du token permettent le lookup/revocation côté backend. **Pour permettre la régénération sur un autre appareil en conservant le même QR**, la conservation du token brut **uniquement chiffré au repos, avec accès extrêmement restreint**, peut être utilisée si validée par ADR sécurité et gestion des clés. Sinon il faut choisir une **rotation/réémission explicite** qui invalide le QR antérieur. Il est **impossible de récupérer un token uniquement depuis son hash**. Ne jamais inventer une récupération implicite.
- Une sauvegarde du **credential structuré chiffré** et des données métier est autorisée conformément à [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md) ; sauvegarder un **fichier PDF, image, thumbnail ou archive d'invitation** sur serveur reste strictement interdit.
- Les liens/credentials V1 (`qr_value` historique pour check-in, `invitation_access_tokens` pour RSVP) **ne sont pas fusionnés destructivement**. La V2 introduit des données/versionnements additifs et une branche de résolution legacy testée : ancien QR de contrôle et ancien lien invité continuent à fonctionner selon leurs droits historiques. Une nouvelle invitation V2 utilise exclusivement le QR unifié. Aucune migration silencieuse modifiant un QR déjà distribué.
- La création/réémission d'un lien RSVP V1 révoque actuellement le lien précédent : la V2 ne doit **pas déclencher une rotation du QR d'accès** lors d'un simple envoi, d'un nouvel export PDF/image, d'une réponse RSVP ou d'une prévisualisation. Seule une opération de sécurité/réémission explicite peut révoquer/rotater.

## Deux surfaces de sécurité, un token porte-bon

1. **Vue invité** : possession du lien permet uniquement les opérations publiques prévues (consulter un minimum d'informations de *sa* pièce, répondre au RSVP selon deadline/version, sélectionner les bénéficiaires prévus). Aucun endpoint public ne retourne la clé d'agent, le registre global des invités, les admissions des tiers, l'export d'autres documents ou un bouton d'admission.
2. **Vue agent** : authentification forte selon système existant, membership événement/organisation, session/zone/porte, permission ADMIT, vérification du token révoqué/rotaté/expiré, entitlement et capacité, limites de re-entry, règles de RSVP, transactions et idempotence. La simple lecture du lien par une caméra ordinaire **n'est jamais une validation d'entrée**.
3. **Lien URL sensible** : utiliser `Cache-Control: no-store` pour réponses porteuses de données personnelles, `Referrer-Policy: no-referrer`, pages `noindex`, aucune analytics tierce/script tiers sur la page invitée, pas de préchargement ni preview enrichie révélant le token ; s'assurer que reverse-proxy/CDN, access logs, APM, exceptions, support et marketing ne collectent **pas le chemin tokenisé**. Redaction de l'URL en amont de tous logs. Les moteurs de partage peuvent conserver l'URL sur des systèmes tiers choisis par l'utilisateur : ne pas promettre de confidentialité totale après partage.
4. **QR copiable** : cette architecture identifie un **titre porteur** et **ne prouve pas l'identité physique de la personne**. Énoncer cette limite dans la formation ; selon l'événement, contrôler l'identité du porteur ou utiliser des tickets nominatifs, des quotas atomiques et les historiques de scan. Une photographie du QR peut être réutilisée : ne pas promettre une anti-fraude absolue.

## Règles RSVP et effet sur l'admission

- `RSVP_NOT_REQUIRED` : le QR ouvre la page d'informations sur l'invitation ; aucun formulaire obligatoire. Le même QR fonctionne au contrôle.
- `RSVP_REQUIRED` : la page permet de confirmer/refuser et, pour un groupe, de sélectionner 0..N bénéficiaires dans la limite de la capacité. **Seules les personnes confirmées** sont admissibles par défaut, sauf dérogation de supervision auditée. Aucune admission automatique au moment de la réponse.
- `RSVP_OPTIONAL` : la réponse est informative ; son effet sur le check-in doit être défini **explicitement** par la politique événement avant l'émission. Une réponse refusée ne doit pas être silencieusement traitée comme « confirmée ».
- À l'expiration du délai RSVP, le même lien ouvre si encore autorisé une **page lecture seule** avec statut et informations autorisées ; ne pas remplacer le QR. Une date limite RSVP n'est pas par définition une date d'expiration du droit d'accès.
- À la révocation/rotation, le même ancien QR ouvre une page « lien invalide/expiré » sans divulgation d'invités et est refusé au scanner.
- Un RSVP groupe partiel ne supprime pas la capacité émise, mais l'admission respecte **à la fois** capacité d'entitlement, bénéficiaires confirmés, places encore disponibles et politique par session. Deux scanners concurrents ne peuvent jamais admettre davantage de personnes que le solde autorisé.
- Un changement de statut RSVP après une admission existante doit conserver l'audit et **ne pas annuler rétroactivement l'admission physique**. La règle des admissions futures et une éventuelle supervision doivent être documentées.
- Billets, accréditations et passes peuvent réutiliser le **principe d'URL canonique reconnue par deux lecteurs**, mais leur page ordinaire montre le statut et les informations propres au titre, et ne présente de RSVP **que lorsque ce parcours a été explicitement activé**. Une ANNOUNCEMENT sans droit d'accès ne reçoit **aucun QR de validation d'entrée**.

## Contrats API candidats, sans implantation supposée

- `POST /api/v1/events/{eventId}/invitations/{id}/issue` (illustratif) : authentifié, idempotent, droits/credential logiques seulement ; ne crée aucun fichier.
- `GET /api/v1/events/{eventId}/documents/{documentId}/render-payload` (route déjà proposée en 30) : autorisé, réponse JSON contenant `unifiedQrUrl` canonique sous les conditions du credential, avec `documentKind`, `rsvpMode`, `credentialVersion`, statut et informations minimisées ; **aucun binaire PDF/image**.
- `POST /api/v1/public/invitation-links/resolve` / `PUT .../rsvp` : sémantique publique RSVP existante réutilisée ou adaptée de façon compatible, jamais une opération d'admission.
- `POST /api/v1/access/resolve-qr` (illustratif) : **route protégée**, corps contenant `qrContent` = URL intégrale + `eventId/sessionId/gateId` et identifiant d'idempotence selon action ; retourne informations de décision autorisées sans consommer nécessairement une admission ; `check-in` confirmé via transaction distincte si l'UX le demande. **Ne jamais admettre sur simple `GET` de page.**
- Scanner Android : parser strict de schémas `https:`, host allowlist, path `/i/{token}`, aucune redirection réseau externe, aucun suivi de lien avant validation, aucune conversion automatique en `qrValue` legacy ; le backend décide de la validité et l'application **doit bloquer les faux succès offline**.
- Tous les noms d'endpoints proposés devront être réconciliés avec les routes V1 `/api/v1/invitations/resolve`, `/api/v1/check-ins` et l'OpenAPI ; pas de route créée par le présent document.

## Exigences UI, Figma, rendu local et exploitation

- Sur chacun des **30 masters Figma compatibles**, la zone de QR correspond à un **slot dynamique unique** `{{credential.unifiedQrUrl}}` ; conserver zone calme, contraste et lisibilité après compression, photo, écran ou impression. **Pas de QR RSVP séparé** sur la même invitation.
- Le PDF, PNG, JPEG, WebP d'une même pièce portent les **mêmes octets de contenu QR** pour une version donnée, sans le stocker côté serveur. Sur Android/Web l'application cliente produit les fichiers **localement** depuis un payload métier sécurisé conformément à 30 ; le backend ne stocke jamais le QR comme image.
- L'interface de l'invité affiche RSVP ouvert/confirmé/partiel/refusé/fermé sans donner de bouton « Valider l'entrée ». L'interface terrain affiche les droits et consommations par événement et session.
- Prévoir le support opérationnel : URL compromise ou imprimé perdu => rotation/reissue explicitée, téléchargement local d'un nouveau document, anciens QR refusés ; pas de récupération de PDF sur serveur.

## Tests contractuels UQR (bloquants)

| ID | Preuve à fournir |
|---|---|
| UQR-01 | **Même QR exact** sur PDF, PNG, JPEG, WebP, impression et double export local : le contenu décodé est identique ; zéro fichier serveur |
| UQR-02 | Caméra ordinaire sur ce QR → URL HTTPS autorisée → page RSVP de cette invitation ; aucune admission créée |
| UQR-03 | Scanner Android HappiGuest sur **les mêmes octets** → parse URL et résolution côté backend avec permission agent ; état d'accès exact |
| UQR-04 | Agent absent/non habilité : refus d'API d'admission malgré possession de l'URL ; aucun appel public ne déclenche un check-in |
| UQR-05 | RSVP REQUIRED : pending/declined/partially accepted → droits et capacités cohérents avec politique, sans admission automatique |
| UQR-06 | RSVP expiré : page lecture seule autorisée ; QR inchangé ; pas d'expiration automatique du droit d'admission |
| UQR-07 | Rotation/révocation : ancien QR refusé au contrôle, page publique non divulguante ; nouveau QR émis seulement par action explicite |
| UQR-08 | Événement multi-cérémonies : un QR pointe vers la bonne invitation, accès refusé aux sessions non autorisées |
| UQR-09 | Famille 4 places, 2 RSVP confirmés : deux admissions max, et sous concurrence de plusieurs appareils aucun double débit ni suradmission |
| UQR-10 | Ancien QR V1 brut et ancien lien RSVP continuent de fonctionner selon leur comportement historique, sans migration cassante |
| UQR-11 | URL tokenisée jamais présente dans logs HTTP, APM, reverse-proxy, analytics, captures crash ; réponse page no-store/no-referrer/noindex |
| UQR-12 | Téléphones/reproducteurs multimédias et images compressées : QR lisible, URL intacte, y compris variantes Figma 9:16/4:5/1:1 |
| UQR-13 | Réexport PDF/image depuis un second client autorisé reproduit le token, ou entraîne une rotation **explicite** testée ; jamais de récupération implicite depuis hash |
| UQR-14 | ANNOUNCEMENT sans droit d'accès ne permet pas un check-in ; titre billet/accréditation n'ouvre pas automatiquement un RSVP non prévu |
| UQR-15 | Host, schéma, path ou URL mal formés/non autorisés : refus sûr, pas de navigation du scanner vers un site externe |
| UQR-16 | Perte réseau côté scanner : statut non validé sans admission ; opération relancée idempotente avec serveur disponible |

**Gates :** UQR-01..16 sont bloquants avant commercialisation de la **première invitation V2 RSVP avec QR unifié** ; chaque test a une trace exécutable backend, Web et Android, plus photos/vidéos de test sur appareils, hash du commit et contexte événement. Croiser avec TAX, MEDIA, DOM, NS et CAT. Aucune CI et aucun dispositif réel testé lors de la rédaction.

## Découpage / non-régression

- **P1** : ne pas modifier le périmètre sécurité P1-01 ; relever les dépendances V1.
- **P2/P3** : concevoir le modèle de credential versionné, génération serveur du **token métier**, page RSVP/infos publique, payload de rendu JSON et application cliente avec QR URL généré localement ; interdire plusieurs QR sur invitation RSVP.
- **P4** : adapter le scanner Android pour URL canonicalisée + resolver protégé et règles RSVP/entitlement/scans. Livraison avant activation commerciale du QR unifié, pas de génération de QR V2 non scannables.
- **P5** : titres payants/badges/passes selon parcours propres ; mutualiser le parseur et service d'accès, pas les règles commerciales.
- **P6** : tests UQR complets terrain + sécurité + impression/compression + migration legacy, respect strict de [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md).

**Préséance :** ce document **32** est l'autorité pour la sémantique « un QR deux lecteurs » et ses contraintes de sécurité. Il remplace spécifiquement toute phrase antérieure qui imposait **deux QR graphiques** distincts pour RSVP et contrôle, tout en **conservant la séparation logique et API** entre interface invité, credential et admission.
