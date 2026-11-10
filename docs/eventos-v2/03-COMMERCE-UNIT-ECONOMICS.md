# 03 — Modèle économique, tarifs et conditions commerciales

## Principes financiers

Tarifs initiaux exprimés par le porteur du produit, **à conserver provisoirement pour les invitations privées uniquement**. Ne pas les présenter comme prix universels pour billetterie ou grands événements. L'absence de coûts réellement mesurés interdit de promettre un taux de marge.

| SKU proposé | Prix d'appel USD | Unité | Contenu et garde-fou |
|---|---:|---|---|
| INVITE-DIGITAL-SELF | 1,30 | invitation numérique émise | Modèle, personnalisation standard, QR, RSVP et contrôle d'accès dans limites contractuelles ; sans personnel sur site, sans envois payants non explicitement inclus |
| INVITE-DIGITAL-ASSISTED | 2,50 | invitation numérique émise | Fonctions numériques + coordination/accompagnement vendu seulement avec réservation et périmètre mesurable ; jamais « équipe terrain illimitée pour chaque quantité » |
| INVITE-PHYSICAL-PREMIUM | 5,00 | invitation avec impression catalogue sélectionnée | Numérique + modèle physique standard défini, matériaux/finition et quantité limités, prix hors frais variables non inclus ; livraison selon zone |
| TICKET-STANDARD | À définir | billet payant émis/vendu | Commission service (pourcentage + fixe ou crédit par billet), frais PSP séparés et barème pays ; publication seulement après calcul de marge et conformité |
| ENTERPRISE-EVENT | Devis | projet/prestation | Multi-gate, forte affluence, service spécial, matériel, sécurité/production et contrat avec jalons |

**Correspondance des identifiants :** les noms économiques des trois offres d'invitation ci-dessus sont des libellés de cadrage. Leurs SKU applicatifs proposés pour les futurs contrats sont `HG-INV-SELF`, `HG-INV-ASSIST` et `HG-INV-PRINT`, respectivement définis dans [10](10-OFFRES-CONDITIONS-NORMATIVES.md). Ne pas créer un produit distinct par alias. Ces prix et SKU restent soumis aux validations économiques, juridiques et PSP.

**Règle COM-01 :** définir précisément « invitation » (un document émis), « personne autorisée » (un access entitlement) et « ticket vendu » (unité commerciale distincte). Une invitation groupe doit avoir capacité maximum et politique d'accès par forfait ; sinon arbitrage commercial et risques de marge.

**Règle COM-02 :** la quantité facturée est irréversible après émission sauf avoir autorisé ; prévisualisation non facturée et brouillon non consommateur. Avoir/remboursement gère explicitement les entitlements déjà émis.

**Règle COM-03 :** tout devis expose prix de base, quantités, plafond de bénéficiaires, supports, frais de transaction, taxes si applicables, frais de service, zone/date d'intervention, livraison, annulation et politique de remboursement.

## Tarification d'accompagnement : modèle viable

L'accompagnement est principalement un **coût fixe par événement et par vacation**, pas un coût strictement proportionnel aux invitations. À 2,50 USD, la différence d'avec le digital autonome est seulement **1,20 USD par invitation**. Elle ne peut pas garantir une équipe terrain illimitée.

Solution recommandée :
- Facturer la composante numérique à l'unité ;
- Ajouter des **packs terrain** par personnel × heures × portes × date/zone, avec tarif minimum, frais de transport et éventuellement matériel ;
- Conserver « à partir de 2,50 USD/invitation, sous conditions de volume et disponibilité » uniquement si le pack inclus défini et testé est rentable ;
- Bloquer l'achat automatique du service tant que les ressources terrain ne sont pas réservées ; proposer une demande de devis ferme si indisponible.
- Séparer SLA d'assistance en ligne, support à distance et présence physique : trois prestations distinctes.

