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
- DocumentDefinition : documentKind, source métier, état émission, template version/révision/locale en base. Aucun DocumentArtifact binaire côté serveur ; état, format et hash de fichier restent locaux sur l'appareil.
- AgencyDelegation : agencyOrgId, clientOrgId, event scope/permissions, début/expiration, émetteur/acceptation, révocation/audit. Une agence ne possède pas les données de son client et ne peut pas s'octroyer un scope via le seul client.
- ServiceBooking, Quote, Order, PaymentAttempt, CommercialEntitlement restent distincts des droits d'admission.

## Règles API candidates compatibles V1 — données uniquement

Conserver /api/v1 et réconcilier le contrat OpenAPI existant. Routes de conception à valider :
- CRUD contrôlé de sessions/lieux, invitations de groupe, délégations et droits.
- POST d'émission métier idempotente : droit/credential et document logique, **aucun fichier produit**.
- GET /api/v1/events/{eventId}/documents/{documentId}/render-payload?revision=... : renvoie **JSON** des champs autorisés, template/version et credential uniquement si accès permis ; HTTPS + Cache-Control: no-store, sans rendu binaire.
- POST de réémission/révocation : effets sur droits/credential auditables.
- Endpoints séparés pour paiement/attribution Ticket et Accreditation, sans passer par une route d'invitation permettant de contourner la preuve de paiement.
- **Interdit** : POST /render-requests serveur, /render-jobs serveur, GET /artifacts/{id}/download, stockage de fichiers PDF/image, worker ou cache de rendus.

Toute progression de rendu PDF/PNG/JPEG/WebP, contrôle du QR et sauvegarde sont **dans le client Web/Android** ; erreurs et reprises locales ne modifient pas quota commercial ni paiement. Schéma et protocole complets en [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md).

## Machines d'états à ne pas confondre

| Domaine | États (proposition) | Transition sensible |
|---|---|---|
| Document | DRAFT, READY, ISSUED, REVISED, REVOKED, EXPIRED | ISSUE consomme éventuellement quota commercial ; RENDER non |
| Rendu (local, non persistant au serveur) | QUEUED, PROCESSING, READY, FAILED, SAVED | Réessai local sans nouvel accès ou débit |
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
7. Aucun fichier PDF/image d'invitation, ticket, badge, pass ou annonce n'est conservé/généré sur le serveur, même temporairement ; seules les données métier structurées et credentials protégés sont servis aux appareils habilités.
8. Migration expand/migrate/contract forward-only, snapshot backup vérifié avant promotion, prise en compte des données V1 et QR externes ; aucune édition de Flyway V1..V11. Pas de duplicata de moteur d'admission.
9. Toutes les décisions sur versions / droits appliquées côté backend ; interfaces et exports dérivent des snapshots métier.
10. Pas d'identification biométrique, de stockage de paiement carte ou d'envoi commercial tiers sans ADR et audit spécifiques.

## Dépendances et arbitrages

- La création de sessions/venues doit être conçue en P2 avec compatibilité V1 ; aucun code de gestion multi-portes n'est prétendu opérationnel avant P4.
- Le mode agence exige étude des memberships existants et tests BOLA sur lecture, écriture, export, téléchargement et révocation ; pilotage manuel autorisé seulement si légitime et audité.
- Les transactions de billetterie ont leurs propres règlements, remboursements et obligations juridiques : ne pas réutiliser un paiement d'invitation comme paiement d'un ticket.
- Les moteurs de génération PDF/images seront exclusivement des moteurs **clients Web/Android** ; les assets sources non personnels viennent de Figma ; aucun moteur de rendu serveur. Vérifier les licences, contraintes mémoire et la sauvegarde locale.
- La sémantique « changement de session après émission » est à arbitrer explicitement entre correction de document, réémission et remboursement.

## Tests DOM

DOM-01 isolation nouvelle API ; DOM-02 mandat agence expiré ; DOM-03 session d'un autre événement ; DOM-04 rendu **local** répété sans fichier serveur ; DOM-05 même QR sur PDF/image ; DOM-06 ticket impayé sans droit ; DOM-07 session modifiée et credential révoqué ; DOM-08 récupération payload interdite après révocation permission ; DOM-09 admission groupe concurrente ; DOM-10 V1 sans EventSession. Ajouter NS-01..10 et CAT-01..07.


## QR unifié RSVP / accès — norme prioritaire du 7 novembre 2026

**Contrat UQR :** un `UnifiedInvitationCredential` logique versionné (nom à rapprocher des entités SQL V1), token opaque hashé pour vérification et, si nécessaire pour re-rendu, chiffré au repos sous contrôle ; `render-payload` donne `unifiedQrUrl` seulement à client habilité. Scanner Android transmet URL intégrale à une route **authentifiée** avec event/session/gate et ne navigue pas. Le site invité résout le même token sans pouvoir admettre. Règles rétrocompatibles : QR brut V1 et token RSVP V1 continuent ; aucun double QR en V2. [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).
