# 40 — Matrice de suivi EventOS V2

**Mise à jour :** 29 décembre 2026
**Référence technique :** `main` — `2300309` (post-merge P3-03 preview vérifié)
**Source de vérité :** cette matrice, la roadmap [04](04-ROADMAP-ACCEPTATION.md), les gates [29](29-GATES-ROADMAP-ET-DECISIONS.md) et les registres de preuves [37](37-P1-CLOSURE-STATUS.md) et [39](39-P2-NONFINANCIAL-QUALIFICATION.md).

## Règle de calcul

Le pourcentage est un indicateur de couverture technique du périmètre EventOS V2. Il ne signifie pas que le système est prêt à vendre ou à déployer.

Chaque phase possède un poids fixe dans le périmètre global :

| Phase | Poids global |
|---|---:|
| P0 — cadrage et gouvernance | 5 % |
| P1 — fondations et sécurité | 20 % |
| P2 — onboarding et commerce | 20 % |
| P3 — invitations production-ready | 20 % |
| P4 — contrôle d’accès universel | 15 % |
| P5 — billetterie et opérations élargies | 10 % |
| P6 — préparation commerciale et montée en charge | 10 % |
| **Total** | **100 %** |

Pour chaque lot, le statut produit une valeur de suivi :

| Statut | Valeur de progression |
|---|---:|
| `TODO` | 0 % |
| `IN_PROGRESS` | 50 % |
| `READY_FOR_REVIEW` | 90 % |
| `VALIDATED` | 100 % |
| `BLOCKED_EXTERNAL` | avancement technique constaté, gate non validé |

Formule : `progression globale = somme(poids de phase × progression de phase)`. Les valeurs sont arrondies à l'entier le plus proche. Un gate bloqué est affiché séparément et interdit le GO, même si le pourcentage augmente.

## Situation de référence

