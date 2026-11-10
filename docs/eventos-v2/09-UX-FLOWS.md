# 09 — Parcours UX, inventaire des écrans et états obligatoires

**Statut :** spécification de conception V2 ; aucune UI V2 implémentée.
**But :** éliminer l'improvisation de parcours pendant P2/P3/P5 et préserver les interfaces opérationnelles V1.

## Principes normatifs

- **UX-01** Design plat, sobre, premium, sans empilement de cartes/ombres inutiles ; hiérarchie typographique évidente ; composants et tokens harmonisés entre portails.
- **UX-02** À 320/360 px, zoom 200 %, clavier ouvert, libellés longs et réseau lent : aucun texte recouvert, bouton hors écran, modal impossible à fermer ni élément chevauchant.
- **UX-03** Afficher la progression du parcours client et une reprise de brouillon ; préserver les modifications avant paiement/émission. Ne pas faire ressaisir tout le formulaire après erreur de paiement.
- **UX-04** Ne jamais afficher « payé », « envoyé », « imprimé » ou « admis » sur simple action de l'utilisateur : chacun exige l'état serveur autoritatif.
- **UX-05** Les opérations irréversibles sont précédées d'une prévisualisation explicite de leurs effets (émission quota, révocation, annulation, paiement).
- **UX-06 (rectifié par 32)** Le **QR unique** d'une invitation RSVP est une URL HTTPS opaque ouvrant la page invité dans un lecteur ordinaire et déclenchant la résolution d'accès protégée dans l'app scanner ; les **permissions et APIs restent distinctes**, aucune admission publique.
- **UX-07** Aucune opération métier ne dépend uniquement d'une saisie de champ technique type qrValue ou UUID. Les identifiants sont gérés par le système.
- **UX-08** Tous les formulaires utilisent validation accessible (erreur sous champ, focus pertinent) ; états vide/chargement/retry/succès/échec cohérents.
- **UX-09** Français par défaut et architecture i18n, dates en fuseau événement, devise d'encaissement explicite, taux de change calculé côté serveur.
- **UX-10** Navigation et données strictement contextualisées par organisation et événement actif.

## Carte des applications (réutiliser les projets existants)

| Surface | Public/acteur | Fonctions |
|---|---|---|
| clients/web-marketing | Anonyme | Valeur du produit, cas d'usage, tarifs vérifiables, CTA démarrer, documentation et contact |
| clients/web-organizer | Organisateur | Inscription et onboarding, événements, devis/achat, invitations, RSVP, participants, équipe, rapports, facturation |
| clients/web-guest | Invité/acheteur | RSVP, billet, statut, détails non sensibles, support et notifications |
| clients/web | Personnel HappiGuest / opérateurs | Configuration plateforme, contrôle d'accès, supervision, finances autorisées |
| app | Agent et superviseur terrain | Auth, événement/porte, scanner, décision de contrôle, historique, incidents/réseau |

Les routes exactes, noms de fichiers et choix de partage de composants sont à finaliser après inventaire Next.js et contrats existants, sans rupture des URL V1.

## UX-P2 — Tunnel self-service organisateur

**Écran 01 — Accueil commercial et prix.** Présentation de l'offre, limites exactes, exemples de coûts et bouton « Créer mon événement ». Afficher explicitement si prestation terrain dépend d'une réservation. Pas de faux prix « tout compris » pour transport, paiement ou physique.

**Écran 02 — Inscription / connexion / récupération.** Auth existante conservée pour utilisateurs historiques ; création de compte avec vérification contact, contrôle anti-abus, consentements, erreurs génériques contre énumération, récupération sécurisée.

**Écran 03 — Création organisation.** Nom, pays/zone, responsable, coordonnées nécessaires, acceptation conditions et paramètres de notification. Créer une organisation et un owner dans une transaction ; écran de reprise si erreur réseau.

**Écran 04 — Nouveau brouillon d'événement.** Nom, type libre assisté, mode INVITATION_ONLY/TICKETED/HYBRID, date début/fin, fuseau, lieu, estimation participants. Sauvegarde brouillon avant paiement ; validation des incohérences.

