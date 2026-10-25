# 16 — Dossiers d'exécution P2 à P6 pour Codex

**Contrat :** ce document complète [04 — Roadmap](04-ROADMAP-ACCEPTATION.md), qui est **la source normative unique des identifiants de lots et de leurs gates**. Les anciens identifiants alphabétiques P2-A..F/P3-A..E/P4-A..E/P5-A..E/P6-A..E présents dans des versions antérieures sont **obsolètes**. Les briefings ci-dessous utilisent exclusivement les IDs numériques du document 04. Les travaux techniques commencent **après la cérémonie V1**, à partir de P1-01 (voir [25 — Reprise](25-PREPARATION-REPRISE-2026-10-25.md)).

## Préalables communs

- Une seule PR de portée maîtrisée par lot ; baseline du HEAD, tests négatifs, OpenAPI/SDK/interfaces synchronisés, revue des migrations et garde-fous de confidentialité.
- Une phase ne vaut pas gate réussi sans preuves CI, tests d'intégration, sécurité, et, lorsqu'applicable, partenaires/légal/finance/ops.
- Préserver code V1, données historiques, scopes événement, auth, locks PostgreSQL et idempotence ; aucun PSP simulé en production.
- Le QR universel URL est une **cible produit**, pas une capacité actuelle. Appliquer ADR-006 et cas QRU-01..08 avant exposition publique.

## P2 — Self-service et commerce (7 livraisons)

**P2-01 — Account onboarding.** Inscription, vérification de contact, récupération, anti-énumération, limites anti-abus, sessions et propriétaire de première organisation créé atomiquement ; impossibilité d'atteindre d'autres organisations sans mandat.

**P2-02 — Event wizard.** Création de brouillon gratuite selon politique, fuseau, dates, type et configuration ; publication selon P1-02, sans contournement par archive/restore, interfaces mobile/desktop et erreurs explicites.

**P2-03 — Catalogue, pricing, quotes.** SKU normatifs du doc 10, tarifs/version, pays/devise/taxes, remises, droits quotas, devis immuable, vérification prix de commande après mise à jour catalogue.

**P2-04 — Order + Payment infrastructure.** Commandes, tentatives, ledger provider, webhook signé, API de vérification, déduplication, réconciliation, remboursement de base, reversals ; sandbox déterministe **désactivé en production**, PSP réel seulement après accord. Tests PAY-01..06.

**P2-05 — Commercial usage rights.** `CommercialEntitlement`, réservations/consommations atomiques, historique, annulation et compensation ; aucune émission non payée.

**P2-06 — Facturation / release UX.** Vues commandes/paiement/justificatifs, statuts, communication, conformité réglementaire à confirmer ; scénario sandbox E2E. G2 réel interdit sans contrat PSP et rapprochement.

**P2-07 — Activation progressive et télémétrie.** Feature flags par organisation/zone, cohortes de pilotes, métriques de parcours sans données d'invités ou QR, kill switch et journal d'activation.

## P3 — Invitations + modèles (6 livraisons)

**P3-01 — QR issuer et URL universelle.** Valeurs imprévisibles générées côté serveur, émission, lien public option RSVP, QR image, rotation/révocation, compatibilité QR opaques existants ; aucune fuite dans logs/cache/analytics/referrers. Définir l'endpoint opérateur sécurisé avec P4-03 ; tests QR-01..04 et QRU-01..08. Les QR URL ne constituent pas des sessions opérateur.

**P3-02 — Templates et renderer.** Modèles versionnés, personnalisation, prévisualisation non facturée, exports numériques et physiques, caractères longs, zone calme et imprimabilité QR ; TMP-01..04.

**P3-03 — Guest import / issuance.** CSV avec prévisualisation, doublons contrôlés, quota atomique, groupe/couple, droits nominatifs et liaison événement-table sûre ; reprises idempotentes.

**P3-04 — RSVP and sharing.** Page d'invitation universelle sans connexion obligatoire, RSVP **facultatif par événement**, préférences minimisées, consentement, limites, règles P1-06 et communication avec fournisseurs contractualisés ; mobile bas débit.

**P3-05 — Physical fulfilment.** BAT, contrôle avant impression, épreuve QR, sous-traitance, production et livraison traçables ; jamais de prix d'appel 5 USD garanti sans marge réelle.

**P3-06 — Mesures et suivi des invitations.** Analytics par événement des documents émis et quotas consommés, réponses RSVP si activées, envois, statuts, incidents ; export avec permissions, sans secret.

**Gate G3 :** scénario complet émission/consultation/éventuel RSVP/scan et reporting ; codes imprimables, unités de facturation conformes ; aucun QR V1 cassé et règles QRU satisfaites sur clients pertinents.

## P4 — Access engine (5 livraisons)