| Phase | Progression estimée | État | Éléments déterminants | Gate |
|---|---:|---|---|---|
| P0 | 100 % | `VALIDATED` | cadrage, architecture, sécurité, contrats et gouvernance documentés | accepté |
| P1 | 86 % | `BLOCKED_EXTERNAL` | six lots code validés ; P1-05 opérationnel non prouvé sur infrastructure réelle | G1 bloqué |
| P2 | 80 % | `IN_PROGRESS` | SMTP P2-01 prouvé en production ; recette FairScale, usages commerciaux, sauvegarde/restauration et conformité restent à prouver | G2 ouvert |
| P3 | 2 % | `IN_PROGRESS` | P3-01 fusionné (#122) : credential UQR versionné, chiffrement au repos, émission idempotente et rotation explicite ; invitations, import, groupes et rendu local non livrés | G1/G2 restent ouverts |
| P4 | 0 % | `TODO` | entitlement d'accès universel, zones, portes et multi-connexions non livrés | non ouvert |
| P5 | 0 % | `TODO` | ticketing et opérations élargies non livrés | non ouvert |
| P6 | 0 % | `TODO` | E2E final, charge, pilotes, conformité et lancement non livrés | non ouvert |
| **Total** | **38 %** | `NO-GO` commercial | couverture technique pondérée, non-readiness commerciale | — |

Le chiffre de référence actuel est donc **38 %**. Il sera recalculé à chaque clôture de lot selon cette matrice, et non à partir d'une impression ou d'un nombre de fichiers.

## Détail des lots déjà ouverts

### P1 — Fondations

| Lot | État | Preuve / prochaine condition |
|---|---|---|
| P1-01 | `VALIDATED` | isolation tenant/événement et tests négatifs fusionnés |
| P1-02 | `VALIDATED` | publication explicite, droits et transitions |
| P1-03 | `VALIDATED` | migration forward-only et intégrité des tables |
| P1-04 | `VALIDATED` | capacité, idempotence et concurrence |
| P1-05 | `BLOCKED_EXTERNAL` | sauvegarde indépendante restaurée, réseau secondaire et rollback réel à prouver |
| P1-06 | `VALIDATED` | contrat RSVP/admission |
| P1-07 | `VALIDATED` pour le code | CI, sécurité et contrats ; ne remplace pas P1-05 |

### P2 — Onboarding, commerce et planning

| Lot | État | Prochaine condition |
|---|---|---|
| P2-01 | `VALIDATED` pour la livraison SMTP | e-mail reçu en production ; reset complet et anti-énumération restent à qualifier séparément |
| P2-02 | `VALIDATED` pour le socle | compléter la recette des transitions et permissions |
| P2-03 | `VALIDATED` pour le code | catalogue publié, lecture normalisée, snapshot de prix et règle de réservation ; validation fiscale externe restante |
| P2-04 | `READY_FOR_REVIEW` côté code | recette FairScale, réconciliation et remboursement selon contrat officiel |
| P2-05 | `IN_PROGRESS` | valider réservations, consommations, compensations et annulations |
| P2-06 | `IN_PROGRESS` | finaliser vues de facturation, justificatifs et conformité contractuelle |
| P2-07 | `VALIDATED` pour le code | flags organisationnels, rollout déterministe, audit et tests d'autorisation ; activation production à gouverner |
| P2-08 | `VALIDATED` pour le code | recette organisation/session/délégation sur données isolées |

## Phases à construire après les gates

### P3 — Invitations production-ready

Backend d'abord : taxonomie des droits, credential unique, QR HTTPS opaque commun RSVP/admission, import CSV, déduplication, groupes, capacité, RSVP, consentements et notifications. Aucun PDF/image final ne sera généré ou conservé sur le serveur.

| Lot | État | Preuve / prochaine condition |
|---|---|---|
| P3-01 | `IN_PROGRESS` | PR #122 fusionnée au commit `2242fa0` ; migration V19 additive, chiffrement du bearer au repos, émission idempotente et rotation explicite ; tests UQR-01..16 et intégration scanner encore à réaliser |
| P3-02 | `BLOCKED_EXTERNAL` | les 30 masters Figma / 77 frames prescrits par [31] ne sont pas livrés dans le dépôt ; aucun template de substitution ne doit être inventé |
| P3-03 | `IN_PROGRESS` | prévisualisation CSV v1 fusionnée (#124) ; import transactionnel, déduplication base, quotas et groupes restent à livrer |
| P3-04 | `TODO` | RSVP, capacité, communications et consentements |
| P3-05 | `TODO` | catalogue physique et production |
| P3-06 | `TODO` | analytics et notifications |

**Condition d'ouverture :** G1 validé et contrat P2 stabilisé. P3-01 a été réalisé comme tranche technique explicitement autorisée malgré les gates externes ouverts.
**Condition de clôture :** UQR-01..16, tests de fuite de token, tests d'isolation et API/SDK documentés, avec intégration scanner P4 et preuves de rendu local sur les masters Figma livrés.

**Blocages actuels vérifiés :** G1/P1-05 reste sans preuve de restauration indépendante ; G2 reste ouvert côté FairScale/commerce ; P3-02 est bloqué faute de livraison Figma ; P3-05 est bloqué faute de catalogue physique, fournisseur, BAT et coûts/marges vérifiés. Aucune invitation V2 avec QR unifié ne doit être commercialisée sur la seule base de P3-01.

**Tranche backend livrée :** P3-03 fournit désormais `POST /api/v1/events/{eventId}/invitations/import/preview` avec CSV v1 strict, limites de taille/lignes, validation des champs et détection des doublons intra-fichier. Cette route ne crée aucune donnée, n'émet aucun credential et ne consomme aucun quota ; elle ne constitue pas encore l'import d'invitations.

### P4 — Contrôle d'accès universel

Backend d'abord : `AccessEntitlement`, `Credential`, zones, portes, sessions, rôles terrain, admission/refus, entrée/sortie, idempotence, concurrence et observabilité temps réel.

**Condition d'ouverture :** P3 backend validé.
**Condition de clôture :** tests multi-portes, capacité, reprise réseau et compatibilité V1.

### P5 — Billetterie et opérations

Backend d'abord : billets, catégories, transferts, annulations, remboursements, fraude, checkout participant, tâches, prestataires, ressources et rapports.

**Condition d'ouverture :** P4 validé et règles FairScale contractuellement confirmées.
**Condition de clôture :** cycles financiers et opérationnels vérifiés de bout en bout.

### P6 — Go-live contrôlé

E2E, charge, accessibilité, localisation, réseau dégradé, monitoring SLO, runbooks, backups/restauration, pilote réel, CGV, confidentialité, contrats et lancement progressif.

**Condition de clôture :** G6 validé. Aucun lancement global ne sera déduit du seul pourcentage.

## Discipline de suivi

1. Une PR par lot testable et réversible.
2. Toute PR met à jour l'état du lot concerné et ses preuves.
3. Aucun pourcentage n'est modifié sans test exécuté, SHA, résultat et limite documentés.
4. Une phase ne passe à `VALIDATED` que lorsque son gate est prouvé.
5. Les branches Android/Figma restent séparées du travail backend jusqu'à stabilisation des contrats.
6. Une branche fusionnée est supprimée automatiquement ; une branche de planification sans PR ouverte est conservée uniquement si elle porte une référence encore utile.

## Signal de démarrage

Le prochain lot de code ne démarre pas automatiquement après cette documentation. Le signal de démarrage sera donné lorsque :

- P1-05 sera validé par des preuves d'exploitation réelles ;
- les éléments P2 bloquants seront qualifiés, notamment FairScale ;
- `main` sera à jour et sa CI exacte au vert ;
- le lot suivant aura un contrat API/DB, une stratégie de compatibilité et des tests positifs/négatifs.

À ce moment, le travail commencera par **P3 backend**, puis seulement par les clients qui consomment ses contrats stabilisés.