**Écran 05 — Configuration adaptée.** Afficher seulement sections pertinentes : tables, invités, sessions, zones, catégories billets, limites d'entrée, agents, impression et livraison. Le changement de mode exige aperçu des impacts sur données existantes.

**Écran 06 — Offre / devis.** Lignes séparées : invitations émises, unités d'accès, billets, impression, envois, service terrain, livraison. Quantité, prix unitaire, devise, taxes/frais, éventuelle remise et total figé avec date de validité. Refuser l'ambiguïté entre invitation et personnes admises.

**Écran 07 — Choix d'accompagnement.** Choisir présence physique éventuelle, date, horaires, lieu, agents/portes, matériel ; afficher disponibilité ou « confirmation nécessaire ». Le système bloque une vente ferme si la ressource n'est pas réservée.

**Écran 08 — Checkout.** Identité payeur et moyen réellement disponible ; confirmation du prix et conditions ; paiement délégué au PSP via flux sécurisé. État PENDING visible jusqu'à preuve webhook/verify côté serveur ; retry ne crée pas plusieurs commandes ni droits.

**Écran 09 — Confirmation et activation.** Récapitulatif commande, reçu/facture selon politique, quota acheté, statut événement, action « Préparer mes invitations ». Si paiement retardé : écran suivi sans émission prématurée.

**Écran 10 — Tableau de bord événement.** Préparation, progression invitations, RSVP, participants, admissions, demandes support, commandes, dépenses optionnelles et incidents ; messages de contexte pour brouillon/actif/terminé.

## UX-P3 — Invitants et invités

**Écran 11 — Catalogue de modèles.** Filtrage digital/physique ; prix final et formats ; template sûr prévisualisable sans unité débitée.

**Écran 12 — Éditeur invitation.** Formulaire structuré plutôt que glisser-déposer fragile : thème, couple/hôtes, textes, date, adresse et options, champs adaptatifs ; aperçu web/mobile/export imprimable avec zones de sécurité et texte débordant détecté.

**Écran 13 — Gestion des listes.** Création individuelle, CSV import preview, erreurs ligne par ligne, dédoublonnage choisi par organisateur, groupe/capacité/attribution tables, consentement communications.

**Écran 14 — Émission.** Nombre de documents, total invités autorisés et quota restant visibles avant confirmation ; génération de QR côté serveur ; doublons/retry idempotents ; état READY/ISSUED/SENT séparé.

**Écran 15 — Distribution.** Télécharger/partager un lien/QR, envoyer par canal autorisé, suivi et statut ; pas de coût SMS/WhatsApp implicite.

**Écran 16 — PWA invité / RSVP.** Afficher événement et droits pertinents sans exposer d'autres invités ; accepter/décliner, nombre de places, date limite, préférences autorisées, retour clair ; révocation/expiration et incident expliqués sans fuite des données.

**Écran 17 — Impression.** Choix catalogue, BAT, nombre d'exemplaires, état de commande, preuve de validation, livraison/retrait, facture complémentaire et incident qualité.

## UX-P4/P5 — Portiques, billets et opérations

**Écran 18 — Android : choix de mission.** Événement et zone/porte, rôle, état réseau et disponibilité serveur avant ouverture scanner.

**Écran 19 — Android : contrôle QR.** Caméra > vérification serveur > état ADMIT/DENY/REVIEW avec motif court, contraste élevé, retour haptique/visuel, annuler/corriger via supervision ; ne pas afficher validé avant réponse autoritative.

**Écran 20 — Dashboard opérateur.** Suivi entrées par événement, porte/zone, saturation, erreurs scanner, opérateurs, incidents et état système ; données autorisées minimales.

**Écran 21 — Public billeterie.** Événement, catégories, limites, frais, créneau, réservation de places bornée, checkout PSP, accusé paiement en attente, billet après confirmation.

**Écran 22 — Participant ticketed.** Mes billets, droits/zones/heures, billet révoqué/remboursé, politique cession éventuelle ; n'afficher que tickets du détenteur vérifié.

