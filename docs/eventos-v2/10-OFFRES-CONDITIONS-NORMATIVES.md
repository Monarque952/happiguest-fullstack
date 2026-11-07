# 10 — Catalogue commercial et règles de vente V1 de HappiGuest EventOS V2

**Édition :** 21 octobre 2026. **Statut :** règle métier proposée et validée pour le cadrage, soumise à confirmation de coûts, fiscalité, PSP et publication tarifaire. Les montants ici sont des tarifs envisagés de l'offre initiale d'invitations privées ; aucun engagement client tant que CGV et fiche tarifaire ne sont pas publiées.

## 1. Unités incontestables

- **Document d'invitation numérique** : instance personnalisée finalisée, pouvant représenter 1 ou plusieurs bénéficiaires dans les limites du SKU choisi. Une prévisualisation ou un brouillon ne débite pas l'unité. Un duplicata à contenu inchangé ne débite pas une nouvelle unité sauf si la politique précise un support additionnel.
- **Bénéficiaire / capacité d'admission** : personne autorisée à entrer. La capacité reste distincte du nombre d'invitations. Pour une invitation « couple », la capacité est 2 ; pour une invitation de groupe, le quota de personnes est un champ séparé, plafonné par l'offre et explicitement affiché.
- **Billet** : droit commercial individualisé ou nominatif de participer à une session/zone. Le nombre de billets n'est pas le nombre d'invitations.
- **Intervention terrain** : unité de réservation (agents × vacation, portes, distance, matériel), indépendamment du nombre de documents. Une présence jour J sans limite est interdite dans la fiche produit.
- **Impression physique** : exemplaire imprimé d'un modèle approuvé et d'un format/finition précis. Le prix unitaire n'inclut pas par défaut la livraison, l'affranchissement, l'installation ou des matériaux premium.

## 2. SKUs prévus et politique d'exposition

| SKU | Prix de départ | Facturation de base | Comprend | Conditions essentielles |
|---|---:|---|---|---|
| HG-INV-SELF | 1,30 USD | Invitation numérique émise | Catalogue standard, personnalisation encadrée, QR, accès invité, RSVP, reporting et contrôle d'entrée standard | Sans opérateur sur site ; coût d'envois intégrés externes à clarifier |
| HG-INV-ASSIST | 2,50 USD | Invitation numérique émise | Digital standard + accompagnement selon formule/volume | La différence de 1,20 USD n'inclut aucune promesse illimitée ; intervention physique soumise à réservation/forfait fixe additionnel ou minimum viable |
| HG-INV-PRINT | 5,00 USD | Invitation physique standard commandée, avec sa version numérique | Modèle du catalogue éligible, impression standard validée, QR et accès | Minimum de commande / délai / finition / livraison affichés ; prix conditionné au coût réel du fournisseur |
| HG-TICKET | À valider | Billet vendu (et éventuellement commande) | Billetterie, vente, paiement et accès | Barème distinct pour gratuit/payé et frais PSP ; aucune commission publiée à ce stade |
| HG-OPS | Devis calculé ou manuel | Mission terrain ou événement complexe | Agents, équipement, zones, supervision, déplacement | Réservation préalable, périmètre, SLA et conditions définis |

### Décision à appliquer à l'interface

Les trois prix servent de **prix d'appel**, jamais de promesse « sans limitation ». Pour HG-INV-ASSIST et HG-INV-PRINT, le parcours doit déterminer l'éligibilité à la variante standard avant d'afficher un prix payable. Si le client demande une prestation non éligible, générer un devis détaillé ou un pack complémentaire, ne pas valider une commande inexécutable.

Le devis comporte deux groupes de postes : **produits numériques à consommation** et **prestations physiques/logistiques**. Le montant final peut être supérieur au produit de la quantité et du prix d'appel si des options explicites sont choisies. Tous les montants et exclusions sont montrés avant validation.

## 3. Tarification et droits : invariants COM-N

**COM-N01 — Source de vérité :** le backend retourne le devis versionné. Le navigateur ne fixe ni unitAmount, ni currency, ni taxes, ni discount, ni service availability.

**COM-N02 — Argent :** enregistrer integer minor units et code ISO 4217 avec précision définie par la devise ; ne pas supposer 2 décimales pour toutes les monnaies. USD (2) ; CDF selon règles comptables/PSP à confirmer. Aucun montant float pour la comptabilité.

**COM-N03 — Remises :** réduire ligne par ligne selon règles versionnées et dates de validité, garder base, remise, taxes, frais et total. Interdire remise négative, plafond dépassé, double cumul non prévu.

**COM-N04 — Devis :** une quote immuable après ISSUED, avec TTL de paiement explicite et signature/version de prix. Si la configuration ou la disponibilité change, générer une nouvelle quote ; ne jamais altérer une commande historique.

**COM-N05 — Quotas :** émission de chaque unité payante atomique et idempotente ; vérifier remaining >= requested avant réservation ; une sortie d'impression peut nécessiter un quota physique distinct.

**COM-N06 — PSP :** les commissions sont calculées selon la politique et les taux réellement sous contrat ; passage ou absorption de frais au client dépend de la loi/du PSP. Séparer revenu HappiGuest, ventes organisateur, taxes et frais PSP.

**COM-N07 — Emission :** after provider settlement/confirmed capture selon méthode approuvée, créditer droit d'usage unique par orderLineId ; retries concurrents idempotents.

