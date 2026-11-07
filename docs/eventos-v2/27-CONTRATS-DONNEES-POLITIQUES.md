# 27 — Contrats de domaine et stratégie de migration EventOS V2 enrichie

**Statut : blueprint proposé, non implémenté, 7 novembre 2026.** À réconcilier avec OpenAPI, migrations SQL et modèles présents avant toute PR. Ce document spécifie des invariants, pas des noms SQL imposés à l'aveugle.

## Noyau commun et discriminants

- Event : organizationId, eventKind, admissionMode, timezone, statut, visibility, publishedRevision.
- EventSession : eventId, sessionKind/displayName, startsAt/endsAt, venueId, capacity, status. Un événement V1 sans session explicite reçoit une session logique par compatibilité sans migration destructive.
- Venue : adresse textuelle, géolocalisation facultative, liens d'itinéraire whitelistés HTTPS si autorisés, notes d'accès ; plusieurs sessions peuvent partager un lieu.
- RecipientGroup : événement, groupe, nombre maximal bénéficiaires, participants facultativement identifiés, choix RSVP, consentement.
- Invitation : document d'invitation, recipientGroupId, sessionScopes, statut, templateVersion ; une invitation n'est pas un ticket ni une transaction financière.
- TicketType/Ticket : événement/session/catégorie/prix snapshot, ligne de commande ou allocation gratuite, propriétaire/transfert selon contrat, statut et droits d'accès.
- Accreditation : eventId, personne/entité, rôle autorisé, scope de session/zone, dates, approbation/révocation auditée ; jamais une commande payée par défaut.
- AccessPass : usageMax et fenêtres de réentrée, source de droit, consommations et révocation.
- AccessEntitlement : autorisation tenant/event/session/zone/capacité/usage, issu d'une source métier explicite. Credential : secret opaque associé et révocable. Admission : consommation transactionnelle distincte.
- DocumentDefinition : documentKind, objet source, état émission, template version, révision, locale et champ de schéma. DocumentArtifact : format/profil/hash/état de rendu du document.
- AgencyDelegation : agencyOrgId, clientOrgId, event scope/permissions, début/expiration, émetteur/acceptation, révocation/audit. Une agence ne possède pas les données de son client et ne peut pas s'octroyer un scope via le seul client.
- ServiceBooking, Quote, Order, PaymentAttempt, CommercialEntitlement restent distincts des droits d'admission.

## Règles API (routes illustratives — non garanties)

Avant création d'API, inventorier les endpoints déjà livrés ; conserver /api/v1 compatible avec V1 et SDK. Les routes suivantes sont **candidates**, noms exacts à arbitrer en ADR et OpenAPI :
- CRUD contrôlé sessions/venues depuis événement et délégations d'agence acceptées.
- Invitation group draft + RSVP partiel + émission idempotente avec sessions autorisées.
- POST /api/v1/events/{eventId}/documents/{documentId}/render-requests : corps (format, profileId, locale, revision) ; retourne jobId/status PENDING/READY/FAILED. Pas de documentId accessible inter-tenant.
- GET /api/v1/events/{eventId}/render-jobs/{jobId} : statut sans credential ni données non autorisées.
- GET /api/v1/events/{eventId}/artifacts/{artifactId}/download : vérification auth, droits, expiration, réponse stream/redirection URL signée courte après autorisation ; jamais secret QR dans URL.
- POST /api/v1/events/{eventId}/documents/{documentId}/reissue : motif, effet explicite sur credential, tests idempotents.
- Ticket purchase/allocation et accreditation issuance sont des routes **séparées**, non un « emit-any-document » contournant la validation de paiement.
- Agent : endpoint de décision unique sur entitlement + session/gate, les permissions sont vérifiées côté backend.

Exigences transversales : idempotence scindée par opération ; If-Match/version sur mutations de brouillon ; erreurs cohérentes ; 202 pour rendu asynchrone ; job d'outbox et retries bornés ; protections anti-énumération ; validation MIME des uploads et limite payload ; vérification RGPD/RDC applicable avant traitement de données client ; observations sans secret.

## Machines d'états à ne pas confondre

