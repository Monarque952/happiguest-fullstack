# F2 — Portail Web Opérations : état de livraison

Date : 29 décembre 2026

## Livré dans cette tranche

- contrat TypeScript pour zones, portes, décision et admission ;
- service client sur `/api/v1/events/{eventId}/access` ;
- chargement des zones et portes actives de l’événement sélectionné ;
- sélection explicite de zone et de porte avant lecture ;
- lecture QR par caméra existante ou saisie manuelle ;
- résolution serveur avant toute admission ;
- admission seulement sur décision `ADMIT` ;
- affichage distinct d’une décision refusée ou à revoir ;
- conservation du refus officiel avec motif et idempotence ;
- clé d’idempotence et `clientRequestId` stables pour une même tentative ;
- état de succès, reprise, erreurs réseau/API et absence de configuration ;
- préservation de la règle QR : le contenu reste dans le corps POST et n’est
  jamais construit dans l’URL.

## Vérifications exécutées

- test contrat service QR : passé (URL sans token, corps POST exact) ;
- test contrat admission : passé (porte, `clientRequestId`,
  `Idempotency-Key`) ;
- `npm run typecheck` : passé ;
- `npm run lint` : passé après correction de la règle React ;
- `npm run build` : passé, route `/checkins/control` générée ;
- `git diff --check` : passé ;
- test backend ciblé `AccessControlServiceTest` : passé avec Testcontainers ;
- audit Edge non authentifié : route protégée et retour login observés.

## État de clôture

`READY_FOR_REVIEW` pour revue et test authentifié terrain.

La clôture F2 exige encore un test réel avec un compte autorisé, un événement
actif, une zone/porte active, un QR V1 ou UQR de test, puis la preuve des cas
`ADMIT`, refus, capacité insuffisante, retry idempotent et caméra indisponible.
Ces points ne sont pas déclarés réussis sans exécution réelle. Le backend
applicatif n’était pas disponible sur les ports locaux vérifiés pendant cet
audit ; aucune session Edge authentifiée n’a donc été fabriquée ni simulée.

