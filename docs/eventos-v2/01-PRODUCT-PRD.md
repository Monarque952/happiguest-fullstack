# 01 — Spécification produit normative V2

**Objectif :** organiser, commercialiser, inviter et contrôler l'accès aux événements sans assistance administrative pour le parcours standard, tout en offrant des prestations accompagnées réservable et des prestations complexes sur devis.

## 1. Personas et autorité

| Acteur | Périmètre | Droits centraux |
|---|---|---|
| Visiteur | Public | Consulter marketing, devis indicatif et événements publics visibles |
| Organisateur propriétaire | Son organisation | Créer compte/organisation, gérer événements, collaborateurs, facturation |
| Gestionnaire d'événement | Événements assignés | Planifier, concevoir invitations, gérer participants selon délégation |
| Agent terrain | Portes/zones assignées | Scanner, admettre/refuser, consulter résultats autorisés |
| Superviseur terrain | Événement assigné | Superviser, traiter exceptions, auditer interventions |
| Invité/participant | Son invitation/billet | RSVP, consulter sa pièce d'accès, recevoir communications |
| Prestataire / imprimier | Commandes/tâches explicitement allouées | Suivre livrables sans voir les listes d'invités globales |
| Support HappiGuest | Administration plateforme | Support limité, accès justifié/audité, aucun superpouvoir implicite |
| Finance / opérations | Commandes, réservations, paiement | Rapprocher, rembourser, planifier les équipes selon mandat |

La propriété de compte plateforme est distincte de la propriété d'organisation. La visibilité de l'interface ne constitue jamais une autorisation.

## 2. Catégories de produit

- **INVITATION_ONLY :** mariage, anniversaire, cérémonie, conférence sur invitation, célébration, accès réservé.
- **TICKETED :** concert, salon, spectacle, conférence payante, festival, séminaire commercial.
- **HYBRID :** tickets publics + invités VIP/accrédités/gratuits, quotas différenciés.
- Les modèles d'interface sont configurés par besoins (participants, places, tables, sessions, zones, prestations) ; ne pas coder un workflow rigide par type d'événement.
- Mode par défaut : site physique, compatible événements virtuels/hybrides si besoins et contrôles définis ultérieurement.

## 3. Parcours commercial de bout en bout

**PRD-01** Un visiteur s'inscrit par email/identifiant, vérifie le moyen de contact, accepte les conditions et ouvre une session. Anti-abus, récupération de compte et verrouillage de tentatives requis.

**PRD-02** L'utilisateur peut créer sa première organisation sans ADMIN plateforme, devient propriétaire dans une transaction atomique et voit ses espaces depuis un sélecteur d'organisation.

**PRD-03** Un organisateur crée un événement brouillon, choisit son modèle, sa date/zone horaire, devise de vente, visibilité, règles de capacité et options. Création gratuite d'un brouillon : recommandation produit, à soumettre à tests anti-abus et conditions commerciales.

**PRD-04** Le panier/devis sépare quantités de documents d'invitation, droits d'admission, billets, livraisons et prestations. Les prix et limites sont affichés avant paiement. Le devis est gelé par version, devise, taxes/frais et expiration.

**PRD-05** L'organisateur passe commande, choisit un canal de paiement réellement disponible dans sa zone, paye par redirection/checkout sécurisé. L'application attend confirmation côté serveur (pas simple retour navigateur). Les commandes manuelles restent en attente de vérification, sans émission payante prématurée.

**PRD-06** Dès paiement confirmé, le système crédite les droits d'usage idempotents ; seules les ressources autorisées peuvent être émises, générées ou téléchargées.

**PRD-07** L'événement passe explicitement de DRAFT à PUBLISHED/ACTIVE lorsque ses contrôles sont satisfaits ; une mise en pause et l'archivage suivent des règles distinctes. La visibilité publique ne dépend jamais d'une restauration depuis ARCHIVED.

