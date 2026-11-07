# 29 — Complément exécutable : roadmap, validations et gouvernance des optimisations

**Édition : 7 novembre 2026.** Ce complément ne déclare aucune réalisation de code. Références : 25 taxonomie, 26 media, 27 domaines/API/DB et 28 UX. Les gates de 04/05/19/24 restent obligatoires.

## Décisions produit retenues pour le cadrage

- OPT-01 : EventKind, AdmissionMode, DocumentKind sont trois concepts distincts. Un template ne crée jamais un droit.
- OPT-02 : groupe/famille : capacité, RSVP partiel et consommations d'accès atomiques.
- OPT-03 : cérémonie/session et lieu sont des entités réutilisables, validées pour compatibilité V1.
- OPT-04 : une émission logique peut donner plusieurs **rendus créés et enregistrés localement** PDF/PNG/JPEG/WebP ; aucun fichier généré ou conservé sur serveur ; aucun droit/achat additionnel par format.
- OPT-05 : profils 9:16, 4:5, 1:1 prévus avec reflow, qualité QR contrôlée et fallback de partage.
- OPT-06 : accès d'agence délégué et accepté par propriétaire avec expiration et révocation, jamais accès global.
- OPT-07 : invitation, billet, accréditation, pass et annonce suivent des origines et cycles de vie distincts ; service de rendu partagé, contrôle d'accès central.
- OPT-08 : programme et liens d'itinéraire par lieu sans credential dans les liens.
- OPT-09 : brouillon + aperçu avant achat, paiement vérifié avant émission payante, partage non confondu avec envoi effectif.
- OPT-10 : sécurité/online-first et architecture propriétaire conservées, sans prétention d'offline anti-duplicata.
- OPT-11 : interdiction absolue de fichier d'invitation/ticket/badge généré côté serveur ; **client-only local render & save**, voir [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md).
- OPT-12 : catalogue de **30 masters Figma** / 11 catégories / 77 frames numériques et impression, voir [31](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md).

## Ordre des lots et placement

| Lot | Livrable supplémentaire | Gate |
|---|---|---|
| P0-DOC | Revoir 25..29, confirmer les champs/états, identifier les conflits avec 00..24 et archiver les décisions | Revue documentaire PR ; pas de CI code présumée |
| P1 | Aucun changement de scope : isolation, publication, tables, RSVP, exploitation et tests ; préparer invariants de groupe/session sans migrations spéculatives | G1 inchangé |
| P2 | Profil événement, sessions/lieux, délégation agence limitée, brouillons/quotas/offres et paiements vérifiés ; schéma évolutif | G2 + DOM-01/02/03 |
| P3-A | Modèles livrés par designer depuis Figma ; moteur **local Web/Android** PDF/images, aperçu inactif ; reflow par ratio et aucune sortie binaire serveur | G3 + MEDIA-01/02/04/06 + NS-01/06 + CAT-01/03 |
| P3-B/C/D/E | QR cryptographique, groupes, émissions, RSVP, partage/retours, impression et BAT | G3 + TAX-01/04/08, MEDIA-03/05/07/09 |
| P4 | Politiques sessions/zones/portes, scan groupé, concurrence, continuité online-first | G4 + TAX-02/05/09 |
| P5 | Ticketing, accréditations, passes et hybride, planification/logistique, approbations, rapports ; réutiliser rendu P3 | G5 + TAX-03/06, MEDIA-10 |
| P6 | Tests événements, canaux de partage, QR, impression, **zéro artefact serveur**, validation catalogue Figma, fiscalité/PSP et opérations | G6 + NS-01..10 + CAT-01..07 + régressions |

Un petit projet pilote d'invitation privée peut être ouvert en GO limité seulement après gates applicables, PSP/contrats et vraie preuve de contribution. Le registre 24 garde le statut NO-GO jusqu'à nouvelle preuve signée ; ne pas annoncer « prêt à vendre » à partir de la présence de ces textes.

## Plan de validation ciblé

1. **Statique** : même documentKind, session, venue et droit à travers UI/API/renderer ; interdiction de générer QR pour ANNOUNCEMENT.
2. **Transactionnelle** : ADM-01/02 et TAX-04 avec 2, 10 et 50 scanners ; tests de groupe partiellement consommé.
3. **Rendu local seulement** : MEDIA-01..12, **NS-01..10**, CAT-01..07, tests appareils Web/Android, compression, PDF/QR, cadres Figma, aucun artefact serveur.
4. **Permissions** : TEN-01..06 + DOM-01..10 sur rendus, agence, sessions, billetterie et partage.
5. **Paiements** : PAY-01..06 sur tickets + autres commandes ; impossible d'émettre un ticket payé non rapproché.
6. **UX** : UX-C01..10, longueurs et écrans 320/360 px, zoom 200%, clavier et lecteur d'écran.
7. **Exploitation** : backup hors site/restauration réelle, réseau secondaire, tests dégradés, temps de réponse du rendu sous charge ; budget de stockage et purge.
8. **Légal** : licence d'exploitation, identité exploitant, contrat imprimeur, CGV/DPA, conformité financière, droits photos/polices et protection des invités.