**Écran 23 — Logistique événement.** Planning, tâches, jalons, responsables, prestataires, pièces, réservations personnel/matériel, incidents et budgets selon droits.

**Écran 24 — Finance et support.** Journal commandes, paiements, rapprochement, remboursements, droits restants et factures ; accès support limité et audité.

## Matrice obligatoire des états

Pour chaque écran : **loading, empty, success, validation error, conflict/stale data, offline/timeout, forbidden, expired, canceled, system error, retry safe**. Les opérations de paiement et émission disposent en plus de PENDING, CONFIRMED, FAILED, REVIEW_REQUIRED. Aucun écran vide sans CTA utile ; ne jamais fabriquer de confirmation locale.

## Scénarios d'acceptation UX

- UX-T01 : nouvel utilisateur crée une organisation puis un événement sans support plateforme.
- UX-T02 : abandonné à mi-chemin, l'organisateur retrouve son brouillon.
- UX-T03 : paiement redirect revient mais fonds non confirmés : aucune invitation/billet émis.
- UX-T04 : commande payée, webhooks répétés : quota crédité une fois.
- UX-T05 : import CSV 1 000 lignes avec erreurs/doublons : prévisualisation et reprise sans réémission.
- UX-T06 : écran 320 px, zoom 200 %, nom long et devise CDF : aucun chevauchement ni prix caché.
- UX-T07 : prestation sur site indisponible : on ne propose pas un achat confirmé.
- UX-T08 : Android en coupure réseau : scan en mode non validé, aucune admission fausse.
- UX-T09 : 2 organisateurs sur événements différents portent « Table 1 » : contexte correct, aucune contamination.
- UX-T10 : RSVP décliné/QR révoqué : message cohérent avec décision métier et statut serveur.

## Guide de réalisation

Codex doit implémenter **une tranche fonctionnelle et testable à la fois**, commençant par correction socle P1, puis onboarding/checkout P2, invitations P3, moteur d'accès P4, billets/opérations P5. Ne pas créer toutes les 24 pages en coquilles vides ; chaque écran livré doit être connecté au backend et doté de ses états d'erreur et tests.

## UX différenciée par document et partage — 7 novembre 2026

Conserver les 24 écrans comme inventaire racine ; les composants et scénarios spécifiques sont définis dans [28](28-PARCOURS-METIER-COMPLETS.md). Wizard : d'abord l'objectif (inviter/vendre/accréditer/informer), ensuite les cérémonies, lieux, zones et personnes ; brouillon et aperçu avant la consommation de quota. Dans l'atelier, sélecteur PDF digital/print, PNG, JPEG, WebP et profils 9:16, 4:5, carré, avec reflow sans QR rogné.

Montrer explicitement les états « prêt à partager », « soumis à un fournisseur », « livré confirmé », « lien expiré », « rendu en erreur », « RSVP partiel », « billet en attente de règlement » et « accréditation révoquée ». Une agence doit voir exactement à quel client elle agit. Les permissions et montants proviennent exclusivement du backend. Tests UX-C01..10 et MEDIA-01..12.

## Décision impérative : génération locale et catalogue Figma — 7 novembre 2026

**États obligatoires du rendu local :** « aperçu local », « génération sur cet appareil », « choisir un dossier/enregistrer », « fichier enregistré », « échec local », « partager ce fichier », sans faux état « téléchargé du serveur ». Les maquettes Figma initiales sont définies **par les 30 IDs du catalogue [31](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md)**, avec variantes D1/D2/D3/print. Les écrans restent conçus dans le design system, mais la sauvegarde de PDF/images doit être effectuée sur appareil selon [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md).


## QR unifié RSVP / accès — norme prioritaire du 7 novembre 2026

**UX-QR-01 :** une invitation RSVP avec droit affiche un **unique QR** ; caméra téléphone → consultation/RSVP, scanner Android HappiGuest → décision d'admission sur API authentifiée. Le formulaire RSVP ne valide pas automatiquement une présence physique. Après date limite RSVP, page lecture seule autorisée et QR conservé ; groupe partiellement confirmé/consommé et droits par cérémonie clairement indiqués. Tests UQR-01..16 et [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).
