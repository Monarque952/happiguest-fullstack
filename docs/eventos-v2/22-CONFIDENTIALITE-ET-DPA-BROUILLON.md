# 22 — Notice de confidentialité et accord de traitement de données (projets)

**BROUILLON CONFIDENTIALITÉ / DPA — NON PUBLIABLE — 21 octobre 2026**

Fondement de recherche : Code du numérique RDC, ordonnance-loi n° 23/010 du 13 mars 2023 : https://are.gouv.cd/download/ordonnance-loi-23-010-du-13-mars-portant-code-du-numerique/ . Les obligations et bases légales applicables doivent être confirmées par spécialiste local ; ne pas affirmer conformité complète.

## A. Projet de notice utilisateur

### Responsable et contact

**[ENTITÉ QUI DÉTERMINE LES FINALITÉS À CONFIRMER]**, [adresse], [contact données personnelles], [responsable/DPO si requis]. HappiGuest est une plateforme utilisée par des organisateurs tiers qui peuvent déterminer les finalités de leurs listes d'invités ; la répartition des responsabilités doit être décrite pour chaque fonction.

### Catégories de données

- Organisateurs : identité, moyen de contact, organisation, rôle, demandes support, connexions de sécurité, documents de facturation si requis.
- Invités/participants : nom, téléphone/email éventuels, groupe/table/zone attribués, statut RSVP, capacité, présence/heure de passage et incident d'admission, préférences librement déclarées.
- Paiements : référence PSP, statut, montant, devise, remboursement ; pas de numéro de carte complet ni CVV sur HappiGuest.
- Données techniques : journaux de sécurité minimisés, dispositif/connexion, horodatage, identifiants de requête. Ne pas conserver QR secret en clair dans analytics/logs.

**Interdit par défaut :** recopier dans une base analytique des données de santé ou des préférences sensibles, importer des listes marketing sans base valable, imposer une biométrie pour des invités ordinaires.

### Finalités et justification

- Fournir invitations, réponses et contrôle d'accès selon instructions contractuelles.
- Gérer commandes, justificatifs, paiements et obligations de conservation applicables.
- Assurer sécurité, prévention fraude, audit accès et gestion des incidents.
- Communication transactionnelle inhérente au service, et communication promotionnelle **seulement avec base licite/opt-out appropriés**.
- Mesurer performance au niveau agrégé/anonymisé lorsque possible.

Déterminer par finalité la base licite selon la législation locale et le rôle du responsable ; **ne pas présenter le « consentement » comme base unique de tous les traitements**.

### Destinataires et hébergement

Organisateurs et agents autorisés, prestataires de paiement et fournisseurs de canaux si activés, imprimeurs limités aux fichiers nécessaires, hébergeur technique et autorités légalement habilitées. Liste nominative des prestataires, localisation, transferts internationaux et contrats DPA **à compléter** avant production.

### Durées de conservation

Les durées sont à fixer par finalité et obligation fiscale/contractuelle : compte pendant son activité + période réglementaire ; données invités jusqu'à la clôture/recours de l'événement + durée minimale justifiée ; audit de sécurité selon besoins proportionnés ; paiements/justificatifs selon règles légales. **Aucune durée chiffrée arbitraire n'est déclarée légale dans cette version.**

Prévoir suppression et anonymisation distinctes ; backup avec expiration; suppression vérifiable sans destruction des données légalement conservables.

### Droits et demandes

Canal [EMAIL PRIVACY À COMPLÉTER] pour accès, rectification, opposition, effacement, information et autres droits applicables. Les demandes concernant liste d'invités gérée par un organisateur sont aiguillées vers le responsable pertinent tout en restant tracées. Contrôler identité du demandeur sans conserver copie d'identité inutile ; répondre dans les délais réglementaires confirmés.

### Traceurs, sécurité, incidents

Cookies essentiels de session et mécanismes de protection explicités ; cookies statistiques/marketing et consentement selon obligations applicables. HTTPS, permissions événement, authentification forte adaptée, contrôle accès au support, sauvegardes chiffrées et procédure d'incident. La plateforme ne doit pas annoncer qu'un événement passé n'est plus récupérable tant que sauvegardes rémanentes ou lois imposent conservation.

## B. Projet d'annexe « DPA » exploitant ↔ organisateur

### 1. Rôles

Pour une invitation créée à la demande de l'organisateur, **hypothèse à valider** : organisateur décide finalité et catégories invitées (responsable), exploitant HappiGuest traite les données pour fournir l'outil (sous-traitant). HappiGuest demeure susceptible d'être responsable indépendant pour sécurité des comptes, facturation et conformité légale. Certaines opérations ticketing/marketing pourraient modifier la répartition ; un tableau de rôles par traitement doit être approuvé avant contrat.

### 2. Objet et durée

Prestations d'hébergement, invitation, RSVP, contrôle d'accès, communication, suivi/exports pendant la durée de la commande/du compte, et purge ou restitution aux termes du contrat sous contraintes réglementaires.

### 3. Instructions documentées

