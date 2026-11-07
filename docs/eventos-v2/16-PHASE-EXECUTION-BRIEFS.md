# 16 — Dossiers d'exécution P2 à P6 pour Codex

**Contrat :** ce document complète 04-ROADMAP-ACCEPTATION.md ; les phases commencent seulement après critères de sortie précédents et arbitrages externes requis. Un lot doit être vertical, testé, observable et prêt à être relu.

## P2 — Self-service et commerce (6 livraisons)

**P2-A — Account onboarding.** PR : inscription, vérification, reset de mot de passe, anti-énumération, abuse/rate limits, sessions et owner organisation créé en transaction. Entrées AuthRoutes/JdbcOrganizationService et tests d'isolement. Terminé si un visiteur crée son organisation sans ADMIN global et ne peut atteindre les autres.

**P2-B — Event wizard.** PR : formulaire brouillon, fuseau, type d'événement, publication après préconditions P1-02, reprise de brouillon, visibilité selon rôle. Terminé si parcours mobile et desktop sans escalade plateforme, states et errors stables.

**P2-C — Pricing catalogue/quotes.** PR : SKU versions, prix serveur, promotions, quota personnes/documents, devis immuable, contraintes frais/taxes et expiration, API + UI. Test changement de tarif pendant checkout => prix de commande figé.

**P2-D — Order + Payment infrastructure.** PR : commandes, tentative, webhook signé, API vérification, ledger événements PSP, retries/dedup et réconciliation. Implémenter adaptateur sandbox déterministe **non activable en production**, puis un PSP réel seulement après contrat. Tests PAY-01..06.

**P2-E — Usage rights.** PR : commercial entitlements, consommation/réservation idempotente, UI de quotas, audit, aucune émission sans droits. Test COM-02 et refunds/chargeback.

**P2-F — Billing UX and release.** PR : pages commandes et états, facture/reçu sous réserve légale DGI, emails transactionnels, instrument analytics, recette complète d'un achat marchand sandbox. Gate G2 : pas de GO sans PSP réel, contrats et tests de réconciliation.

## P3 — Invitations + modèles (5 livraisons)

**P3-A — Templates et renderer.** Schéma versions et catalogue ; previews/exports numériques et physiques ; noms longs/QR safe zone/bleed. TMP-01..04.

**P3-B — QR issuer.** Générateur cryptographique, credentials uniques, rotation/révocation, intégration legacy, zéro QR brut en URLs/logs. TMP-05/08/09 ; QR fingerprint sensible.

**P3-C — Guest import and issuance.** CSV prévisualisé, quota atomique, éditions et catégories groupe/couple, invitations avec plusieurs invités. Tests reprises et conflits.

**P3-D — RSVP and sharing.** Liens invités tokenisés, notifications choisies, data minimization, consentement et règles d'admission définies en P1-06. Multilingue et mobile low-bandwidth.

**P3-E — Physical fulfilment.** BAT, approbation, impression, QA, expédition, retours/incidents, frais séparés, suivi de commande ; aucun prix 5 USD si coût fournisseur non validé. Gate G3 : scenario complet payé -> invitation émise -> RSVP -> scan -> rapport, sans aide humaine.

## P4 — Access engine (5 livraisons)

**P4-A — Entitlements access model.** Migration additive, read adapter invitations V1, construction d'AccessEntitlement et Credential ; ne pas changer comportement historique sans test.

**P4-B — Gates/venues/zones/sessions.** Modèle de sessions, portes, règles et capacités ; permissions des agents limitées à mission.

**P4-C — Scanner SDK/Web/Android.** Backend central décisionnaire, adaptations Kotlin API/Android Compose et opérateur Web, scan camera rapide, état réseau explicite, messages sans données excessives.

**P4-D — Concurrency and reversal.** Multi-gate, entrée/sortie, usage unique ou pass selon produit, audit, idempotence. Bench de 2/10/50 scanners simulés avec Testcontainers et staging.

**P4-E — Continuity.** Réseau principal/secondaire, monitoring, SOP offline dégradé supervisé. Mode serveur edge ultérieur seulement sous ADR de partition. Gate G4 prouvant absence de double consommation.

## P5 — Ticketing et opérations (5 livraisons)

**P5-A — Public ticket catalogue.** Types/categories, quantité, sessions/zones, prix gratuit/payé, allotements, disponibilité.

**P5-B — Buyer checkout et émission.** Reservation courte expirante, paiement vérifié, ticket lié orderLineId et right d'accès, suppression des doubles ventes par concurrence.

