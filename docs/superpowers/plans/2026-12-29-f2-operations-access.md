# F2 — Portail Opérations : contrôle d’accès terrain

## Objectif

Rendre le poste web Opérations exploitable sur le terrain avec le contrat
backend d’accès déjà livré, sans modifier le backend, les autres clients ni la
norme QR unifiée.

## Périmètre

- charger les zones et portes actives de l’événement sélectionné ;
- scanner avec caméra ou saisir le contenu QR sans le placer dans une URL ;
- demander la décision au backend avant toute admission ;
- afficher clairement `ADMIT`, refus et revue manuelle ;
- permettre l’admission uniquement après une décision `ADMIT` ;
- réutiliser une même clé d’idempotence pour une nouvelle tentative identique ;
- gérer les erreurs, absence de contexte événement, caméra indisponible et
  absence de porte configurée ;
- conserver une interface utilisable à 320 px et au clavier.

## Hors périmètre

- aucune modification Kotlin/Ktor, DB, migration, rôle ou règle de sécurité ;
- aucune génération, conservation ou journalisation de QR côté serveur ;
- aucun flux paiement, ticketing ou mode offline ;
- aucune refonte du site public.

## Validation

- tests Vitest du service et du parcours décision/admission ;
- typecheck, lint, build et `git diff --check` du client web ;
- audit visuel réel du login et du poste de contrôle dans Edge ;
- rapport F2 avec limites explicites si un parcours authentifié ne peut pas être
  exercé sans session de test.