Des tests sur papier ne valent pas tests exécutés. Pour les PR de code, joindre SHA, commandes, rapports, bench et captures. La CI peut rester bloquée par quotas : jamais convertir une dispense documentaire en gate technique.

## Exclusions volontaires du premier lancement

Pas de marketplace nationale, pas de gestion de plan de salle 3D, pas de génération de vidéo/GIF, pas d'IA obligatoire de design, pas d'admission globale offline sans arbitre, pas d'envoi WhatsApp/SMS illimité, pas de wallet/escrow de fonds des organisateurs, pas de reconnaissance biométrique, pas de fiscalité universelle.

## Principes d'arbitrage et conflits

- 00 est la baseline observée et reste historique ; 25..29 sont des **cibles**, non des observations d'implémentation.
- 01 est le PRD général ; les définitions propres à documentKind, EventSession et accès de groupe sont normées par 25.
- 02/12 gouvernent migration et invariants conservés ; 27 ajoute des propositions sans autoriser de migration irréversible.
- 09 gouverne carte UX des surfaces ; 28 précise les scénarios et composants par métier.
- 14/23 gouvernent tokens et accessibilité ; 15/26 gouvernent le design et les rendus, avec 26 prioritaire sur les variantes PDF/image.
- 03/10 gouvernent les offres à prix provisoires ; 26 interdit de re-facturer implicitement un document pour chaque format.
- 04/05/19/24 gouvernent la qualification technique et commerciale ; les tests nouveaux ne diminuent aucun gate.
- Toute contradiction entre norme nouvelle et code V1 existant doit être résolue dans une ADR + plan migration + tests avant développement. Pas de modifications de production dans le présent cadrage.

## Restant à arbitrer avant implémentation respective

- Politique exacte des groupes/capacités par SKU et type d'événement ; réutilisation de credential partagé ou titres individuels.
- Politique des sessions : QR unitaire multi-sessions ou credentials scindés par session selon risque et contrat.
- Définition des révisions post-émission et notifications de changement ; seuil de reissue.
- Formats de rendu et qualité/budget après essais appareils et applications de partage à Lubumbashi.
- Choix d'un **moteur de rendu local Web/Android** et du mode de livraison de **ressources statiques non personnelles des gabarits Figma** après études des licences, compatibilité, mémoire des appareils et sécurité. **Stockage serveur des fichiers finaux interdit.**
- Offres et coûts des agences/événements accompagnés, PSP contractuel, tarifs et droits d'auteur.
- Conformité contractuelle, fiscalité RDC et durées de conservation à valider localement.

## Instruction de passation

Avant P1-01, Codex lit AGENTS.md, 00..24, ce complément et 25..28 ainsi que 30/31/32 ; il ne code **que P1-01** sur branche dédiée et en PR propre. P2-P5 sont divisés en lots verticaux, chaque nouveau concept obtient ADR/contrat/tests avant migration. Ne jamais avancer automatiquement après un gate non prouvé.

## Règles complémentaires prioritaires — 7 novembre 2026

**Normes prioritaires ajoutées par décision utilisateur** : [30 — aucun fichier final généré/conservé côté serveur](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md) et [31 — inventaire des 30 masters Figma](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md). En cas de conflit avec le texte des spécifications historiques, 30/31 prévalent pour la génération et le catalogue. Les preuves NS/CAT sont obligatoires avant GO P3 et P6 ; la première PR de code demeure P1-01.


## Exigence prioritaire de QR unifié à double usage — 7 novembre 2026

**OPT-13 — exigence ferme QR unifié :** une URL HTTPS opaque dans **un seul QR** permet RSVP au lecteur ordinaire et contrôle via l'app HappiGuest authentifiée ; émission unique, pas de rotation pour une réponse RSVP, même contenu PDF/image/print. Pages publiques et admissions restent deux autorisations distinctes ; protections contre copies/logs et compatibilité V1. **UQR-01..16 bloquants P3/P4/P6 et GO commercial**. [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).