**P5-C — Ticket lifecycle.** Annulation, remboursement, litige, transfert autorisé, réémission, anti-fraude ; tests de révocation après paiement reversed.

**P5-D — Event planning.** Jalons, tâches, prestataires, responsables, budgets et exports autorisés. Démarrer petit (checklists + fournisseurs + responsables), pas un ERP complet.

**P5-E — Resource booking and finance.** Agences, équipements, impressions et personnel avec calendrier, disponibilités et coût ; devis et factures, rapprochement, tableau de bord de contribution. Gate G5 : premier billet acheté/émis/scanné/remboursé avec statut correct.

## P6 — Qualification, opérations et go-to-market (5 livraisons)

**P6-A — Test matrix.** Scénarios E2E, perf et sécurité, compatibilité 320 px, zoom, Android réel, multi-tenant, multi-zone, QR imprimé.

**P6-B — Protection/observabilité.** Monitoring SLO, backup et restore, drills, fraude PSP, métriques billing/entitlement, incidents.

**P6-C — Pilots.** Essais avec clients réels consentants, pilote digital, accompagnement, impression et tickets (après autorisations). Mesurer coûts et incidents, pas seulement feedback esthétique.

**P6-D — Regulatory and service sign-off.** Licences, fiscalité, contrats, confidentialité, assurance, PSP, SLA terrain ; tests et procédures de remboursements.

**P6-E — Controlled rollout.** Déployer par fonctionnalité et zone limitée (feature flags), runbook, canary et suivi indicateurs ; freeze et rollback en cas de problème majeur.

## Protocole de revue

Chaque PR contient : référence ID et ADR, nouveaux contrats, migration/compatibilité, preuves tests automatisés/négatifs, captures UI (si interface), benchmark (si critique), instrumentation, feature flag, plan d'activation et rollback. Un module est terminé uniquement quand backend + contrat + surface client pertinente + tests + observabilité marchent ensemble.

## Délégation à Codex

Donner à Codex seulement le briefing de phase/lot en cours. Un prompt maître de cadrage est dans 07-CODEX-HANDOFF.md. Si une dépendance externe n'est pas disponible, implémenter interface et fake **sandbox**, déclarer la fonction bloquée en production et ne jamais laisser de fake PSP actif avec données réelles.

## Complément lots d'implémentation — 7 novembre 2026

- **P2** : profils d'événement, sessions/lieux, groupes, délégation agence autorisée, devis et paiement vérifié.
- **P3-A** : renderer sémantique partagé avec PDF numérique/print + PNG/JPEG/WebP, ratios et previews inactifs ; aucune deuxième émission par format.
- **P3-B/C/D/E** : génération QR, invitations groupe et capacités, RSVP partiel, partage honnête, impression/BAT.
- **P4** : contrôle de session/zone/porte, scan/admission de groupe en concurrence, idempotence centrale.
- **P5** : billets, accréditations, passes et hybride avec cycles commerciaux spécifiques, renderer réutilisé.
- **P6** : charge et essais QR après compression/partage, permissions agence, coût de stockage/rendu et gates juridiques.

Références [25](25-TAXONOMIE-EVENEMENTS-DROITS.md) à [29](29-GATES-ROADMAP-ET-DECISIONS.md). Ne jamais commencer un lot futur avant la validation du gate précédent ; première mission P1-01 toujours limitée.

## Décision impérative : génération locale et catalogue Figma — 7 novembre 2026

**Règle P3-A/P3-B/C/P5** : tout moteur de rendu PDF/image reste **sur appareil Web/Android** ; les templates sources sont reçus dans Figma, manifestés/versionnés sans données personnelles ; seules émission/QR/paiement/autorisation sont côté serveur. P3-0 doit réceptionner les **30 masters/77 frames**, les règles d'import d'assets et leur licence avant implémentation. Le critère additionnel de P6 est NS-01..10 (zéro fichier sur serveur) et CAT-01..07 (Figma). Voir [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md), [31](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md).


## Exigence prioritaire de QR unifié à double usage — 7 novembre 2026

P2/P3 : émettre un seul token logique et une URL HTTPS canonique pour toute invitation RSVP avec entrée, puis réaliser localement le QR dans tous les formats PDF/image. Portail invité /i/{token} pour la réponse, sans admission. **P4** : parser cette même URL dans l'app Android et vérifier via API **authentifiée** avec contexte événement/session/porte, avant check-in transactionnel. Ne pas activer la vente des QR V2 RSVP sans P3+P4+UQR-01..16. P5 réutilise un résolveur pour tickets/badges mais conserve leurs règles métier. [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).
