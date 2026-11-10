# 04 — Roadmap exécutable et portes de validation

## Règles de travail

Une phase devient « terminée » uniquement si ses critères objectifs sont prouvés par tests, revue et notes de version. La présence d'écrans ou de classes ne suffit pas. Chacune doit être découplée en PR raisonnables. Les estimations S/M/L sont des **tailles relatives**, pas des engagements calendaires ni des coûts.

## Dépendances prioritaires

P0 -> P1 -> P2 -> P3 -> P4 -> P5 -> P6. Des tranches de P4 peuvent avancer après P1 ; les billets P5 reposent obligatoirement sur les entitlements, paiements et décisions d'accès P2/P4. Les correctifs P1 sécuritaires ne dépendent pas d'une interface V2.

## P0 — Dossier directeur [documentation]

| ID | Travail | Preuve de sortie |
|---|---|---|
| P0-01 | État de référence du dépôt et risques | 00-BASELINE-RISQUES.md sourcé et daté |
| P0-02 | Vision et parcours normatifs | PRD avec identifiants traçables |
| P0-03 | Décisions d'architecture et migration | ADR et modèle conceptuel |
| P0-04 | Modèle économique et garde-fous | Prix existants, marges calculables, inconnues explicites |
| P0-05 | Plan de livraison, qualité, sécurité | Roadmap, scénarios de tests, gates et playbook |
| P0-06 | Revue du dossier | PR documentée approuvée, modifications à intégrer si besoin |

**DoD P0 :** tous les fichiers présents et cohérents ; pas de code modifié ; conflits de périmètre signalés ; approbation pour débuter P1.

## P1 — Stabiliser les fondations [priorité absolue]

| ID | Taille | Livraison vérifiable |
|---|---|---|
| P1-01 | M | Tests et correction isolation multi-tenant + permissions de lecture/mutation, suppression chemins de privilège global non justifiés |
| P1-02 | M | Event publish explicite et autorisé, états/transitions documentés ; retirer contournement archive/restore des tests |
| P1-03 | M | Migration forward-only des tables, unicité par événement, intégrité table/invitation, traitement legacy |
| P1-04 | M | Intégrité des capacités/quotas et validation table/zone en transaction ; idempotence opérationnelle préservée |
| P1-05 | M | Vérification restauration off-site, lien de secours, surveillance et drill rollback réel avec preuves, sinon commercial NO-GO |
| P1-06 | S | Contrat RSVP -> contrôle d'accès défini et tests du refus explicite |
| P1-07 | S | Validation sécurité BOLA, logs PII, privilèges support et régressions OpenAPI/SDK |

**Gate G1 :** deux organisations avec événements/« Table 1 » identiques fonctionnent ; aucune fuite croisée ; aucune mutation non autorisée ; publish/rollback d'état cohérents ; backup restauré prouvé avant expansion commerciale.

## P2 — Onboarding et Commerce [première autonomie]

| ID | Taille | Livraison vérifiable |
|---|---|---|
| P2-01 | L | Signup, vérification de contact, reset mot de passe, anti-abus, ownership organisation transactionnel |
| P2-02 | M | Wizard événement brouillon, droits owner, configuration date/zone/type |
| P2-03 | L | Catalogue versionné, devis, remises, unités, panier, limites et prix snapshots |
| P2-04 | L | Commandes, paiement provider abstraction, webhooks vérifiés, rapprochement et remboursement de base |
| P2-05 | M | Quotas/entitlements commerciaux idempotents, états et journal |
| P2-06 | M | Portail facturation/commandes, messages de statut, conformité contractuelle minimale revue |
| P2-07 | S | Feature flags, activation progressive par organisation et télémétrie funnel |

**Gate G2 :** nouveau client sans ADMIN plateforme crée organisation/événement, connaît prix final, paie via méthode réellement validée, reçoit son droit et peut consulter son état ; retries ne provoquent ni double débit logique ni double quota. Si PSP pas activé : on ne déclare pas le checkout public terminé.

## P3 — Invitations production-ready

| ID | Taille | Livraison vérifiable |
|---|---|---|
| P3-01 | M | Émission idempotente du QR V2 unique contenant l'URL HTTPS canonique tokenisée, révocation/rotation explicites, protection contre les fuites et compatibilité QR/lien V1 ; critères UQR-01..16 |
| P3-02 | L | Catalogue modèles numériques, aperçu/export stable, rendu responsive, personnalisation sûre |
| P3-03 | M | Émission, import CSV, déduplication, quotas et droits de groupe |
| P3-04 | M | RSVP, réponse invite, capacité, communications et consentements |
| P3-05 | M | Catalogue physique, bon à tirer, commande production et tracking |
| P3-06 | S | Analytics invitations par événement, consommation quota et notifications |

**Gate G3 :** événements privés autonomes de bout en bout et aucune invitation émise hors droits payés ; rendu sans collision de texte, fonctionnement sur écrans mobiles, export et QR correctement scannables.

## P4 — Moteur de contrôle d'accès universel

| ID | Taille | Livraison vérifiable |
|---|---|---|
| P4-01 | L | Domaine AccessEntitlement/Credential, contrôle partagé invitations et futurs tickets |
| P4-02 | M | Zones, portes, sessions, heures, rôles terrain, capacités |
| P4-03 | L | Adapter backend + SDK + Android Compose + opérateur Web sans régression check-in |
| P4-04 | M | Admission/refus/entrée-sortie, preuve d'idempotence et concurrence multi-portes |
| P4-05 | M | Procédure dégradée, multi-connexions, observabilité temps réel et tests charges |