| Domaine | États (proposition) | Transition sensible |
|---|---|---|
| Document | DRAFT, READY, ISSUED, REVISED, REVOKED, EXPIRED | ISSUE consomme éventuellement quota commercial ; RENDER non |
| Rendu | QUEUED, PROCESSING, READY, FAILED, EXPIRED | Retry d'une même variante sans doublon |
| Credential | ACTIVE, ROTATED, REVOKED, EXPIRED | ROTATE invalide ancien secret |
| RSVP | PENDING, ACCEPTED, PARTIAL, DECLINED, REVOKED | Ne crédite pas paiement ni admission |
| Ticket | RESERVED, ISSUED, USED, CANCELED, REFUNDED | Payé vérifié ou allocation gratuite autorisée |
| Accréditation | REQUESTED, APPROVED, ISSUED, REVOKED, EXPIRED | Approbation auditable, scopes explicites |
| Admission | PENDING, ADMITTED, DENIED, REVIEW | ADMITTED seul après transaction centrale |
| Délégation agence | REQUESTED, ACCEPTED, ACTIVE, SUSPENDED, REVOKED, EXPIRED | Acceptation du client et rôles bornés |

Un ticket vendu n'est ni livré ni admis lorsque seul le paiement est en cours ; le document exporté ne constitue jamais une mutation de paiement.

## Invariants SQL / sécurité et rétrocompatibilité

1. Index par organizationId + eventId, FK cohérentes entre Event, Session, Venue, Zone, Tables et droits ; même nom de table autorisé sur deux événements.
2. Un Credential secret actif unique par règle d'émission ; décisions de scan transactionnelles et bornées. Plusieurs documents PDF/PNG d'une même émission réutilisent le même droit sans autoriser une nouvelle entrée.
3. ledger quotas : purchase, reservation, consumption, compensation traçables. Un export supplémentaire ne crée pas une charge ni un quota consommé.
4. RSVP groupe et admission groupe ont des plafonds distincts, transitions atomiques, aucune admission négative/double.
5. Ticket paid => proof PSP or free allocation autorisée ; refund/chargeback => effet sur statut d'accès audité même après utilisation.
6. AgencyDelegation tenant A -> tenant B : pas d'accès sans acceptation et scope, compte de service limité, révocation immédiate testée ; éviter rôle global trop permissif.
7. Fichiers d'images et PDFs protégés en stockage privé, URL temporaires, contrôles pour ressources de clients distincts.
8. Migration expand/migrate/contract forward-only, snapshot backup vérifié avant promotion, prise en compte des données V1 et QR externes ; aucune édition de Flyway V1..V11. Pas de duplicata de moteur d'admission.
9. Toutes les décisions sur versions / droits appliquées côté backend ; interfaces et exports dérivent des snapshots métier.
10. Pas d'identification biométrique, de stockage de paiement carte ou d'envoi commercial tiers sans ADR et audit spécifiques.

## Dépendances et arbitrages

- La création de sessions/venues doit être conçue en P2 avec compatibilité V1 ; aucun code de gestion multi-portes n'est prétendu opérationnel avant P4.
- Le mode agence exige étude des memberships existants et tests BOLA sur lecture, écriture, export, téléchargement et révocation ; pilotage manuel autorisé seulement si légitime et audité.
- Les transactions de billetterie ont leurs propres règlements, remboursements et obligations juridiques : ne pas réutiliser un paiement d'invitation comme paiement d'un ticket.
- Le stockage et les moteurs de PDF/images doivent faire l'objet d'une décision d'implémentation après prototype, avec calcul des coûts de rendu et d'archivage. Pas de nouvelle dépendance lourde automatiquement imposée.
- La sémantique « changement de session après émission » est à arbitrer explicitement entre correction de document, réémission et remboursement.

## Tests DOM

DOM-01 inter-tenant de chaque nouvelle route ; DOM-02 lien d'agence expiré / refusé ; DOM-03 session d'un autre événement ; DOM-04 render job rejoué ; DOM-05 même QR PDF/image ; DOM-06 paiement ticket en attente => zéro droit ; DOM-07 changement de session et révocation ; DOM-08 export d'artefact interdit après révocation permission ; DOM-09 groupe sous concurrence ; DOM-10 rétrocompatibilité événements V1 sans EventSession physique.
