# 13 — Préparation juridique, paiements, fiscalité et partenaires

**État :** analyse de préparation datée du 21 octobre 2026, **ni conseil juridique ni certificat de conformité**. Les contrats PSP, autorités, fiscalité et dispositions en vigueur doivent être confirmés avec des interlocuteurs qualifiés avant le lancement. Le présent document ne signifie pas que HappiGuest a reçu un agrément marchand.

## Sources primaires consultées et portée

1. **Ordonnance-loi n° 23/010 du 13 mars 2023 portant Code du numérique**, publiée via l'Autorité de régulation de l'électricité (ARE) : https://are.gouv.cd/download/ordonnance-loi-23-010-du-13-mars-portant-code-du-numerique/ ; référence de texte : https://www.refworld.org/legal/natleginstr/natlegbod/2023/fr/150225 . Cette loi couvre notamment numérique, commerce électronique, protection des données personnelles. **Le texte exact, les dispositions d'application et leur situation actuelle exigent une revue locale.**
2. **Vodacom RDC — APIs M-Pesa** : https://www.vodacom.cd/particulier/m-pesa/service-financier/les-apis-mpesa ; C2B, statut des transactions, paiements de billets cités par l'opérateur. **Existence des APIs ≠ droit de les exploiter en production**.
3. **Vodacom / M-Pesa Business — Onboarding DRC** : https://business.m-pesa.com/vodacom-drc/onboarding-your-business-in-drc/ ; processus marchand, KYC, contrat, compte business, sandbox, tests, rapprochement et go-live sous contrôle de l'opérateur.
4. **Orange Money RDC — Developer** : https://www.orange.cd/fr/orange-developer.html ; https://business.orange.cd/fr/orange-developer.html ; offre d'intégration Web au catalogue local.
5. **Orange Developer — Web Payment / M Payment** : https://developer.orange.com/apis/om-webpay?hl=fr-fr ; nécessite compte marchand approuvé et conditions propres au pays. La RDC apparaît parmi les marchés proposés sur cette documentation, mais la disponibilité effective doit être vérifiée.
6. Documentation générale pour intégration carte : portail et contrat du PSP choisi, exigences de paiement sécurisé et d'externalisation de la saisie de carte. La qualification PCI dépend du flux réel.
7. Avant toute publication juridique, demander à un avocat/experts fiscaux RDC de confirmer références d'articles, conditions applicables aux services d'événement, transfert international éventuel de données et taxes.

## Liste de vérification commerciale et juridique

| ID | Sujet | Preuve à recueillir | Gate |
|---|---|---|---|
| LEG-01 | Identité de l'exploitant | Raison sociale, RCCM, ID Nationale, coordonnées légales, adresse professionnelle officielle, titulaire compte bancaire, pouvoir de contracter | Avant CGV |
| LEG-02 | Licence HappiGuest | Licence d'exploitation écrite entre détenteur des droits et exploitant commercial ; droits de marque/logo et sous-traitance | Avant vente |
| LEG-03 | Contrat de service | CGV, devis acceptés, périmètre, SLA réel, politique annulation/remboursement, garanties et responsabilités légalement admissibles | Avant checkout |
| LEG-04 | Données personnelles | Qualification rôles responsable/sous-traitant, registre traitements, information participants, base licite, accès et effacement, contrat DPA fournisseurs | Avant collecte élargie |
| LEG-05 | Commerce et fiscalité RDC | Exigences de facturation, taxes, champs légaux, preuve de paiement, archivage et éventuelle conformité DGI applicable ; avis local documenté | Avant facture réelle |
| LEG-06 | Paiement pour services HappiGuest | Compte marchand, frais/fonds, KYC, webhook, remboursement, commissions, service contractuel de règlement | Avant première transaction |
| LEG-07 | Billetterie pour tiers | Qui est marchand de référence, qui détient les fonds, rétrocessions, contrôle d'identité, litiges, chargebacks, règles de billetterie | Avant vente tickets tiers |
| LEG-08 | Prestataire impression/terrain | Commande, garantie qualité BAT, SLA/délai, sécurité du personnel, responsabilités, couverture responsabilité civile à vérifier | Avant offre assistée/physique |
| LEG-09 | Sous-traitants données | Hébergeur, email/SMS/WhatsApp, imprimerie, support, analytics, PSP ; rôles, sous-traitance, durée, localisation des données et autorisation | Avant connexion fournisseur |
| LEG-10 | Notifications marketing | Consentements/opt-out adaptés, preuve d'information, interdiction du spam et gestion des données de contacts invités | Avant campagne automatisée |

