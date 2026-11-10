# HappiGuest — Instructions pour agents de développement

Ce dépôt contient la plateforme **propriétaire** HappiGuest. Les règles de `LICENSE` et `docs/legal/` s'appliquent. Ne divulguer aucun secret, donnée personnelle, QR brut ou identifiant financier.

## Mission EventOS V2

La vision produit, le backlog et les règles de sécurité sont dans `docs/eventos-v2/README.md`. **Lire impérativement** `docs/eventos-v2/07-CODEX-HANDOFF.md`, `docs/eventos-v2/08-BACKLOG-P1.md`, `docs/eventos-v2/04-ROADMAP-ACCEPTATION.md` et `docs/eventos-v2/05-QUALITE-SECURITE-OPERATIONS.md` avant tout travail V2. Étudier le code existant avant toute modification.

### Ordre des travaux

- Commencer **uniquement par P1-01** (contrôle d'accès et isolation inter-tenant) si aucune tâche plus précise n'est fournie.
- P1-02 (publication), P1-03 (migration tables), P1-04 (capacité/admissions), P1-06 (RSVP), P1-07 (qualification) suivent les dépendances. P1-05 (exploitation) est un gate parallèle avec preuves réelles.
- P2 (onboarding+paiement), P3 (invitations/QR), P4 (contrôle universel), P5 (billetterie), P6 (go-live) sont **futurs**. Ne pas commencer un lot sans que la demande n'en autorise la portée.
- Une PR par lot testable et réversible ; ne jamais changer simultanément architecture, billing, UI et DB sous prétexte de « refonte globale ».

### Invariants à préserver

1. Kotlin/Ktor/JDK21, PostgreSQL/Flyway/JDBC, Jetpack Compose Android natif, portails Next.js ; **pas de réécriture par défaut**, pas de dépendance Firebase/CDN imposée.
2. Backend seule autorité sur rôle, organisation, événement, quota, paiement, réservation et admission ; vérifier appartenances actives pour chaque route/ID/ressource.
3. Protéger les flux check-in transactionnels, idempotence, capacité, SELECT FOR UPDATE et audit ; ne pas annoncer de mode offline global sans arbitre.
4. Ne jamais éditer une migration Flyway déjà appliquée (V1..V11 de la baseline) ; inventaire actuel, nouvelle migration forward-only, tests sur clone avant production.
5. Le QR V2 peut contenir l'URL canonique HTTPS à token opaque définie par le document 32 ; cette URL est un secret porteur. Ne jamais l'exposer dans logs, analytics, Referer, erreurs, traces ou paramètres de requête. Conserver les QR V1. Ne pas enregistrer PAN/CVV ; ne jamais marquer un paiement « PAID » depuis le seul retour navigateur.
6. SDK, OpenAPI et clients existants restent compatibles sauf décision contractuelle explicite. Pour tout changement : tests positifs et négatifs, contrat, documentation et stratégie de compatibilité.
7. Interface plate, minimaliste, responsive 320px et zoom 200 % ; aucun chevauchement de texte, QR, boutons ou panneaux imprévu.
8. Toute opération production/destructive/tiers financier exige autorisation spécifique, backup vérifié, plan rollback. **Les brouillons de CGV et confidentialité ne sont pas publiables.**

### Contexte CI et tickets

GitHub Issues est désactivé dans ce dépôt ; le backlog d'IDs P1 est versionné dans `docs/eventos-v2/08-BACKLOG-P1.md`.

Le propriétaire a indiqué le 21/10/2026 que l'échec GitHub Actions de PR #67 provenait de quotas, qu'il prendra en charge. Cette information **ne vaut pas passage des tests** : pour toute PR de code, exécuter et citer les tests effectivement réalisés, ou signaler explicitement le BLOCKED.

### Attendus du compte rendu

- Résumer les constats vérifiés, les fichiers modifiés, l'API/DB/SDK impactés, les tests lancés et leur résultat réel.
- Inclure contrôle sécurité inter-tenant et tests négatifs, limites, rollback et état exact READY_FOR_REVIEW/BLOCKED.
- Ne jamais signaler « production prête » sans preuves de sauvegarde indépendante/restauration, PSP légal, marge et validation juridique.

## Complément EventOS V2 — 7 novembre 2026

Avant tout lot V2, lire les nouvelles spécifications [25](docs/eventos-v2/25-TAXONOMIE-EVENEMENTS-DROITS.md) à [29](docs/eventos-v2/29-GATES-ROADMAP-ET-DECISIONS.md). **Commencer toujours par P1-01** tant que ce gate n'est pas clos. Ne jamais considérer un export PDF/PNG/JPEG/WebP comme une émission de nouveau droit. INVITATION, TICKET, ACCREDITATION, ACCESS_PASS et ANNOUNCEMENT ne partagent ni leurs règles commerciales ni leurs droits d'admission ; seul le moteur de rendu doit être commun. Les concepts nouveaux sont des plans, pas des capacités livrées.

## Invariants nouveaux et prioritaires — 7 novembre 2026

**Obligatoire pour Codex :** lire [30](docs/eventos-v2/30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md) et [31](docs/eventos-v2/31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md) avant toute PR. **Interdit de créer des PDF/images finaux sur un serveur HappiGuest**, même temporairement (worker, S3/bucket, CDN, dump, cache, backup). Les documents finaux sont générés et enregistrés exclusivement **sur l'appareil de l'utilisateur**, depuis payload métier JSON autorisé ; aucun endpoint de téléchargement d'artefact. Les modèles source non personnels doivent provenir de Figma et respecter 30 masters/11 catégories/77 frames ; ne pas inventer de templates substitutifs. Tous les anciens passages contradictoires sur rendu/stockage serveur sont supersédés par 30. P1-01 demeure la première PR de code et ne comprend aucune refonte UI.


## QR unifié RSVP / accès — norme prioritaire du 7 novembre 2026

**Norme de première importance :** lire `docs/eventos-v2/32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md` après 30/31, puis consulter le snapshot de préparation [33](docs/eventos-v2/33-PREPARATION-P1-2026-11-10.md) avant P1. Pour une invitation RSVP avec droit d'entrée, **UN QR canonique HTTPS** sert à la page RSVP avec lecteur standard et à la résolution protégée par l'app Android HappiGuest. L'URL porteuse est le seul emplacement prévu pour ce token dans le QR ; ne pas la recopier dans logs, analytics, Referer, erreurs ou traces. Le scanner ne doit pas suivre l'URL avec un navigateur ; l'agent doit être authentifié. Un seul token/droit logique, pas deux QR ni rotation au RSVP/réexport. Garantir compatibilité avec QR V1 et tests UQR-01..16. Respecter rendu uniquement sur appareil et aucun fichier serveur.
