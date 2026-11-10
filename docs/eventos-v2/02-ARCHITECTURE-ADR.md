# 02 — Architecture cible et ADR initiales

## ADR-001 — Conserver le monolithe modulaire Kotlin/Ktor

**Décision : adoptée pour la conception.** Garder l'API Ktor/JDK21, PostgreSQL/Flyway, les transactions JDBC, l'Android Compose natif et les portails Next.js. Pas de réécriture en framework supplémentaire, pas de Firebase ni d'exigence CDN. La séparation modulaire se fait par domaine et contrats API versionnés, avec modules découplés au sein du backend et événements métiers internes.

**Justification :** la sûreté actuelle des admissions et la disponibilité d'interfaces existantes sont des actifs coûteux. L'évolution additive et testée réduit les risques opérationnels.

**Architecture logique :**
- Identity & Accounts : inscription, vérification, récupération, sessions.
- Organizations & Policy : propriétaire, memberships, rôles, ressources, contrôles ABAC/RBAC.
- Events & Configuration : calendrier, cycle de vie, capacités, sessions/zones.
- Catalog & Pricing : produits, packages, conditions, promotions et devis versionnés.
- Orders & Payment : commandes, paiements, remboursements, rapprochement, facturation justificative.
- Entitlements & Fulfilment : droits d'émission et d'accès, quotas, émission d'invitations et billets.
- Invitations & RSVP : modèles, contacts, invitations, invités, confirmations.
- Ticketing : catégories, allotements, émission/révocation/transferts.
- Access Engine : vérification, admission, sorties, décisions, audit.
- Operations & Services : équipe, équipements, impression, commandes physiques, prestataires.
- Messaging : canaux et notifications avec consentement et plafonds.
- Reporting & Audit : indicateurs, piste append-only, exports.
- Platform Configuration : tenant isolation, paramètres de pays/devise, feature flags, supervision.

Les frontières sont conceptuelles : éviter une création mécanique de microservices.

## ADR-002 — Isoler chaque domaine par tenant et événement

**ARCH-01** Chaque objet métier appartient explicitement à une organisation, et aux événements pertinents. Aucun endpoint ne prend organization_id ou event_id comme autorité : il le croise avec le principal authentifié et une appartenance active.

**ARCH-02** Abandon progressif des privilèges « global ADMIN = autorisation événement » pour les actes métiers normaux, hors plateforme/support audité. Une session peut choisir son organisation/événement, mais jamais autoriser l'accès en seule fonction d'un header contrôlé par le client.

**ARCH-03** Les clés étrangères renforcent le contexte : quand une invitation a event_id et table_id, vérifier la cohérence par jointure/clé composite ou transaction validant table.event_id = invitation.event_id. De même pour zones, sessions, commandes et droits.

**ARCH-04** Index/uniques par tenant : event_tables unique(event_id, normalized_name), avec normalisation explicitée ; inventaire des enregistrements hérités (event_id nullable) et plan de nettoyage avant NOT NULL.

**ARCH-05** Test de non-divulgation pour tous les endpoints : lire/modifier/supprimer et liste d'un tenant B depuis A => 403 ou 404 constant selon la politique, aucune existence révélée.

## ADR-003 — Distinguer produit, document et droit d'accès

L'entité métier universelle est un **AccessEntitlement**, distinct du **Credential** (QR) et du **CommercialEntitlement** (quotas achetés). Les capacités ne doivent pas être inférées de la quantité de QR.

Modèle logique de départ (à confronter au SQL avant migration) :

| Entité | Champs/contrats essentiels |
|---|---|
| Account / OrganizationMembership | accountId, organizationId, role, expiresAt, revokedAt |
| Event | id, organizationId, mode, status, timezone, startsAt, endsAt, publishedAt |
| EventZone / Session / Gate | id, eventId, capacity, accessRules, schedules |
| PriceCatalogVersion / Offer | sku, region, currency, validFrom/To, immutable unit price |
| Quote / QuoteLine | organizationId, eventId, sku, quantity, unitMinor, currency, tax, expiry |
| Order / OrderLine | snapshot des prix, statut, bénéficiaire payeur, conditions acceptées |
| PaymentAttempt / PaymentEvent | providerRef, provider, method, amountMinor, currency, state, signatureProof, unique provider event ID |
| CommercialEntitlement | orgId/eventId, sku, purchasedQty, consumedQty, holds, expiry, provenance |
| Invitation / Guest | eventId, contacts facultatifs, templateVersion, RSVP, capacity |
| Ticket / TicketType | eventId, sessionId, category, orderLineId, issuance/refund status |
| AccessEntitlement | eventId, guest/attendeeRef, zones, sessions, allowedUses, consumedUses, validity, status |
| Credential | entitlementId, random secret reference, status, issuedAt, revokedAt, rotation |
| Admission / AccessDecision | credential/entitlement, gate, actor, result, reason, idempotencyKey, timestamp |
| StaffBooking / PhysicalOrder | date, location, service, resources, SLA, status, cost |

