# 13 — Conformité, données personnelles, facturation et intégration des paiements RDC

**Préparation au 21 octobre 2026.** Ce document est un registre de contrôles et de clauses à faire valider ; **ce n'est pas un avis juridique ni une attestation de conformité**. Les sources publiques signalent des obligations et possibilités, mais ne confirment pas les contrats/agréments de HappiGuest.

## 1. Sources publiques officielles consultées

| Sujet | Source et observation | Décision produit |
|---|---|---|
| Droit numérique en RDC | Autorité de Régulation de l'Électricité (ARE) héberge le texte de l'Ordonnance-loi n°23/010 du 13 mars 2023 portant Code du numérique : https://are.gouv.cd/download/ordonnance-loi-23-010-du-13-mars-portant-code-du-numerique/ | Faire une revue juridique locale des traitements de données, responsabilité de l'organisateur, sous-traitance et contrats |
| Facture normalisée | DGI, page de communiqués officiels, notamment n°01/043/2026, évoque la pleine effectivité de l'obligation d'émission/délivrance de facture normalisée pour les opérations concernées : https://dgi.gouv.cd/communiques-officiels/ | Étudier obligations d'assujettissement, délais et système fiscal homologué avant émission de documents prétendus réglementaires |
| M-Pesa RDC | Vodacom confirme les API C2B et opérations marchand, avec accès, test et création de compte business sous prérequis : https://www.vodacom.cd/particulier/m-pesa/service-financier/les-apis-mpesa | Candidat à vérifier, non activé automatiquement |
| Airtel RDC | Portail développeur local https://developers.airtel.cd/home décrit inscription, sandbox et approbation juridique avant production | Candidat à vérifier, obtenir contrat marchand, callback et frais |
| Orange Money | Orange Developer inclut RD Congo parmi les pays Web Payment ; inscription marchand/approbation locale requise : https://developer.orange.com/apis/om-webpay?hl=fr-fr | Candidat à vérifier, statut compte et flux de réconciliation |
| PCI DSS | PCI SSC FAQ SAQ A et redirection : https://www.pcisecuritystandards.org/faqs/if-a-merchant-s-e-commerce-implementation-meets-the-criteria-that-all-elements-of-payment-pages-originate-from-a-pci-dss-compliant-service-provider-is-the-merchant-eligible-to-complete-saq-a-or-saq-a-ep/ ; FAQ 1604 pour tests ASV en v4.x : https://www.pcisecuritystandards.org/faqs/1604/ | Checkout hébergé n'élimine pas toutes les obligations ; validation scope avec PSP/acquéreur nécessaire |

**Ne pas transformer « API existe » en « HappiGuest peut déjà encaisser en production ».** Les fonds des billets d'organisateurs tiers exigent un schéma de responsabilité contractuel spécifique, éventuellement PSP marketplace, et examen du cadre local.

## 2. Matrice des rôles contractuels

- **Client organisateur** : détermine l'événement, les invités, l'utilisation des coordonnées et les consentements/avertissements nécessaires, sauf régime juridique particulier.
- **HappiGuest opérateur de plateforme** : fournit technologie, sécurité, contrôle d'accès, support et traitements associés ; la qualification de responsable/sous-traitant/co-responsable au sens du droit applicable doit être confirmée par conseil juridique.
- **Prestataire de paiement** : encaisse et/ou traite les fonds selon son contrat, sa réglementation et sa capacité locale.
- **Prestataire d'impression** : traite minimum requis pour production, confidentialité, destruction/restitution des fichiers, qualité et délais.
- **Personnel terrain** : habilitations minimales, confidentialité des listes et suppression d'accès en fin de mission.

Un événement avec enfants, listes nominatives, photos, badges, numéro de téléphone, régime alimentaire ou demandes de santé implique une analyse de nécessité/consentement et de sensibilité renforcée. Ne pas recueillir de données sensibles pour le simple QR sans nécessité.

## 3. Politiques documentaires requises

1. Conditions générales de vente (service standard, forfaits, prestation terrain, impression, tickets).
2. Conditions d'utilisation organisateur, acheteur, invité et opérateur.
3. Politique de confidentialité et notice courte adaptée à chaque interface ; identité du fournisseur, bases légales et finalités.
4. DPA / accord de sous-traitance avec organisateurs, imprimeurs, email/SMS/WhatsApp/PSP concernés.
5. Politique cookies et analytics ; pas de traceurs non nécessaires sans base appropriée.
6. Politique de rétention par catégorie, export/suppression, purge des anciens événements et backup.
7. Registre incident et traitement des demandes de personnes concernées, notification incidents selon droit applicable.
8. Politique de remboursements/annulations, chargebacks, rapports et délais de paiement.
9. Conditions et pièce d'agrément/licence d'exploitation du logiciel entre titulaire du code et société exploitante.

