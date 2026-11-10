# 18 — Playbook terrain, soutien client, impression et incident événement

**Statut :** SOP de référence à compléter selon moyens réellement disponibles. Ne garantit pas qu'une équipe, un dispositif ou un réseau de secours est en place.

## Avant événement — organisateur autonome

T-14 à T-7 jours (selon contrat) :
- Vérifier le statut de publication, l'intégrité des dates/lieu/fuseau, la liste des invités ou billets, les limites de places, tables, zones et les politiques RSVP.
- Vérifier paiements des unités émises, statut des envois, code QR et plans d'accès.
- Export de secours **autorisé et minimisé**, partagé uniquement avec personnel de contrôle habilité ; jamais exposer tous les credentials en feuille publique.
- Contrôle des prestataires et commandes physiques avec bon à tirer signé et réception.

T-48 à T-24 heures :
- Inventaire appareils Android et batteries/chargeurs, SIM ou réseau principal/secondaire, matériel QR, accès aux portes, rôles et permissions des agents.
- Tester connexion à l'API et 2 scans de démonstration distincts sur environnement de qualification, sans marquer un vrai invité admis.
- Vérifier sauvegardes/restaurations périodiques, health/readiness, alertes et capacité d'escalade.
- Confirmer heures de vacation et localisation des équipes. Si manque de personnel, escalade avant promesse.

T-2 heures :
- Brief superviseur et agents : missions assignées, portes/zones, seuil de capacité, procédure de refus/reverse, contacts, sortie de secours.
- Ouvrir dashboards et probes. Vérifier que les appareils utilisent la dernière version testée et l'événement correct.
- Vérifier statut réseau **à chaque porte**, appareils de rechange et batterie.

## Pendant événement — scanner et incidents

1. Lire le QR ; demander résolution serveur au sein du contexte événement/porte.
2. Montrer ADMIT/DENY/REVIEW et motif clair ; ne pas admettre sur simple « QR décodé ».
3. Sur résultat UNKNOWN, REVOKED, WRONG_EVENT, WRONG_ZONE, ALREADY_USED, CAPACITY_REACHED : ne pas forcer un succès ; appeler superviseur et tracer cas au minimum nécessaire.
4. Sur panne réseau : afficher ÉTAT INCONNU / RÉSEAU INDISPONIBLE, contacter superviseur et basculer réseau de secours. **Aucun enregistrement offline présenté comme admission confirmée.**
5. En cas d'erreur humaine, le reverse check-in est une opération auditée, avec motif et rôle autorisé, pas un effacement.
6. Les captures écran d'un QR, logs PII et messageries personnelles pour résoudre un incident sont proscrites ; utiliser identifiant d'incident redigé/minimisé.
7. Les interventions de support à distance sont limitées aux permissions de rôle ; toute dérogation support « break glass » doit être justifiée et journalisée.

## Après événement

- Fermer les accès et basculer en état conforme au cycle de vie ; retirer missions agents non nécessaires.
- Consolider comptages d'admission/refus/incident et rapprocher les quotas et tickets consommés.
- Clore les commandes physiques/services selon preuve de livraison, débiter coûts et enregistrer avoirs.
- Produire rapport événement et calcul de contribution ; collecter feedback avec consentement.
- Planifier purge/archivage des données nominatives selon politique et obligation légale, sans détruire audit/finance requis.

## Incident technique — escalade de sévérité

| Sévérité | Critère | Action immédiate |
|---|---|---|
| SEV-1 | Admission fausse ou double-consommation, incident multi-tenant, fuite de QR/PII, paiement indu | Arrêt flux concerné, isolement feature flag, suspendre émission/paiement si nécessaire, préserver traces minimisées, responsabilité incident |
| SEV-2 | Scan indisponible sur plusieurs portes, panne PSP, billetterie non fonctionnelle | Bascule réseau/provider si validée, supervision manuelle sous procédures contractuelles, communication statut organisateurs |
| SEV-3 | Retard de message, problème individuel de rendu, modèle d'invitation | Retry contrôlé, support asynchrone, suivi de correction |

