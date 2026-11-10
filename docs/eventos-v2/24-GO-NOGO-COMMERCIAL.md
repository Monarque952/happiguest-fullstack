# 24 — Registre GO / NO-GO et premières offres commercialisables

## Décision

Une architecture déployée n'est pas nécessairement un produit commercial « autonome ». Les validations sont **par capacité et par zone**, pas par nom de version. Aucun feu vert global EventOS V2 n'est accordé par la création de ce document.

### Lot A — Invitation digitale autonome (premier produit visé)

Doit remplir :
- Comptes vérifiés et organisations autonomes, permissions tenant testées.
- Création/publication événement explicite ; modèles, QR automatiques et RSVP testés.
- Affichage complet 1,30 USD/invitation **selon fiche SKU validée**, capacité groupe plafonnée, quota payé et pas de support terrain promis.
- PSP marché RDC confirmé, commande, webhook, rapprochement, facture/justificatif conforme au cadre applicable.
- Data privacy, CGV, support minimal, backups, monitoring et protocole panne.
- Pilote de vente réelle à faible montant, réconciliation et contribution positive après coûts variables.

**Verdict initial : NO-GO jusqu'à preuve des points.**

### Lot B — Invitation assistée

Requiert Lot A + disponibilité staff/portes/vacation/transport, réservation, SLA, devis et coût au réel. **Le prix 2,50 USD/invitation n'autorise pas une prestation sur site illimitée** ; la condition exacte du prix public doit être fixée avant publication.

**Verdict initial : NO-GO.**

### Lot C — Invitation physique premium

Requiert Lot A + catalogue réel, BAT, procédure de fabrication, prix fournisseur/marges, emballage, réception, support défaut/livraison, contrat prestataire. Les 5 USD ne sont valides que pour une variante imprimée spécifiée et profitable.

**Verdict initial : NO-GO.**

### Lot D — Ticketing public pour tiers

Requiert contrôle d'accès universel et commercial entitlements, billet émis après paiement, rôle marchand clarifié, chargeback/remboursement, conformité et contrôle fraude, test de charge. Conditions et commissions distinctes invitations.

**Verdict initial : NO-GO.**

## Matrice de preuves

| ID | Signal | Source exigée | Décideur |
|---|---|---|---|
| GO-01 | Autorisation inter-tenant | tests CI + revue sécurité | Technique |
| GO-02 | Restauration offsite | logs de restore indépendant, RPO/RTO | Ops |
| GO-03 | Publication/émission sans admin | scénario E2E profil nouveau client | Produit |
| GO-04 | Paiement réconcilié | traces sandbox et faible montant réel | Finance |
| GO-05 | Prix fiable et marge | carnet coûts support, impression, PSP | Produit + Finance |
| GO-06 | Offre terrain exécutable | agent/lieu/temps confirmés et contrat | Ops |
| GO-07 | Identité/CGV/confidentialité | revue juriste/tiers autorisés | Juridique |
| GO-08 | Accès terrain fiable | épreuve 2 portes, panne réseau, double scan | Sécurité + Ops |
| GO-09 | Billetterie tiers légale | modèle marchand/PSP et avenant | Juridique + Finance |
| GO-10 | CI stable et reproductible | workflows verts / logs et raison de dispenses | Technique |

## Exception CI temporaire

Le propriétaire du dépôt a indiqué le 21/10/2026 que les échecs actuels de GitHub Actions provenaient de **quotas**, problème qu'il traitera personnellement. Cette information provient de sa déclaration, pas d'un diagnostic des logs. Par conséquent la **PR documentaire** peut être évaluée/acceptée malgré l'échec CI technique, à condition de noter explicitement cette dispense. Les tâches de **développement P1-P6 ne sont jamais présumées testées** sur cette base, et GO-10 demeure non rempli pour la commercialisation.

## Règles de pilote

- Démarrer par événements privés volontaires, à petite échelle, sur une zone opérationnelle maîtrisable.
- Un pilote doit collecter sans PII superflue : invités émis, admis, support, temps intervention, coût SMS/impression/transport, frais PSP, incidents et satisfaction.
- Définir le seuil de rentabilité/qualité après calcul avec vrais coûts ; ne pas inventer un volume minimal.
- Maintenir possibilité d'intervention manuelle supervisée pour réconciliation et remboursement pendant pilote, sans en faire un passage obligatoire du client standard.
- Préparer un plan d'arrêt du checkout et de repli si doublons/fraude/indisponibilité.

## Décision finale par lot

`lot, version, zone, PSP, preuve, exceptions, responsable_tech, responsable_ops, responsable_finance, date, GO|NO-GO` ; tous les champs obligatoires. Un GO sur Lot A ne vaut pas GO sur Lots B/C/D.

## Contrôles commerciaux ajoutés — 7 novembre 2026

Lot A : si les exports image sont annoncés, PDF et variante image partageable doivent être testés sur appareils/canaux, sans altérer le QR, avec quota d'émission unique et gestion des groupes/sessions selon l'offre activée. Lot D : les billets payants, gratuits et accréditations nécessitent leur propre validation de droit, règlement, remboursement/révocation et conditions, non héritées des invitations. Prestations d'agence : mandat, périmètre et révocation testés.

**Statut maintenu : NO-GO V2.** Les documents 25..29 n'autorisent ni vente ni déploiement. Les nouveaux critères renforcent, sans remplacer, les preuves GO-01..10 existantes.

## Règles complémentaires prioritaires — 7 novembre 2026

**Gate supplémentaire obligatoire** : lot A/B/C/D **NO-GO** si des fichiers personnalisés sont générés, stockés, archivés ou cachés côté serveur ; tests NS-01..10 et QA Figma CAT-01..07 doivent être réussis pour les fonctionnalités réellement vendues. Les 30 masters sont **des demandes de design**, pas des créations déjà livrées. Un format inaccessible sur un client est désactivé, sans fallback serveur. Le verdict V2 reste NO-GO sans preuves des autres gates.


## Exigence prioritaire de QR unifié à double usage — 7 novembre 2026

**Gate UQR bloquant :** ne pas vendre/activer en V2 une invitation annoncée « un QR = RSVP + entrée » tant que les comportements sur lecteur standard **et** scanner Android autorisé ne sont pas démontrés sur le même QR exact, avec 16 tests UQR-01..16, statuts RSVP, groupes/sessions, révocation et héritage V1. Un backend RSVP isolé, un QR image non exploitable par l'app ou une app qui ouvre un navigateur donnent **NO-GO** ; le statut V2 global reste NO-GO. [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).