## 4. Rétention — choix d'architecture proposés, non délais légaux

| Catégorie | Recommandation initiale | Condition |
|---|---|---|
| Comptes et droits | Actifs pendant le contrat ; anonymisation/suppression après clôture selon obligations | Délai exact selon avis juridique et obligations de preuve |
| Contacts/invités | Minimisation, visibilité événement limitée ; purge planifiée après événement | Consentement/contrat + option de rétention stricte pour archives autorisées |
| QR et jetons RSVP | Révocation après clôture, stockage hash/chiffré ; ne pas reléguer QR au cache CDN/logs | Reprise incidents si nécessaire |
| Statistiques agrégées | Pseudonymisation/anonymisation avant conservation longue | Absence de ré-identification |
| Paiements et factures | Durées réglementaires applicables, séparées des données invitées | Conseil fiscal/tenue de comptes |
| Logs/audit | Moindre privilège, périodes proportionnées ; backups protégés | Traçabilité fraude/sécurité et droit local |

Les durées de conservation chiffrées seront fixées et documentées après validation : ne pas faire passer un nombre arbitraire pour une exigence légale.

## 5. Projet de structure de CGV (à transformer en textes juridiques)

**Article A — Identité et champ.** Dénomination sociale, coordonnées, identification légale, rôle du titulaire des droits et de la société exploitante, pays, périmètre B2B/B2C.

**Article B — Services.** Invitation numérique, nombre d'unités émises, participants admis, RSVP, génération QR, support, prestation terrain réservée, impression et billets : périmètres distincts.

**Article C — Commande.** Devis horodaté, tarifs/quantités/frais/TVA applicables, période de validité, conditions d'émission, preuve de commande et droit à facture conforme pour opérations concernées.

**Article D — Paiement.** Méthode, devise, dénouement du PSP, confirmation serveur, cas paiement en attente, rejet/retour et litiges.

**Article E — Fourniture et délais.** Moyens numériques, limite de scan réseau, création/émission, BAT imprimé, logistique terrain, report de date, force majeure.

**Article F — Annulations.** Remboursements distincts avant/après émission, impression, scan, remboursement PSP, commission service et chargebacks, obligations consommateur applicables.

**Article G — Données et confidentialité.** Rôles et devoirs de chaque partie, bases juridiques, confidentialité des opérateurs, export/suppression et données invitées.

**Article H — Sécurité et SLA.** Mesures de sécurité, modes dégradés, exclusions véridiques, support réservé, journalisation, responsabilité et assurance sous loi applicable.

**Article I — Propriété intellectuelle.** Usage limité des licences d'invitations et marque, contenus des organisateurs, détenteur du logiciel et licence distincte de la société exploitante.

**Article J — Résolution des litiges.** Procédure de réclamation, délais, médiation et juridiction selon contrat/droit applicable.

Ne publier aucun article incomplet avec placeholders légaux.

## 6. Due diligence partenaire de paiement — questionnaires

Pour chacun de M-Pesa, Airtel Money, Orange Money, agrégateur et cartes, exiger :
- Structure exacte du marchand : bénéficiaire légal, PSP agréé, pays d'onboarding et pièces KYC/KYB.
- Paiements C2B possibles en RDC ; support USD/CDF, taux, frais minimum/%, taxes/frais de retrait.
- Modalités sandbox, mise en production, webhooks signés, vérification transaction, rejouabilité et timestamps.
- Délai de reversement, limites par opération/jour, retraits, reversals, remboursements partiels et réconciliation.
- Qui reçoit les fonds de billets tiers, split/marketplace, réserve de risque et chargebacks.
- Moyens de recours, SLA opérationnel, protection/fuite des données, localisation des serveurs et sortie du contrat.
- Exigences particulières d'usage dans la billetterie, paiements d'événements gratuits, précommandes et prestations futures.

### Gate juridique GO/NO-GO

Lancement commercial du checkout : GO uniquement si contrat marchand actif, fiscalité/facturation conformes pour les transactions concernées, documents légaux approuvés, responsabilité encaissement clarifiée, données personnelles cadrées et procédure de remboursement testée. Des démos en sandbox peuvent précéder ce gate sans affichage public de moyens prétendus disponibles.