Aucune promesse de délais chiffrés d'intervention 24/7 sans équipe, astreinte et SLA budgétés. Définir les seuils temporels et responsables avant un contrat terrain.

## Procédure paiements/commande

- Commande PENDING_PAYMENT : aucune émission, informer client du délai et option de reprise.
- PSP annonce succès et ordre discordant : suspendre délivrance, rapprocher montant, devise, transaction et merchant ; ne pas simplement régulariser par clic admin sans trace.
- Remboursement demandé : contrôler service utilisé, impression, politiques, disponibilité PSP et conséquences droits d'accès ; aucune suppression brutale d'historique.
- Livraison physique contestée : bon à tirer, photo/rapport qualité avec confidentialité, ticket de réclamation, éventuel avoir.

## Standards de facturation et sous-traitance

- Toute intervention terrain a ordre de mission, volume, heure, lieu, personnel et matériel identifiés.
- Toute impression a BAT et devis d'imprimeur approuvés avant passage en production.
- Tous les coûts imputables sont associés à commande/événement, même si fournisseur est payé ultérieurement.
- Les opérateurs voient uniquement les événements/portes assignés.

## Simulations minimales avant lancement

- Coupure 4G/connexion principale dans une porte et restauration.
- Double scan même QR simultané par 2 agents.
- Android perdu/révoqué pendant événement et reconnexion sur appareil de secours.
- Paiement en attente prolongée et webhook en retard.
- Erreur d'impression après BAT, test de reprint contrôlé.
- Perte d'un serveur et lecture du runbook ; ne pas déclencher réelle destruction.
- Restauration backup hors site en environnement isolé et revue des métriques RPO/RTO.

## Procédures complémentaires terrain et fichiers — 7 novembre 2026

Avant chaque événement, vérifier le fichier **réellement distribué** (PDF/image) et le scanner sur appareils représentatifs ; contrôler les dates/lieux de chaque cérémonie, le nombre de bénéficiaires et les accès par session. Un fichier retransmis peut contenir un QR valide : vérifier le droit serveur et les annulations avant de laisser entrer. La perte réseau n'autorise jamais une fausse admission confirmée.

En échec de rendu local, réessayer sur l'appareil sans nouvelle émission ni paiement ; aucun job serveur ni artefact personnalisé n'existe. En erreur d'adresse/salle, produire une révision à partir du payload métier autorisé et demander au client de régénérer son fichier ; appliquer la politique de révocation aux anciens credentials sans chercher une copie serveur. En groupe partiellement admis, afficher et mettre à jour le solde transactionnel ; en révocation d'agence, interrompre tout nouvel accès au payload. Ne pas exposer URL tokenisée, QR ou fichier personnel dans les incidents ou captures diffusées.

## Règles complémentaires prioritaires — 7 novembre 2026

**Procédure support** : les agents HappiGuest ne recherchent jamais une copie d'invitation/ticket dans un serveur : aucune n'y existe. En cas de perte de fichier, organiser une **nouvelle génération sur l'appareil habilité** après permission et vérification du credential ; le support ne reçoit ni QR ni copie de PDF par ticket de support automatique. Pour impression, l'utilisateur donne volontairement un fichier local à son fournisseur. Interdire tout backup serveur de fichiers personnalisés.


## Exigence prioritaire de QR unifié à double usage — 7 novembre 2026

Procédure agents : QR unique RSVP/contrôle, un appareil photo personnel ouvre uniquement l'invitation et la réponse, **l'application HappiGuest et une session agent autorisée** sont nécessaires pour décider/admettre. Scanner authentifié ne doit pas ouvrir les URLs QR dans un navigateur. En cas de refus RSVP, dépassement de places ou QR révoqué : supervision auditée, pas d'override local muet. En cas de vol/lien divulgué : révocation/rotation, réexport **sur appareil**, ancien QR refusé. Ne pas considérer l'ouverture du lien comme un check-in. [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).
