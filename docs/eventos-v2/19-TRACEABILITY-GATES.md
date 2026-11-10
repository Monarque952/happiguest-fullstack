# 19 — Traçabilité exigences, interfaces, tests et décision de transfert

**But :** aucun lot ne peut être déclaré « fait » à partir d'une page esthétique ou d'une classe existante. La table relie chaque programme à des preuves concrètes. Les IDs de tests n'expriment pas que ces tests ont déjà été écrits.

| Domaine | Spécifications | Livraison | Tests clés | Gate |
|---|---|---|---|---|
| Auth/onboarding | PRD-01/02, ARCH-01/02, UX-T01/02 | P2-01/02 | TEN-01/05/06, UX-T01 | G2 |
| Lifecycle event | PRD-03/07, ADR-004 | P1-02 | EVT-01..04 | G1 |
| Multi-tenant / DB | ARCH-01..05, ADR-002 | P1-01/03 | TEN-01..06 | G1 |
| Quotes / prix | PRD-04/05, COM-N01..04 | P2-03 | COM-01, UX-T03 | G2 |
| Paiements | PRD-05/06, ARCH-06..10 | P2-04/05 | PAY-01..06, COM-02 | G2 |
| Invitation QR / scan | PRD-10/13/35/36, ADR-006/014 | P3-01/03 + P4-03 | QR-01..04, UQR-01..16, TMP-05/08 | G3/G4 |
| Templates | PRD-11, UX-01..10 | P3-02/05 | TMP-01..04, UX-T06 | G3 |
| Guests + RSVP | PRD-12/14/15/16 | P1-06, P3-03/04 | RSVP-01/02, UX-T05 | G3 |
| Contrôle d'accès | PRD-19..22, ADR-003/008 | P4-01..05 | ADM-01..04, UX-T08 | G4 |
| Billetterie | PRD-17/18, COM-N10 | P5-01..03 | PAY-06, QR-02/03 | G5 |
| Prestations | PRD-24, COM-N08 | P5-05 | COM-03/04, UX-T07 | G5 |
| Organisation | PRD-23/25 | P5-04/06 | permissions/export + reporting | G5 |
| Sécurité / qualité | SEC-G1..G6, UX-T01..10 | P1-07/P6-01/02 | TEN/OPS/UX/PAY | G6 |
| Production | 05, 13, 17, 18 | P1-05/P6-04..06 | OPS-01..04 + signature | G6 |

## Prise en compte du CI quota

Le propriétaire du dépôt indique le 21/10/2026 que les échecs des workflows sur la branche de planification sont liés aux **quotas GitHub Actions**, et prend personnellement en charge la correction. Cette indication est une information de propriétaire, **pas une cause racine confirmée par logs**. Ne pas lancer automatiquement des re-runs coûteux. Les gates de **documentation** peuvent être évalués par vérification statique des fichiers ; les gates de **code** restent impossibles à déclarer passés sans exécution CI/tests.

## Feuille de signature en revue

- **Architecture / produit** : aucune réécriture, exigences traçables, corrections identifiées.
- **Commerce** : prix initial conditionnels, unités distinctes, pas de marge fictive, décision PSP ouverte.
- **Légal** : confidentialité, facturation normalisée, flux financiers tiers et licences non présumés conformes.
- **Exploitation** : statut réel backup hors site/restauration/connexion secours nécessaire.
- **Sécurité** : gate inter-tenant obligatoire avant checkout.
- **Décision :** APPROVED FOR P1 PLANNING / APPROVED FOR P1 CODING / BLOCKED / GO FOR PRODUCTION ; ces quatre états sont **distincts**.

## Définition de « transfert prêt »

Le dossier 00..33 doit être accessible et cohérent ; la branche de code P1 doit partir du `main` autoritatif après revue/acceptation des documents ; P1-01 et ses tests sont identifiés. Les tests d'isolement n'exigent pas l'accès production ; ils exigent toutefois une base PostgreSQL de test (Testcontainers ou équivalent).

**État historique au 21 octobre 2026 :** prêt pour passation documentaire, non qualifié pour lancement commercial. La situation de préparation au 10 novembre est consignée dans [33](33-PREPARATION-P1-2026-11-10.md) ; elle ne constitue pas une validation des tests ni un GO commercial.

## Traçabilité supplémentaire — 7 novembre 2026

| Sujet | Norme | Phases | Tests à implémenter | Gate existant |
|---|---|---|---|---|
| Événements multi-sessions et groupes | 25, 27 | P2-P4 | TAX-01/02/04/08/09 | G2/G3/G4 |
| Formats PDF + PNG/JPEG/WebP et partage | 26 | P3/P6 | MEDIA-01..12, UX-C03 | G3/G6 |
| Billet, accréditation, pass, annonce distincts | 25, 27 | P3/P5 | TAX-03/05/06, DOM-06 | G3/G5 |
| Agences et exports privés | 27, 28 | P2/P6 | DOM-01/02/08, UX-C05 | G2/G6 |
| UX et cas d'erreur | 28 | P2-P6 | UX-C01..10 | G2-G6 |

Les IDs ne prouvent pas que ces tests existent. Les gates de sécurité et NO-GO commercial demeurent inchangés. Voir [29](29-GATES-ROADMAP-ET-DECISIONS.md).

## Règles complémentaires prioritaires — 7 novembre 2026

| Aucun PDF/image sur serveur ; génération et sauvegarde sur client | [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md) | P3/P6 | NS-01..10 | G3/G6 |
| 30 masters Figma, 11 catégories, 77 frames exactes | [31](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md) | P3/P6 | CAT-01..07 | G3/G6 |

**Contrat de sortie :** si un format nécessite un fichier temporaire côté serveur, ce format est **bloqué**, jamais dégradé vers rendu serveur. Aucun test NS/CAT n'est exécuté par cette documentation.


## Exigence prioritaire de QR unifié à double usage — 7 novembre 2026

| QR V2 unique URL pour RSVP public et admission protégée | [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md) | P2/P3 + P4 + P6 | **UQR-01..16** + tests appareil, compat V1, aucune admission publique | **G3/G4/G6 et commercial NO-GO** |

L'existence du QR URL ou d'une page RSVP, sans app Android compatible et tests UQR, **ne suffit pas** pour déclarer une offre prête. Aucune des 16 preuves n'est présumée exécutée.
