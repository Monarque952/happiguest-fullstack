# 17 — Plan de pilotes, métriques et critères de décision commerciale

**Statut :** proposition de protocole, pas un programme déjà recruté. Cibles Kolwezi puis Lubumbashi **à titre d'hypothèse géographique**, sous réserve de capacités locales et de la demande.

## 1. Pilotes par ordre de risque

| Vague | Hypothèse | Taille indicative | Mesures principales | Gate |
|---|---|---|---|---|
| 0 | Qualifier le socle sans vente | 2–3 événements internes fictifs | erreurs cross-tenant, admission concurrents, latence, scan QR | G1 puis G3 tech |
| 1 | Self-service privé numérique | 10–20 événements tests | conversion, tickets support, documents émis, scan validé, contribution | Tarifs/UX amendés |
| 2 | Accompagnement jour J | 5 événements tests | agent-heures, distance, frais, portes, incidents, heure d'ouverture | Grille terrain viable |
| 3 | Physique catalogue | 3 imprimeurs × 3 épreuves/modèles | marge physique, défauts, délais, réimpressions, QR lisible | SKU 5 USD autorisé/refusé |
| 4 | Paiement réel | Sous plafond PSP et autorisation | taux de confirmation, reversements, erreurs, chargebacks, délais | PSP qualifié |
| 5 | Billetterie payante | 1–3 événements fermés contrôlés | oversell, refund, rôle encaisseur, admissions, fraude | Ticketing public limité |

Les tailles sont **des objectifs d'échantillon**, non preuves de significativité statistique. Ne pas déclarer PMF sur 10 événements ou prendre un pilote gratuit pour un signal de volonté de payer.

## 2. Entonnoir d'activation (événements de télémétrie proposés)

`landing_view` -> `signup_started` -> `account_verified` -> `organization_created` -> `event_draft_created` -> `quote_issued` -> `checkout_started` -> `payment_confirmed` -> `first_invitation_issued` -> `first_access_admitted` -> `event_closed`.

Chaque événement analytique retient eventId pseudonymisé ou agrégé, étape, horodatage et SKU, sans QR/bruts ni PII invités. Donner consentement/avis analytique là où requis.

**Taux activation J7** = organisations vérifiées ayant publié un événement et émis au moins un document valide dans les 7 jours / organisations vérifiées créées pendant cohorte, en précisant si elles ont un achat requis.

**Taux paiement confirmé** = commandes créées et soldées dans période d'observation / commandes ayant initié un checkout réel, par canal/PSP ; exclure transactions de test et délais non arrivés à échéance.

**% événements autonomes** = événements self-service terminés sans intervention d'un agent HappiGuest / événements self-service terminés ; séparer ticket support obligatoire et assistance facultative.

**Taux de défaut scan** = décisions erronées confirmées sur audit / décisions vérifiables ; mesurer faux refus et admissions indûment validées séparément, pas somme opaque.

**Marge contribution %** = somme des contributions commandes / somme revenus nets hors taxes pour les mêmes commandes, après frais directement imputables ; ne pas confondre GMV billetterie avec revenus propres de plateforme.

**Rétention organisateur** = organisations de cohorte ayant créé/acheté un second événement sous 90/180 jours / organisations éligibles ayant terminé un premier événement ; attention saisonnalité mariages/anniversaires.

## 3. Instrumentation expérience et incidents

- Chaque étape client a durée p50/p95, taux d'échec, code erreur et taux de relance.
- Chaque scan mesure verdict, motif, porte, latence API p50/p95/p99, retries et connexions.
- Alertes critiques : webhook paiement non rapproché, 0 sauvegardes vérifiées, doublon admission, consumptions incohérentes, émissions après remboursement, PII en logs.
- Enquête organisateur 24–72h après événement : réussite du parcours, précision des invitations, fiabilité entrée et qualité support ; sollicitation opt-in.
- Enquête participant : réception et usage de son invitation/billet, difficultés et accessibilité ; ne jamais demander de QR ou données médicales.

## 4. Budget de pilote : aucune fausse précision

Avant chaque pilote, produire feuille de coûts remplie à partir de devis réels : infrastructure, PSP, transfert messages, personnel, impression, stockage, matériel, transport, sous-traitance, remboursement et support. Définir budget plafond par vague et responsable qui autorise les achats.

**Aucun coût n'est estimé comme réel dans ce dossier.** La décision de lancement se fait sur contribution observée et risque accepté, pas uniquement chiffre d'affaires brut.

## 5. Choix GO/NO-GO

- **NO-GO technique** : violation tenant, check-in race non résolue, admission offline fausse, SQL migration non garantie, secret exposé.
- **NO-GO paiement** : PSP non contractualisé, signature webhook non vérifiée, absence de réconciliation ou statut paiement incertain.
- **NO-GO légal** : identité commerçant/encaisseur incertaine, documents légaux non validés, facturation réglementaire concernée non traitée.
- **NO-GO terrain** : pas de backup restauré indépendant, pas de connexion secours validée pour événement promis, ressources agents non réservées.
- **NO-GO économique** : catégorie vendue à contribution négative au scénario de coûts prudent.
- **GO limité** : invariants tous testés, contrat PSP actif, coûts contrôlés, support/plan incident en place, fonctionnalités cantonnées aux contextes pilotés.

## 6. Décision de mise à l'échelle

Élargir progressivement ville/type/volume seulement après revue des résultats pilotes, réclamations, incidents de passage et coûts unitaires. Les métriques exigent cohorte/date de calcul et exclusion des démonstrations internes.

## Pilotes additionnels — 7 novembre 2026

Qualifier aussi : mariage multi-cérémonies avec deux lieux, invitation famille avec RSVP et admissions partielles ; conférence multi-sessions ; événement hybride billet payant/invitation gratuite ; agence dont le mandat est retiré ; rendu PDF/PNG/JPEG/WebP en 9:16, 4:5 et carré puis partage via applications réelles sur des appareils représentatifs. Mesurer erreurs de rendu, capacité admise, temps de téléchargement, QR illisible après compression, confusion entre émission et livraison, coût d'export/stockage et incidents d'accès. Aucun taux de succès ni rentabilité n'est réputé mesuré au 7 novembre. Voir [26](26-RENDU-PDF-IMAGE-PARTAGE.md), [29](29-GATES-ROADMAP-ET-DECISIONS.md).

## Règles complémentaires prioritaires — 7 novembre 2026

**Pilotes NS/CAT obligatoires** : tests sur vrais appareils (Android, navigateur mobile/desktop) de génération et sauvegarde locale PDF/PNG/JPEG/WebP ; sélecteur de dossier et partage natif ; zéro fichier final dans API, logs, proxy, files workers, stockage objet, CDN ou backup ; perte du fichier et re-rendu local depuis payload autorisé. Revue de **30 masters Figma et 77 frames** avec tests CAT-01..07. Aucune métrique de succès n'est présumée constatée.


## Exigence prioritaire de QR unifié à double usage — 7 novembre 2026

Pilotes UQR obligatoires sur deux smartphones et appareils réels : **un même QR** doit ouvrir le RSVP avec caméra standard, puis permettre le contrôle avec app HappiGuest sans ouvrir la page publique. Vérifier RSVP après délai, confirmation partielle, sessions, QR révoqué, scan concurrent, lecteurs tiers, PDF/image après partage/compression, origine HTTPS, liens non tracés et héritage V1. Capturer UQR-01..16 en preuves de test ; aucune métrique réelle supposée. [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).
