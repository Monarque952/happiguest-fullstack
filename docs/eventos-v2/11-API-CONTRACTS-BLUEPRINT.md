# 11 — Blueprint des API V2, contrats métier et erreurs

**Statut :** proposition de contrat à traduire en OpenAPI après P1 ; les routes ici ne sont pas encore implémentées. Versionnement conservé sous /api/v1 autant que compatible avec le dépôt ; ne pas dupliquer des endpoints existants sans inspecter backend/src/main/resources/openapi/happiguest.yaml.

## 1. Conventions impératives

- JSON UTF-8 ; timestamps RFC3339 timezone-aware en UTC sur fil, fuseau IANA propre à l'événement conservé pour affichage.
- Auth backend, tenant résolu depuis membership actif, pas depuis un paramètre arbitraire. Routes publiques séparées des routes organisateur.
- Identifiants serveur UUID non séquentiels. Le QR V2 prévu contient une URL HTTPS à token opaque ; ne jamais recopier cette URL dans les paramètres d'API, métriques, logs, traces, erreurs ou Referer. Voir [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).
- Error envelope cohérent avec le backend V1 : status HTTP, code stable, message sûr, requestId, fieldErrors facultatifs ; adapter les noms à l'enveloppe existante.
- Idempotency-Key sur mutations créant paiement, commande, droits, invitation/billet ou admission ; scope (principal, opération, tenant, payload canonicalisé) et TTL documentés.
- Concurrence optimiste sur modifications via version/If-Match lorsque pertinent, pas overwrites silencieux.
- Pagination cursor/keyset ou système existant, interrogeable par eventId et tenant autorisés.
- Réponse 202 + état PENDING pour travaux externes (impression, envoi, paiement), jamais faux 200 livré.
- Codes attendus : 400 invalid shape, 401 unauthenticated, 403 forbidden, 404 non-accessible/not found, 409 conflict/idempotency, 422 rule failed, 429 abuse, 503 provider unavailability ; choisir conformément à la politique API existante et documenter.
- Transactions et ledger de consommation atomiques ; aucune écriture de quota côté UI.

## 2. Surface REST de référence (à confronter à OpenAPI)

| Domaine | Route proposée | Accès | Résultat |
|---|---|---|---|
| Accounts | POST /api/v1/auth/register | Public protégé | Compte en attente vérification (pas login autom. si non vérifié) |
| Accounts | POST /api/v1/auth/verify-contact | Token de vérification | Compte validé |
| Accounts | POST /api/v1/auth/password-reset/request | Public limité | Réponse neutre anti-énumération |
| Accounts | POST /api/v1/auth/password-reset/confirm | Token de récupération | Secret renouvelé, sessions invalidées |
| Organizations | POST /api/v1/organizations | Connecté vérifié | Création + propriétaire dans une transaction |
| Organizations | GET /api/v1/organizations/mine | Connecté | Organizations visibles et rôle actif |
| Events | POST /api/v1/organizations/{orgId}/events | Owner/gestionnaire | Brouillon |
| Events | POST /api/v1/events/{eventId}/publish | Owner/gestionnaire autorisé | Transition explicite ACTIVE |
| Events | GET /api/v1/events/{eventId}/configuration | Membership autorisé | Mode, capacité, sessions, zones, état |
| Catalog | GET /api/v1/catalog/offers?country=CD | Public | Versions de prix accessibles, non décisives |
| Pricing | POST /api/v1/events/{eventId}/quotes | Owner/finance | Quote calculée côté serveur |
| Orders | POST /api/v1/orders | Principal payeur autorisé | Order liée à quote valable |
| Orders | GET /api/v1/orders/{orderId} | Payeur/finance autorisée | État serveur, totaux et lignes |
| Payment | POST /api/v1/orders/{orderId}/payment-attempts | Payeur | URL/intent du provider approuvé |
| Payment | POST /api/v1/payment-webhooks/{provider} | PSP vérifié, pas principal utilisateur | Événement validé et dédupliqué |
| Entitlement | GET /api/v1/events/{eventId}/usage-rights | Owner/gestionnaire | Quotas consommés/réservés/restants |
| Invitations | POST /api/v1/events/{eventId}/invitations/batch | Owner/gestionnaire | Émission en lot avec idempotence |
| Invitations | POST /api/v1/events/{eventId}/invitation-imports | Owner/gestionnaire | Traitement CSV validé avec preview |
| Invitations | POST /api/v1/invitations/{id}/issue | Permission émission | Document final et credential géré serveur |
| Tickets | POST /api/v1/events/{eventId}/ticket-types | Owner/gestionnaire | Catégories validées |
| Tickets | POST /api/v1/events/{eventId}/ticket-orders | Acheteur/public sous politique | Réservation bornée et checkout |
| Tickets | GET /api/v1/me/tickets | Acheteur authentifié | Billets détenus |
| Access | POST /api/v1/access/resolve | Agent assigné | Décision prévisionnelle sans consommation |
| Access | POST /api/v1/access/admit | Agent assigné | Consommation transactionnelle |
| Services | POST /api/v1/events/{eventId}/service-bookings | Owner | Ressources held ou demande de devis |
| Reporting | GET /api/v1/events/{eventId}/metrics | Autorisé | Stats événement sans fuite cross-tenant |

Les endpoints check-in V1 existants ne doivent pas être retirés avant compatibilité des scanners ; prévoir une façade d'adaptation.