**COM-N08 — Prestations :** resourceBooking HELD avant la commande ferme ; hold expire, libération sur paiement échoué ; confirmer uniquement après paiement et disponibilité atomique.

**COM-N09 — Annulation :** brouillon/preview gratuits ; document émis, billet utilisé, impression lancée et frais transactionnels suivent règles d'avoir/remboursement explicites, jamais une politique implicite.

**COM-N10 — Ticketing :** ne pas déployer tant que l'identité du marchand encaisseur, conditions de reversement et légalité de la collecte des fonds des organisateurs n'ont pas été revues.

## 4. Prix et quotas variables (paramétrables, pas compilés)

Champs de catalogue : sku, product_family, country, effective_date, currency, unit_price_minor, allowed_participants_per_document, included_sms/email/whatsapp, storage_term, minimum_order_qty, maximum_qty, eligible_templates, physical_variant, assisted_service_scope, addons, support_sla, refund_policy_version, tax_rules, published_version.

Les limites « groupe » / minimum de commande / support ne sont **pas numériquement définies ici** : les fixer uniquement après simulation des coûts de scan, de contact et de traitement. Ne pas inventer « illimité ».

## 5. Scénarios de sensibilisation (exemples, non devis)

| Hypothèse de 100 invitations | Produit x 100 | Recette brute sans frais/taxes/options |
|---|---:|---:|
| Numérique autonome | 1,30 | 130 USD |
| Numérique accompagné | 2,50 | 250 USD |
| Physique standard | 5,00 | 500 USD |

La différence de **120 USD** entre les deux premières lignes n'est pas une marge : elle doit couvrir toute intervention supplémentaire, le transport, le matériel, la charge humaine et les risques. À 100 invitations, deux agents pendant 6 heures chacun à un coût **fictif** de 10 USD/h représenteraient déjà 120 USD **avant** transport, supports et paiements. Une formule réellement assistée doit donc appliquer une commande minimum, un pack fixe complémentaire, ou une zone/mission délimitée et rentable.

### Calcul de contribution par commande

`contribution = revenu_neto_hors_taxes - PSP_absorbe - coût_email_sms - coût_support_variable - impression_fournisseur - emballage - transport - agent_heures_chargees - matériel - commissions - remboursements_perdus`.

**Règle de validation** : lancement d'une catégorie seulement après constat des coûts et d'une marge de contribution positive au scénario prudent, pas seulement au panier moyen.

## 6. Clauses commerciales à décliner dans les CGV

- Définition claire du service souscrit et période d'utilisation des unités.
- Invitation de groupe : seuil de participants autorisés et plafond explicite.
- Responsabilité de la qualité et de l'exactitude des contacts importés par l'organisateur.
- Consentement et droit de traitement/notification des invités, opposition et suppression.
- Facturation de l'impression après validation BAT ; modification tardive peut entraîner frais documentés.
- Disponibilité d'un opérateur terrain réservée par créneau, avec horaire, nombre d'agents, zone et exclusions.
- Gestion panne réseau, maintenance, restitution de données, délai d'incident et comportement du scanner (aucune admission offline garantie).
- Conditions de modification de date/lieu/zone d'accès, annulation, remboursement et chargeback.
- Taxes, devise, taux FX et éventuels frais PSP avant paiement.
- Contrat distinct pour grands événements, mission complexe, matériel et billetterie avec flux de fonds tiers.

**Pas de CGV finales sans revue juridique locale.** Voir 13-LEGAL-PAYMENTS-READINESS.md.

## 7. Comparaisons marché

Eventbrite applique des frais variables selon pays/devise et sépare frais de service et de traitement ; ce n'est pas une référence directe pour prix RDC : https://www.eventbrite.com/help/en-us/articles/755615/how-much-does-it-cost-for-organizers-to-use-eventbrite/ . HappiGuest ne doit pas copier un tarif d'un autre pays sans coûts locaux. Comparer plutôt coût total transactionnel, moyens de paiement, fiabilité d'entrée et part des prestations physiques.

## Précision sur la facturation et les pièces — 7 novembre 2026

L'émission d'un document, son nombre de bénéficiaires et ses téléchargements PDF/PNG/JPEG/WebP sont trois quantités distinctes. Plusieurs variantes du même document émis ne consomment pas de nouveau crédit, sauf service payant expressément accepté et tracé au devis. Les règles de vente des tickets et des prestations de tiers ne doivent jamais être dérivées des offres d'invitations privées. Les quotas groupe, tarifs d'envoi, impression et services d'agence restent à chiffrer et contractualiser. Ne pas afficher comme disponible un format non testé ou un opérateur de messagerie non validé. Voir [25](25-TAXONOMIE-EVENEMENTS-DROITS.md), [26](26-RENDU-PDF-IMAGE-PARTAGE.md).

## Décision impérative : génération locale et catalogue Figma — 7 novembre 2026

**Hypothèse contractuelle nouvelle** : HappiGuest ne conserve **aucune copie** du document PDF/image émis, même à titre de re-téléchargement. Le client doit conserver ses fichiers sur son appareil ou régénérer localement après authentification et contrôle du droit ; cette limitation doit figurer dans conditions de service avant vente. Aucun supplément de quota par format local. Norme [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md). Les styles proposés sont des gabarits Figma (non livrés à ce jour), voir [31](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md).
