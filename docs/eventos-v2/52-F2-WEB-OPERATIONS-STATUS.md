# F2 — Portail Web Opérations : état de livraison

Date : 29 décembre 2026

## Livré dans cette tranche

- contrat TypeScript pour zones, portes, décision et admission ;
- service client sur `/api/v1/events/{eventId}/access` ;
- chargement des zones et portes actives de l’événement sélectionné ;
- chargement et sélection explicite de la session opérationnelle active ;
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
- backend local dédié démarré sur PostgreSQL isolé, `GET /ready` : HTTP 200 ;
- parcours authentifié local avec compte administrateur synthétique : session,
  zone et porte chargées dans le portail ;
- résolution d’un UQR synthétique : `ADMIT` ;
- admission locale de 1 personne puis de 2 personnes : capacité totale atteinte ;
- nouvelle résolution après capacité atteinte : `DENY`, motif « Capacité déjà
  consommée. » ;
- saisie d’un QR non canonique : rejetée par l’API avec `VALIDATION_ERROR` ;
- caméra indisponible : état d’erreur et saisie manuelle affichés.

## État de clôture

`READY_FOR_REVIEW` — implémentation et parcours local F2 vérifiés.

Le parcours authentifié a été exécuté avec des données synthétiques locales,
sans modification du backend applicatif, de la base de production ou des autres
clients. Les tests automatisés couvrent le contrat POST, l’absence de token dans
l’URL et l’idempotence. Le test backend complet n’est pas déclaré ici : seul le
test ciblé `AccessControlServiceTest` a été exécuté avec succès.

La production n’a pas été déployée dans cette tranche. Avant fusion, une revue
du diff et une CI verte sur le commit exact restent nécessaires ; avant une
mise en production, il faut appliquer les procédures de sauvegarde, rollback et
validation opérationnelle prévues par les règles du dépôt.