**PRD-08** L'organisateur dispose d'un écran de suivi : paiement, émission, RSVP, admissions, statistiques, reste à consommer, commandes, échéances, incidents et assistance.

**PRD-09** Le parcours standard numérique est réalisable sur mobile et desktop sans échange obligatoire avec l'équipe. Des validations réglementaires/paiement peuvent exiger un traitement externe et doivent être affichées honnêtement.

## 4. Invitations, invités et communication

**PRD-10** Génération serveur d'un identifiant d'accès non prédictible et unique ; cryptographie sécurisée, au moins 128 bits d'entropie. Les QR V1 importés restent compatibles selon un chemin vérifié. En V2, l'URL canonique tokenisée n'est permise que comme contenu du QR d'invitation prévu par PRD-35 ; elle est un secret porteur et ne doit jamais apparaître dans les journaux, analytics, Referer, erreurs ou traces. Voir [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).

**PRD-11** Modèles paramétrables de carte digitale et physique, avec zones éditables sécurisées (noms, heures, lieu, message, thème, logo, codes), aperçu et rendu stable en export ; zéro superposition imprévue et prise en charge des petits écrans.

**PRD-12** Import CSV de contacts avec prévisualisation, dédoublonnage explicite, validation des données et reprise idempotente ; ne pas permettre le contournement des quotas par import ou duplicata.

**PRD-13** Définition de l'unité facturée : une invitation émise = une unité de document/droit de génération vendu, avec quantité de bénéficiaires définie et plafonnée par produit ; un accès = droit d'admettre une personne dans un contexte précis. Ne pas confondre ces deux quantités.

**PRD-14** Envoi par lien/copier/télécharger d'abord, canaux intégrés email/WhatsApp/SMS après validation des fournisseurs, consentement, prix et restrictions. Messages payants et physiques facturés distinctement si non inclus contractuellement.

**PRD-15** RSVP avec statuts DECLINED/ACCEPTED/PENDING/REVOKED, réponse multi-personnes si applicable, date limite, capacité et règles d'admission définies : par défaut, une réponse DECLINED interdit l'accès tant que l'organisateur ne la réactive pas explicitement ; tester ce contrat et rendre la règle configurable seulement si cohérente.

**PRD-16** Gestion des tables/places : unicité par événement, capacité vérifiée, attribution événement-cohérente ; export, recherche et filtres contextualisés.

## 5. Billetterie, accès et terrain

**PRD-17** Types de billets (gratuit, payant, VIP, early-bird), quantités, fenêtres de vente, capacité totale et par catégorie, zones, sessions, annulation et changement de titulaire si politique autorisée.

**PRD-18** Une commande payée produit des billets et justificatifs seulement après transaction de règlement validée. Les annulations, remboursements, chargebacks et réémissions révoquent ou ajustent les droits en transaction et la piste d'audit.

