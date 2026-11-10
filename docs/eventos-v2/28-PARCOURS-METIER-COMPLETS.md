# 28 — Parcours UX EventOS V2 par type de prestation

**Statut : référentiel UX cible, 7 novembre 2026.** Il complète l'inventaire 09 sans ajouter 30 coquilles d'écran vides. Tous les parcours incluent chargement, erreur, état vide, reprise, annulation et droits.

## Parcours organisateur commun

1. Entrer dans l'application en session ou créer un compte ; vérification et organisation explicite.
2. Déclarer événement, catégorie informative et objectif : inviter, vendre des billets, accréditer ou combiner plusieurs modes.
3. L'assistant configure uniquement les champs pertinents et révèle les sous-parcours au moment utile ; brouillon sauvegardé.
4. Configurer sessions/cérémonies, lieux/itinéraires, zones et jauges. Afficher l'effet des modifications déjà publiées.
5. Ajouter invités/personnes/groupes avec saisie ou CSV, aperçu et dédoublonnage explicite, ou configurer catégories de tickets/staff selon mode.
6. Choisir style visuel par documentKind, personnaliser et prévisualiser PDF/PNG/JPEG/WebP. Prévisualisation libre sans QR actif.
7. Voir quantités : documents émis, bénéficiaires, billets, impressions, canaux et services terrain. Devis final puis confirmation vérifiée de paiement si exigé.
8. Émettre document et credential une fois ; choisir les formats et profils partage/print ; partager manuellement ou commander une distribution admissible.
9. Gérer RSVP/ventes, équipes, participants, exports, admissions et incidents ; clôturer événement avec rapports et purge contrôlée.

La facturation n'interrompt pas l'aperçu et la préparation du brouillon ; aucune émission effective n'est accordée avant les droits requis.

## Scénario A — Mariage / dot / réception multi-cérémonies

- Cérémonies distinctes : date, lieu, programme, liste d'accès ; permettre un même invité à une cérémonie et pas aux autres.
- Invitation à un couple/famille : nombre borné, tableau des personnes attendues et arrivées. RSVP partiel ; admissions partielles sécurisées.
- Choisir version image « partage » et PDF « impression » ; aperçu des deux à partir des mêmes informations ; QR unique ou droits session selon politique.
- Tables pour réception uniquement si nécessaire ; réattribution avant clôture avec historique.
- Erreurs métier : doublon, transfert de QR, invitation retirée, cérémonie reportée, invité ne répondant pas, échec de partage, perte réseau au portail.
- Critère de réussite : invité peut consulter programme et route du lieu autorisé, agents peuvent admettre la capacité exacte au bon endroit.

## Scénario B — Conférence / formation / événement institutionnel

- Sessions thématiques et horaires, ticket gratuit ou invitation/accréditation, badges staff et presse.
- Inscrit à session 1 seulement doit être refusé en session 2 sans droit supplémentaire.
- Accréditation d'un prestataire n'est pas vendue ni convertie en ticket.
- Téléchargement d'une pièce PDF/image avec catégories et dates valables, contrôle d'accès par porte.
- Rôles organisateur/partenaire/agent limités au contexte assigné.

## Scénario C — Concert / festival / salon payant

- Catalogue de billets : prix, devise, catégorie, quantité, jours/sessions/zones, pass si prévu.
- Achat : paiement en PENDING, webhook confirmé, billet seulement après règlement ou allocation gratuite autorisée.
- Ticket visuel en image/PDF ; droit individuel ou pass à usages explicitement définis, contrôle entrées/sorties si activé.
- Annulation, remboursement, chargeback, transfert ou révocation selon CGV; toute opération auditable.
- Rejet des ventes si jauge ou créneau dépassé, pas de survente ni de ticket à partir d'un retour navigateur seul.

## Scénario D — Invitation corporate / événement réservé

- Plusieurs équipes côté client, invitations VIP, collaborateurs et prestataires ; logotypes tiers uniquement sur autorisation.
- Certaines invitations sont nominatives et certaines accordent plusieurs places ; l'audience et les téléchargements restent privés.
- Impression possible avec BAT, données minimisées et rétention définie.

## Scénario E — Agence partenaire