L'organisateur configure données, finalités, accès et suppression dans les limites contractuelles. HappiGuest ne traite pas pour publicité tierce ou modèles de données externes sans base et instructions conformes. Les sous-traitants ultérieurs sont soumis à l'accord/notification contractuel prévu.

### 4. Mesures techniques et organisationnelles

Séparation tenant/event, RBAC, journaux audit minimisés, transport chiffré, sauvegardes, tests de restauration, contrôle du personnel, secrets gérés hors dépôt, tests d'intrusion adaptés, plan incident et mesures de continuité. La sécurité déclarée doit refléter les contrôles réellement en place ; au 21/10/2026 la qualification opérationnelle reste incomplète.

### 5. Sous-traitants ultérieurs

Registre nom, nature mission, localisation, type de données, période, preuve du contrat et transferts. Remplacer « tous les prestataires internet » par des sous-traitants identifiés lorsque disponibles.

### 6. Assistance aux personnes concernées

HappiGuest permet export, rectification, retrait accès et purge selon permissions ; l'organisateur gère réponses sur ses contacts. Les requêtes reçues directement par HappiGuest sont renvoyées ou traitées selon son rôle et la loi. Les délais doivent être spécifiés après avis local.

### 7. Incidents et fin du contrat

Définir circuit d'alerte, délais réalistes juridiquement requis, niveau d'information, preuves et récupération ; restitution structurée/export dans format documenté, suppression des données expirées et backups selon politique validée. Prévoir droits d'audit et revue fournisseur proportionnés.

## C. Matrice à compléter avant P2/P3

| Traitement | Responsable supposé | Données | Destinataires | Base et durée légales à valider |
|---|---|---|---|---|
| Compte organisateur | Exploitant HappiGuest | Identité/contact/session | Support/hébergeur | Oui |
| Invitation/contacts/RSVP | Organisateur | Invités/participation | Agents et HappiGuest | Oui |
| Envoi WhatsApp/SMS | Organisateur et/ou exploitant selon canal | Contact/message | Fournisseur canal | Oui |
| Facturation HappiGuest | Exploitant | Facturation/paiement | PSP/comptabilité | Oui |
| Billetterie public | À déterminer par modèle marchand | Acheteur/billet/paiement | Organisateur/PSP | Oui |
| Contrôle d'accès | Organisateur et/ou exploitant selon finalité | Décision/scan/incident | Agents assignés | Oui |
| Reporting multi-clients | Exploitant si anonymisé selon méthode | Agrégats | Équipe produit | Oui |

## D. Liste d'acceptation

[ ] Qualification juridique des rôles par fonctionnalité  
[ ] Notices à l'invité et à l'organisateur visibles avant collecte  
[ ] Organisateur peut gérer ses agents et retirer leurs accès  
[ ] Erasure/export, conservation, backups et incident playbook implémentés/testés  
[ ] Canaux fournisseurs, DPA et localisation documentés  
[ ] Pas de QR bruts ni identités d'autres événements dans logs et analytics  
[ ] Juriste RDC a approuvé version finale et délais légaux

## Protection des rendus et mandats d'agence — 7 novembre 2026 (brouillon)

Les PDF/PNG/JPEG/WebP nominatifs, QR et liens de téléchargement doivent avoir des règles explicites de conservation/purge, permissions, expiry, prestataires de stockage/rendu et traitement des demandes d'accès/suppression. Le transfert d'une image peut être réalisé par l'organisateur et ne constitue pas une livraison vérifiée par HappiGuest. Les agences ne disposent d'aucune autorité sur toutes les données clients : mandat accepté, scope et révocation immédiate à définir. Les lieux des cérémonies privées doivent rester non indexés lorsqu'ils ne sont destinés qu'aux invités. Ces clauses restent **NON PUBLIABLES** sans validation locale ; voir [26](26-RENDU-PDF-IMAGE-PARTAGE.md) et [27](27-CONTRATS-DONNEES-POLITIQUES.md).

## Règles complémentaires prioritaires — 7 novembre 2026

**Décision non négociable pour les fichiers générés :** aucun serveur, sous-traitant de rendu, stockage, sauvegarde, cache ou CDN HappiGuest ne conserve PDF/PNG/JPEG/WebP personnalisés ; ils sont créés sur appareil uniquement. Cela ne supprime pas les obligations de protection des **données métier** en base et des credentials nécessaires au scan/rendu. Évaluer diffusion volontaire vers messagerie, imprimier, stockage personnel de l'utilisateur et protection des sources Figma. Revue juridique locale avant publication.


## Exigence prioritaire de QR unifié à double usage — 7 novembre 2026

Le lien HTTPS encodé dans le QR unifié est une **capacité porteuse secrète**, pouvant être partagé/copier ; les pages invitées doivent limiter les données de tiers, éviter tracking et indexation, imposer no-store/no-referrer et supprimer le chemin tokenisé de journaux/proxy/APM. L'app scanner garde une authentification forte/permissions ; le simple RSVP n'est pas une admission. Les fichiers demeurent exclusivement locaux. Clauses toujours NON PUBLIABLES sans revue juridique. [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).