## Architecture PSP et responsabilités

### Cas A : organisateur achète des services HappiGuest

L'exploitant HappiGuest facture sa prestation. L'intégration PSP collecte le prix du service sur son compte marchand approuvé. Aucun transfert de fonds de participants vers organisateur.

### Cas B : participant achète un billet pour un événement tiers

**Modèle non tranché** : organisateur vendeur qui encaisse directement, PSP marketplace avec contrat split, ou exploitant HappiGuest marchand de référence. Chaque option a obligations, frais, remboursements et traitement fiscal différents. **Interdit de coder l'encaissement/reversement comme une simple variable de configuration avant arbitrage juridique et bancaire.**

### Checklist d'évaluation opérateur

- Pays et devise de règlement effectivement ouverts au marchand ; KYC et documents ; signature du contrat.
- Initiation C2B, statut final, notifications de paiement, délai de reversement, API remboursement, annulation et contestation.
- Codes d'erreur, timeouts, idempotence, références de transaction, validité des signatures/webhooks.
- Frais par moyen de paiement (fixe, variable, minima), taxes sur commissions, FX, chargebacks, remboursements et pénalités.
- Sandbox réaliste : paiement refusé, paiement tardif, double callback, webhook désordonné, succès navigateur sans fonds.
- Audit trace de rapprochement : date, devise, identifiant provider et versement bancaire correspondant.
- Statuts juridiques de conservation des fonds, escrow et commissions sur billets. Ne jamais annoncer « sécurisé/certifié » sans preuve de portée.

## Règles de déploiement commercial recommandées

1. **Phase invitations numériques** : encaissement direct de service HappiGuest uniquement, après PSP marchand confirmé ; pas de fonds organisateurs.
2. **Physique / terrain** : réserver les capacités, marge prévisionnelle et sous-traitants avant achat ferme ; ne pas présenter les services comme toujours disponibles.
3. **Billetterie tierce** : garder devis/pilote et activation conditionnée à LEG-07 et procédures chargeback/remboursement.
4. Toute preuve de paiement doit être vérifiée serveur et rapprochée ; retour front et capture d'écran de transaction ne suffisent pas.
5. Les entreprises clientes doivent pouvoir télécharger termes/version acceptés, devis, facture/justificatif et détail de commande selon règles locales validées.

## Registre des risques juridiques

- Invités contactés sans information/permission appropriée.
- Informations sensibles déduites de listes invitées et exposées par portails/exports.
- Confusion entre organisateur et HappiGuest quant au remboursement d'un billet.
- Encaissement et redistribution de fonds tiers sans cadre.
- Facture déclarée conforme sans validation fiscale.
- Clause limitant des droits impératifs ou promettant un service matériel inexécutable.
- Conservation indéfinie des données invitées ou transfert non documenté.

## Exigences de validation

Le dossier est « prêt pour développement conditionnel » mais **pas « prêt pour production commerciale »** tant que LEG-01..10 applicables n'ont pas de preuves. La validation légale ne doit ni être simulée ni déduite d'un test technique.

## Risques complémentaires avec les images — 7 novembre 2026

Ajouter au dossier de revue : permissions des photos, logos, polices et modèles utilisés dans les images/PDF ; qualité des mandats agences ; règles de conservation/effacement des documents nominatifs et QR, hébergement privé, liens éphémères, droit des destinataires et sous-traitants de rendu ; distinction billetterie/remboursement vs invitation/accréditation ; informations de localisation éventuellement sensibles des cérémonies privées. Les images peuvent être copiées ou retransmises, ne pas garantir l'impossibilité de fraude. CGV, DPA et conformité fiscale restent à valider localement. Voir [25](25-TAXONOMIE-EVENEMENTS-DROITS.md) et [26](26-RENDU-PDF-IMAGE-PARTAGE.md).

## Décision impérative : génération locale et catalogue Figma — 7 novembre 2026

**Politique de stockage local imposée** : les PDF/images d'invitation/ticket/badge/pass/annonce ne sont ni générés ni hébergés par HappiGuest ; vérifier les mentions contractuelles de conservation locale, la sécurité du credential délivré au client, les risques de partage vers WhatsApp/imprimeurs choisis par le client, et les droits de licence des fichiers sources Figma. La base conserve les données métier seulement ; ne pas confondre absence de fichiers et absence de données personnelles. Voir [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md) et [31](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md).