- Une agence demande une délégation de gestion pour un client précis ; le propriétaire du client accepte explicitement scope, période, permissions et événements.
- Agence bascule entre dossiers clients avec contexte visible, ne peut voir d'autres clients sans délégation.
- Le client peut révoquer la délégation immédiatement ; sessions de l'agence ne contournent pas la révocation.
- Commissions commerciales et apport d'affaires sont calculées séparément après décisions contractuelles, jamais par un nouveau droit sur les données des invités.

## Parcours de correction et secours

- Correction brouillon avant émission : versionnement optimiste, retour arrière contrôlé.
- Correction après émission : aperçu des effets sur document, sessions, droits, RSVP et livraison ; consentement requis pour rotation du credential selon politique.
- Partage manuel : afficher « prêt à partager », puis ne jamais inférer « reçu » sans fournisseur.
- Expiration de lien de téléchargement : régénérer autorisation d'accès sans dupliquer le billet/invitation émis.
- Réseau indisponible : scanner affiche décision inconnue ; aucune fausse admission confirmée. L'organisateur peut consulter son brouillon local temporaire si conçu et sans autorité.
- Rejet ou litige : motif concis, chemin de supervision auditée, pas de modification directe en base.
- Conformité a11y : navigation clavier, contraste, targets tactiles, capture d'écran 320/360px/200% zoom et polices absentes.

## Écrans et composants supplémentaires nécessaires

Sans créer de redondance avec 09 :
- EventSessionsEditor avec liste + formulaire date/heure/lieu/programme + impact des changements.
- DocumentKindPicker contextuel (invitation, ticket, accréditation, pass, annonce) avec règles de disponibilité et prix avant activation.
- RecipientGroupEditor + répartition des droits d'accès par session et admission partielle.
- RenderPreviewSwitcher : PDF / PNG / JPEG / WebP + portrait/square/4:5, qualité et partage/téléchargement, affichage coût et statut.
- AgencyDelegationPanel avec client, rôle, périmètre, expiration, révocation et audit.
- TicketCheckoutStatus / AccreditationApproval différenciés, réutilisant un RenderPreview sans confondre ordre et accès.
- ImpactReviewDialog pour déplacement/annulation/session/réémission ; confirme actions irréversibles et effets.
- MultiSessionAccessSummary et ScanGroupDecision sur Android (sans faux succès offline).

Chaque composant nécessite états LOADING, EMPTY, READY, FAILED, FORBIDDEN, CONFLICT, RETRY_SAFE, REVOKED/EXPIRED si pertinent. Pas de design purement décoratif présenté comme opérationnel.

## Tests UX-C

UX-C01 : un organisateur mariages réalise le parcours invitation image et PDF depuis brouillon sans savoir ce qu'est un UUID. UX-C02 : le destinataire ne voit que ses sessions. UX-C03 : image non rognée sur trois ratios. UX-C04 : parcours billet attend preuve PSP. UX-C05 : agence révoquée ne télécharge pas des fichiers du client. UX-C06 : un billet remboursé est refusé au scanner. UX-C07 : lien de partage manuel n'est pas abusivement « reçu ». UX-C08 : erreur réseau réessayée sans double émission. UX-C09 : bascule de mode INVITATION_ONLY à HYBRID affiche impacts et exige décision explicite. UX-C10 : chaque écran est utilisable aux petites largeurs et au clavier.

## Règles complémentaires prioritaires — 7 novembre 2026

**Règle de navigation :** lorsque le parcours indique « télécharger PDF/image », la fonction doit **fabriquer le fichier sur l'appareil** depuis le payload métier puis proposer une sauvegarde/partage local(e), et **jamais** télécharger un document binaire généré côté serveur. Les 30 modèles de départ sont fournis dans Figma selon [31](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md), mais ne sont pas encore livrés. Les tests NS-01..10 sont obligatoires.


## QR unifié RSVP / accès — norme prioritaire du 7 novembre 2026

**Parcours UQR :** invitation familiale avec RSVP : aperçu sans QR actif, émission unique du lien opaque, plusieurs rendus locaux avec QR identique, scan ordinaire → RSVP (ou lecture seule après deadline), scanner HappiGuest → décision d'accès vérifiant les personnes confirmées et la session. Le clic RSVP n'est pas une admission ; un ancien QR révoqué n'ouvre plus le droit. Voir [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md) et cas UQR-01..16.