Noms de tables et migrations finaux restent sujets à revue ; ne pas créer ces tables sans inventaire des modèles existants.

## ADR-004 — États explicites, sans transitions implicites

- Event : DRAFT -> READY -> PUBLISHED/ACTIVE -> COMPLETED -> ARCHIVED ; CANCELED possible selon conditions. PAUSED temporaire et rollback définis contractuellement. Publication doit vérifier ressources, date, règles d'accès, organisation active ; activation indépendante du paiement de toutes les options facultatives.
- Quote : DRAFT -> ISSUED -> ACCEPTED -> EXPIRED/REJECTED.
- Order : CREATED -> PENDING_PAYMENT -> PAID -> FULFILLING -> COMPLETED, avec CANCELED/REFUND_PENDING/PARTIALLY_REFUNDED/REFUNDED/DISPUTED.
- PaymentAttempt : CREATED -> PENDING -> SUCCEEDED/FAILED/EXPIRED/REVERSED. Une tentative échouée ne détruit pas la commande.
- Invite/Ticket : RESERVED -> ISSUED -> DELIVERED -> REVOKED/EXPIRED, sans consommation lors du simple aperçu.
- StaffBooking : REQUESTED -> HELD -> CONFIRMED -> COMPLETED ou RELEASED/CANCELED.
- Définir par machine d'état : acteur, précondition, postcondition, audit, effet quota, idempotence, compensation et code d'erreur.

## ADR-005 — Flux de paiement fiable et réconciliable

**ARCH-06** Backend initie chaque tentative ; page de paiement via fournisseur vérifié ; callback navigateur = information non probante.

**ARCH-07** Webhooks de paiement authentifiés selon la signature réelle du fournisseur, horodatés, dédoublonnés par identifiant d'événement ; machine d'état avec transaction et outbox pour l'émission. Ne jamais débiter deux fois un quota après un retry.

**ARCH-08** Vérifier montant, devise, orderId, provider account, merchant, état final et éventuelle API de vérification avant PAID. Reconciliation quotidienne des écarts, gestion remboursements et contestations.

**ARCH-09** Ne jamais conserver PAN/CVV ni intégrer un formulaire carte maison ; privilégier checkout hébergé/redirect d'un PSP autorisé. L'étendue PCI dépend de l'intégration réelle et doit être revue.

**ARCH-10** USD comme devise de calcul/configuration de catalogue initiale possible ; chaque commande stocke des montants entiers en sous-unités, devise réelle, taux FX horodaté et frais/taxes. Une présentation CDF n'autorise pas à réutiliser une valeur USD sans snapshot de conversion et réconciliation. Aucun taux fixe prétendu actuel.

## ADR-006 — Génération et protection QR

- Secret opaque aléatoire avec entropie >=128 bits ; unique et non réutilisable ; pas de séquence/incrément susceptible d'énumération.
- Évaluation sécurité du stockage : empreinte/lookup avec pepper si compatible aux contraintes d'index et de résolution, ou secret chiffré ; pas de migration sauvage du qr_value historique.
- Pour V1, conserver le QR opaque de contrôle et le lien RSVP distincts. Pour V2, appliquer ADR-014 : le QR unique encode l'URL HTTPS canonique prévue pour l'invitation ; son token est un secret porteur. Ne jamais le divulguer dans logs, télémétrie, analytics, Referer, erreurs ou paramètres de requête. Les pages RSVP et la décision d'accès restent des opérations distinctes.
- Rotation/révocation atomique ; émission liée à l'entitlement ; une admission vérifie le droit courant côté serveur.
- Pour les anciennes invitations QR externe, maintenir l'import et les lectures de compatibilité jusqu'à plan de retrait explicitement approuvé.

