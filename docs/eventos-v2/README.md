# HappiGuest EventOS V2 — Dossier directeur

**Version documentaire :** 0.5.0 — 7 novembre 2026 (baseline de code : 21 octobre)  
**Statut :** Phase 0, dossier de conception autorisé pour préparation du développement ; aucune implémentation V2 livrée  
**Périmètre :** HappiGuest, invitations privées, contrôle d'accès, billetterie et gestion événementielle  
**Référence de code analysée :** main @ 78e75f7de3d87478bc8bd74b53bf86a181fd163a (6 octobre 2026)

## Décision directrice

Faire évoluer le socle propriétaire existant vers un système événementiel modulaire et multi-organisations, plutôt que repartir de zéro. Préserver les garanties de contrôle d'accès, l'application Android native et la conformité aux contrats API existants. Ajouter une expérience réellement autonome : création de compte, organisation, événement, devis calculé, achat, paiement vérifié, émission d'invitations ou billets, exploitation et reporting.

**Les documents du dossier sont prescriptifs pour le travail à venir uniquement après revue/acceptation de cette PR.** Une proposition commerciale ou un seuil marqué « à valider » ne constitue ni un prix contractuel, ni un fait opérationnel vérifié.

## Lecture conseillée

1. [00 — Baseline et risques](00-BASELINE-RISQUES.md) : constat de code et limitations de preuve.
2. [01 — Produit et parcours](01-PRODUCT-PRD.md) : exigences fonctionnelles, acteurs, règles.
3. [02 — Architecture et données](02-ARCHITECTURE-ADR.md) : frontières des modules, choix techniques, migration.
4. [03 — Modèle commercial](03-COMMERCE-UNIT-ECONOMICS.md) : prix actuels, garde-fous, formules de marge, billetterie.
5. [04 — Feuille de route et critères](04-ROADMAP-ACCEPTATION.md) : tickets de travail, dépendances, Definition of Done.
6. [05 — Sécurité et exploitation](05-QUALITE-SECURITE-OPERATIONS.md) : matrice de tests, sécurité, production.
7. [06 — Décisions et validations externes](06-DECISIONS-VALIDATIONS.md) : choix actés, hypothèses et ressources manquantes.
8. [07 — Passation à Codex](07-CODEX-HANDOFF.md) : protocole d'exécution, garde-fous et anomalie CI.
9. [08 — Backlog P1 détaillé](08-BACKLOG-P1.md) : tâches opérationnelles, cibles et preuves de sortie.
10. [09 — Parcours UX et écrans](09-UX-FLOWS.md) : flux mobile/Web, inventaire et états de qualité obligatoires.
11. [10 — Offres et conditions](10-OFFRES-CONDITIONS-NORMATIVES.md) : SKU, unités, support et rentabilité.
12. [11 — Contrats API proposés](11-API-CONTRACTS-BLUEPRINT.md) : endpoints, quotas et paiements.
13. [12 — Stratégie SQL](12-DATABASE-MIGRATION-STRATEGY.md) : migrations et héritage.
14. [13 — Conformité RDC](13-LEGAL-PAYMENTS-READINESS.md) : fiscalité, PSP, données.
15. [14 — Design system](14-DESIGN-SYSTEM-UX-QUALITY.md) : identité existante et qualité.
16. [15 — Catalogue invitations](15-INVITATION-TEMPLATE-CATALOGUE.md) : 12 modèles et impression.
17. [16 — Livraisons P2 à P6](16-PHASE-EXECUTION-BRIEFS.md) : plan d'implémentation Codex.
18. [17 — Pilotes et métriques](17-PILOT-LAUNCH-METRICS.md) : rentabilité et GO/NO-GO.
19. [18 — Opérations](18-OPERATIONS-PLAYBOOK.md) : procédures terrain.
20. [19 — Traçabilité](19-TRACEABILITY-GATES.md) : matrice tests-gates.
21. [20 — Démarrage Codex P1-01](20-CODEX-START-P1-01.md) : instruction autonome pour premier lot.
22. [21 — Projet de CGV et conditions](21-PROJET-CGV-ET-CONDITIONS.md) : brouillon juridique NON PUBLIABLE.
23. [22 — Confidentialité et DPA](22-CONFIDENTIALITE-ET-DPA-BROUILLON.md) : brouillon juridique NON PUBLIABLE.
24. [23 — Design system complémentaire](23-DESIGN-SYSTEM-NORMATIF.md) : composants, tokens et règles UX.
25. [24 — GO/NO-GO commercial](24-GO-NOGO-COMMERCIAL.md) : conditions de mise en vente par offre.