**P4-01 — AccessEntitlement & Credential.** Nouveau domaine de droits et credentials, lecture adaptatrice V1, migration additive, politiques par personne/groupe, aucun changement silencieux des usages historiques.

**P4-02 — Gates/venues/zones/sessions.** Contexte événement, portes, zone, session, horaire, capacité et rôles terrain attachés à une mission active.

**P4-03 — Scanners backend/SDK/Web/Android.** Un même QR URL V2 reconnaissable côté scanner donne accès à une résolution **opérateur authentifiée** sans ouvrir l'URL ni effectuer de requête externe ; le lecteur classique ouvre la page invité. Conserver résolution opaque V1, SDKs synchronisés, refus URL falsifiée, domaine imitateur, absence d'autorisation, multi-événement, et tests QRU. Ne pas fournir de jeton agent dans l'URL.

**P4-04 — Check-in concurrent et nominatif.** Choix des invités d'un groupe si politique nominative, admissions fractionnées, état par personne et compteurs cohérents, refus, retours et reverse, scans concurrentiels (2/10/50) et retries ; SELECT FOR UPDATE/idempotence et non-régression V1 obligatoires.

**P4-05 — Continuité online-first.** Réseau de secours, monitoring, interface de panne, processus superviseur, simulation de partition, pas de faux scan réussi hors ligne. Edge local seulement après ADR spécifique.

**Gate G4 :** QRU-01..08, contrôle par contexte/mission, aucune consommation concurrente illégitime, réversibilité auditée, récupération réseau démontrée.

## P5 — Billetterie et opérations (6 livraisons)

**P5-01 — Public ticket catalogue.** Types/catégories, capacité, zones/sessions, billets payants ou gratuits, fenêtre de vente, allotements.

**P5-02 — Ticket lifecycle et fraude.** Révocation, transfert autorisé, réémission, remboursements/chargebacks/annulations et droits d'accès associés ; aucun rétablissement indu après reversal.

**P5-03 — Buyer checkout & issuance.** Sélection et réservation expirante de billets, paiement vérifié par PSP, billet émis après capture/règlement conforme à la politique, anti-oversell par transactions ; reçu/justificatif selon exigences applicables.

**P5-04 — Event planning.** Jalons, tâches, prestataires, responsables, documents, échéances, notifications et exports autorisés ; ne pas reconstruire un ERP généraliste.

**P5-05 — Staff/equipment/print booking.** Personnel, agences, équipements et impressions avec calendriers, holds atomiques, contrats, disponibilités, frais par zone/temps, devis et coûts mesurés.

**P5-06 — Reporting financier et opérationnel.** Tableau de bord revenu propre vs GMV tiers, contribution nette, audits, statuts PSP, fréquentation, incidents, exports sous permissions ; preuve GO séparée par zone et lot.

**Gate G5 :** ticket payé, émis, scanné, révoqué après événement de remboursement et réconcilié, tests fraude/tenant/charge.

## P6 — Qualification, exploitation et lancement (6 livraisons)

**P6-01 — Test matrix E2E.** Tests positifs/négatifs, charge et sécurité, 320 px, zoom 200 %, QR imprimé, Android réel, multi-zone, tenants.

**P6-02 — UX, accessibilité, langues, réseau.** Audit parcours réels, navigation clavier, contraste, traductions, états vides/erreurs, connexions faibles et compatibilité des dispositifs.

**P6-03 — Pilotes.** Événements volontaires consentis, prix/temps personnel/coûts réels, contrats et ROI, retours clients ; aucun succès marketing inféré d'un prototype.

**P6-04 — Exploitation et incidents.** Runbooks, SLO, alertes, sauvegardes chiffrées hors site **restaurées depuis source indépendante**, procédure rollback, tests réseau, opérateurs responsables.

**P6-05 — Validation juridique et de service.** CGV/DPA validés, licence exploitation, fiscalité RDC, contrat PSP et imprimeurs, politiques de remboursement, responsabilité fonds tiers, disponibilité équipe.

**P6-06 — Rollout contrôlé.** Feature flags par zone et capacité, canary, surveillance, kill switch, revue GO/NO-GO indépendante par produit et périmètre de lancement.

## Protocole de revue et handoff

Chaque lot cite `P?-??`, PRD/ADR et gate, impact base/contrats/clients, migrations forward-only, tests automatisés et négatifs, preuve CI réelle, suivi de performance, plan de rollback, accord des décideurs requis. Voir [07 — Codex handoff](07-CODEX-HANDOFF.md), [19 — Traçabilité](19-TRACEABILITY-GATES.md), [24 — GO/NO-GO](24-GO-NOGO-COMMERCIAL.md) et [25 — Reprise](25-PREPARATION-REPRISE-2026-10-25.md).

**Seule première mission de code autorisable après la cérémonie : P1-01**, après relecture du HEAD et vérification des dépendances. Aucun brief P2–P6 ne remplace un gate précédent.
