# 40 — Matrice de suivi EventOS V2

**Mise à jour :** 29 décembre 2026
**Référence technique :** `main@38894e581cb09be50d47de5d783177212e64e6a7` — P5 backend fusionné et CI post-fusion verte.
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
| P3 | 7 % | `IN_PROGRESS` | UQR fondation, import transactionnel idempotent, quotas/groupes, politique RSVP/consentement et analytics backend livrés en revue ; rendu Figma, communications réelles et production physique restent externes/non livrés | G1/G2 restent ouverts |
| P4 | 60 % | `IN_PROGRESS` | backend, SDK Kotlin, scanner Android et portail opérateur Web reliés au resolver/check-in protégé ; concurrence multi-portes, qualification appareil/terrain, observabilité et tests de charge restent à prouver | G4 non validé |
| P5 | 45 % | `IN_PROGRESS` | backend P5-01 à P5-06 partiellement livré : catégories, capacité, cycle ticket, credential UQR, admission idempotente, opérations, ressources, réservations et synthèse ; FairScale réel, checkout participant, fraude et G5 restent ouverts | G4/G5 non validés |
| P6 | 10 % | `BLOCKED_EXTERNAL` | registre de qualification et matrice P6 établis ; E2E réel, charge, pilotes, conformité, restauration et rollout non livrés | G6 bloqué |
| **Total** | **54 %** | `NO-GO` commercial | couverture technique pondérée, non-readiness commerciale | — |

Le chiffre de référence actuel est donc **53 %**. Il sera recalculé à chaque clôture de lot selon cette matrice, et non à partir d'une impression ou d'un nombre de fichiers.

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
| P3-03 | `READY_FOR_REVIEW` | preview #124 puis import atomique/idempotent : migration V20, déduplication par événement, quotas `HG-INV-SELF`, groupes et émission UQR dans la même transaction |
| P3-04 | `IN_PROGRESS` | RSVP/capacité existants renforcés par migration V21 : politique `NOT_REQUIRED/OPTIONAL/REQUIRED` et consentement versionné ; communications sortantes restent à brancher sur un fournisseur validé |
| P3-05 | `BLOCKED_EXTERNAL` | catalogue physique, fournisseur, BAT, coûts et marges non fournis ; aucune commande fictive ne sera créée |
| P3-06 | `READY_FOR_REVIEW` | analytics événementiels backend (UQR, liens, RSVP, admissions, refus, imports, quota) ajoutés ; notifications et preuve de livraison restent à intégrer |

**Condition d'ouverture :** G1 validé et contrat P2 stabilisé. P3-01 a été réalisé comme tranche technique explicitement autorisée malgré les gates externes ouverts.
**Condition de clôture :** UQR-01..16, tests de fuite de token, tests d'isolation et API/SDK documentés, avec intégration scanner P4 et preuves de rendu local sur les masters Figma livrés.

**Blocages actuels vérifiés :** G1/P1-05 reste sans preuve de restauration indépendante ; G2 reste ouvert côté FairScale/commerce ; P3-02 est bloqué faute de livraison Figma ; P3-05 est bloqué faute de catalogue physique, fournisseur, BAT et coûts/marges vérifiés. Aucune invitation V2 avec QR unifié ne doit être commercialisée sur la seule base de P3-01.

**Tranche backend livrée en revue :** P3-03 fournit `POST /api/v1/events/{eventId}/invitations/import/preview` puis `POST .../import/commit`. Le commit revalide le CSV, verrouille la clé d’idempotence, consomme le quota par ligne, crée invitations/groupes, déduplique à l’échelle de l’événement et émet le credential UQR dans la même transaction. Aucun fichier PDF/image n’est généré ou conservé côté serveur.

### P4 — Contrôle d'accès universel

Backend d'abord : `AccessEntitlement`, `Credential`, zones, portes, sessions, rôles terrain, admission/refus, entrée/sortie, idempotence, concurrence et observabilité temps réel.

| Lot | État | Preuve / prochaine condition |
|---|---|---|
| P4-01 | `VALIDATED` pour la tranche code | migration V22 `access_entitlements`, résolution UQR strictement HTTPS et rejet des credentials révoqués/hors événement ; `AccessControlServiceTest` et CI verte |
| P4-02 | `READY_FOR_REVIEW` | zones/portes événementielles, sessions existantes réutilisées, affectation d’un entitlement à une session et CRUD protégé de zone/porte |
| P4-03 | `READY_FOR_REVIEW` pour l’intégration | SDK Kotlin, scanner Android et portail opérateur Web utilisent le resolver puis l’admission protégée ; saisie manuelle de secours et caméra navigateur progressive |
| P4-04 | `IN_PROGRESS` | décision `ADMIT/DENY/REVIEW`, admission contextualisée session/porte, RSVP/capacité et idempotence V1 préservés ; preuve multi-portes et scans concurrents réalistes à compléter |
| P4-05 | `IN_PROGRESS` | clients sans succès offline et retry idempotent ; procédure réseau secondaire, métriques, tests de charge et preuve terrain restent externes |