Pour les invitations physiques, faire une matrice de variantes catalogues. Prix 5,00 USD uniquement si coût variable total (impression, papier, découpe, encres, emballage, contrôle qualité, pertes, main-d'œuvre, amortissement et commissions) laisse la contribution cible ; variantes luxe et déplacement sur devis.

## Formules à instrumenter (pas de marge inventée)

- **Chiffre d'affaires HT net de remises** = somme(prix_unitaire × quantités) − remises − avoirs ; taxes et montants encaissés pour le compte de tiers séparés.
- **Marge de contribution commande** = CA net − frais PSP supportés − commissions de distribution − coût variable de génération/envoi − coût impression+packaging − coût personnel terrain et déplacement imputables − remboursements non récupérables.
- **Marge de contribution %** = contribution / CA net, quand CA net >0.
- **Coût personnel vacation** = nombre d'agents × heures réellement payées × coût chargé/heure + transports + hébergement éventuel + équipement imputable.
- **Seuil invitations pour couvrir coût fixe additionnel terrain** = arrondi supérieur[coût fixe terrain / (1,20 USD − surcoût variable par invitation)], seulement si le dénominateur est positif. Exclut support et coûts de vente : calcul indicatif, pas prix validé.
- **Marge unité physique** = 5,00 − coût complet variable physique − coût numérique unitaire − PSP/commissions imputables.
- **Contribution billetterie** = commissions gagnées − frais PSP effectivement supportés − fraude/chargebacks − distribution/support/operations imputés.

### Sensibilité purement illustrative

Surplus unitaire « assisté vs self » : 1,20 USD. Si un coût terrain fixe hypothétique est 120 USD et le surcoût variable est 0,20 USD par invitation, le seuil de couverture simplifié est **120 invitations**. Si le surcoût variable monte à 0,60 USD, seuil = **200 invitations**. Ces chiffres ne reflètent aucune facture fournisseur vérifiée ; ils expliquent pourquoi le nombre d'invitations seul est insuffisant.

## Paiements et gestion des fonds

- Backend de paiements sous abstraction ProviderAdapter (initier/vérifier/rembourser, recevoir webhook signé, rapprocher).
- Priorité RDC : vérifier contractuellement M-Pesa, Airtel Money, Orange Money et cartes via PSP/agrégateur ; ne pas supposer que tous les marchands/API sont ouverts en RDC.
- Devise de référence USD et affichage CDF selon source FX documentée ; la monnaie encaissée, sa devise, sa commission et son taux contractuel sont toujours enregistrés en snapshot.
- Ne pas héberger/conserver fonds de tiers, organiser split/escrow ou garantir remboursements sans cadrage juridique et bancaire.
- Remboursements : règles par date événement/type de prestation, produits physiques déjà fabriqués, billets déjà consommés, frais PSP non récupérables. Faire valider par conseil local avant mise en vente.
- Fiscalité DRC, pièces justificatives, identification marchand et traitement de données : validation locale obligatoire. Pas d'affirmation de conformité non auditée.

## Expérimentation avant adoption définitive

| Expérience | Données | Décision |
|---|---|---|
| 10 à 20 événements pilotes numériques | Conversion, quantité, heures de support, coût moyen émission, incidents | Confirmer ou ajuster 1,30 USD et limites produit |
| 5 prestations accompagnées | Agents, heures, frais, distance, incidents, contribution | Définir grille de vacation, quantités minimales et SLA |
| 3 fournisseurs imprimeurs × 3 modèles | Coût épreuve, taux rebut, délai, packaging, volume | Fixer catalogue éligible à 5,00 USD |
| Pilote paiement réel faible montant par opérateur | Frais nets, conversion, délais, réconciliation, remboursements | Activer PSP/moyens de paiement vérifiés par pays |
| Événement pilote ticketing | Taux scan, support, chargebacks, prix moyen, coût par ticket | Fixer commission fixe/% soutenable et règles commerciales |

Sans jeux de données réels, toute hypothèse de coût ou commission est explicitement provisoire.

## Indicateurs

- Acquisition : visites -> comptes vérifiés -> événement créé -> devis -> commandes payées.
- Activation : proportion des organisations ayant émis leur première invitation / créé première billetterie dans 7 jours.
- Qualité : taux de paiement rapproché, événement autonome sans ticket de support, échecs d'émission, admissions refusées à tort.
- Rentabilité : contribution par SKU, événement, canal et ville ; coûts support par événement ; revenus nets hors taxes ; refunds et chargebacks.
- Rétention : réachat par organisateur sur 90/180 jours.
- Risque : quota négatif impossible, ventes sans entitlement, webhook répété sans double émission, intervention terrain sans réservation impossible.

## Veille marché — sources consultées le 21/10/2026

- Eventbrite, modèle tickets gratuits et barème par pays : https://www.eventbrite.com/organizer/pricing/ ; https://www.eventbrite.com/help/fr/articles/755615/combien-coute-aux-organisateurs-l-utilisation-d-eventbrite/ . **Les barèmes US ne sont pas des tarifs RDC.**
- Ticket Tailor, crédits par ticket, paiement et frais distincts : https://www.tickettailor.com/en-us/pricing . Également non transposable sans adaptation.
- Ces comparaisons soutiennent la séparation du tarif billetterie, des frais de paiement et des services terrain ; elles ne prouvent ni la demande locale ni la rentabilité propre de HappiGuest.

## Coûts et unités PDF/image — 7 novembre 2026

Une invitation émise est distincte de son nombre de bénéficiaires, de ses admissions et du **nombre de fichiers** exportés. Pour une même émission et version, les rendus PDF/PNG/JPEG/WebP ne sont pas de nouvelles unités à facturer ; une option commerciale payante (impression, personnalisation premium, distribution, équipe terrain) doit être explicitement visible dans le devis. Les billets ont leur prix et cycle de paiement propres ; accréditations et annonces ne sont pas des billets déguisés.

Ajouter aux marges : maintenance du moteur client de rendu, ressources Figma statiques, essais de compression et support client, retouches, droits des médias, coûts de re-génération locale et accompagnement des utilisateurs. **Aucun coût d'hébergement de documents générés côté serveur** puisque leur stockage est interdit. Aucune marge ni tarif d'export n'est présumé. Voir [25](25-TAXONOMIE-EVENEMENTS-DROITS.md), [26](26-RENDU-PDF-IMAGE-PARTAGE.md).
