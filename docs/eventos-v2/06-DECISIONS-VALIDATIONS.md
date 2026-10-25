# 06 — Registre des décisions et validations nécessaires

## Décisions stratégiques retenues dans le cadrage

| ID | Décision | Statut |
|---|---|---|
| D-001 | Évolution du dépôt actuel sans réécriture ; Kotlin/Ktor/PostgreSQL et Android natif conservés | Retenue |
| D-002 | Architecture modulaire API-first : invitation, ticket, accès et services sur socle commun | Retenue |
| D-003 | Self-service prioritaire pour prestation standard ; accompagnement séparé avec allocation de moyens | Retenue |
| D-004 | Préserver provisoirement 1,30 / 2,50 / 5 USD pour les offres d'invitation privée et tester marge | Retenue sous conditions économiques |
| D-005 | Billetterie standard tarifée sur modèle propre après validation des coûts ; grands événements sur devis | Retenue |
| D-006 | Paiements et émissions gouvernés par preuves serveur, quotas et droits distincts | Retenue |
| D-007 | Ne pas promettre admissions totalement offline sans arbitre ni tests | Retenue |
| D-008 | P0 documentation isolée en PR ; P1 sécurité avant paiement et ticketing | Retenue |
| D-009 | QR universel URL d'invitation pour les nouveaux flux V2 (navigation publique + résolution opérateur authentifiée), compatibilité QR opaques V1 | Orientation produit retenue ; garde-fous d'ADR-006 et tests QRU à valider avant activation |
| D-010 | Pendant la préparation et l'exécution de la dot, gel des changements métier V1 ; EventOS V2 préparé uniquement dans une branche documentaire | Retenue jusqu'à clôture et accord explicite de reprise |

Les choix ci-dessus sont des décisions de conception à formaliser dans des PR ; ils ne constituent pas un certificat de préparation de production.

## Validations externes obligatoires

| ID | À obtenir | Nécessité et alternative |
|---|---|---|
| EXT-01 | Merchant onboarding confirmé (M-Pesa/Airtel/Orange ou agrégateur), frais par moyen/pays, API/webhooks sandbox, délais de reversement, remboursements | Bloque commercialisation de paiements réels ; pilotage interne sans émission marchande possible |
| EXT-02 | Conditions juridiques fiscales/conformité RDC : CGV/CGU, données personnelles, factures, billetterie, rôle de marchand/encaisseur | Bloque lancement public de produits réglementés |
| EXT-03 | Contrat/licence d'exploitation des droits HappiGuest par MonarQue Group SAS/LTEX | Bloque exploitation non couverte par licence |
| EXT-04 | Coût terrain observé : agent/h, vacation minimum, porte, distance, matériel, urgence, dimanche/nuit | Bloque prix ferme « accompagnement sur site illimité » |
| EXT-05 | Devis et épreuves d'impression, consommables, pertes, packaging, livraison, délais | Bloque marge validée du forfait physique à 5 USD |
| EXT-06 | Inventaire et backup de la production, preuve de restauration off-site et liaison alternative | Bloque GO opérationnel de déploiement augmenté |
| EXT-07 | Mise à disposition de données anonymisées représentatives pour tester migration et charge | Bloque migration risquée vers production |
| EXT-08 | Politique contractualisée no-show/RSVP DECLINED, duplicata, cession billets, annulation et remboursement | Bloque certains cas limites du moteur d'accès et des paiements |
| EXT-09 | Validation produit et sécurité : URL universelle et exposition du jeton, RSVP facultatif, rotation/republication QR imprimés, identité nominative au check-in | Bloque activation du QR universel et annonces de suivi nominatif, mais pas P1-01 |

## Hypothèses révisables

- H-01 : priorité marché géographique RDC, avec Kolwezi/Lubumbashi comme zones pilotes suggérées, non exclusives.
- H-02 : UX française prioritaire, extensible à l'anglais et aux autres langues.
- H-03 : devise de référence USD, affichage/encaissement CDF selon intégration PSP et FX vérifié.
- H-04 : l'organisateur ouvre son compte et prépare des brouillons sans paiement ; émission/diffusion via droits achetés.
- H-05 : premières tranches de ticketing ouvertes seulement lorsque les entitlements et réconciliations financières ont été qualifiés.
- H-06 : aucune estimation de coûts de personnel, commissions PSP ou dépenses d'impression n'est confirmée à date.

## Arbitrages à inscrire dans les futures ADR au bon moment

- Qui porte légalement l'encaissement de billets du tiers ? Prestataire organisateur, PSP marketplace ou HappiGuest marchand selon cadre.
- Conditions de remboursement, chargeback et retrait d'accès après consommation.
- Limites incluses par invitation : invités/capacité, nombre de campagnes, fréquence d'envoi et stockage.
- Coût minimum d'une prestation sur site et faculté réelle de réservation automatisée.
- Fournisseurs et canaux WhatsApp/SMS et politique consentement/opt-out.
- Période de conservation des listes d'invités et journaux de scan.
- Disponibilité de données/hardware réalistes pour tests de charge et éventuel edge serveur.

## Marche à suivre après cette PR

1. Revue de cohérence produit + technique + commerce (ne pas substituer approbation du dossier à la validation des éléments externes).
2. Ouvrir P1-01/02/03 en PR séparées ; tests négatifs en premier.
3. Instrumenter dès P1 les signaux de migration, accès inter-tenant et stabilité admission.
4. Éviter d'engager des dépenses PSP, imprimeur, agents ou marketing tant que rentabilité réelle et obligations contractuelles sont incertaines.
5. Les décisions changées sont consignées dans ce fichier avec date, motif, propriétaire, impact et lien PR.