**PRD-19** Un entitlement (droit d'accès) spécifie événement, personne/groupe, zone, session, catégorie, nombre d'usages, fenêtres temporelles, état et source métier (invitation/billet/accréditation). Son QR est une preuve de présentation, pas la règle d'accès à lui seul.

**PRD-20** Le moteur d'accès central décide ADMIT/DENY/REVIEW, et produit motif, statut et journal sans fuite d'informations personnelles non nécessaires. L'opérateur voit son périmètre, pas tout le tenant.

**PRD-21** Multi-portes, multi-zones, entrées/sorties et pass réutilisables uniquement si explicitement configurés ; protection transactionnelle contre double admission et course concurrente.

**PRD-22** Mode online-first. En coupure : interface dégradée et protocole supervisé ; ne jamais afficher « valide » après écriture locale non confirmée. L'edge server local est une évolution P5/P6 éventuelle après tests de conflit et arbitrage.

## 6. Gestion événementielle élargie

**PRD-23** Planning jalons, tâches, responsables, rôles, listes de contrôle, prestataires, documents, échéances et notifications contextualisées.

**PRD-24** Gestion des ressources réservables HappiGuest (agents, équipements, impression, livraison), sans survente des capacités. Pour accompagnement sur site : validation de créneau/zone/volumes avant commande confirmée, ou statut « sous réserve de confirmation ».

**PRD-25** Rapports de résultat : ventes nettes, participants attendus, arrivés, refusés, incidents, événements à venir, coût d'opération et satisfaction. Exports soumis aux permissions et règles de conservation.

## 7. Hors périmètre du premier lancement V2

Place de marché publique nationale, messagerie gratuite illimitée, moteur de plans de salle 3D, arbitrage multi-site offline sans infrastructure locale, paiements conservés par HappiGuest sans cadre légal/partenaire, comptabilité fiscale universelle, remboursements automatiques pour tout opérateur. Ne pas afficher ces promesses avant leur réalisation.

## 8. Critères d'expérience

- Responsive réel, utilisable sur réseaux mobiles instables, états chargement/erreur/reprise explicites.
- Texte et contrôles ne se chevauchent pas à 320 px et 360 px, à 200 % de zoom et avec longs noms.
- Conservation cohérente du brouillon ; aucune mutation de paiement sans accusé serveur et idempotence.
- Interface plate/minimaliste cohérente ; affichage du prix final et de ses composantes, sans frais surprises.
- Accessibilité clavier/étiquettes/sémantique des erreurs et contraste vérifiés.
- Français prioritaire, architecture de traduction extensible ; heures et devises explicites.

## Complément PRD — 7 novembre 2026

- PRD-26 : distinguer eventKind, admissionMode et documentKind ; invitation, ticket, accréditation, pass et annonce ne sont pas interchangeables.
- PRD-27 : événement multi-cérémonies/sessions/lieux et itinéraires associés avec droits distincts.
- PRD-28 : couples/familles/groupes : capacité autorisée, RSVP partiel, admissions partielles atomiques.
- PRD-29 : exports PDF numériques/print et PNG/JPEG/WebP (9:16, 4:5, 1:1) d'un document émis, **sans dupliquer droit, QR ou consommation**.
- PRD-30 : agences partenaires avec délégation client explicite, révocable et auditée.
- PRD-31 : aperçu avant paiement sans QR actif ; distinction préparation de partage, envoi prestataire et livraison confirmée.
- PRD-32 : vente de billets et allocation d'accréditations avec cycles de vie, remboursements et droits propres.

Règles détaillées : [25](25-TAXONOMIE-EVENEMENTS-DROITS.md), [26](26-RENDU-PDF-IMAGE-PARTAGE.md), [28](28-PARCOURS-METIER-COMPLETS.md). Ces fonctions sont **à construire**, pas disponibles dans la V1.

## Décision impérative : génération locale et catalogue Figma — 7 novembre 2026

**PRD-33 (obligatoire) :** fichiers PDF/PNG/JPEG/WebP de documents personnels générés et enregistrés **exclusivement sur appareil Web/Android** ; backend métier uniquement, sans document binaire, rendu serveur ni stockage/cache/backup d'artefact. **PRD-34 :** les premiers designs proviennent des **30 masters Figma / 11 catégories** du catalogue [31](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md), aucun template déclaré opérationnel avant réception. Norme technique [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md).


## QR unifié RSVP / accès — norme prioritaire du 7 novembre 2026

**PRD-35 :** les invitations V2 donnant accès avec RSVP doivent afficher un **QR unique encodant une URL HTTPS canonique à token opaque**. Caméra standard → page RSVP/informations ; scanner HappiGuest authentifié → vérification des droits, du RSVP, des sessions, quotas et admission sur décision serveur. Le même QR est réutilisé sur tous formats locaux. La page publique n'effectue aucun check-in. **PRD-36 :** rétrocompatibilité des deux mécanismes V1, révocation explicite, délai RSVP différent du droit d'entrée. Voir [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).