**Tranche backend livrée en revue :** migration V22 forward-only, entitlements backfillés pour les invitations existantes, zones/portes, affectation session, `POST /api/v1/events/{eventId}/access/resolve-qr` sans admission et `POST /api/v1/events/{eventId}/access/check-in` avec autorisation serveur avant le check-in transactionnel. Le parseur accepte uniquement l’URL UQR HTTPS canonique autorisée et ne suit jamais le lien dans un navigateur.
**Validation ciblée :** émission UQR, résolution dans le bon événement, rejet d’un domaine non autorisé et rejet après rotation couverts par `AccessControlServiceTest`; suite backend et ktlint exécutés.

**Intégration client validée localement :** le SDK Kotlin expose `resolveAccess`/`accessCheckIn`; Android route une URL UQR vers les endpoints P4 et refuse toute admission sans serveur ; le portail opérateur expose `/events/{eventId}/access`, une caméra `BarcodeDetector` progressive et la saisie manuelle. Les builds/tests SDK, Android et Web ont été exécutés sur la tranche dédiée.

**Condition d'ouverture :** P3 backend validé.
**Condition de clôture :** tests multi-portes, capacité, reprise réseau et compatibilité V1.

### P5 — Billetterie et opérations

Backend d'abord : billets, catégories, transferts, annulations, remboursements, fraude, checkout participant, tâches, prestataires, ressources et rapports.

**Tranche backend livrée en revue :** [41 — P5 ticketing backend](41-P5-TICKETING-BACKEND-TRANCHE.md), migration `V23` et routes événementielles. La capacité est réservée sous verrou transactionnel ; une commande gratuite émet des billets structurés, tandis qu'une commande payante reste `PENDING` sans émission. Cette tranche ne valide ni P4/G4 ni G5.

**Complément backend livré en revue :** migrations `V24`/`V25`, credential UQR ticket, transfert soumis à politique, admission ticket idempotente via le resolver P4, tâches, prestataires, ressources, réservations bornées par capacité et synthèse opérationnelle. Les méthodes de confirmation/remboursement restent appelables uniquement par un webhook/worker serveur vérifié ; aucune route publique ne simule un règlement.

**F5 — Commerce Web et FairScale :** le portail organisateur consomme désormais le devis serveur puis `checkout-quote` FairScale, affiche les états non sensibles après rechargement et protège les statuts contre les webhooks désordonnés. Le code est `READY_FOR_REVIEW` ; la recette sandbox authentifiée, la réconciliation, les remboursements, la conformité et le GO commercial restent externes. Voir [rapport F5](../superpowers/reports/2026-12-29-f5-commerce-fairscale.md).

**Condition d'ouverture :** P4 validé et règles FairScale contractuellement confirmées.
**Condition de clôture :** cycles financiers et opérationnels vérifiés de bout en bout.

### P6 — Go-live contrôlé

E2E, charge, accessibilité, localisation, réseau dégradé, monitoring SLO, runbooks, backups/restauration, pilote réel, CGV, confidentialité, contrats et lancement progressif.

**État actuel :** `BLOCKED_EXTERNAL`. Le registre de qualification est documenté dans [43 — P6 qualification status](43-P6-QUALIFICATION-STATUS.md). Les mécanismes locaux et CI sont vérifiés, mais aucune preuve de pilote réel, de restauration hors site indépendante, de réseau secondaire, de PSP/légalité ou de rollback production n'est disponible dans ce lot.

**Condition de clôture :** G6 validé avec preuves UQR/NS/CAT, E2E multi-client, charge, SLO, restauration indépendante, réseau de secours, pilote réel, validations juridiques/PSP et décision GO/NO-GO par périmètre. Aucun lancement global ne sera déduit du seul pourcentage.

### F6 — Guest Web / PWA

| Lot | État | Preuve / prochaine condition |
|---|---|---|
| F6-01 | `READY_FOR_REVIEW` | Guest Web enrichi avec statut, informations pratiques, programme des sessions autorisées, politique RSVP, échéance lisible et consentement versionné ; backend et Web validés localement. Les tickets/pass restent hors F6 et nécessitent le contrat public F7 ; E2E navigateur/appareil et preuve de déploiement restent à exécuter. Voir [rapport F6](../superpowers/reports/2026-12-29-f6-guest-web-pwa.md). |

### F7 — Frontend Web EventOS V2

| Lot | État | Preuve / prochaine condition |
|---|---|---|
| F7-01 | `READY_FOR_REVIEW` | Portail organisateur raccordé aux contrats tickets/opérations/réservations : catégories, capacité, commandes, émission gratuite, annulation, synthèse, tâches, prestataires, ressources et réservations. |
| F7-02 | `READY_FOR_REVIEW` | Guest Web sait résoudre un lien billet `/i/{token}` via une projection publique sans renvoyer le bearer; admission Web accepte invitation et billet. Test négatif et builds locaux exécutés. |
| F7-03 | `BLOCKED_EXTERNAL` | Transfert avec UX titulaire, remboursement/chargeback FairScale, contrats PASS/ACCREDITATION et recette authentifiée de production restent à traiter avant validation finale. Voir [rapport F7](../superpowers/reports/2026-12-29-f7-frontend-web-eventos-v2.md). |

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