Les instructions permanentes pour les agents de développement sont dans [AGENTS.md](../../AGENTS.md) à la racine.

## Portée des sept phases

- **P0** : audit final, spécifications, décisions, acceptation du programme (ce dossier).
- **P1** : correction du socle (tenants, tables, états, permissions, sûreté d'exploitation).
- **P2** : identité self-service, commande, tarification, paiements, droits d'usage.
- **P3** : invitations numériques/physiques, génération QR, catalogue, RSVP et diffusion.
- **P4** : contrôle d'accès unifié, Android/opérateur, multi-zones, haute fiabilité.
- **P5** : billetterie, suivi opérationnel, tâches, prestataires et devis complexes.
- **P6** : qualification de bout en bout, pilotes, observabilité, lancement progressif.

Les P1 à P6 sont **futures**, pas déclarées terminées. Elles nécessitent des PR de code séparées, compatibles et testées. Chaque livraison doit rester réversible lorsque possible. Aucun déploiement production automatique ne résulte de l'acceptation de ce dossier.

## Gouvernance de réalisation

- Branche de référence : main (aucun commit direct de développement V2 sans revue).
- Une PR par tranche verticale et de taille vérifiable ; migrations SQL et contrats API revus avant interface.
- IDs d'exigences : PRD-*, ARCH-*, COM-*, SEC-* ; IDs de livraison : P1-*, P2-*, etc.
- Toute modification des exigences de sécurité, de l'architecture ou des tarifs passe par une ADR ou un change log daté.
- Le backend demeure source d'autorité ; aucune permission, capacité, dépense ou admission n'est décidée exclusivement côté client.
- Les opérations hors ligne ne doivent jamais promettre la prévention des doubles entrées sans arbitre de coordination.

## Points de livraison

- GitHub Issues est désactivé ; 08-BACKLOG-P1.md contient les lots exécutables.
- Le propriétaire indique un problème de quotas GitHub Actions, qu'il réglera. Cause non vérifiée par logs ; aucune CI de code n'est présumée verte.
- Les documents n'impliquent ni paiement actif, ni conformité déjà approuvée, ni déploiement en production.

## Critère de clôture P0

Dossier cohérent et traçable ; risques P1 priorisés ; dépendances, tests et séquencement écrits ; hypothèses financières explicitement non confirmées ; impacts juridiques et paiement listés. La revue de la PR de planification fait office de porte de décision avant P1.

## Propriété intellectuelle

Respecter le fichier LICENSE et les documents légaux du dépôt existant. La planification ne cède aucun droit du titulaire du code ; toute exploitation par MonarQue Group S.A.S. via son pôle LTEX doit respecter la licence d'exploitation distincte prévue par le dépôt.

## Prototype UX de référence

- [Concept interactif autonome : organisateur V2](./prototypes/organizer-v2-concept.html) — HTML/CSS/JS autonome, sans API, données réelles, QR ou paiement. La maquette illustre accueil, création de brouillon, tarifs et preview d'invitation. **Ne pas déployer comme produit.** Ouvrir localement dans un navigateur depuis le fichier exporté pour le prévisualiser.

## Actualisation du cadrage au 7 novembre 2026

L'extension ajoute, **sans réécrire le code ni valider le lancement commercial**, un support de divers événements et de pièces distinctes, avec exports PDF numériques et d'impression, PNG, JPEG et WebP pour le partage. Le périmètre des QR historiques, l'architecture Ktor/PostgreSQL/Android/Next.js, l'isolation tenant, le online-first et la priorité P1 restent inchangés.

**Documents complémentaires à consulter :**
26. [25 — Taxonomie événements, sessions, invitations, billets, accréditations et droits](25-TAXONOMIE-EVENEMENTS-DROITS.md)
27. [26 — Rendus PDF, images et partage](26-RENDU-PDF-IMAGE-PARTAGE.md)
28. [27 — Contrats domaines/API/DB et compatibilité](27-CONTRATS-DONNEES-POLITIQUES.md)
29. [28 — Parcours UX par type d'événement](28-PARCOURS-METIER-COMPLETS.md)
30. [29 — Phasage, décisions, tests et gates](29-GATES-ROADMAP-ET-DECISIONS.md)

**Précédence :** 25 gouverne la taxonomie et les droits ; 26 les rendus/partages ; 27 les contrats candidats ; 28 les scénarios UX ; 29 les critères additionnels. 04/05/19/24 gardent leur autorité sur sécurité et commercialisation. Aucun prix, test, rendu final ou déploiement n'est validé par ces textes.

## Décision ferme : aucun fichier généré sur le serveur

Les PDF/images d'invitation, billet, accréditation, pass et annonce ne sont **jamais** produits, mis en cache, archivés ni sauvegardés côté serveur en production. Le backend conserve **seulement des données métier structurées et droits/credentials protégés** ; les fichiers sont générés, enregistrés et partagés **uniquement depuis l'appareil client**. Voir [30 — Rendu local, zéro fichier serveur](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md). Les modèles de départ **proviennent exclusivement de Figma** et suivent [31 — Catalogue initial de 30 modèles / 11 catégories et dimensions](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md). Les 12 noms historiques de 15 ne sont plus le catalogue à produire. Priorité normative 30 et 31 sur toute instruction contradictoire dans 00..29. Ce changement documentaire n'implémente pas un générateur et ne valide aucune mise en production.


## QR unifié RSVP / accès — norme prioritaire du 7 novembre 2026

**Norme UQR ajoutée le 7 novembre 2026 :** [32 — QR unifié à double usage RSVP et admission](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md). Pour toute invitation avec droit d'accès/RSVP, **un seul QR URL HTTPS opaque** ouvre le RSVP sur un lecteur ordinaire et le contrôle d'accès transactionnel sur le scanner HappiGuest authentifié ; pas de QR séparé et aucune admission par la page publique. Valeur strictement identique sur toutes variantes PDF/images imprimées et générées localement ; héritage V1 conservé, tokens protégés et aucun fichier final serveur. Tests bloquants **UQR-01..16** avant offre commerciale.


## Index Figma EventOS pour l'implémentation — 8 novembre 2026

**Fichier maître :** https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt

Le projet Figma contient 30 pages, dont les parcours métier, les états d'erreur/reprise, les dialogues CRUD, les formats de documents et les cas particuliers Android/QR. Les documents suivants constituent la **passation de conception** :

| Document | Contenu |
|---|---|
| [33](33-FIGMA-ECRANS-CODEX.md) | 343 maquettes métier des pages 01–19 et IDs d'origine |
| [34](34-FIGMA-ETATS-CRUD-ET-PROTO.md) | 212 états UX et 160 dialogues CRUD |
| [35](35-FIGMA-TEMPLATES-MANIFEST.md) | 30 masters et 77 cadres documentaires |
| [36](36-FIGMA-RECONCILIATION-API-QR-MEDIA.md) | 76 variantes complémentaires : largeur 320/360, API actuelle, terrain Android et QR V2 |
| [37](37-CODEX-CONTRATS-UX-ET-RECETTE.md) | Parcours, contrats conceptuels, règles d'autorité, cas limites et tests de réception |
| [38](38-AUDIT-COUVERTURE-FIGMA.md) | Audit de couverture des 791 frames et limites des validations statiques |
| [39](39-FIGMA-ICONES-SCANNER-ANDROID.md) | 66 icônes vectorielles et 29 écrans Android natifs ; interactions et règles d'implémentation |

**Niveau de maturité : conception seulement.** Les écrans ne sont pas des fonctions implémentées. Un QR de maquette n'est pas un token réel, les boutons Figma ne produisent aucune admission ni paiement, et les formats Figma ne sont pas un moteur de rendu local. L'OpenAPI/code existant et les normes 30/32 doivent être vérifiés. **Ne pas interpréter cette livraison comme levée des gates P1 ou feu vert commercial.**
