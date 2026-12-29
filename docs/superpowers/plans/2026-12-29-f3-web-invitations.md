# F3 — Portail Web Opérations : invitations, capacité et import V2

## Objectif

Compléter `clients/web` pour qu’un opérateur autorisé puisse préparer un import
CSV, examiner les erreurs, le committer de façon idempotente et suivre les
capacités, RSVP, consentements et credentials sans opération hors système.

## Périmètre

- consommation des contrats backend F3 existants ;
- import CSV local avec prévisualisation serveur puis commit explicite ;
- affichage ligne par ligne des erreurs, doublons et lignes valides ;
- clé d’idempotence stable pendant une tentative et retries sûrs ;
- analytics invitations/RSVP/UQR/refus/import/quota ;
- configuration RSVP et consentement versionné ;
- aucun affichage ou journalisation d’URL UQR/bearer ;
- aucune modification backend, migration, Android ou site public.

## Critères d’acceptation

1. Un fichier non sélectionné, vide ou invalide ne peut pas être committé.
2. Une prévisualisation avec ligne invalide/doublon bloque le commit et détaille
   les motifs par ligne.
3. Le commit envoie le CSV et une clé stable ; un retry ne crée pas de second
   import côté client et n’affiche jamais les URLs retournées par le backend.
4. Les cartes analytics affichent invitations, RSVP, confirmés, admis, refus,
   imports et quota pour l’événement sélectionné.
5. La politique RSVP et le consentement peuvent être lus/modifiés avec les
   droits backend, une confirmation de sauvegarde et un état d’erreur/reprise.
6. Les écrans sont utilisables à 320 px, clavier et états loading/empty/error.

## Vérifications prévues

- tests services : corps CSV, idempotency key, absence d’URL bearer dans la vue ;
- tests composant : blocage des lignes invalides et rendu des erreurs ;
- typecheck, lint, tests, build et diff whitespace ;
- E2E local synthétique : preview valide/invalide, commit rejoué, analytics et
  mise à jour RSVP ;
- CI sur la PR puis CI post-fusion sur le SHA de `main`.

## Limites explicites

Cette tranche ne fournit pas le renderer Figma/local ni l’espace Guest Web,
n’émet aucun fichier et ne déploie pas en production. Les masters Figma et les
preuves UQR/MEDIA complètes restent gouvernés par les gates EventOS V2.