## 3. DTOs conceptuels (à préciser en OpenAPI)

### QuoteRequest

`{eventId, countryCode:"CD", priceCurrency:"USD", lines:[{sku:"HG-INV-SELF", quantity:100, options:{templateId:"..."}}], couponCode:null}`

Le serveur résout produits, limites, prix, taxes, frais, disponibilité ; retour contient id, versionCatalogue, expiration, breakdown, total, devise, policyVersion et serviceHolds. `total` en unités mineures, jamais un float client.

### Order

`{id, quoteId, tenantId, eventId, status:"PENDING_PAYMENT", currency, amountsMinor:{base,discount,tax,providerFee,total}, acceptedTermsVersion, createdAt}`

Transition PAID uniquement après `PaymentVerification` authentifiée ; ne pas accorder de quota avec status PENDING_PAYMENT.

### CommercialEntitlement

`{id, orderLineId, organizationId, eventId, sku, purchasedQuantity, reservedQuantity, consumedQuantity, expiresAt, version}`.

Invariant : `purchasedQuantity >= reservedQuantity + consumedQuantity >= 0` selon définition des annulations, autoriser ajustement par ledger compensatoire uniquement. Idempotence emission (orderLineId + emissionOperationId).

### AccessEntitlement

`{id, eventId, participantRef, sourceKind, sourceId, allowedUses, consumedUses, zoneIds, sessionIds, validFrom, validTo, status}`.
La session/zone est validée serveur et incluse dans la résolution ; pas d'usage inter-événement même si token QR découvert.

### ScanResponse

`{result:"ADMIT"|"DENY"|"REVIEW", reasonCode, eventId, gateId, decisionId, serverTime, remainingUses, display:{maskedDisplayName,accessLabel}}`. Les résultats en échec ne révèlent pas de PII d'un autre événement.

## 4. Protocole d'idempotence

- Prendre une clé unique fournie par client sur POST critique ; serveur associe hash du payload canonique et tenant.
- Même clé + même corps => même résultat logique (même orderId, invitationId, paymentAttemptId), jamais nouveau débit.
- Même clé + corps différent => HTTP409 avec code stable IDEMPOTENCY_CONFLICT.
- Protéger avec unique DB et transaction, y compris sous appels simultanés.
- Webhook PSP utilise clé/provider event ID distinct du header client. Exiger vérification signature réelle et séquence monotone des états.
- Expiration TTL définie au regard du cycle de paiement ; déduplication des paiements/émissions ne peut reposer uniquement sur TTL court de 24 h.
- Corrélation requestId et journal événement sans secrets.

## 5. Autorisations minimales

- Création org par utilisateur vérifié, owner attribué atomiquement.
- Publication événement et commandes par membre assigné au tenant ; support plateforme non autorisé sans mandat audité.
- Emission invitation/billet contrôlée par droits commerciaux et privilège événement, deux vérifications indépendantes.
- Scan uniquement dans mission event + gate + zone autorisée et compte actif.
- Contacts d'invités, paiements et exports strictement au rôle et contexte autorisés.
- Ne jamais exposer le credential secret par endpoint de liste générale ; canal final contrôlé et durée.

## 6. Cohérence et compatibilité

Chaque ajout REST suit séquence : modèles -> OpenAPI -> backend -> test contractuel -> TypeScript/Kotlin SDK -> UI -> E2E. Les schémas manquants ne sont pas devinés ; les routes existantes et leurs rôles doivent être inventoriés d'abord.

**Interdiction :** traiter le présent blueprint comme un endpoint disponible, ou demander à un front de contourner le backend pour avancer visuellement.

## Contrats supplémentaires proposés — 7 novembre 2026

Voir [27](27-CONTRATS-DONNEES-POLITIQUES.md) pour EventSession, Venue, RecipientGroup, DocumentDefinition, AgencyDelegation et la séparation Ticket/Accreditation/Invitation. **Aucun DocumentArtifact binaire ni RenderJob serveur** conformément à [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md). Les routes de 27 sont **indicatives**, à confronter à l'OpenAPI V1 avant développement.

Après émission métier unique, **GET render-payload renvoie uniquement JSON** (template/version, profils, champs sémantiques minimisés, credential à l'acteur habilité) sous HTTPS/no-store ; tout rendu PDF/PNG/JPEG/WebP et sauvegarde s'effectue **sur appareil client**. Aucun job/rendu/téléchargement de fichier côté serveur. Le réexport local ne modifie ni quota, ni paiement, ni AccessEntitlement/Credential. Billet payant bloqué jusqu'à preuve serveur ; preview sans QR actif. Voir [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md).


## QR unifié RSVP / accès — norme prioritaire du 7 novembre 2026

**Contrat UQR candidat :** URI canonique HTTPS `/i/{opaqueToken}` transmise via `unifiedQrUrl` au renderer local par payload JSON autorisé ; GET/PUT publics RSVP restent distincts du **POST protégé de résolution de QR** en contexte agent/event/session/gate, puis de l'opération transactionnelle d'admission. Réconcilier avec `/api/v1/invitations/resolve` et `/api/v1/check-ins` V1 ; aucun `GET /i/...` ne doit déclencher de check-in. Origines allowlist, tokens jamais en logs ; aucun fichier généré sur serveur. Norme [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).