## ADR-007 — Asynchronisme limité, pas d'exécution silencieuse

Introduire une outbox transactionnelle pour email/WhatsApp/SMS, PDF, exécution d'impressions et événements de paiement. Réessais bornés, déduplication, DLQ/quarantaine et observabilité. Aucune tâche externe ne conditionne la validation en base d'un paiement sans mécanisme de compensation et statut observable.

## ADR-008 — Offline et haute fiabilité

Online-first central pour décisions finales. Réseau mobile de secours, dispositifs scannant en ligne, procédure superviseur en mode dégradé ; ne jamais promettre un contrôle double-entrée offline global. Si futur edge sur site : un seul arbitre de consommations pendant une partition, protocole de resynchronisation et preuve de robustesse avant activation commerciale.

## Stratégie de migration

1. Ajouter les nouvelles colonnes/tables et index non bloquants, avec lecture des anciennes valeurs.
2. Backfill tenant/event sur clones ; quarantaines pour incohérences historiques.
3. Écrire et exécuter tests d'invariants multi-tenant et de capacités.
4. Basculer les API vers nouvelle autorité derrière feature flags ; cohabiter avec legacy pendant la fenêtre de compatibilité.
5. Retirer contraintes globales seulement après inventaire et maintien des contraintes équivalentes par événement.
6. Supprimer champs/compatibilité seulement après télémétrie prouvant absence d'usage, communication et plan de récupération.
7. Chaque migration Flyway est additive et non réécrite ; restaurer base depuis backup, jamais « rollback SQL » improvisé en production.

## Conséquences

Architecture moins rapide à amorcer qu'un simple CRUD, mais elle préserve la sécurité d'accès et la capacité de vendre des produits distincts. L'unification des droits d'accès constitue le pivot technique de P4/P5, non une obligation de réécrire tous les modules dès P1.

## Décisions de conception additionnelles — 7 novembre 2026

- **ADR-009 :** eventKind, admissionMode et documentKind sont indépendants ; EventSession et Venue composent un événement multi-cérémonies. Pas de rôle ou droit implicitement créé par type d'événement.
- **ADR-010 (rectifié) :** DocumentDefinition émis une fois, payload métier contrôlé par le backend ; les clients Web/Android produisent localement les PDF/PNG/JPEG/WebP, sans DocumentArtifact binaire serveur. Seul AccessEntitlement/Credential gouverne l'accès, une annonce n'a pas de QR d'admission, les exports ne reconsomment aucun quota. Voir [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md).
- **ADR-011 :** AgencyDelegation exige consentement du client, portée, expiration, révocation et audit ; aucune lecture inter-tenant implicite.
- **ADR-012 :** migrations uniquement additives et compatibles V1 ; respecter les QR externes historiques, l'OpenAPI actuel et les protections transactionnelles. Aucune route/table candidate de [27](27-CONTRATS-DONNEES-POLITIQUES.md) ne devient obligatoire sans inventaire et ADR d'implémentation.

Voir [25](25-TAXONOMIE-EVENEMENTS-DROITS.md) et [26](26-RENDU-PDF-IMAGE-PARTAGE.md).

## ADR-013 — Source Figma uniquement et politique sans fichier serveur

Le catalogue initial de **30 masters** est décrit en [31](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md) ; seuls les assets non personnels et manifests validés sont déployés côté clients. Aucun document nominatif final ne transite sous forme de fichier par backend, worker, CDN, stockage ou backup. QR/droits restent sous contrôle serveur, les données de rendu sont retournées en JSON minimal sous autorisation. Cette décision prévaut sur toute mention antérieure de DocumentArtifact serveur ou rendu asynchrone backend. Référence [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md).


## QR unifié RSVP / accès — norme prioritaire du 7 novembre 2026

**ADR-014 — QR URL unifié à deux contextes de lecture :** URL HTTPS token opaque, origine allowlist, page publique RSVP à droits limités et resolveur d'admission exclusivement authentifié/autorisé. Le backend est autorité pour le check-in ; QR et document visuel sont rendus sur appareil. Modèle migratoire versionné : QR V1 brut et token RSVP V1 continuent leurs comportements historiques ; QR V2 unique pour les deux usages. Récupération inter-appareils : token chiffré au repos avec contrôles ou rotation explicite, jamais reconstitution depuis hash. Norme [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).