**Gate G4 :** 2 portes/agents concurrents ne consomment jamais le même usage interdit ; accès isolé par zone/événement ; conditions réseau simulées ; aucune fausse admission validée offline.

## P5 — Billetterie et opérations élargies

| ID | Taille | Livraison vérifiable |
|---|---|---|
| P5-01 | L | Types de billets, catégories, vente, capacités, pauses, tickets gratuits |
| P5-02 | M | Émission/revente ou transfert contrôlé, annulation, remboursements, fraude et statuts paiement |
| P5-03 | M | Checkout participant mobile, justificatif, accès non transférable selon policy |
| P5-04 | M | Planning événement, tâches, prestataires, jalons, documents, équipes et notifications |
| P5-05 | M | Réservation agents/matériel/impression, gestion capacité de prestations et devis |
| P5-06 | M | Tableau de bord financier et opérationnel, exports, conformité opérationnelle |

**Gate G5 :** achat réel d'un billet, émission après fonds confirmés, contrôle au portique, révocation effective après remboursement, prise en compte du risque PSP et des prestations réservées.

## P6 — Préparation commerciale et montée en charge

| ID | Taille | Livraison vérifiable |
|---|---|---|
| P6-01 | L | Tests E2E complets parcours client, sécurité, charge, PWA/Android |
| P6-02 | M | Audit des interfaces, a11y, localisation, compatibilité réseau dégradé |
| P6-03 | M | Pilotes événements réels avec mesure des coûts, incidents et marges |
| P6-04 | M | Runbooks d'exploitation, monitoring SLO, backups off-site/restauration, réponse incident |
| P6-05 | S | Validation CGV, protection des données, contrats prestataires, licence d'exploitation |
| P6-06 | M | Lancement limité par zone, type d'événement, moyen de paiement et feature flags |

**Gate G6 :** zéro problème bloquant confirmé ; coûts/commissions constatés ; disponibilité terrain vérifiée ; go/no-go explicitement signé par propriétaire produit et responsables opérations.

## Premier lot technique à ouvrir après acceptation P0

1. Tests BOLA multi-tenant et inventaire SQL (P1-01, P1-03) avant migration.
2. ADR état événement et API publish (P1-02).
3. Migration event_tables + validation références croisées (P1-03/P1-04).
4. Vérifications sécurité/CI et exploitation (P1-05 à 07).

**Règle anti-dérive :** aucune PR P1 n'ajoute simultanément billing, ticketing, refonte graphique complète ou changement de framework. Les travaux futurs se connectent par contrats.

## Definition of Done commune

- PR petite, traçable à un ID, revue et description des impacts rétrocompatibilité/migration.
- Tests backend et contractuels + client concerné, résultats joints à la PR.
- Tests négatifs : absence de privilège, mauvaise organisation, double clic, double webhook, course concurrente, réseau absent.
- Migration additive testée sur clone si schéma affecté ; plan d'observabilité et retour arrière.
- Mise à jour README/contrat OpenAPI/SDK/feature flags lorsque nécessaire.
- Aucun secret ni donnée personnelle introduits dans le dépôt, journaux ou captures.
- Mesure du succès/failure et capture des erreurs.
- Pas de nouvelle déclaration de complétude sans preuves d'intégration.

## Extension de la roadmap sans changement des gates — 7 novembre 2026

- **P1** inchangée : P1-01 isolation avant tout ajout produit.
- **P2** : eventKind/admissionMode, sessions/lieux, groupes, délégations agence sous contrôle tenant et devis/paiements.
- **P3** : parcours invitation complet avec preview inactif, QR serveur, PDF/image multi-profil, RSVP, groupes/admissions partielles et partage manuel, impression selon BAT.
- **P4** : règles par session/zone/porte, contrôle groupe et multi-scanners sans double usage.
- **P5** : billet payé/gratuit, accréditation, pass et événement hybride, réutilisant le renderer P3 mais pas les cycles commerciaux d'invitation.
- **P6** : tests de compression images, impression, QR, permissions agence, coûts, juridiction, continuité et plusieurs catégories événements.

Tests additionnels TAX/MEDIA/DOM/UX-C de [29](29-GATES-ROADMAP-ET-DECISIONS.md). Un livrable graphique n'est pas une fonctionnalité validée : conserver preuves par PR et gates existants.

## Décision impérative : génération locale et catalogue Figma — 7 novembre 2026

**Amendement P3/P6** : tous les PDF/images sont **rendus et sauvegardés sur l'appareil client** à partir de modèles Figma livrés et du payload JSON métier autorisé, zéro fichier généré côté API, worker, bucket, cache ou backup. P3 réceptionne le catalogue de [31](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md) (30 masters, 77 frames) et construit un rendu local ; P6 ajoute les validations **NS-01..10** et **CAT-01..07**. Voir [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md). P1 et tous les gates restent inchangés.


## QR unifié RSVP / accès — norme prioritaire du 7 novembre 2026

**Gate UQR transversal :** P2/P3 incluent émission du token/URL canonique, portail invité RSVP et rendus locaux d'un QR identique sur PDF/images ; **P4 doit adapter le scanner Android** pour URL → contrôle d'accès serveur sous authentification. Ne pas vendre les nouvelles invitations RSVP V2 avant l'intégration P3+P4 et réussite de **UQR-01..16** ; les QR legacy restent admis selon leurs règles. P6 inclut tests appareils/compression, sessions, RSVP partiel, révocation et protection des tokens. Norme [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).
