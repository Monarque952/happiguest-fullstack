# HappiGuest EventOS V2 — Dossier directeur

**Version documentaire :** 0.1.0 — 21 octobre 2026  
**Statut :** Phase 0, proposition structurée soumise à revue de la PR ; aucune implémentation V2 livrée  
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

## Critère de clôture P0

Dossier cohérent et traçable ; risques P1 priorisés ; dépendances, tests et séquencement écrits ; hypothèses financières explicitement non confirmées ; impacts juridiques et paiement listés. La revue de la PR de planification fait office de porte de décision avant P1.

## Propriété intellectuelle

Respecter le fichier LICENSE et les documents légaux du dépôt existant. La planification ne cède aucun droit du titulaire du code ; toute exploitation par MonarQue Group S.A.S. via son pôle LTEX doit respecter la licence d'exploitation distincte prévue par le dépôt.
